package com.aijavamentor.service;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.BudgetExceededException;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.properties.QuestionProperties;
import com.aijavamentor.properties.TopicsProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuestionPoolService - управление пулом вопросов")
class QuestionPoolServiceTest {

    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;
    private static final ContentType UNSUPPORTED_CONTENT = ContentType.CODE_REVIEW;
    private static final int LIMIT = 20;
    private static final int REFILL_THRESHOLD = 10;
    private static final long LOCK_WAIT_SECONDS = 20;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionGenerator questionGenerator;

    @Mock
    private QuestionProperties questionProperties;

    @Mock
    private TopicsProperties topicsProperties;

    @Mock
    private QuestionRankingService rankingService;

    @Mock
    private QuestionCacheService questionCacheService;

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private BudgetService budgetService;

    @InjectMocks
    private QuestionPoolService questionPoolService;

    @Test
    @DisplayName("ensureAvailable - ничего не делает когда пула хватает и рейтинг заполнен")
    void ensureAvailable_shouldDoNothing_whenPoolSufficientAndRankingPresent() {
        // given
        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(LIMIT);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(rankingService.isEmpty(TOPIC.name(), CONTENT)).thenReturn(false);

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 5);

        // then
        verify(redissonClient, never()).getLock(anyString());
        verify(questionGenerator, never()).generate(any(), any(), anyInt());
        verify(rankingService, never()).replace(anyString(), eq(CONTENT), anyMap());
    }

    @Test
    @DisplayName("ensureAvailable - только перестраивает рейтинг когда пула хватает, но рейтинг пуст")
    void ensureAvailable_shouldRebuildRanking_whenPoolSufficientButRankingEmpty() {
        // given
        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(LIMIT);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(rankingService.isEmpty(TOPIC.name(), CONTENT)).thenReturn(true);
        when(questionRepository.findByTopicNameAndContentType(TOPIC, CONTENT))
                .thenReturn(List.of(TestData.question().usedCount(3).build()));

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 5);

        // then
        verify(rankingService).replace(eq(TOPIC.name()), eq(CONTENT), anyMap());
        verify(redissonClient, never()).getLock(anyString());
        verify(questionGenerator, never()).generate(any(), any(), anyInt());
    }

    @Test
    @DisplayName("ensureAvailable - доливает пул под локом когда вопросов не хватает")
    void ensureAvailable_shouldGenerateBatch_whenRefillNeeded() throws InterruptedException {
        // given
        int total = 5;
        int expectedBatchSize = LIMIT - total;
        List<Question> batch = IntStream.range(0, 5)
                .mapToObj(i -> TestData.question().usedCount(0).build())
                .toList();

        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(total);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(questionProperties.theory()).thenReturn(generationConfig());

        RLock lock = mock(RLock.class);
        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(lock.tryLock(LOCK_WAIT_SECONDS, TimeUnit.SECONDS)).thenReturn(true);
        when(lock.isHeldByCurrentThread()).thenReturn(true);

        when(questionGenerator.generate(TOPIC, CONTENT, expectedBatchSize)).thenReturn(batch);
        when(questionRepository.findByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(batch);

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 5);

        // then
        verify(budgetService).enforceBudget();
        verify(questionGenerator).generate(TOPIC, CONTENT, expectedBatchSize);
        verify(questionRepository).saveAll(batch);
        verify(rankingService).replace(eq(TOPIC.name()), eq(CONTENT), anyMap());
        verify(lock).unlock();
    }

    @Test
    @DisplayName("ensureAvailable - доливает батчами, пока не хватит на длинную сессию")
    void ensureAvailable_shouldGenerateUntilEnough_whenSingleBatchSmallerThanCount() throws InterruptedException {
        // given - пул пуст, батч 4, а сессии нужно 6
        List<Question> batch = questions(4);

        RLock lock = acquiredLock();
        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(0);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(questionProperties.theory()).thenReturn(new QuestionProperties.GenerationConfig(4, 3, 4));
        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(questionGenerator.generate(TOPIC, CONTENT, 4)).thenReturn(batch);
        when(questionRepository.findByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(batch);

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 6);

        // then
        verify(questionGenerator, times(2)).generate(TOPIC, CONTENT, 4);
        verify(questionRepository, times(2)).saveAll(batch);
    }

    @Test
    @DisplayName("ensureAvailable - пустой батч прерывает долив без зацикливания")
    void ensureAvailable_shouldStopRefill_whenGenerationReturnsEmpty() throws InterruptedException {
        // given
        RLock lock = acquiredLock();
        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(0);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(questionProperties.theory()).thenReturn(generationConfig());
        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(questionGenerator.generate(eq(TOPIC), eq(CONTENT), anyInt())).thenReturn(List.of());
        when(questionRepository.findByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(List.of());

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 6);

        // then - повторный вызов модели не делается
        verify(questionGenerator, times(1)).generate(eq(TOPIC), eq(CONTENT), anyInt());
    }

    @Test
    @DisplayName("ensureAvailable - долив останавливается на лимите темы, даже если сессии нужно больше")
    void ensureAvailable_shouldStopAtLimit_whenLimitBelowCount() throws InterruptedException {
        // given - лимит темы 4, а сессии нужно 6
        List<Question> batch = questions(4);
        RLock lock = acquiredLock();

        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(0);
        when(topicsProperties.configFor(CONTENT)).thenReturn(new TopicsProperties.TopicModeConfig(Map.of(TOPIC, 4)));
        when(questionProperties.theory()).thenReturn(generationConfig());
        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(questionGenerator.generate(eq(TOPIC), eq(CONTENT), anyInt())).thenReturn(batch);
        when(questionRepository.findByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(batch);

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 6);

        // then
        verify(questionGenerator, times(1)).generate(eq(TOPIC), eq(CONTENT), anyInt());
    }

    @Test
    @DisplayName("ensureAvailable - исчерпанный бюджет прерывает долив и освобождает лок")
    void ensureAvailable_shouldPropagateBudgetExceeded_andUnlock() throws InterruptedException {
        // given - бюджет кончается перед вторым батчем
        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(0);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(questionProperties.theory()).thenReturn(new QuestionProperties.GenerationConfig(4, 3, 4));
        RLock lock = acquiredLock();
        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(questionGenerator.generate(TOPIC, CONTENT, 4)).thenReturn(questions(4));
        doNothing().doThrow(BudgetExceededException.dailyLimitReached()).when(budgetService).enforceBudget();

        // when & then
        assertThatThrownBy(() -> questionPoolService.ensureAvailable(TOPIC, CONTENT, 6))
                .isInstanceOf(BudgetExceededException.class);
        verify(questionGenerator, times(1)).generate(TOPIC, CONTENT, 4);
        verify(lock).unlock();
    }

    @Test
    @DisplayName("ensureAvailable - не генерирует когда лок захватить не удалось")
    void ensureAvailable_shouldSkipGeneration_whenLockNotAcquired() throws InterruptedException {
        // given
        when(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(5);
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());
        when(questionProperties.theory()).thenReturn(generationConfig());

        RLock lock = mock(RLock.class);
        when(redissonClient.getLock(anyString())).thenReturn(lock);
        when(lock.tryLock(LOCK_WAIT_SECONDS, TimeUnit.SECONDS)).thenReturn(false);

        // when
        questionPoolService.ensureAvailable(TOPIC, CONTENT, 5);

        // then
        verify(questionGenerator, never()).generate(any(), any(), anyInt());
        verify(rankingService, never()).replace(anyString(), eq(CONTENT), anyMap());
        verify(lock, never()).unlock();
    }

    @Test
    @DisplayName("deleteByTopic - чистит кэш и рейтинг до удаления вопросов из Mongo")
    void deleteByTopic_shouldEvictCacheAndRanking_beforeMongoDelete() {
        // given
        Question question = TestData.question().build();
        when(questionRepository.findByTopicNameAndContentType(TOPIC, CONTENT)).thenReturn(List.of(question));

        // when
        questionPoolService.deleteByTopic(TOPIC, CONTENT);

        // then
        InOrder inOrder = inOrder(questionCacheService, rankingService, questionRepository);
        inOrder.verify(questionCacheService).evict(question.getId());
        inOrder.verify(rankingService).remove(TOPIC.name(), CONTENT);
        inOrder.verify(questionRepository).deleteByTopicNameAndContentType(TOPIC, CONTENT);
    }

    @Test
    @DisplayName("enforceSupported - пропускает пару, описанную в topics.yml")
    void enforceSupported_shouldPass_whenPairConfigured() {
        // given
        when(topicsProperties.configFor(CONTENT)).thenReturn(topicConfig());

        // when & then
        assertThatNoException().isThrownBy(() -> questionPoolService.enforceSupported(TOPIC, CONTENT));
    }

    @Test
    @DisplayName("enforceSupported - отвергает пару, которой в topics.yml нет")
    void enforceSupported_shouldThrow_whenPairMissing() {
        // given - у этого типа контента тема не описана
        when(topicsProperties.configFor(UNSUPPORTED_CONTENT))
                .thenReturn(new TopicsProperties.TopicModeConfig(Map.of()));

        // when & then
        assertThatThrownBy(() -> questionPoolService.enforceSupported(TOPIC, UNSUPPORTED_CONTENT))
                .isInstanceOf(InvalidLearningRequestException.class);
    }

    private RLock acquiredLock() throws InterruptedException {
        RLock lock = mock(RLock.class);
        when(lock.tryLock(LOCK_WAIT_SECONDS, TimeUnit.SECONDS)).thenReturn(true);
        when(lock.isHeldByCurrentThread()).thenReturn(true);
        return lock;
    }

    private List<Question> questions(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> TestData.question().usedCount(0).build())
                .toList();
    }

    private TopicsProperties.TopicModeConfig topicConfig() {
        return new TopicsProperties.TopicModeConfig(Map.of(TOPIC, LIMIT));
    }

    private QuestionProperties.GenerationConfig generationConfig() {
        return new QuestionProperties.GenerationConfig(LIMIT, REFILL_THRESHOLD, LIMIT);
    }

}
import {inject, Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable, map} from 'rxjs';
import {environment} from '@env/environment';

import {
  CommonResponse,
  Session,
  SessionResult,
  Question,
  AnswerRequest,
  AnswerResponse,
  TopicStats,
  TopicName,
  LearningMode, SessionLength, ContentType, ClientConfig
} from '@core/models/models';
import {SseEvent, SseService} from '@core/services/sse.service';

@Injectable({providedIn: 'root'})
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiUrl;
  private readonly sse = inject(SseService);

  prepareSession(sessionId: string): Observable<Session> {
    return this.http
      .post<CommonResponse<Session>>(`${this.base}/sessions/${sessionId}/prepare`, {})
      .pipe(map(r => r.data));
  }

  createSession(topicName: TopicName, mode: LearningMode, sessionLength: SessionLength): Observable<Session> {
    return this.http
      .post<CommonResponse<Session>>(`${this.base}/sessions`, {topicName, mode, sessionLength})
      .pipe(map(r => r.data));
  }

  getNextQuestion(sessionId: string): Observable<Question> {
    return this.http
      .get<CommonResponse<Question>>(`${this.base}/sessions/${sessionId}/next-question`)
      .pipe(map(r => r.data));
  }

  submitAnswer(sessionId: string, body: AnswerRequest): Observable<AnswerResponse> {
    return this.http
      .post<CommonResponse<AnswerResponse>>(`${this.base}/sessions/${sessionId}/answers`, body)
      .pipe(map(r => r.data));
  }

  submitAnswerStream(sessionId: string, body: AnswerRequest): Observable<SseEvent> {
    return this.sse.post(`${this.base}/sessions/${sessionId}/answers/stream`, body);
  }

  finishSession(sessionId: string): Observable<SessionResult> {
    return this.http
      .post<CommonResponse<SessionResult>>(`${this.base}/sessions/${sessionId}/finish`, {})
      .pipe(map(r => r.data));
  }

  getTopicStats(topicName: TopicName): Observable<TopicStats> {
    return this.http
      .get<CommonResponse<TopicStats>>(`${this.base}/topics/${topicName}/stats`)
      .pipe(map(r => r.data));
  }

  getAllTopicStats(contentType: ContentType): Observable<TopicStats[]> {
    return this.http
      .get<CommonResponse<TopicStats[]>>(`${this.base}/topics/stats`, { params: { contentType } })
      .pipe(map(r => r.data));
  }

  getClientConfig(): Observable<ClientConfig> {
    return this.http
      .get<CommonResponse<ClientConfig>>(`${this.base}/config`)
      .pipe(map(r => r.data));
  }
}

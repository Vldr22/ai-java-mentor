package com.aijavamentor.controller.admin;

import com.aijavamentor.controller.BaseWebMvcTest;
import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.domain.enums.ApiResponseStatus;
import com.aijavamentor.dto.request.CreateAccessKeyRequest;
import com.aijavamentor.dto.request.UpdateAccessKeyStatusRequest;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.facade.admin.AdminAccessKeyFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AdminAccessKeyController - веб-фрагмент (фасад замокан, доступ под ADMIN)")
class AdminAccessKeyControllerTest extends BaseWebMvcTest {

    private static final String ACCESS_KEYS_PATH = "/api/v1/admin/access-keys";

    @MockitoBean
    private AdminAccessKeyFacade adminAccessKeyFacade;

    @Test
    @DisplayName("POST /access-keys - валидный запрос создаёт ключ и возвращает 201 с сырым значением")
    void createAccessKey_validRequest_returnsCreated() throws Exception {
        // given
        CreateAccessKeyRequest request = new CreateAccessKeyRequest("Иван, тестовый доступ");
        CreatedAccessKeyResponse response = new CreatedAccessKeyResponse("key-1", "raw-secret", request.description());

        when(adminAccessKeyFacade.createAccessKey(any())).thenReturn(response);

        // when & then
        mockMvc.perform(post(ACCESS_KEYS_PATH)
                        .cookie(adminCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.SUCCESS.name()))
                .andExpect(jsonPath("$.data.id").value("key-1"))
                .andExpect(jsonPath("$.data.key").value("raw-secret"));
    }

    @Test
    @DisplayName("POST /access-keys - пустое описание даёт 400")
    void createAccessKey_blankDescription_returnsBadRequest() throws Exception {
        // given
        CreateAccessKeyRequest request = new CreateAccessKeyRequest("");

        // when & then
        mockMvc.perform(post(ACCESS_KEYS_PATH)
                        .cookie(adminCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("PATCH /access-keys/{id} - смена статуса существующего ключа даёт 204")
    void updateAccessKeyStatus_existingKey_returnsNoContent() throws Exception {
        // given
        UpdateAccessKeyStatusRequest request = new UpdateAccessKeyStatusRequest(AccessKeyStatus.INACTIVE);

        // when & then
        mockMvc.perform(patch(ACCESS_KEYS_PATH + "/{id}", "key-1")
                        .cookie(adminCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("PATCH /access-keys/{id} - несуществующий ключ даёт 404")
    void updateAccessKeyStatus_missingKey_returnsNotFound() throws Exception {
        // given
        String id = "missing";
        UpdateAccessKeyStatusRequest request = new UpdateAccessKeyStatusRequest(AccessKeyStatus.INACTIVE);
        doThrow(ResourceNotFoundException.accessKeyById(id))
                .when(adminAccessKeyFacade).updateAccessKeyStatus(eq(id), any());

        // when & then
        mockMvc.perform(patch(ACCESS_KEYS_PATH + "/{id}", id)
                        .cookie(adminCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }
}

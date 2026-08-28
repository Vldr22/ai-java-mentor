package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Пути API, на которые ссылается security-инфраструктура.
 */
@UtilityClass
public class ApiPaths {

    public final String ADMIN = "/api/v1/admin/**";
    public final String LOGIN = "/api/v1/auth/login";
    public final String LOGOUT = "/api/v1/auth/logout";
    public final String CURRENT_USER = "/api/v1/auth/me";
    public final String CONFIG = "/api/v1/config";

}
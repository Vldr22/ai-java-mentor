package com.aijavamentor.client.tool;

import lombok.experimental.UtilityClass;

/**
 * Словарь JSON Schema для ручной сборки схем инструментов Anthropic.
 */
@UtilityClass
public class JsonSchema {

    // ========== КЛЮЧИ ==========
    public final String TYPE = "type";
    public final String DESCRIPTION = "description";
    public final String PROPERTIES = "properties";
    public final String REQUIRED = "required";
    public final String ITEMS = "items";
    public final String ENUM = "enum";

    // ========== ТИПЫ ==========
    public final String OBJECT = "object";
    public final String ARRAY = "array";
    public final String STRING = "string";
    public final String INTEGER = "integer";
}

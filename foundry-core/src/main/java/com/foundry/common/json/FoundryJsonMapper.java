package com.foundry.common.json;

import java.text.SimpleDateFormat;
import java.util.TimeZone;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.json.JsonMapper;

/**
 * 统一 JSON Mapper（与 application.yml 的 spring.jackson 配置保持一致）
 *
 * @author itorac
 */
public final class FoundryJsonMapper
{
    private static final JsonMapper MAPPER = JsonMapper.builder()
            .defaultTimeZone(TimeZone.getTimeZone("GMT+8"))
            .defaultDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"))
            .build();

    private static final ObjectWriter PRETTY_WRITER = MAPPER.writerWithDefaultPrettyPrinter();

    private FoundryJsonMapper()
    {
    }

    public static JsonMapper getMapper()
    {
        return MAPPER;
    }

    public static ObjectWriter getPrettyWriter()
    {
        return PRETTY_WRITER;
    }
}

package io.destinyos.api.dto;

import java.util.List;
import java.util.Map;

/** A caveat an engine attached to a usable result: a stable code and a Vietnamese sentence for the reader. */
public record EngineWarningDto(String code, String message) {

    public static List<EngineWarningDto> listOf(Map<String, ?> messagesByCode) {
        return messagesByCode.entrySet().stream()
                .map(e -> new EngineWarningDto(e.getKey(), String.valueOf(e.getValue())))
                .toList();
    }
}

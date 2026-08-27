package com.careertwin.api.client.ai;

import java.util.UUID;

/**
 * category is a lowercase string ("skill", "project", ...) to match ai-service's Pydantic
 * models exactly, rather than Java's uppercase enum .name() — this DTO crosses a language
 * boundary, so the JSON shape is the contract, not the Java type.
 */
public record EvidenceItemInputDto(UUID id, String claimText, String category, float[] embedding) {
}

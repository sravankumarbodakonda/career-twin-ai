package com.careertwin.api.entity.converter;

import jakarta.persistence.AttributeConverter;

/**
 * Maps a Java enum (e.g. GITHUB_REPO) to the lower_snake_case string stored in the
 * database CHECK-constrained varchar columns (e.g. "github_repo"), and back. Every enum
 * in this codebase follows the convention that its DB value is simply its name lowercased,
 * so a single generic implementation covers all of them.
 */
public abstract class AbstractSnakeCaseEnumConverter<E extends Enum<E>> implements AttributeConverter<E, String> {

    private final Class<E> enumType;

    protected AbstractSnakeCaseEnumConverter(Class<E> enumType) {
        this.enumType = enumType;
    }

    @Override
    public String convertToDatabaseColumn(E attribute) {
        return attribute == null ? null : attribute.name().toLowerCase();
    }

    @Override
    public E convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Enum.valueOf(enumType, dbData.toUpperCase());
    }
}

package com.careertwin.api.entity.converter;

import com.careertwin.api.entity.enums.SourceType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SourceTypeConverter extends AbstractSnakeCaseEnumConverter<SourceType> {
    public SourceTypeConverter() {
        super(SourceType.class);
    }
}

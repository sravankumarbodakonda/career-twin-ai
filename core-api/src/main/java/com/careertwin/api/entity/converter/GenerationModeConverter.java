package com.careertwin.api.entity.converter;

import com.careertwin.api.entity.enums.GenerationMode;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GenerationModeConverter extends AbstractSnakeCaseEnumConverter<GenerationMode> {
    public GenerationModeConverter() {
        super(GenerationMode.class);
    }
}

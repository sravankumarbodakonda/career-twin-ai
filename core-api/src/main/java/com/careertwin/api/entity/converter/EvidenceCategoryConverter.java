package com.careertwin.api.entity.converter;

import com.careertwin.api.entity.enums.EvidenceCategory;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EvidenceCategoryConverter extends AbstractSnakeCaseEnumConverter<EvidenceCategory> {
    public EvidenceCategoryConverter() {
        super(EvidenceCategory.class);
    }
}

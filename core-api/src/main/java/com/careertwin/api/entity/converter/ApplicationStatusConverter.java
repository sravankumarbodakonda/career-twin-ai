package com.careertwin.api.entity.converter;

import com.careertwin.api.entity.enums.ApplicationStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ApplicationStatusConverter extends AbstractSnakeCaseEnumConverter<ApplicationStatus> {
    public ApplicationStatusConverter() {
        super(ApplicationStatus.class);
    }
}

package com.careertwin.api.entity.converter;

import com.careertwin.api.entity.enums.AuditActor;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AuditActorConverter extends AbstractSnakeCaseEnumConverter<AuditActor> {
    public AuditActorConverter() {
        super(AuditActor.class);
    }
}

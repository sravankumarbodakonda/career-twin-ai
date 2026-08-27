package com.careertwin.api.entity;

import com.careertwin.api.entity.converter.PgVectorUserType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "target_jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TargetJob extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    private String company;

    @Column(name = "raw_description", nullable = false, columnDefinition = "text")
    private String rawDescription;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parsed_requirements", columnDefinition = "jsonb")
    private List<String> parsedRequirements;

    @Type(PgVectorUserType.class)
    @Column(name = "embedding", columnDefinition = "vector(384)")
    private float[] embedding;
}

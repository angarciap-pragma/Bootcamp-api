package com.onclass.bootcamp.infrastructure.output.mysql.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("bootcamps")
public class BootcampEntity {

    @Id
    private Long id;

    @Column("name")
    private String name;

    @Column("normalized_name")
    private String normalizedName;

    @Column("description")
    private String description;

    @Column("launch_date")
    private LocalDate launchDate;

    @Column("duration_weeks")
    private Integer durationWeeks;

    @Column("capability_ids")
    private String capabilityIds;

}

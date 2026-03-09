package com.onclass.bootcamp.infrastructure.output.mysql.mapper;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-08T20:57:27-0500",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-9.3.1.jar, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class BootcampEntityMapperImpl implements BootcampEntityMapper {

    @Override
    public BootcampEntity toEntity(Bootcamp bootcamp) {
        if ( bootcamp == null ) {
            return null;
        }

        BootcampEntity bootcampEntity = new BootcampEntity();

        bootcampEntity.setId( bootcamp.getId() );
        bootcampEntity.setName( normalizeName( bootcamp.getName() ) );
        bootcampEntity.setDescription( normalizeName( bootcamp.getDescription() ) );
        bootcampEntity.setLaunchDate( bootcamp.getLaunchDate() );
        bootcampEntity.setDurationWeeks( bootcamp.getDurationWeeks() );

        bootcampEntity.setNormalizedName( normalizeName(bootcamp.getName()) );
        bootcampEntity.setCapabilityIds( serializeCapabilityIds(bootcamp.getCapabilityIds()) );

        return bootcampEntity;
    }
}

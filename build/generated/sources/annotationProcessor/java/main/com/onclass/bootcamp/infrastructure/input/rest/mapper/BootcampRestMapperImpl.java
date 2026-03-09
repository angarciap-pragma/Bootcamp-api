package com.onclass.bootcamp.infrastructure.input.rest.mapper;

import com.onclass.bootcamp.domain.model.Bootcamp;
import com.onclass.bootcamp.infrastructure.input.rest.dto.response.BootcampResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-08T20:57:27-0500",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-9.3.1.jar, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class BootcampRestMapperImpl implements BootcampRestMapper {

    @Override
    public BootcampResponse toResponse(Bootcamp bootcamp) {
        if ( bootcamp == null ) {
            return null;
        }

        Long id = null;
        String name = null;
        String description = null;
        LocalDate launchDate = null;
        Integer durationWeeks = null;
        List<Long> capabilityIds = null;

        id = bootcamp.getId();
        name = bootcamp.getName();
        description = bootcamp.getDescription();
        launchDate = bootcamp.getLaunchDate();
        durationWeeks = bootcamp.getDurationWeeks();
        List<Long> list = bootcamp.getCapabilityIds();
        if ( list != null ) {
            capabilityIds = new ArrayList<Long>( list );
        }

        BootcampResponse bootcampResponse = new BootcampResponse( id, name, description, launchDate, durationWeeks, capabilityIds );

        return bootcampResponse;
    }
}

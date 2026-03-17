package com.onclass.bootcamp.application.service;

import com.onclass.bootcamp.domain.exception.NotFoundException;
import com.onclass.bootcamp.domain.exception.ValidationException;
import com.onclass.bootcamp.domain.port.BootcampRepositoryPort;
import com.onclass.bootcamp.domain.port.CapabilityCommandPort;
import com.onclass.bootcamp.domain.usecase.DeleteBootcampUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class DeleteBootcampService implements DeleteBootcampUseCase {

    private final BootcampRepositoryPort bootcampRepositoryPort;
    private final CapabilityCommandPort capabilityCommandPort;
    private final TransactionalOperator transactionalOperator;

    @Override
    public Mono<Void> deleteById(Long id) {
        if (id == null || id <= 0) {
            return Mono.error(new ValidationException("Bootcamp id must be greater than 0"));
        }

        return bootcampRepositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Bootcamp not found")))
                .flatMap(targetBootcamp -> bootcampRepositoryPort.findAll()
                        .filter(existing -> !existing.getId().equals(id))
                        .collectList()
                        .flatMap(otherBootcamps -> {
                            // Calcula capacidades que siguen referenciadas por otros bootcamps.
                            Set<Long> stillReferencedCapabilityIds = otherBootcamps.stream()
                                    .flatMap(bootcamp -> bootcamp.getCapabilityIds().stream())
                                    .collect(Collectors.toSet());

                            // Calcula capacidades huerfanas del bootcamp objetivo.
                            List<Long> orphanCapabilityIds = targetBootcamp.getCapabilityIds().stream()
                                    .filter(capabilityId -> !stillReferencedCapabilityIds.contains(capabilityId))
                                    .toList();

                            log.debug("Deleting bootcamp id={} with orphan capabilityIds={}", id, orphanCapabilityIds);
                            return bootcampRepositoryPort.deleteById(id)
                                    .then(capabilityCommandPort.deleteByIds(orphanCapabilityIds))
                                    .as(transactionalOperator::transactional)
                                    .doOnSuccess(unused -> log.info("Bootcamp deleted id={}", id));
                        }));
    }
}

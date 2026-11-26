package com.safestep.platform.experimentation.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.experimentation.domain.model.aggregates.UsageEvent;
import com.safestep.platform.experimentation.domain.repositories.UsageEventRepository;
import com.safestep.platform.experimentation.infrastructure.persistence.jpa.entities.UsageEventPersistenceEntity;
import com.safestep.platform.experimentation.infrastructure.persistence.jpa.repositories.UsageEventPersistenceRepository;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link UsageEventRepository} on top of Spring Data. */
@Repository
public class UsageEventRepositoryImpl implements UsageEventRepository {
  private final UsageEventPersistenceRepository repository;

  /** Creates the {@code UsageEventRepositoryImpl} with the collaborators it depends on. */
  public UsageEventRepositoryImpl(UsageEventPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Checks whether an event with the given identifier was already stored. */
  @Override
  public boolean existsByEventId(String eventId) {
    return repository.existsByEventId(eventId);
  }

  /** Saves the given event. */
  @Override
  public UsageEvent save(UsageEvent event) {
    var entity = new UsageEventPersistenceEntity();
    entity.setEventId(event.getEventId());
    entity.setName(event.getName());
    entity.setUserKey(event.getUserKey());
    entity.setSessionId(event.getSessionId());
    entity.setPlatform(event.getPlatform());
    entity.setAppVersion(event.getAppVersion());
    entity.setOccurredAt(event.getOccurredAt());
    entity.setProperties(event.getProperties());
    entity.setAssignments(event.getAssignments());
    event.setId(repository.save(entity).getId());
    return event;
  }
}

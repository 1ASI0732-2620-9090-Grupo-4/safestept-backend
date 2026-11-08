package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.aggregates.ShippingAddress;
import com.safestep.platform.commerce.domain.repositories.ShippingAddressRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.ShippingAddressPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.ShippingAddressPersistenceRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link ShippingAddressRepository} on top of Spring Data. */
@Repository
public class ShippingAddressRepositoryImpl implements ShippingAddressRepository {
  private final ShippingAddressPersistenceRepository repository;

  /** Creates the {@code ShippingAddressRepositoryImpl} with the collaborators it depends on. */
  public ShippingAddressRepositoryImpl(ShippingAddressPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Finds the shipping addresses by username. */
  public List<ShippingAddress> findByUsername(String u) {
    return repository.findByUsername(u).stream()
        .map(
            e ->
                new ShippingAddress(
                    e.getId(),
                    e.getExternalId(),
                    e.getUsername(),
                    e.getLabel(),
                    e.getRecipientName(),
                    e.getPhone(),
                    e.getCountry(),
                    e.getRegion(),
                    e.getCity(),
                    e.getDistrict(),
                    e.getPostalCode(),
                    e.getStreet(),
                    e.getStreetNumber(),
                    e.getReference(),
                    e.isDefaultAddress()))
        .toList();
  }

  /** Saves the given shipping address. */
  public void save(ShippingAddress v) {
    var e = new ShippingAddressPersistenceEntity();
    e.setExternalId(v.getExternalId());
    e.setUsername(v.getUsername());
    e.setLabel(v.getLabel());
    e.setRecipientName(v.getRecipientName());
    e.setPhone(v.getPhone());
    e.setCountry(v.getCountry());
    e.setRegion(v.getRegion());
    e.setCity(v.getCity());
    e.setDistrict(v.getDistrict());
    e.setPostalCode(v.getPostalCode());
    e.setStreet(v.getStreet());
    e.setStreetNumber(v.getStreetNumber());
    e.setReference(v.getReference());
    e.setDefaultAddress(v.isDefaultAddress());
    repository.save(e);
  }

  /** Checks whether a shipping address exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}

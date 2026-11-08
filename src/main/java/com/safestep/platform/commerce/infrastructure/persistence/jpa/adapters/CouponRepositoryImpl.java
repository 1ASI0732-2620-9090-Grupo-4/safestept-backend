package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.CouponType;
import com.safestep.platform.commerce.domain.repositories.CouponRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CouponPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.CouponPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** JPA adapter that implements {@link CouponRepository} on top of Spring Data. */
@Repository
public class CouponRepositoryImpl implements CouponRepository {
  private final CouponPersistenceRepository repository;

  /** Creates the {@code CouponRepositoryImpl} with the collaborators it depends on. */
  public CouponRepositoryImpl(CouponPersistenceRepository repository) {
    this.repository = repository;
  }

  /** Finds all coupons. */
  public List<Coupon> findAll() {
    return repository.findAll().stream().map(this::toDomain).toList();
  }

  /** Finds the coupon by external id. */
  public Optional<Coupon> findByExternalId(String id) {
    return repository.findByExternalId(id).map(this::toDomain);
  }

  /** Saves the given coupon. */
  public Coupon save(Coupon v) {
    var e = new CouponPersistenceEntity();
    e.setId(v.getId());
    e.setExternalId(v.getExternalId());
    e.setTitle(v.getTitle());
    e.setCostCoins(v.getCostCoins());
    e.setType(v.getType().name());
    e.setDiscountPercentage(v.getDiscountPercentage());
    e.setMinPurchaseAmount(v.getMinPurchaseAmount());
    var s = repository.save(e);
    v.setId(s.getId());
    return v;
  }

  private Coupon toDomain(CouponPersistenceEntity e) {
    return new Coupon(
        e.getId(),
        e.getExternalId(),
        e.getTitle(),
        e.getCostCoins(),
        CouponType.from(e.getType()),
        e.getDiscountPercentage(),
        e.getMinPurchaseAmount());
  }

  /** Checks whether a coupon exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }

  /** Deletes the given coupon. */
  public void delete(Coupon coupon) {
    repository.deleteById(coupon.getId());
  }
}

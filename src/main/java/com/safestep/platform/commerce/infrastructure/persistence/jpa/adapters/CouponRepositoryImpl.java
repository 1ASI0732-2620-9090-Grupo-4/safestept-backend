package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.CouponType;
import com.safestep.platform.commerce.domain.repositories.CouponRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.CouponPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.CouponPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class CouponRepositoryImpl implements CouponRepository {
  private final CouponPersistenceRepository repository;

  public CouponRepositoryImpl(CouponPersistenceRepository repository) {
    this.repository = repository;
  }

  public List<Coupon> findAll() {
    return repository.findAll().stream().map(this::toDomain).toList();
  }

  public Optional<Coupon> findByExternalId(String id) {
    return repository.findByExternalId(id).map(this::toDomain);
  }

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

  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }

  public void delete(Coupon coupon) {
    repository.deleteById(coupon.getId());
  }
}

package com.safestep.platform.commerce.infrastructure.persistence.jpa.adapters;

import com.safestep.platform.commerce.domain.model.aggregates.Order;
import com.safestep.platform.commerce.domain.model.entities.OrderItem;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.OrderStatus;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.PaymentStatus;
import com.safestep.platform.commerce.domain.repositories.OrderRepository;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.entities.OrderPersistenceEntity;
import com.safestep.platform.commerce.infrastructure.persistence.jpa.repositories.OrderPersistenceRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** JPA adapter that implements {@link OrderRepository} on top of Spring Data. */
@Repository
public class OrderRepositoryImpl implements OrderRepository {
  private final OrderPersistenceRepository repository;

  /** Creates the {@code OrderRepositoryImpl} with the collaborators it depends on. */
  public OrderRepositoryImpl(OrderPersistenceRepository repository) {
    this.repository = repository;
  }

  private Order domain(OrderPersistenceEntity e) {
    return new Order(
        e.getId(),
        e.getExternalId(),
        e.getUsername(),
        e.getItems().stream()
            .map(
                i ->
                    new OrderItem(
                        i.getProductId(), i.getProductName(), i.getUnitPrice(), i.getQuantity()))
            .toList(),
        OrderStatus.from(e.getStatus()),
        e.getOrderedAt(),
        e.getPaymentProvider(),
        PaymentStatus.from(e.getPaymentStatus()),
        e.getStripeCheckoutSessionId(),
        e.getStripePaymentIntentId(),
        e.getPaidAt(),
        e.getAppliedDiscountPercentage(),
        e.getRedeemedCouponExternalId());
  }

  private OrderPersistenceEntity entity(Order d) {
    var e = new OrderPersistenceEntity();
    e.setId(d.getId());
    e.setExternalId(d.getExternalId());
    e.setUsername(d.getUsername());
    e.setStatus(d.getStatus().name());
    e.setOrderedAt(d.getCreatedAt());
    e.setPaymentProvider(d.getPaymentProvider());
    e.setPaymentStatus(d.getPaymentStatus().name());
    e.setStripeCheckoutSessionId(d.getStripeCheckoutSessionId());
    e.setStripePaymentIntentId(d.getStripePaymentIntentId());
    e.setPaidAt(d.getPaidAt());
    e.setAppliedDiscountPercentage(d.getAppliedDiscountPercentage());
    e.setRedeemedCouponExternalId(d.getRedeemedCouponExternalId());
    e.setItems(
        d.getItems().stream()
            .map(
                i ->
                    new OrderPersistenceEntity.OrderItemEmbeddable(
                        i.productId(), i.productName(), i.unitPrice(), i.quantity()))
            .toList());
    return e;
  }

  /** Finds the orders by username. */
  @Transactional(readOnly = true)
  public List<Order> findByUsername(String u) {
    return repository.findByUsernameOrderByOrderedAtDesc(u).stream().map(this::domain).toList();
  }

  /** Finds the order by external id. */
  @Transactional(readOnly = true)
  public Optional<Order> findByExternalId(String id) {
    return repository.findByExternalId(id).map(this::domain);
  }

  /** Finds the order by stripe checkout session id. */
  @Transactional(readOnly = true)
  public Optional<Order> findByStripeCheckoutSessionId(String sessionId) {
    return repository.findByStripeCheckoutSessionId(sessionId).map(this::domain);
  }

  /** Saves the given order. */
  @Transactional
  public Order save(Order d) {
    var s = repository.save(entity(d));
    d.setId(s.getId());
    return d;
  }

  /** Checks whether a order exists for the given external id. */
  public boolean existsByExternalId(String id) {
    return repository.existsByExternalId(id);
  }
}

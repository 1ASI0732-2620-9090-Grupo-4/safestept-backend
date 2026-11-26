package com.safestep.platform.commerce.infrastructure.persistence.jpa.seed;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.commerce.domain.model.aggregates.Order;
import com.safestep.platform.commerce.domain.model.aggregates.Product;
import com.safestep.platform.commerce.domain.model.aggregates.ShippingAddress;
import com.safestep.platform.commerce.domain.model.entities.CartItem;
import com.safestep.platform.commerce.domain.model.entities.OrderItem;
import com.safestep.platform.commerce.domain.model.valueobjects.Category;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.CouponType;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.OrderStatus;
import com.safestep.platform.commerce.domain.model.valueobjects.EmergencyKit;
import com.safestep.platform.commerce.domain.model.valueobjects.PaymentMethod;
import com.safestep.platform.commerce.domain.model.valueobjects.ProductRecommendation;
import com.safestep.platform.commerce.domain.repositories.CategoryRepository;
import com.safestep.platform.commerce.domain.repositories.CouponRepository;
import com.safestep.platform.commerce.domain.repositories.EmergencyKitRepository;
import com.safestep.platform.commerce.domain.repositories.OrderRepository;
import com.safestep.platform.commerce.domain.repositories.PaymentMethodRepository;
import com.safestep.platform.commerce.domain.repositories.ProductRecommendationRepository;
import com.safestep.platform.commerce.domain.repositories.ProductRepository;
import com.safestep.platform.commerce.domain.repositories.ShippingAddressRepository;
import com.safestep.platform.commerce.domain.repositories.ShoppingCartRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Seeds the commerce reference data when the application starts. */
@Component
public class CommerceSeedEventHandler {
  private static final String DESCRIPTION = "description";

  private final ObjectMapper mapper;
  private final ProductRepository products;
  private final ShoppingCartRepository carts;
  private final OrderRepository orders;
  private final CategoryRepository categories;
  private final EmergencyKitRepository kits;
  private final CouponRepository coupons;
  private final ShippingAddressRepository addresses;
  private final PaymentMethodRepository payments;
  private final ProductRecommendationRepository recommendations;

  /** Creates the {@code CommerceSeedEventHandler} with the collaborators it depends on. */
  public CommerceSeedEventHandler(
      ObjectMapper m,
      ProductRepository p,
      ShoppingCartRepository c,
      OrderRepository o,
      CategoryRepository ca,
      EmergencyKitRepository k,
      CouponRepository co,
      ShippingAddressRepository a,
      PaymentMethodRepository pm,
      ProductRecommendationRepository r) {
    mapper = m;
    products = p;
    carts = c;
    orders = o;
    categories = ca;
    kits = k;
    coupons = co;
    addresses = a;
    payments = pm;
    recommendations = r;
  }

  private BigDecimal money(JsonNode n, String field) {
    return n.path(field).isNumber() ? n.path(field).decimalValue() : BigDecimal.ZERO;
  }

  private String owner(JsonNode n) {
    var v = n.path("userId").asText();
    return "usr-001".equals(v) || "1".equals(v) ? "backend.check" : v;
  }

  /** Handles the application ready event. */
  @EventListener(ApplicationReadyEvent.class)
  public void seed() throws Exception {
    try (var in = new ClassPathResource("safestep-seed.json").getInputStream()) {
      var root = mapper.readTree(in);
      seedProducts(root);
      seedCategories(root);
      seedEmergencyKits(root);
      seedCoupons(root);
      seedShippingAddresses(root);
      seedPaymentMethods(root);
      seedRecommendations(root);
      seedCartItems(root);
      seedOrders(root);
    }
  }

  private void seedProducts(JsonNode root) {
    for (var n : root.path("products")) {
      var id = n.path("id").asText();
      if (!products.existsByExternalId(id)) {
        var tags = new ArrayList<String>();
        n.path("tags").forEach(t -> tags.add(t.asText()));
        products.save(
            new Product(
                null,
                id,
                n.path("name").asText(),
                n.path("category").asText(),
                n.path("type").asText(),
                money(n, "price"),
                n.path("oldPrice").isNumber() ? money(n, "oldPrice") : null,
                n.path("rating").asDouble(),
                n.path("stock").asInt(),
                n.path("imageUrl").asText(),
                n.path(DESCRIPTION).asText(),
                tags));
      }
    }
  }

  private void seedCategories(JsonNode root) {
    for (var n : root.path("categories")) {
      var id = n.path("id").asText();
      if (!categories.existsByExternalId(id)) {
        categories.save(
            new Category(null, id, n.path("name").asText(), n.path("productCount").asInt()));
      }
    }
  }

  private void seedEmergencyKits(JsonNode root) {
    for (var n : root.path("emergencyKits")) {
      var id = n.path("id").asText();
      if (!kits.existsByExternalId(id)) {
        kits.save(
            new EmergencyKit(
                null,
                id,
                n.path("name").asText(),
                n.path(DESCRIPTION).asText(),
                n.path("level").asText(),
                money(n, "individualPrice"),
                money(n, "kitPrice"),
                money(n, "savings"),
                n.path("savingsPercentage").asInt(),
                n.path("imageUrl").asText(),
                n.path("isPopular").asBoolean()));
      }
    }
  }

  private void seedCoupons(JsonNode root) {
    for (var n : root.path("coupons")) {
      var id = n.path("id").asText();
      if (!coupons.existsByExternalId(id)) {
        coupons.save(
            new Coupon(
                null,
                id,
                n.path("title").asText(),
                n.path("costCoins").asInt(),
                CouponType.from(n.path("type").asText()),
                n.path("discountPercentage").asInt(),
                n.path("minPurchaseAmount").isNumber() ? money(n, "minPurchaseAmount") : null));
      }
    }
  }

  private void seedShippingAddresses(JsonNode root) {
    for (var n : root.path("shippingAddresses")) {
      var id = n.path("id").asText();
      if (!addresses.existsByExternalId(id)) {
        addresses.save(
            new ShippingAddress(
                null,
                id,
                owner(n),
                n.path("label").asText(),
                n.path("recipientName").asText(),
                n.path("phone").asText(),
                n.path("country").asText(),
                n.path("region").asText(),
                n.path("city").asText(),
                n.path("district").asText(),
                n.path("postalCode").asText(),
                n.path("street").asText(),
                n.path("streetNumber").asText(),
                n.path("reference").asText(),
                n.path("isDefault").asBoolean()));
      }
    }
  }

  private void seedPaymentMethods(JsonNode root) {
    for (var n : root.path("paymentMethods")) {
      var id = n.path("id").asText();
      if (!payments.existsByExternalId(id)) {
        payments.save(
            new PaymentMethod(
                null,
                id,
                n.path("type").asText(),
                n.path("label").asText(),
                n.path(DESCRIPTION).asText(),
                money(n, "processingFee"),
                n.path("isAvailable").asBoolean()));
      }
    }
  }

  private void seedRecommendations(JsonNode root) {
    for (var n : root.path("personalizedRecommendations")) {
      var id = n.path("id").asText();
      if (!recommendations.existsByExternalId(id)) {
        recommendations.save(
            new ProductRecommendation(
                null,
                id,
                owner(n),
                n.path("productId").asText(),
                n.path("reason").asText(),
                n.path("relatedSimulationId").asText(),
                n.path("priority").asText(),
                n.path("isDismissed").asBoolean()));
      }
    }
  }

  private void seedCartItems(JsonNode root) {
    for (var n : root.path("cartItems")) {
      var id = n.path("id").asText();
      if (!carts.existsByExternalId(id)) {
        carts.save(
            new CartItem(
                null,
                id,
                owner(n),
                n.path("productId").asText(),
                Math.max(1, n.path("quantity").asInt()),
                Instant.parse(n.path("addedAt").asText())));
      }
    }
  }

  private void seedOrders(JsonNode root) {
    for (var n : root.path("orders")) {
      var id = n.path("id").asText();
      if (orders.existsByExternalId(id)) {
        continue;
      }
      var items = new ArrayList<OrderItem>();
      for (var item : n.path("items")) {
        products
            .findByExternalId(item.asText())
            .ifPresent(
                p -> items.add(new OrderItem(p.getExternalId(), p.getName(), p.getPrice(), 1)));
      }
      if (!items.isEmpty()) {
        orders.save(
            new Order(
                null,
                id,
                owner(n),
                items,
                OrderStatus.from(n.path("status").asText()),
                LocalDate.parse(n.path("createdAt").asText().substring(0, 10))));
      }
    }
  }
}

package com.safestep.platform.commerce.application.internal.queryservices;

import com.safestep.platform.commerce.application.queryservices.CommerceQueryService;
import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.commerce.domain.model.aggregates.Order;
import com.safestep.platform.commerce.domain.model.aggregates.Product;
import com.safestep.platform.commerce.domain.model.aggregates.RedeemedCoupon;
import com.safestep.platform.commerce.domain.model.aggregates.ShippingAddress;
import com.safestep.platform.commerce.domain.model.entities.CartItem;
import com.safestep.platform.commerce.domain.model.queries.GetCartByUsernameQuery;
import com.safestep.platform.commerce.domain.model.queries.GetCategoriesQuery;
import com.safestep.platform.commerce.domain.model.queries.GetCouponsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetEmergencyKitsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetOrdersByUsernameQuery;
import com.safestep.platform.commerce.domain.model.queries.GetPaymentMethodsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetProductByIdQuery;
import com.safestep.platform.commerce.domain.model.queries.GetProductsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetRecommendationsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetRedeemedCouponsByUsernameQuery;
import com.safestep.platform.commerce.domain.model.queries.GetShippingAddressesQuery;
import com.safestep.platform.commerce.domain.model.valueobjects.Category;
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
import com.safestep.platform.commerce.domain.repositories.RedeemedCouponRepository;
import com.safestep.platform.commerce.domain.repositories.ShippingAddressRepository;
import com.safestep.platform.commerce.domain.repositories.ShoppingCartRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Implementation of {@link CommerceQueryService}. */
@Service
public class CommerceQueryServiceImpl implements CommerceQueryService {
  private final ProductRepository products;
  private final ShoppingCartRepository carts;
  private final OrderRepository orders;
  private final CategoryRepository categories;
  private final EmergencyKitRepository kits;
  private final CouponRepository coupons;
  private final RedeemedCouponRepository redeemedCoupons;
  private final ShippingAddressRepository addresses;
  private final PaymentMethodRepository payments;
  private final ProductRecommendationRepository recommendations;

  /** Creates the {@code CommerceQueryServiceImpl} with the collaborators it depends on. */
  public CommerceQueryServiceImpl(
      ProductRepository p,
      ShoppingCartRepository c,
      OrderRepository o,
      CategoryRepository ca,
      EmergencyKitRepository k,
      CouponRepository co,
      RedeemedCouponRepository rc,
      ShippingAddressRepository a,
      PaymentMethodRepository pm,
      ProductRecommendationRepository r) {
    products = p;
    carts = c;
    orders = o;
    categories = ca;
    kits = k;
    coupons = co;
    redeemedCoupons = rc;
    addresses = a;
    payments = pm;
    recommendations = r;
  }

  @Override
  public List<Product> handle(GetProductsQuery query) {
    return products.findAll();
  }

  @Override
  public Optional<Product> handle(GetProductByIdQuery query) {
    return products.findByExternalId(query.id());
  }

  @Override
  public List<Category> handle(GetCategoriesQuery query) {
    return categories.findAll();
  }

  @Override
  public List<EmergencyKit> handle(GetEmergencyKitsQuery query) {
    return kits.findAll();
  }

  @Override
  public List<Coupon> handle(GetCouponsQuery query) {
    return coupons.findAll();
  }

  @Override
  public List<ProductRecommendation> handle(GetRecommendationsQuery query) {
    var list = recommendations.findByUsername(query.username());
    return list.isEmpty() ? recommendations.findAll() : list;
  }

  @Override
  public List<CartItem> handle(GetCartByUsernameQuery query) {
    return carts.findByUsername(query.username());
  }

  @Override
  public List<Order> handle(GetOrdersByUsernameQuery query) {
    return orders.findByUsername(query.username());
  }

  @Override
  public List<ShippingAddress> handle(GetShippingAddressesQuery query) {
    return addresses.findByUsername(query.username());
  }

  @Override
  public List<PaymentMethod> handle(GetPaymentMethodsQuery query) {
    return payments.findAll();
  }

  @Override
  public List<RedeemedCoupon> handle(GetRedeemedCouponsByUsernameQuery query) {
    return redeemedCoupons.findByUsername(query.username());
  }
}

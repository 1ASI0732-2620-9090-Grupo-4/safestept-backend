package com.safestep.platform.commerce.application.queryservices;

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
import java.util.List;
import java.util.Optional;

/** Query service of the commerce bounded context for commerce data. */
public interface CommerceQueryService {
  /** Handles the get products query. */
  List<Product> handle(GetProductsQuery query);

  /** Handles the get product by id query. */
  Optional<Product> handle(GetProductByIdQuery query);

  /** Handles the get categories query. */
  List<Category> handle(GetCategoriesQuery query);

  /** Handles the get emergency kits query. */
  List<EmergencyKit> handle(GetEmergencyKitsQuery query);

  /** Handles the get coupons query. */
  List<Coupon> handle(GetCouponsQuery query);

  /** Handles the get recommendations query. */
  List<ProductRecommendation> handle(GetRecommendationsQuery query);

  /** Handles the get cart by username query. */
  List<CartItem> handle(GetCartByUsernameQuery query);

  /** Handles the get orders by username query. */
  List<Order> handle(GetOrdersByUsernameQuery query);

  /** Handles the get shipping addresses query. */
  List<ShippingAddress> handle(GetShippingAddressesQuery query);

  /** Handles the get payment methods query. */
  List<PaymentMethod> handle(GetPaymentMethodsQuery query);

  /** Handles the get redeemed coupons by username query. */
  List<RedeemedCoupon> handle(GetRedeemedCouponsByUsernameQuery query);
}

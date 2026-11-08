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

public interface CommerceQueryService {
  List<Product> handle(GetProductsQuery query);

  Optional<Product> handle(GetProductByIdQuery query);

  List<Category> handle(GetCategoriesQuery query);

  List<EmergencyKit> handle(GetEmergencyKitsQuery query);

  List<Coupon> handle(GetCouponsQuery query);

  List<ProductRecommendation> handle(GetRecommendationsQuery query);

  List<CartItem> handle(GetCartByUsernameQuery query);

  List<Order> handle(GetOrdersByUsernameQuery query);

  List<ShippingAddress> handle(GetShippingAddressesQuery query);

  List<PaymentMethod> handle(GetPaymentMethodsQuery query);

  List<RedeemedCoupon> handle(GetRedeemedCouponsByUsernameQuery query);
}

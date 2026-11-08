package com.safestep.platform.commerce.application.commandservices;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.commerce.domain.model.aggregates.Order;
import com.safestep.platform.commerce.domain.model.aggregates.Product;
import com.safestep.platform.commerce.domain.model.aggregates.RedeemedCoupon;
import com.safestep.platform.commerce.domain.model.commands.AddCartItemCommand;
import com.safestep.platform.commerce.domain.model.commands.CancelStripePaymentCommand;
import com.safestep.platform.commerce.domain.model.commands.CaptureStripeWebhookCommand;
import com.safestep.platform.commerce.domain.model.commands.ConfirmStripePaymentCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateOrderCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateProductCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateStripeCheckoutSessionCommand;
import com.safestep.platform.commerce.domain.model.commands.DeleteCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.DeleteProductCommand;
import com.safestep.platform.commerce.domain.model.commands.RedeemCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.UpdateCartItemCommand;
import com.safestep.platform.commerce.domain.model.commands.UpdateCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.UpdateProductCommand;
import com.safestep.platform.commerce.domain.model.entities.CartItem;
import com.safestep.platform.commerce.domain.model.valueobjects.StripeCheckoutSession;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;

/** Command service of the commerce bounded context for commerce operations. */
public interface CommerceCommandService {
  /** Handles the add cart item command. */
  Result<CartItem, ApplicationError> handle(AddCartItemCommand command);

  /** Handles the update cart item command. */
  Result<CartItem, ApplicationError> handle(UpdateCartItemCommand command);

  /** Handles the create order command. */
  Result<Order, ApplicationError> handle(CreateOrderCommand command);

  /** Handles the create stripe checkout session command. */
  Result<StripeCheckoutSession, ApplicationError> handle(
      CreateStripeCheckoutSessionCommand command);

  /** Handles the confirm stripe payment command. */
  Result<Order, ApplicationError> handle(ConfirmStripePaymentCommand command);

  /** Handles the cancel stripe payment command. */
  Result<Order, ApplicationError> handle(CancelStripePaymentCommand command);

  /** Handles the capture stripe webhook command. */
  Result<String, ApplicationError> handle(CaptureStripeWebhookCommand command);

  /** Handles the create product command. */
  Result<Product, ApplicationError> handle(CreateProductCommand command);

  /** Handles the update product command. */
  Result<Product, ApplicationError> handle(UpdateProductCommand command);

  /** Handles the delete product command. */
  Result<String, ApplicationError> handle(DeleteProductCommand command);

  /** Handles the create coupon command. */
  Result<Coupon, ApplicationError> handle(CreateCouponCommand command);

  /** Handles the update coupon command. */
  Result<Coupon, ApplicationError> handle(UpdateCouponCommand command);

  /** Handles the delete coupon command. */
  Result<String, ApplicationError> handle(DeleteCouponCommand command);

  /** Handles the redeem coupon command. */
  Result<RedeemedCoupon, ApplicationError> handle(RedeemCouponCommand command);

  /** Deletes the cart item. */
  void deleteCartItem(String username, String itemId);
}

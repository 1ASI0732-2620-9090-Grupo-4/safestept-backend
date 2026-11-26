package com.safestep.platform.commerce.interfaces.rest;

import com.safestep.platform.commerce.application.commandservices.CommerceCommandService;
import com.safestep.platform.commerce.application.internal.domainservices.CouponPricing;
import com.safestep.platform.commerce.application.queryservices.CommerceQueryService;
import com.safestep.platform.commerce.domain.model.aggregates.ShippingAddress;
import com.safestep.platform.commerce.domain.model.commands.AddCartItemCommand;
import com.safestep.platform.commerce.domain.model.commands.CancelStripePaymentCommand;
import com.safestep.platform.commerce.domain.model.commands.CaptureStripeWebhookCommand;
import com.safestep.platform.commerce.domain.model.commands.ConfirmStripePaymentCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateOrderCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateStripeCheckoutSessionCommand;
import com.safestep.platform.commerce.domain.model.commands.RedeemCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.UpdateCartItemCommand;
import com.safestep.platform.commerce.domain.model.queries.GetCartByUsernameQuery;
import com.safestep.platform.commerce.domain.model.queries.GetCouponsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetOrdersByUsernameQuery;
import com.safestep.platform.commerce.domain.model.queries.GetPaymentMethodsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetRedeemedCouponsByUsernameQuery;
import com.safestep.platform.commerce.domain.model.queries.GetShippingAddressesQuery;
import com.safestep.platform.commerce.domain.model.valueobjects.PaymentMethod;
import com.safestep.platform.commerce.interfaces.rest.resources.AddCartItemResource;
import com.safestep.platform.commerce.interfaces.rest.resources.CartItemResource;
import com.safestep.platform.commerce.interfaces.rest.resources.CreateOrderResource;
import com.safestep.platform.commerce.interfaces.rest.resources.OrderResource;
import com.safestep.platform.commerce.interfaces.rest.resources.RedeemedCouponResource;
import com.safestep.platform.commerce.interfaces.rest.resources.StripeCheckoutSessionResource;
import com.safestep.platform.commerce.interfaces.rest.resources.StripeWebhookResponseResource;
import com.safestep.platform.commerce.interfaces.rest.resources.UpdateCartItemResource;
import com.safestep.platform.commerce.interfaces.rest.transform.CommerceResourceAssembler;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;
import com.safestep.platform.shared.application.services.CurrentUserService;
import com.safestep.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import com.safestep.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST controller that exposes the commerce operations endpoints. */
@RestController
@RequestMapping(value = "/api/v1/commerce", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Commerce Operations", description = "Cart, order, address and payment endpoints")
public class CommerceOperationsController {

  private final CommerceQueryService commerceQueryService;
  private final CommerceCommandService commerceCommandService;
  private final CurrentUserService currentUserService;
  private final CouponPricing couponPricing;

  /** Creates the {@code CommerceOperationsController} with the collaborators it depends on. */
  public CommerceOperationsController(
      CommerceQueryService commerceQueryService,
      CommerceCommandService commerceCommandService,
      CurrentUserService currentUserService,
      CouponPricing couponPricing) {
    this.commerceQueryService = commerceQueryService;
    this.commerceCommandService = commerceCommandService;
    this.currentUserService = currentUserService;
    this.couponPricing = couponPricing;
  }

  @GetMapping("/cart/me")
  @Operation(summary = "Get current user cart")
  @ApiResponse(
      responseCode = "200",
      description = "Items in the cart of the current user",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = CartItemResource.class))))
  public ResponseEntity<Object> getMyCart() {
    return ResponseEntity.ok(
        commerceQueryService
            .handle(new GetCartByUsernameQuery(currentUserService.username()))
            .stream()
            .map(CommerceResourceAssembler::toResource)
            .toList());
  }

  /** Add item to current user cart. */
  @PostMapping("/cart/items")
  @Operation(summary = "Add item to current user cart")
  @ApiResponse(
      responseCode = "201",
      description = "Item added to the cart",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = CartItemResource.class)))
  public ResponseEntity<Object> addCartItem(@Valid @RequestBody AddCartItemResource payload) {
    var result =
        commerceCommandService.handle(
            new AddCartItemCommand(
                currentUserService.username(), payload.productId(), payload.quantity()));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.CREATED);
  }

  /** Update current user cart item. */
  @PutMapping("/cart/items/{itemId}")
  @Operation(summary = "Update current user cart item")
  @ApiResponse(
      responseCode = "200",
      description = "Cart item updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = CartItemResource.class)))
  public ResponseEntity<Object> updateCartItem(
      @PathVariable String itemId, @Valid @RequestBody UpdateCartItemResource payload) {
    var result =
        commerceCommandService.handle(
            new UpdateCartItemCommand(currentUserService.username(), itemId, payload.quantity()));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.OK);
  }

  /** Delete current user cart item. */
  @DeleteMapping("/cart/items/{itemId}")
  @Operation(summary = "Delete current user cart item")
  @ApiResponse(responseCode = "204", description = "Cart item deleted")
  public ResponseEntity<Object> deleteCartItem(@PathVariable String itemId) {
    commerceCommandService.deleteCartItem(currentUserService.username(), itemId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/orders/me")
  @Operation(summary = "Get current user orders")
  @ApiResponse(
      responseCode = "200",
      description = "Orders of the current user",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = OrderResource.class))))
  public ResponseEntity<Object> getMyOrders() {
    return ResponseEntity.ok(
        commerceQueryService
            .handle(new GetOrdersByUsernameQuery(currentUserService.username()))
            .stream()
            .map(CommerceResourceAssembler::toResource)
            .toList());
  }

  /** Create current user order. */
  @PostMapping("/orders")
  @Operation(summary = "Create current user order")
  @ApiResponse(
      responseCode = "201",
      description = "Order created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = OrderResource.class)))
  public ResponseEntity<Object> createOrder(@Valid @RequestBody CreateOrderResource payload) {
    var result =
        commerceCommandService.handle(
            new CreateOrderCommand(
                currentUserService.username(),
                payload.status(),
                payload.redeemedCouponExternalId()));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.CREATED);
  }

  /** Redeem a coupon using current user's SafeCoins. */
  @PostMapping("/coupons/{couponId}/redeem")
  @Operation(summary = "Redeem a coupon using current user's SafeCoins")
  @ApiResponse(
      responseCode = "201",
      description = "Coupon redeemed with SafeCoins",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = RedeemedCouponResource.class)))
  public ResponseEntity<Object> redeemCoupon(@PathVariable String couponId) {
    var username = currentUserService.username();
    var eligible = !currentUserService.isAdmin();
    var price =
        commerceQueryService.handle(new GetCouponsQuery()).stream()
            .filter(coupon -> couponId.equals(coupon.getExternalId()))
            .findFirst()
            .map(coupon -> couponPricing.priceFor(coupon, username, eligible))
            .orElse(null);
    var result = commerceCommandService.handle(new RedeemCouponCommand(username, couponId, price));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.CREATED);
  }

  @GetMapping("/coupons/redeemed/me")
  @Operation(summary = "Get current user's redeemed coupons")
  @ApiResponse(
      responseCode = "200",
      description = "Coupons redeemed by the current user",
      content =
          @Content(
              mediaType = "application/json",
              array =
                  @ArraySchema(schema = @Schema(implementation = RedeemedCouponResource.class))))
  public ResponseEntity<Object> getMyRedeemedCoupons() {
    return ResponseEntity.ok(
        commerceQueryService
            .handle(new GetRedeemedCouponsByUsernameQuery(currentUserService.username()))
            .stream()
            .map(CommerceResourceAssembler::toResource)
            .toList());
  }

  @GetMapping("/shipping-addresses/me")
  @Operation(summary = "Get current user shipping addresses")
  @ApiResponse(
      responseCode = "200",
      description = "Shipping addresses of the current user",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = ShippingAddress.class))))
  public ResponseEntity<Object> getMyShippingAddresses() {
    return ResponseEntity.ok(
        commerceQueryService.handle(new GetShippingAddressesQuery(currentUserService.username())));
  }

  @GetMapping("/payment-methods")
  @Operation(summary = "Get available payment methods")
  @ApiResponse(
      responseCode = "200",
      description = "Available payment methods",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = PaymentMethod.class))))
  public ResponseEntity<Object> getPaymentMethods() {
    return ResponseEntity.ok(commerceQueryService.handle(new GetPaymentMethodsQuery()));
  }

  /** Create Stripe Checkout session for an order. */
  @PostMapping("/orders/{orderId}/payments/stripe-checkout")
  @Operation(summary = "Create Stripe Checkout session for an order")
  @ApiResponse(
      responseCode = "200",
      description = "Stripe Checkout session created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = StripeCheckoutSessionResource.class)))
  public ResponseEntity<Object> createStripeCheckoutSession(@PathVariable String orderId) {
    var result =
        commerceCommandService.handle(
            new CreateStripeCheckoutSessionCommand(currentUserService.username(), orderId));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result,
        session -> new StripeCheckoutSessionResource(session.sessionUrl(), session.sessionId()),
        HttpStatus.OK);
  }

  /** Confirm Stripe Checkout payment for an order. */
  @PostMapping("/orders/{orderId}/payments/stripe-confirm")
  @Operation(summary = "Confirm Stripe Checkout payment for an order")
  @ApiResponse(
      responseCode = "200",
      description = "Payment confirmed and order updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = OrderResource.class)))
  public ResponseEntity<Object> confirmStripePayment(
      @PathVariable String orderId, @RequestParam("sessionId") String sessionId) {
    var result =
        commerceCommandService.handle(
            new ConfirmStripePaymentCommand(currentUserService.username(), orderId, sessionId));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.OK);
  }

  /** Cancel Stripe Checkout payment for an order. */
  @PostMapping("/orders/{orderId}/payments/stripe-cancel")
  @Operation(summary = "Cancel Stripe Checkout payment for an order")
  @ApiResponse(
      responseCode = "200",
      description = "Payment cancelled and order updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = OrderResource.class)))
  public ResponseEntity<Object> cancelStripePayment(
      @PathVariable String orderId,
      @RequestParam(value = "sessionId", required = false) String sessionId) {
    var result =
        commerceCommandService.handle(
            new CancelStripePaymentCommand(currentUserService.username(), orderId, sessionId));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.OK);
  }

  /** Capture Stripe payment webhook. */
  @PostMapping(value = "/payments/stripe/webhook", consumes = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Capture Stripe payment webhook")
  @ApiResponse(
      responseCode = "200",
      description = "Webhook processed",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = StripeWebhookResponseResource.class)))
  @ApiResponse(responseCode = "204", description = "Event ignored")
  public ResponseEntity<Object> captureStripeWebhook(
      @RequestBody String payload,
      @RequestHeader(value = "Stripe-Signature", required = false) String signature) {
    var result = commerceCommandService.handle(new CaptureStripeWebhookCommand(payload, signature));
    return switch (result) {
      case Result.Success<String, ApplicationError> success
          when "Event ignored".equals(success.value()) ->
          ResponseEntity.noContent().build();
      case Result.Success<String, ApplicationError> success ->
          ResponseEntity.ok(new StripeWebhookResponseResource(success.value()));
      case Result.Failure<String, ApplicationError> failure ->
          ErrorResponseAssembler.toErrorResponseFromApplicationError(failure.error());
    };
  }
}

package com.safestep.platform.commerce.interfaces.rest;

import com.safestep.platform.commerce.application.commandservices.CommerceCommandService;
import com.safestep.platform.commerce.application.internal.domainservices.CouponPricing;
import com.safestep.platform.commerce.application.queryservices.CommerceQueryService;
import com.safestep.platform.commerce.domain.model.commands.CreateCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.CreateProductCommand;
import com.safestep.platform.commerce.domain.model.commands.DeleteCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.DeleteProductCommand;
import com.safestep.platform.commerce.domain.model.commands.UpdateCouponCommand;
import com.safestep.platform.commerce.domain.model.commands.UpdateProductCommand;
import com.safestep.platform.commerce.domain.model.queries.GetCategoriesQuery;
import com.safestep.platform.commerce.domain.model.queries.GetCouponsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetEmergencyKitsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetProductByIdQuery;
import com.safestep.platform.commerce.domain.model.queries.GetProductsQuery;
import com.safestep.platform.commerce.domain.model.queries.GetRecommendationsQuery;
import com.safestep.platform.commerce.domain.model.valueobjects.Category;
import com.safestep.platform.commerce.domain.model.valueobjects.EmergencyKit;
import com.safestep.platform.commerce.domain.model.valueobjects.ProductRecommendation;
import com.safestep.platform.commerce.interfaces.rest.resources.CouponResource;
import com.safestep.platform.commerce.interfaces.rest.resources.ProductResource;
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
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller that exposes the commerce catalog endpoints. */
@RestController
@RequestMapping(value = "/api/v1/commerce", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(
    name = "Commerce Catalog",
    description = "Products, categories, kits and commerce recommendation endpoints")
public class CommerceCatalogController {

  private final CommerceQueryService commerceQueryService;
  private final CommerceCommandService commerceCommandService;
  private final CurrentUserService currentUserService;
  private final CouponPricing couponPricing;

  /** Creates the {@code CommerceCatalogController} with the collaborators it depends on. */
  public CommerceCatalogController(
      CommerceQueryService commerceQueryService,
      CommerceCommandService commerceCommandService,
      CurrentUserService currentUserService,
      CouponPricing couponPricing) {
    this.commerceQueryService = commerceQueryService;
    this.commerceCommandService = commerceCommandService;
    this.currentUserService = currentUserService;
    this.couponPricing = couponPricing;
  }

  @GetMapping("/products")
  @Operation(summary = "Get all store products")
  @ApiResponse(
      responseCode = "200",
      description = "Store products",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = ProductResource.class))))
  public ResponseEntity<Object> getProducts() {
    return ResponseEntity.ok(
        commerceQueryService.handle(new GetProductsQuery()).stream()
            .map(CommerceResourceAssembler::toResource)
            .toList());
  }

  /** Get store product by identifier. */
  @GetMapping("/products/{productId}")
  @Operation(summary = "Get store product by identifier")
  @ApiResponse(
      responseCode = "200",
      description = "Product found",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = ProductResource.class)))
  @ApiResponse(responseCode = "404", description = "Product not found")
  public ResponseEntity<Object> getProductById(@PathVariable String productId) {
    return commerceQueryService
        .handle(new GetProductByIdQuery(productId))
        .map(CommerceResourceAssembler::toResource)
        .<ResponseEntity<Object>>map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  /** Create store product. */
  @PostMapping("/products")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Create store product")
  @ApiResponse(
      responseCode = "201",
      description = "Product created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = ProductResource.class)))
  public ResponseEntity<Object> createProduct(@Valid @RequestBody ProductResource payload) {
    var result =
        commerceCommandService.handle(
            new CreateProductCommand(CommerceResourceAssembler.toProduct(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.CREATED);
  }

  /** Update store product. */
  @PutMapping("/products/{productId}")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Update store product")
  @ApiResponse(
      responseCode = "200",
      description = "Product updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = ProductResource.class)))
  public ResponseEntity<Object> updateProduct(
      @PathVariable String productId, @Valid @RequestBody ProductResource payload) {
    var result =
        commerceCommandService.handle(
            new UpdateProductCommand(productId, CommerceResourceAssembler.toProduct(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.OK);
  }

  /** Delete store product. */
  @DeleteMapping({"/products/{productId}", "/products/"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Delete store product")
  @ApiResponse(responseCode = "204", description = "Product deleted")
  public ResponseEntity<Object> deleteProduct(@PathVariable(required = false) String productId) {
    return noContentFromResult(
        commerceCommandService.handle(
            new DeleteProductCommand(productId == null ? "" : productId)));
  }

  @GetMapping("/categories")
  @Operation(summary = "Get product categories")
  @ApiResponse(
      responseCode = "200",
      description = "Product categories",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = Category.class))))
  public ResponseEntity<Object> getCategories() {
    return ResponseEntity.ok(commerceQueryService.handle(new GetCategoriesQuery()));
  }

  @GetMapping("/kits")
  @Operation(summary = "Get emergency kits")
  @ApiResponse(
      responseCode = "200",
      description = "Emergency kits",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = EmergencyKit.class))))
  public ResponseEntity<Object> getEmergencyKits() {
    return ResponseEntity.ok(commerceQueryService.handle(new GetEmergencyKitsQuery()));
  }

  /** Get redeemable coupons, priced for the current user (coupon price experiment). */
  @GetMapping("/coupons")
  @Operation(summary = "Get redeemable coupons")
  @ApiResponse(
      responseCode = "200",
      description = "Redeemable coupons",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = CouponResource.class))))
  public ResponseEntity<Object> getCoupons() {
    var username = currentUserService.username();
    var eligible = !"anonymous".equals(username) && !currentUserService.isAdmin();
    return ResponseEntity.ok(
        commerceQueryService.handle(new GetCouponsQuery()).stream()
            .map(
                coupon -> {
                  var resource = CommerceResourceAssembler.toResource(coupon);
                  return new CouponResource(
                      resource.id(),
                      resource.title(),
                      couponPricing.priceFor(coupon, username, eligible),
                      resource.type(),
                      resource.discountPercentage(),
                      resource.minPurchaseAmount());
                })
            .toList());
  }

  /** Create redeemable coupon. */
  @PostMapping("/coupons")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Create redeemable coupon")
  @ApiResponse(
      responseCode = "201",
      description = "Coupon created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = CouponResource.class)))
  public ResponseEntity<Object> createCoupon(@Valid @RequestBody CouponResource payload) {
    var result =
        commerceCommandService.handle(
            new CreateCouponCommand(CommerceResourceAssembler.toCoupon(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.CREATED);
  }

  /** Update redeemable coupon. */
  @PutMapping("/coupons/{couponId}")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Update redeemable coupon")
  @ApiResponse(
      responseCode = "200",
      description = "Coupon updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = CouponResource.class)))
  public ResponseEntity<Object> updateCoupon(
      @PathVariable String couponId, @Valid @RequestBody CouponResource payload) {
    var result =
        commerceCommandService.handle(
            new UpdateCouponCommand(couponId, CommerceResourceAssembler.toCoupon(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, CommerceResourceAssembler::toResource, HttpStatus.OK);
  }

  /** Delete redeemable coupon. */
  @DeleteMapping({"/coupons/{couponId}", "/coupons/"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Delete redeemable coupon")
  @ApiResponse(responseCode = "204", description = "Coupon deleted")
  public ResponseEntity<Object> deleteCoupon(@PathVariable(required = false) String couponId) {
    return noContentFromResult(
        commerceCommandService.handle(new DeleteCouponCommand(couponId == null ? "" : couponId)));
  }

  @GetMapping("/recommendations/me")
  @Operation(summary = "Get current user personalized product recommendations")
  @ApiResponse(
      responseCode = "200",
      description = "Personalized product recommendations",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = ProductRecommendation.class))))
  public ResponseEntity<Object> getMyRecommendations() {
    return ResponseEntity.ok(
        commerceQueryService.handle(new GetRecommendationsQuery(currentUserService.username())));
  }

  @GetMapping("/reviews")
  @Operation(summary = "Get product reviews")
  @ApiResponse(
      responseCode = "200",
      description = "Always an empty list because product reviews are not implemented yet",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(type = "object"))))
  public ResponseEntity<Object> getReviews() {
    return ResponseEntity.ok(List.of());
  }

  private ResponseEntity<Object> noContentFromResult(Result<String, ApplicationError> result) {
    return switch (result) {
      case Result.Success<String, ApplicationError> ignored -> ResponseEntity.noContent().build();
      case Result.Failure<String, ApplicationError> failure ->
          ErrorResponseAssembler.toErrorResponseFromApplicationError(failure.error());
    };
  }
}

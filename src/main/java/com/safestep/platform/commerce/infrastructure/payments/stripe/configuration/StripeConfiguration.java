package com.safestep.platform.commerce.infrastructure.payments.stripe.configuration;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/** Stripe payment configuration of the commerce bounded context. */
@Configuration
public class StripeConfiguration {
  @Value("${stripe.secret.key:}")
  private String stripeSecretKey;

  /** Initializes the component after its dependencies are injected. */
  @PostConstruct
  public void init() {
    configureApiKey(stripeSecretKey);
  }

  private static void configureApiKey(String apiKey) {
    Stripe.apiKey = apiKey;
  }
}

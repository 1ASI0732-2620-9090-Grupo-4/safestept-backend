package com.safestep.platform.experimentation.application.internal.domainservices;

import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Catalog of the experiments of SafeStep. Each experiment can be switched on or off by
 * configuration, so the phases planned in section 8.2.6 of the report (first the welcome guide,
 * later the coupon price) are controlled without changing code.
 */
@Component
public class ExperimentCatalog {
  private final List<ExperimentDefinition> definitions;

  /** Creates the catalog from the activation flags of the configuration. */
  public ExperimentCatalog(
      @Value("${safestep.experiments.welcome-guide.enabled:true}") boolean welcomeGuide,
      @Value("${safestep.experiments.coupon-price.enabled:false}") boolean couponPrice) {
    definitions =
        List.of(
            new ExperimentDefinition(
                ExperimentDefinition.WELCOME_GUIDE, welcomeGuide, List.of("A", "B"), "A", 91),
            new ExperimentDefinition(
                ExperimentDefinition.COUPON_PRICE,
                couponPrice,
                List.of("A", "B", "C"),
                "B",
                115));
  }

  /** Returns every experiment definition. */
  public List<ExperimentDefinition> all() {
    return definitions;
  }

  /** Finds an experiment by name. */
  public Optional<ExperimentDefinition> find(String name) {
    return definitions.stream().filter(d -> d.name().equals(name)).findFirst();
  }
}

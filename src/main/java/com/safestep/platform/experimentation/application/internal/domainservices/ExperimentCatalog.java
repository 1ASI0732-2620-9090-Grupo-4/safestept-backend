package com.safestep.platform.experimentation.application.internal.domainservices;

import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Catalog of the experiments of SafeStep. Each experiment can be switched on or off by
 * configuration, so the phases planned in section 8.2.6 of the report (first the welcome guide,
 * later the coupon price) are controlled without changing code. A general switch turns off the
 * recording of usage events and every experiment at once, for example until the notice about the
 * usage records is published.
 */
@Component
public class ExperimentCatalog {
  private final boolean enabled;
  private final List<ExperimentDefinition> definitions;

  /** Creates the catalog with the general switch on and the given experiment flags. */
  public ExperimentCatalog(boolean welcomeGuide, boolean couponPrice) {
    this(true, welcomeGuide, couponPrice);
  }

  /** Creates the catalog from the general switch and the activation flags of the configuration. */
  @Autowired
  public ExperimentCatalog(
      @Value("${safestep.experiments.enabled:true}") boolean enabled,
      @Value("${safestep.experiments.welcome-guide.enabled:true}") boolean welcomeGuide,
      @Value("${safestep.experiments.coupon-price.enabled:false}") boolean couponPrice) {
    this.enabled = enabled;
    definitions =
        List.of(
            new ExperimentDefinition(
                ExperimentDefinition.WELCOME_GUIDE,
                enabled && welcomeGuide,
                List.of("A", "B"),
                "A",
                91),
            new ExperimentDefinition(
                ExperimentDefinition.COUPON_PRICE,
                enabled && couponPrice,
                List.of("A", "B", "C"),
                "B",
                115));
  }

  /** Tells whether usage events are recorded and experiments can run at all. */
  public boolean enabled() {
    return enabled;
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

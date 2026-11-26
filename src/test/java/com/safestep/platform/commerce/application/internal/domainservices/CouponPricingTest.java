package com.safestep.platform.commerce.application.internal.domainservices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.safestep.platform.commerce.domain.model.aggregates.Coupon;
import com.safestep.platform.commerce.domain.model.valueobjects.CommerceValueObjects.CouponType;
import com.safestep.platform.experimentation.interfaces.acl.ExperimentationContextFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CouponPricingTest {

    private ExperimentationContextFacade experiments;
    private CouponPricing pricing;

    @BeforeEach
    void setUp() {
        experiments = mock(ExperimentationContextFacade.class);
        pricing = new CouponPricing(experiments);
    }

    private Coupon coupon(String id, int cost) {
        return new Coupon(1L, id, "coupon " + id, cost, CouponType.PERCENTAGE_OFF, 5, null);
    }

    @Test
    @DisplayName("The first coupon costs 100, 150 or 200 SafeCoins according to the variant")
    void firstCouponPriceFollowsTheVariant() {
        when(experiments.variantFor("ana", true, "coupon-price")).thenReturn("A");
        when(experiments.variantFor("luis", true, "coupon-price")).thenReturn("B");
        when(experiments.variantFor("eva", true, "coupon-price")).thenReturn("C");

        assertEquals(100, pricing.priceFor(coupon("cpn-5", 150), "ana", true));
        assertEquals(150, pricing.priceFor(coupon("cpn-5", 150), "luis", true));
        assertEquals(200, pricing.priceFor(coupon("cpn-5", 150), "eva", true));
    }

    @Test
    @DisplayName("The control variant keeps the catalog price even if the catalog changes")
    void controlVariantFollowsTheCatalog() {
        when(experiments.variantFor("luis", true, "coupon-price")).thenReturn("B");

        assertEquals(180, pricing.priceFor(coupon("cpn-5", 180), "luis", true));
    }

    @Test
    @DisplayName("Other coupons always cost their catalog price and do not consult the experiment")
    void otherCouponsKeepTheirPrice() {
        assertEquals(350, pricing.priceFor(coupon("cpn-10", 350), "ana", true));

        verify(experiments, never()).variantFor("ana", true, "coupon-price");
    }
}

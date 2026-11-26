package com.safestep.platform.experimentation.application.internal.queryservices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.safestep.platform.experimentation.application.internal.domainservices.ExperimentCatalog;
import com.safestep.platform.experimentation.domain.model.queries.GetExperimentProgressQuery;
import com.safestep.platform.experimentation.domain.repositories.ExperimentAssignmentRepository;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExperimentationQueryServiceImplTest {

    @Mock
    private ExperimentAssignmentRepository assignments;

    @Test
    @DisplayName("Progress shows users per variant and share of the planned sample, nothing else")
    void progressCountsUsersOnly() {
        when(assignments.countByVariant("welcome-guide")).thenReturn(Map.of("A", 46L, "B", 91L));
        when(assignments.countByVariant("coupon-price")).thenReturn(Map.of("A", 23L));
        var service = new ExperimentationQueryServiceImpl(assignments, new ExperimentCatalog(true, false));

        var progress = service.handle(new GetExperimentProgressQuery());

        assertEquals(2, progress.size());
        var guide = progress.get(0);
        assertEquals("welcome-guide", guide.name());
        assertEquals(91, guide.plannedPerVariant());
        assertEquals(46L, guide.variants().get(0).users());
        assertEquals(50.5, guide.variants().get(0).percentOfPlanned());
        assertEquals(100.0, guide.variants().get(1).percentOfPlanned());
        var price = progress.get(1);
        assertEquals(false, price.active());
        assertEquals(3, price.variants().size());
        assertEquals(0L, price.variants().get(2).users());
        assertEquals(20.0, price.variants().get(0).percentOfPlanned());
    }
}

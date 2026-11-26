package com.safestep.platform.simulation.domain.model.commands;

import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;

/** Command to update simulation. */
public record UpdateSimulationCommand(String simulationId, MedicalSimulation simulation) {}

package com.safestep.platform.simulation.domain.model.commands;

import com.safestep.platform.simulation.domain.model.aggregates.MedicalSimulation;

/** Command to create simulation. */
public record CreateSimulationCommand(MedicalSimulation simulation) {}

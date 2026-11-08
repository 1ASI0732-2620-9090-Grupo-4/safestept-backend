package com.safestep.platform.profiles.domain.model.commands;

/** Command to update profile. */
public record UpdateProfileCommand(
    Long profileId,
    String firstName,
    String lastName,
    String email,
    String street,
    String number,
    String city,
    String postalCode,
    String country) {}

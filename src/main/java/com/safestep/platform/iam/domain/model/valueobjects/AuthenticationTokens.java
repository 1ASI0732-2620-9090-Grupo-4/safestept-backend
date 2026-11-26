package com.safestep.platform.iam.domain.model.valueobjects;

/** Value object that represents the authentication tokens. */
public record AuthenticationTokens(String accessToken, String refreshToken) {}

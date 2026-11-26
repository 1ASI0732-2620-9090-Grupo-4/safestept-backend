package com.safestep.platform.shared.application.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Resolves the username of the authenticated user from the security context. */
@Service
public class CurrentUserService {

  /** Returns the authenticated username, or {@code anonymous} when there is none. */
  public String username() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || authentication.getName() == null) {
      return "anonymous";
    }
    return authentication.getName();
  }
}

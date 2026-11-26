package com.safestep.platform.shared.application.services;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Resolves the username and role of the authenticated user from the security context. */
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

  /** Tells whether the authenticated user holds the administrator role. */
  public boolean isAdmin() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      return false;
    }
    return authentication.getAuthorities().stream()
        .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
  }
}

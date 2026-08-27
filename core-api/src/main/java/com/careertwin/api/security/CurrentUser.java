package com.careertwin.api.security;

import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

/**
 * Every endpoint in this API scopes its data to the authenticated caller (a user only ever
 * sees their own evidence graph, jobs, resumes, and audit log), so this is the single place
 * that pulls "who is calling" out of the security context rather than repeating it per controller.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static UUID id() {
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal.getId();
    }
}

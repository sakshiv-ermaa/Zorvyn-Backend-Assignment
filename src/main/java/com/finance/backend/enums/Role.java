package com.finance.backend.enums;

/**
 * Roles available in the system.
 *  VIEWER   – read-only dashboard access
 *  ANALYST  – read + insights/summaries
 *  ADMIN    – full CRUD + user management
 */
public enum Role {
    VIEWER,
    ANALYST,
    ADMIN
}

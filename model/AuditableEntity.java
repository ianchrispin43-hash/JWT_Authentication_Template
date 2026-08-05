package com.BANK.bankapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Base class for entities requiring audit fields and optimistic locking
 * 
 * Provides:
 * - Optimistic locking with @Version to prevent concurrent update conflicts
 * - Automatic createdAt timestamp on entity creation
 * - Automatic updatedAt timestamp on entity modification
 * 
 * Usage:
 * @Entity
 * public class User extends AuditableEntity {
 *     // Your fields here
 * }
 * 
 * Benefits:
 * - Prevents lost updates in concurrent scenarios
 * - Automatic timestamp management (no manual setting)
 * - Audit trail for entity lifecycle
 */
@MappedSuperclass
public abstract class AuditableEntity {

    /**
     * Version field for optimistic locking
     * Automatically incremented by JPA on each update
     * If two transactions try to update the same entity simultaneously,
     * one will fail with OptimisticLockException
     */
    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    /**
     * Timestamp when entity was created
     * Set automatically on @PrePersist, cannot be updated
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when entity was last updated
     * Automatically updated on @PreUpdate
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Called automatically before entity is persisted (INSERT)
     * Sets both createdAt and updatedAt to current time
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Called automatically before entity is updated (UPDATE)
     * Updates the updatedAt timestamp
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters only - no setters for audit fields to prevent manual modification
    
    public Long getVersion() {
        return version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

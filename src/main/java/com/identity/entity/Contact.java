package com.identity.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents a contact entity in the Identity Reconciliation system.
 * Stores information about a user's contact details and tracks linkages
 * between primary and secondary identities.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Contact {

    /**
     * Unique auto-generated identifier for the contact.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The email address associated with the contact.
     */
    private String email;

    /**
     * The phone number associated with the contact.
     */
    private String phoneNumber;

    /**
     * The ID of the primary contact if this is a secondary contact.
     * Null if this contact is a primary contact.
     */
    private Long linkedId;

    /**
     * Precedence of the link, either "primary" or "secondary".
     */
    private String linkPrecedence;

    /**
     * Timestamp when this contact was created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp when this contact was last updated.
     */
    private LocalDateTime updatedAt;

    /**
     * Automatically sets createdAt and updatedAt timestamps before the entity is persisted.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Automatically updates the updatedAt timestamp before the entity is updated.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

package com.identity.repository;

import com.identity.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Contact entities.
 * Extends JpaRepository to provide standard CRUD operations.
 */
@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    
    /**
     * Finds a list of contacts by their email address.
     *
     * @param email The email address to search for.
     * @return A list of matching contacts.
     */
    List<Contact> findByEmail(String email);
    
    /**
     * Finds a list of contacts by their phone number.
     *
     * @param phoneNumber The phone number to search for.
     * @return A list of matching contacts.
     */
    List<Contact> findByPhoneNumber(String phoneNumber);
    
    /**
     * Finds a list of contacts that match either the provided email or phone number.
     *
     * @param email The email address to search for.
     * @param phoneNumber The phone number to search for.
     * @return A list of matching contacts.
     */
    List<Contact> findByEmailOrPhoneNumber(String email, String phoneNumber);
    
    /**
     * Finds all secondary contacts linked to a specific primary contact ID.
     *
     * @param linkedId The ID of the primary contact.
     * @return A list of linked secondary contacts.
     */
    List<Contact> findByLinkedId(Long linkedId);
}

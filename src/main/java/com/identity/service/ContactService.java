package com.identity.service;

import com.identity.dto.IdentifyRequest;
import com.identity.dto.IdentifyResponse;
import com.identity.entity.Contact;
import com.identity.repository.ContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Service layer responsible for business logic pertaining to identity reconciliation.
 */
@Service
public class ContactService {

    private final ContactRepository contactRepository;

    /**
     * Constructor injection for ContactRepository.
     *
     * @param contactRepository The repository for Contact entities.
     */
    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    /**
     * Processes an identity reconciliation request.
     * Links matching existing contacts, merges primary contacts if necessary, 
     * and returns the aggregated identity cluster.
     *
     * @param request The IdentifyRequest containing an email and/or phone number.
     * @return The IdentifyResponse representing the unified contact identity.
     * @throws IllegalArgumentException if both email and phone number are missing.
     */
    @Transactional
    public IdentifyResponse identifyContact(IdentifyRequest request) {
        String email = request.getEmail();
        String phoneNumber = request.getPhoneNumber();

        // 1. Validation
        if (email == null && phoneNumber == null) {
            throw new IllegalArgumentException("Email and phone number cannot both be null");
        }

        // 2. Fetch existing contacts that match either email or phone number
        List<Contact> existingContacts = contactRepository.findByEmailOrPhoneNumber(email, phoneNumber);

        // Scenario 1: New Customer (No matching contacts found)
        if (existingContacts.isEmpty()) {
            Contact newContact = new Contact();
            newContact.setEmail(email);
            newContact.setPhoneNumber(phoneNumber);
            newContact.setLinkPrecedence("primary");
            
            newContact = contactRepository.save(newContact);
            
            List<Contact> contactsForResponse = new ArrayList<>();
            contactsForResponse.add(newContact);
            return buildResponse(contactsForResponse);
        }

        // Gather all unique primary contacts involved in the matching result
        List<Contact> primaryContacts = new ArrayList<>();
        for (Contact c : existingContacts) {
            if ("primary".equals(c.getLinkPrecedence())) {
                if (!primaryContacts.contains(c)) {
                    primaryContacts.add(c);
                }
            } else {
                Contact primary = contactRepository.findById(c.getLinkedId()).orElse(null);
                if (primary != null && !primaryContacts.contains(primary)) {
                    primaryContacts.add(primary);
                }
            }
        }

        // Sort by createdAt to ensure the oldest is definitively considered the primary
        primaryContacts.sort(Comparator.comparing(Contact::getCreatedAt));
        Contact oldestPrimary = primaryContacts.get(0);

        // Scenario 5: Merge logic for multiple distinct primary contacts
        if (primaryContacts.size() > 1) {
            for (int i = 1; i < primaryContacts.size(); i++) {
                Contact newerPrimary = primaryContacts.get(i);
                newerPrimary.setLinkPrecedence("secondary");
                newerPrimary.setLinkedId(oldestPrimary.getId());
                contactRepository.save(newerPrimary);

                List<Contact> secondariesToUpdate = contactRepository.findByLinkedId(newerPrimary.getId());
                for (Contact sec : secondariesToUpdate) {
                    sec.setLinkedId(oldestPrimary.getId());
                    contactRepository.save(sec);
                }
            }
        }

        boolean emailExists = existingContacts.stream()
                .anyMatch(c -> email != null && email.equals(c.getEmail()));
        boolean phoneExists = existingContacts.stream()
                .anyMatch(c -> phoneNumber != null && phoneNumber.equals(c.getPhoneNumber()));

        // Scenarios 2 & 3: Add new secondary contact if new distinct info is provided
        if (email != null && phoneNumber != null) {
            if (emailExists && !phoneExists) {
                Contact newSecondary = new Contact();
                newSecondary.setEmail(email);
                newSecondary.setPhoneNumber(phoneNumber);
                newSecondary.setLinkPrecedence("secondary");
                newSecondary.setLinkedId(oldestPrimary.getId());
                contactRepository.save(newSecondary);
            } else if (phoneExists && !emailExists) {
                Contact newSecondary = new Contact();
                newSecondary.setEmail(email);
                newSecondary.setPhoneNumber(phoneNumber);
                newSecondary.setLinkPrecedence("secondary");
                newSecondary.setLinkedId(oldestPrimary.getId());
                contactRepository.save(newSecondary);
            }
        }

        // 3. Build and return the response based on the fully resolved cluster
        List<Contact> clusterContacts = new ArrayList<>();
        clusterContacts.add(oldestPrimary);
        clusterContacts.addAll(contactRepository.findByLinkedId(oldestPrimary.getId()));

        return buildResponse(clusterContacts);
    }

    /**
     * Helper method to construct the IdentifyResponse payload from a list of cluster contacts.
     *
     * @param contacts The full list of contacts (primary and secondaries) in the identity cluster.
     * @return A properly formatted IdentifyResponse payload.
     */
    private IdentifyResponse buildResponse(List<Contact> contacts) {
        Long primaryContactId = null;
        List<String> emails = new ArrayList<>();
        List<String> phoneNumbers = new ArrayList<>();
        List<Long> secondaryContactIds = new ArrayList<>();

        for (Contact contact : contacts) {
            if ("primary".equals(contact.getLinkPrecedence())) {
                primaryContactId = contact.getId();
            }
        }

        if (primaryContactId == null && !contacts.isEmpty()) {
            primaryContactId = contacts.get(0).getLinkedId();
        }

        for (Contact contact : contacts) {
            if (contact.getEmail() != null && !emails.contains(contact.getEmail())) {
                emails.add(contact.getEmail());
            }
            if (contact.getPhoneNumber() != null && !phoneNumbers.contains(contact.getPhoneNumber())) {
                phoneNumbers.add(contact.getPhoneNumber());
            }
            if ("secondary".equals(contact.getLinkPrecedence())) {
                secondaryContactIds.add(contact.getId());
            }
        }

        IdentifyResponse.ContactDetail contactDetail = new IdentifyResponse.ContactDetail();
        contactDetail.setPrimaryContactId(primaryContactId);
        contactDetail.setEmails(emails);
        contactDetail.setPhoneNumbers(phoneNumbers);
        contactDetail.setSecondaryContactIds(secondaryContactIds);

        return new IdentifyResponse(contactDetail);
    }
}

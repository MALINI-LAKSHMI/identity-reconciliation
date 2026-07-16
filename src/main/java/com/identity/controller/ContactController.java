package com.identity.controller;

import com.identity.dto.IdentifyRequest;
import com.identity.dto.IdentifyResponse;
import com.identity.service.ContactService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST Controller exposing endpoints for Identity Reconciliation.
 */
@RestController
@RequestMapping
public class ContactController {

    private final ContactService contactService;

    /**
     * Constructs a new ContactController with the required ContactService dependency.
     *
     * @param contactService The service layer handling identity reconciliation logic.
     */
    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    /**
     * Endpoint to identify and reconcile a contact based on email or phone number.
     * 
     * @param request The incoming JSON payload containing email and/or phone number.
     * @return A ResponseEntity containing the aggregated IdentifyResponse or an error message.
     */
    @PostMapping("/identify")
    public ResponseEntity<?> identifyContact(@RequestBody IdentifyRequest request) {
        try {
            IdentifyResponse response = contactService.identifyContact(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred during identity reconciliation"));
        }
    }
}

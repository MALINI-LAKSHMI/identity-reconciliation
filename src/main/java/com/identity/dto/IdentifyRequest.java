package com.identity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object for incoming identity reconciliation requests.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IdentifyRequest {
    
    /**
     * The email address provided in the request.
     */
    private String email;
    
    /**
     * The phone number provided in the request.
     */
    private String phoneNumber;
    
}

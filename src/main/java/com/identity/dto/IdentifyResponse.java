package com.identity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Data Transfer Object for outgoing identity reconciliation responses.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IdentifyResponse {

    /**
     * The aggregated contact details for the resolved identity cluster.
     */
    private ContactDetail contact;

    /**
     * Inner class representing the structure of the aggregated contact details.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContactDetail {
        
        /**
         * The ID of the primary contact representing this cluster.
         */
        private Long primaryContactId;
        
        /**
         * A list of all unique emails associated with this cluster.
         */
        private List<String> emails;
        
        /**
         * A list of all unique phone numbers associated with this cluster.
         */
        private List<String> phoneNumbers;
        
        /**
         * A list of all secondary contact IDs associated with this cluster.
         */
        private List<Long> secondaryContactIds;
    }
}

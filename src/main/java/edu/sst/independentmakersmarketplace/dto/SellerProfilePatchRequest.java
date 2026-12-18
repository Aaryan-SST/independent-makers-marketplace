package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import java.util.Set;

public record SellerProfilePatchRequest(
        String name,
        @Email(message = "Email must be valid") String email,
        String description,
        Set<String> tags
) {}
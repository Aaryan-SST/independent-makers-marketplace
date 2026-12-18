package edu.sst.independentmakersmarketplace.dto;

import java.util.Set;

public record SellerProfileResponse(
        Long id,
        String name,
        String email,
        String description,
        Set<String> tags
) {}
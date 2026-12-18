package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record ProductCreateRequest(
        @NotBlank(message = "Name is required") String name,
        String description,
        Set<String> tags,
        @NotNull(message = "ownerId is required") Long ownerId
) {}
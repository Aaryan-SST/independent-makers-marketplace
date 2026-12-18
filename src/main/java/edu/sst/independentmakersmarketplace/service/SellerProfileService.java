package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SellerProfileService {

    private final SellerProfileRepository repository;

    public SellerProfileService(SellerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String email = request.email().trim();
        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists: " + email);
        }

        SellerProfile profile = new SellerProfile(
                request.name().trim(),
                email,
                request.description(),
                cleanTags(request.tags())
        );

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        SellerProfile profile = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found: " + id));
        return toResponse(profile);
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found: " + id));

        String newEmail = request.email().trim();
        Optional<SellerProfile> existing = repository.findByEmailIgnoreCase(newEmail);
        if (existing.isPresent() && !existing.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists: " + newEmail);
        }

        profile.setName(request.name().trim());
        profile.setEmail(newEmail);
        profile.setDescription(request.description());
        profile.setTags(cleanTags(request.tags()));

        return toResponse(repository.save(profile));
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found: " + id));

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must not be blank");
            }
            profile.setName(request.name().trim());
        }

        if (request.email() != null) {
            String newEmail = request.email().trim();
            if (newEmail.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email must not be blank");
            }
            Optional<SellerProfile> existing = repository.findByEmailIgnoreCase(newEmail);
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists: " + newEmail);
            }
            profile.setEmail(newEmail);
        }

        if (request.description() != null) {
            profile.setDescription(request.description());
        }

        if (request.tags() != null) {
            profile.setTags(cleanTags(request.tags()));
        }

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag query parameter is required");
        }
        return repository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private Set<String> cleanTags(Set<String> tags) {
        if (tags == null) {
            return new HashSet<>();
        }
        Set<String> cleaned = new HashSet<>();
        for (String tag : tags) {
            if (tag != null && !tag.isBlank()) {
                cleaned.add(tag.trim());
            }
        }
        return cleaned;
    }

    private SellerProfileResponse toResponse(SellerProfile profile) {
        return new SellerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                new HashSet<>(profile.getTags())
        );
    }
}
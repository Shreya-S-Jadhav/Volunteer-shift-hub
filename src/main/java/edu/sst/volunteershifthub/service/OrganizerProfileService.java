package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateOrganizerProfileEmailException;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrganizerProfileService {

    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String name = validateTrimmedLength(request.name(), 2, 100, "Organization name");
        String email = validateEmail(request.email());
        String mission = validateTrimmedLength(request.mission(), 5, 1000, "Mission");
        List<String> causes = validateAndNormalizeTags(request.causes());

        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateOrganizerProfileEmailException("Contact email already exists");
        }

        OrganizerProfile profile = new OrganizerProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setMission(mission);
        profile.setCauses(causes);

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return toPageResponse(repository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        OrganizerProfile profile = repository.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile not found: " + id));
        return toResponse(profile);
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = repository.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile not found: " + id));

        String name = validateTrimmedLength(request.name(), 2, 100, "Organization name");
        String email = validateEmail(request.email());
        String mission = validateTrimmedLength(request.mission(), 5, 1000, "Mission");
        List<String> causes = validateAndNormalizeTags(request.causes());

        repository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateOrganizerProfileEmailException("Contact email already exists");
                });

        profile.setName(name);
        profile.setEmail(email);
        profile.setMission(mission);
        profile.setCauses(causes);

        return toResponse(repository.save(profile));
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = repository.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile not found: " + id));

        if (request.name() != null) {
            profile.setName(validateTrimmedLength(request.name(), 2, 100, "Organization name"));
        }

        if (request.email() != null) {
            String email = validateEmail(request.email());
            repository.findByEmailIgnoreCase(email)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new DuplicateOrganizerProfileEmailException("Contact email already exists");
                    });
            profile.setEmail(email);
        }

        if (request.mission() != null) {
            profile.setMission(validateTrimmedLength(request.mission(), 5, 1000, "Mission"));
        }

        if (request.causes() != null) {
            profile.setCauses(validateAndNormalizeTags(request.causes()));
        }

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = validateTrimmedLength(tag, 1, 40, "Tag");
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return toPageResponse(repository.findDistinctByTag(normalizedTag, pageable));
    }

    private String validateTrimmedLength(String value, int min, int max, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(fieldName + " is required and cannot be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(fieldName + " must be between " + min + " and " + max + " characters");
        }
        return trimmed;
    }

    private String validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidRequestException("Contact email is required");
        }
        String trimmed = email.trim();
        if (trimmed.length() > 254) {
            throw new InvalidRequestException("Contact email must be at most 254 characters");
        }
        return trimmed;
    }

    private List<String> validateAndNormalizeTags(List<String> tags) {
        if (tags.size() > 10) {
            throw new InvalidRequestException("At most 10 causes are allowed");
        }
        List<String> normalized = new ArrayList<>();
        for (String tag : tags) {
            normalized.add(validateTrimmedLength(tag, 1, 40, "Cause"));
        }
        return normalized;
    }

    private OrganizerProfilePageResponse toPageResponse(Page<OrganizerProfile> pageData) {
        List<OrganizerProfileResponse> content = pageData.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new OrganizerProfilePageResponse(
                content,
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isFirst(),
                pageData.isLast()
        );
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getMission(),
                List.copyOf(profile.getCauses())
        );
    }
}

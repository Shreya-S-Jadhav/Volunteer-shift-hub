package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPageResponse;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.exception.VolunteerShiftNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(VolunteerShiftRepository shiftRepository,
                                 OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        String title = validateTrimmedLength(request.title(), 2, 100, "Shift title");
        String description = validateTrimmedLength(request.description(), 5, 1000, "Shift description");
        List<String> tags = validateAndNormalizeTags(request.tags());

        OrganizerProfile owner = profileRepository.findById(request.ownerId())
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile not found: " + request.ownerId()));

        VolunteerShift shift = new VolunteerShift();
        shift.setTitle(title);
        shift.setDescription(description);
        shift.setTags(tags);
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return toPageResponse(shiftRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        VolunteerShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new VolunteerShiftNotFoundException("Volunteer shift not found: " + id));
        return toResponse(shift);
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new VolunteerShiftNotFoundException("Volunteer shift not found: " + id));

        String title = validateTrimmedLength(request.title(), 2, 100, "Shift title");
        String description = validateTrimmedLength(request.description(), 5, 1000, "Shift description");
        List<String> tags = validateAndNormalizeTags(request.tags());

        OrganizerProfile owner = profileRepository.findById(request.ownerId())
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile not found: " + request.ownerId()));

        shift.setTitle(title);
        shift.setDescription(description);
        shift.setTags(tags);
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift shift = shiftRepository.findById(id)
                .orElseThrow(() -> new VolunteerShiftNotFoundException("Volunteer shift not found: " + id));

        if (request.title() != null) {
            shift.setTitle(validateTrimmedLength(request.title(), 2, 100, "Shift title"));
        }

        if (request.description() != null) {
            shift.setDescription(validateTrimmedLength(request.description(), 5, 1000, "Shift description"));
        }

        if (request.tags() != null) {
            shift.setTags(validateAndNormalizeTags(request.tags()));
        }

        if (request.ownerId() != null) {
            OrganizerProfile owner = profileRepository.findById(request.ownerId())
                    .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile not found: " + request.ownerId()));
            shift.setOwner(owner);
        }

        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = validateTrimmedLength(tag, 1, 40, "Tag");
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return toPageResponse(shiftRepository.findDistinctByTag(normalizedTag, pageable));
    }

    @Transactional(readOnly = true)
    public VolunteerShiftPageResponse findByOwnerId(Long ownerId, int page, int size) {
        if (!profileRepository.existsById(ownerId)) {
            throw new OrganizerProfileNotFoundException("Organizer profile not found: " + ownerId);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return toPageResponse(shiftRepository.findByOwner_Id(ownerId, pageable));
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

    private List<String> validateAndNormalizeTags(List<String> tags) {
        if (tags.size() > 10) {
            throw new InvalidRequestException("At most 10 tags are allowed");
        }
        List<String> normalized = new ArrayList<>();
        for (String tag : tags) {
            normalized.add(validateTrimmedLength(tag, 1, 40, "Tag"));
        }
        return normalized;
    }

    private VolunteerShiftPageResponse toPageResponse(Page<VolunteerShift> pageData) {
        List<VolunteerShiftResponse> content = pageData.getContent().stream()
                .map(this::toResponse)
                .toList();
        return new VolunteerShiftPageResponse(
                content,
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isFirst(),
                pageData.isLast()
        );
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                List.copyOf(shift.getTags()),
                shift.getOwner().getId()
        );
    }
}

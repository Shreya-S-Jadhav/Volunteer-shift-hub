package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VolunteerShiftPatchRequest(
        String title,

        String description,

        @Size(max = 10, message = "At most 10 tags are allowed")
        List<@NotBlank(message = "Tag cannot be blank") @Size(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters") String> tags,

        @Positive(message = "Owner ID must be a positive integer")
        Long ownerId
) {
}

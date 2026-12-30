package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VolunteerShiftReplaceRequest(
        @NotBlank(message = "Shift title is required")
        @Size(min = 2, max = 100, message = "Shift title must be between 2 and 100 characters")
        String title,

        @NotBlank(message = "Shift description is required")
        @Size(min = 5, max = 1000, message = "Shift description must be between 5 and 1000 characters")
        String description,

        @NotNull(message = "Tags array is required")
        @Size(max = 10, message = "At most 10 tags are allowed")
        List<@NotBlank(message = "Tag cannot be blank") @Size(min = 1, max = 40, message = "Each tag must be between 1 and 40 characters") String> tags,

        @NotNull(message = "Owner ID is required")
        @Positive(message = "Owner ID must be a positive integer")
        Long ownerId
) {
}

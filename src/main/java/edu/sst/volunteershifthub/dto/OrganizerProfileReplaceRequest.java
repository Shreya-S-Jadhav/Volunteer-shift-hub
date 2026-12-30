package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrganizerProfileReplaceRequest(
        @NotBlank(message = "Organization name is required")
        @Size(min = 2, max = 100, message = "Organization name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email must be valid")
        @Size(max = 254, message = "Contact email must be at most 254 characters")
        String email,

        @NotBlank(message = "Mission is required")
        @Size(min = 5, max = 1000, message = "Mission must be between 5 and 1000 characters")
        String mission,

        @NotNull(message = "Causes array is required")
        @Size(max = 10, message = "At most 10 causes are allowed")
        List<@NotBlank(message = "Cause cannot be blank") @Size(min = 1, max = 40, message = "Each cause must be between 1 and 40 characters") String> causes
) {
}

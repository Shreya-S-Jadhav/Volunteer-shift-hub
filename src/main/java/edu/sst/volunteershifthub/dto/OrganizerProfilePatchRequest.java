package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrganizerProfilePatchRequest(
        String name,

        @Email(message = "Contact email must be valid")
        @Size(max = 254, message = "Contact email must be at most 254 characters")
        String email,

        String mission,

        @Size(max = 10, message = "At most 10 causes are allowed")
        List<@NotBlank(message = "Cause cannot be blank") @Size(min = 1, max = 40, message = "Each cause must be between 1 and 40 characters") String> causes
) {
}

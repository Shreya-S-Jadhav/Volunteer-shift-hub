package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;

import java.util.List;

public record OrganizerProfilePatchRequest(
        String name,

        @Email(message = "Contact email must be valid")
        String email,

        String mission,

        List<String> causes
) {
}

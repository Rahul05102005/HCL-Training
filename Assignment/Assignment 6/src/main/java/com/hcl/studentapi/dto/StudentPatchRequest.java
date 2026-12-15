package com.hcl.studentapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Only supplied fields are updated. Omitted fields remain unchanged.")
public record StudentPatchRequest(
        @Schema(example = "Asha M. Menon")
        @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
        @Size(max = 100, message = "Name must be 100 characters or fewer")
        String name,

        @Schema(example = "asha.menon@example.com")
        @Email(message = "Email must be a valid email address")
        @Size(max = 150, message = "Email must be 150 characters or fewer")
        String email,

        @Schema(example = "Information Technology")
        @Pattern(regexp = ".*\\S.*", message = "Department must not be blank")
        @Size(max = 80, message = "Department must be 80 characters or fewer")
        String department,

        @Schema(example = "21", minimum = "16", maximum = "100")
        @Min(value = 16, message = "Age must be at least 16")
        @Max(value = 100, message = "Age must be 100 or less")
        Integer age
) {
    public boolean hasNoChanges() {
        return name == null && email == null && department == null && age == null;
    }
}

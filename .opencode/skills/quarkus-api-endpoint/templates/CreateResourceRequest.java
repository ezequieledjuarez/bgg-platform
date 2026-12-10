package {{PACKAGE}}.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Create{{RESOURCE}}Request(
        @NotBlank @Size(max = 255) String name) {
}

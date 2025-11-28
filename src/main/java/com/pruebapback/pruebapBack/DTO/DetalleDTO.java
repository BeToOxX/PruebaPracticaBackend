package com.pruebapback.pruebapBack.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleDTO {

    private Long id;

    @NotBlank(message = "El tipo de credencial es requerido")
    @Size(min = 1, max = 10, message = "El tipo debe tener máximo 10 caracteres")
    private String type;

    @NotBlank(message = "La organización es requerida")
    private String organization;

    @NotBlank(message = "La credencial adquirida es requerida")
    private String acquiredCredential;

    @NotNull(message = "El año es requerido")
    @Min(value = 1900, message = "El año debe ser mayor a 1900")
    private Integer year;
}

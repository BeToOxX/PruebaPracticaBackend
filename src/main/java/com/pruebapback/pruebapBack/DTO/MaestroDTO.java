package com.pruebapback.pruebapBack.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaestroDTO {

    private Long id;

    @NotBlank(message = "El NIT es no puede quedar vacío")
    @Size(min = 1, max = 10, message = "El NIT debe tener máximo 10 caracteres")
    private String nit;

    @NotBlank(message = "El nombre es requerido")
    private String name;

    @Size(max = 100, message = "La dirección debe tener máximo 100 caracteres")
    private String address;

    @Pattern(regexp = "^\\d{8}$", message = "El número de teléfono debe tener exactamente 8 dígitos")
    private String phoneNumber;

    @NotEmpty(message = "Debe agregar al menos una credencial")
    @Valid
    private List<DetalleDTO> detalles;
}
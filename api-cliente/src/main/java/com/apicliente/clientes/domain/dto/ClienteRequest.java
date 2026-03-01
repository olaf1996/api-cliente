package com.apicliente.clientes.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ClienteRequest {

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "El teléfono celular debe tener entre 10 y 15 dígitos")
    private String telefonoCelular;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato válido")
    private String email;

    @Pattern(regexp = "^[0-9]{2}-[0-9]{8}-[0-9]$", message = "El CUIT debe tener el formato XX-XXXXXXXX-X")
    private String cuit;

    private String razonSocial;
}

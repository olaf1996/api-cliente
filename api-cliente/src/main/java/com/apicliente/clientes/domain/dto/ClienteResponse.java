package com.apicliente.clientes.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponse {
    private Long id;
    private String nombres;
    private String apellidos;
    private String telefonoCelular;
    private String email;
    private String cuit;
    private String razonSocial;
}

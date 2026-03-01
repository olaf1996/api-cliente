package com.apicliente.clientes.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteSearchResponse {
    private Long id;
    private String nombres;
    private String apellidos;
    private String email;
    private String razonSocial;
}

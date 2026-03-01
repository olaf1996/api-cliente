package com.apicliente.clientes.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombres;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(name = "telefono_celular", length = 20)
    private String telefonoCelular;

    @Column(nullable = false, length = 100, unique = true)
    private String email;

    @Column(length = 20)
    private String cuit;

    @Column(name = "razon_social", length = 200)
    private String razonSocial;
}

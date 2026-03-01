package com.apicliente.clientes.repository;

import com.apicliente.clientes.domain.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("SELECT c FROM Cliente c WHERE " +
           "LOWER(c.nombres) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.apellidos) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.razonSocial) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Cliente> buscarClientes(@Param("query") String query);

        @Query("SELECT c FROM Cliente c WHERE " +
            "(:nombres IS NULL OR LOWER(c.nombres) LIKE LOWER(CONCAT('%', :nombres, '%'))) AND " +
            "(:apellidos IS NULL OR LOWER(c.apellidos) LIKE LOWER(CONCAT('%', :apellidos, '%'))) AND " +
            "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:cuit IS NULL OR LOWER(c.cuit) LIKE LOWER(CONCAT('%', :cuit, '%'))) AND " +
            "(:razonSocial IS NULL OR LOWER(c.razonSocial) LIKE LOWER(CONCAT('%', :razonSocial, '%')))"
        )
        List<Cliente> buscarClientesPorFiltro(@Param("nombres") String nombres,
                              @Param("apellidos") String apellidos,
                              @Param("email") String email,
                              @Param("cuit") String cuit,
                              @Param("razonSocial") String razonSocial);

    boolean existsByEmail(String email);
}

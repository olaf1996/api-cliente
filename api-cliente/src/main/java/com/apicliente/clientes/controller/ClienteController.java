package com.apicliente.clientes.controller;

import com.apicliente.clientes.domain.dto.ClienteRequest;
import com.apicliente.clientes.domain.dto.ClienteResponse;
import com.apicliente.clientes.domain.dto.ClienteUpdateRequest;
import com.apicliente.clientes.domain.dto.ClienteFilterRequest;
import com.apicliente.clientes.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clientes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping("/buscar")
    public ResponseEntity<List<ClienteResponse>> buscarClientes(
            @RequestParam(required = false) String query) {
        List<ClienteResponse> clientes = clienteService.buscarClientes(query);
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/buscar/filter")
    public ResponseEntity<List<ClienteResponse>> buscarClientesPorFiltro(
            @RequestParam(required = false) String nombres,
            @RequestParam(required = false) String apellidos,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String cuit,
            @RequestParam(required = false) String razonSocial
    ) {
        ClienteFilterRequest filter = new ClienteFilterRequest(nombres, apellidos, email, cuit, razonSocial);
        List<ClienteResponse> clientes = clienteService.buscarClientesPorFiltro(filter);
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> obtenerCliente(@PathVariable Long id) {
        ClienteResponse cliente = clienteService.obtenerClientePorId(id);
        return ResponseEntity.ok(cliente);
    }

    @PostMapping("/crear")
    public ResponseEntity<ClienteResponse> crearCliente(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse cliente = clienteService.crearCliente(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cliente);
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<ClienteResponse> actualizarCliente(
            @PathVariable Long id,
            @Valid @RequestBody ClienteUpdateRequest request) {
        ClienteResponse cliente = clienteService.actualizarCliente(id, request);
        return ResponseEntity.ok(cliente);
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        clienteService.eliminarCliente(id);
        return ResponseEntity.noContent().build();
    }
}

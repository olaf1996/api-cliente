package com.apicliente.clientes.service;

import com.apicliente.clientes.domain.dto.ClienteRequest;
import com.apicliente.clientes.domain.dto.ClienteResponse;
import com.apicliente.clientes.domain.dto.ClienteFilterRequest;
import com.apicliente.clientes.domain.dto.ClienteUpdateRequest;
import com.apicliente.clientes.domain.entity.Cliente;
import com.apicliente.clientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarClientes(String query) {
        if (query == null || query.trim().isEmpty()) {
            return clienteRepository.findAll().stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        }
        return clienteRepository.buscarClientes(query.trim()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarClientesPorFiltro(ClienteFilterRequest filter) {
        boolean allEmpty = (filter == null) || (
                (filter.getNombres() == null || filter.getNombres().trim().isEmpty()) &&
                (filter.getApellidos() == null || filter.getApellidos().trim().isEmpty()) &&
                (filter.getEmail() == null || filter.getEmail().trim().isEmpty()) &&
                (filter.getCuit() == null || filter.getCuit().trim().isEmpty()) &&
                (filter.getRazonSocial() == null || filter.getRazonSocial().trim().isEmpty())
        );

        if (allEmpty) {
            return clienteRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        }

        String nombres = emptyToNull(filter.getNombres());
        String apellidos = emptyToNull(filter.getApellidos());
        String email = emptyToNull(filter.getEmail());
        String cuit = emptyToNull(filter.getCuit());
        String razonSocial = emptyToNull(filter.getRazonSocial());

        return clienteRepository.buscarClientesPorFiltro(nombres, apellidos, email, cuit, razonSocial).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    private String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtenerClientePorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + id));
        return toResponse(cliente);
    }

    @Transactional
    public ClienteResponse crearCliente(ClienteRequest request) {
        // Validar que el email no exista
        if (clienteRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Ya existe un cliente con el email: " + request.getEmail());
        }

        Cliente cliente = new Cliente();
        cliente.setNombres(request.getNombres());
        cliente.setApellidos(request.getApellidos());
        cliente.setTelefonoCelular(request.getTelefonoCelular());
        cliente.setEmail(request.getEmail());
        cliente.setCuit(request.getCuit());
        cliente.setRazonSocial(request.getRazonSocial());

        Cliente clienteGuardado = clienteRepository.save(cliente);
        return toResponse(clienteGuardado);
    }

    @Transactional
    public ClienteResponse actualizarCliente(Long id, ClienteUpdateRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + id));

        // Validar que el email no esté en uso por otro cliente
        if (!cliente.getEmail().equals(request.getEmail()) && 
            clienteRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Ya existe otro cliente con el email: " + request.getEmail());
        }

        cliente.setNombres(request.getNombres());
        cliente.setApellidos(request.getApellidos());
        cliente.setTelefonoCelular(request.getTelefonoCelular());
        cliente.setEmail(request.getEmail());

        Cliente clienteActualizado = clienteRepository.save(cliente);
        return toResponse(clienteActualizado);
    }

    @Transactional
    public void eliminarCliente(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new RuntimeException("Cliente no encontrado con id: " + id);
        }
        clienteRepository.deleteById(id);
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getTelefonoCelular(),
                cliente.getEmail(),
                cliente.getCuit(),
                cliente.getRazonSocial()
        );
    }

    
}

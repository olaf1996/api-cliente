package com.apicliente.clientes.service;

import com.apicliente.clientes.domain.dto.ClienteFilterRequest;
import com.apicliente.clientes.domain.dto.ClienteRequest;
import com.apicliente.clientes.domain.dto.ClienteResponse;
import com.apicliente.clientes.domain.dto.ClienteUpdateRequest;
import com.apicliente.clientes.domain.entity.Cliente;
import com.apicliente.clientes.exception.ClienteNotFoundException;
import com.apicliente.clientes.exception.EmailDuplicadoException;
import com.apicliente.clientes.repository.ClienteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private static Cliente clienteEntity(Long id) {
        Cliente c = new Cliente();
        c.setId(id);
        c.setNombres("Juan");
        c.setApellidos("Pérez");
        c.setTelefonoCelular("+5491123456789");
        c.setEmail("juan@example.com");
        c.setCuit("20-12345678-9");
        c.setRazonSocial("Pérez S.A.");
        return c;
    }

    @Nested
    @DisplayName("buscarClientes")
    class BuscarClientes {

        @Test
        @DisplayName("query null devuelve findAll")
        void queryNull_returnsFindAll() {
            List<Cliente> lista = List.of(clienteEntity(1L));
            when(clienteRepository.findAll()).thenReturn(lista);

            List<ClienteResponse> result = clienteService.buscarClientes(null);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getEmail()).isEqualTo("juan@example.com");
            verify(clienteRepository).findAll();
            verify(clienteRepository, never()).buscarClientes(any());
        }

        @Test
        @DisplayName("query vacío devuelve findAll")
        void queryEmpty_returnsFindAll() {
            when(clienteRepository.findAll()).thenReturn(List.of());

            List<ClienteResponse> result = clienteService.buscarClientes("   ");

            assertThat(result).isEmpty();
            verify(clienteRepository).findAll();
            verify(clienteRepository, never()).buscarClientes(any());
        }

        @Test
        @DisplayName("query no vacío llama buscarClientes")
        void queryNotEmpty_callsBuscarClientes() {
            List<Cliente> lista = List.of(clienteEntity(1L));
            when(clienteRepository.buscarClientes("test")).thenReturn(lista);

            List<ClienteResponse> result = clienteService.buscarClientes("  test  ");

            assertThat(result).hasSize(1);
            verify(clienteRepository).buscarClientes("test");
            verify(clienteRepository, never()).findAll();
        }
    }

    @Nested
    @DisplayName("buscarClientesPorFiltro")
    class BuscarClientesPorFiltro {

        @Test
        @DisplayName("filter null devuelve findAll")
        void filterNull_returnsFindAll() {
            when(clienteRepository.findAll()).thenReturn(List.of(clienteEntity(1L)));

            List<ClienteResponse> result = clienteService.buscarClientesPorFiltro(null);

            assertThat(result).hasSize(1);
            verify(clienteRepository).findAll();
            verify(clienteRepository, never()).buscarClientesPorFiltro(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("filter con valores llama buscarClientesPorFiltro")
        void filterWithValues_callsRepository() {
            ClienteFilterRequest filter = new ClienteFilterRequest("Juan", null, null, null, null);
            when(clienteRepository.buscarClientesPorFiltro(eq("Juan"), isNull(), isNull(), isNull(), isNull()))
                    .thenReturn(List.of(clienteEntity(1L)));

            List<ClienteResponse> result = clienteService.buscarClientesPorFiltro(filter);

            assertThat(result).hasSize(1);
            verify(clienteRepository).buscarClientesPorFiltro("Juan", null, null, null, null);
        }
    }

    @Nested
    @DisplayName("obtenerClientePorId")
    class ObtenerClientePorId {

        @Test
        @DisplayName("id existente devuelve ClienteResponse")
        void idExists_returnsClienteResponse() {
            Cliente c = clienteEntity(1L);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(c));

            ClienteResponse result = clienteService.obtenerClientePorId(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getEmail()).isEqualTo("juan@example.com");
            verify(clienteRepository).findById(1L);
        }

        @Test
        @DisplayName("id inexistente lanza ClienteNotFoundException")
        void idNotExists_throwsClienteNotFoundException() {
            when(clienteRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clienteService.obtenerClientePorId(999L))
                    .isInstanceOf(ClienteNotFoundException.class)
                    .hasMessageContaining("999");

            verify(clienteRepository).findById(999L);
        }
    }

    @Nested
    @DisplayName("crearCliente")
    class CrearCliente {

        @Test
        @DisplayName("email no existente guarda y devuelve response")
        void emailNotExists_savesAndReturnsResponse() {
            ClienteRequest request = new ClienteRequest();
            request.setNombres("María");
            request.setApellidos("García");
            request.setEmail("maria@example.com");
            request.setTelefonoCelular("+5491111111111");
            request.setCuit("27-11111111-1");
            request.setRazonSocial("García S.R.L.");

            when(clienteRepository.existsByEmail("maria@example.com")).thenReturn(false);
            Cliente saved = clienteEntity(1L);
            saved.setEmail("maria@example.com");
            saved.setNombres("María");
            when(clienteRepository.save(any(Cliente.class))).thenReturn(saved);

            ClienteResponse result = clienteService.crearCliente(request);

            assertThat(result.getEmail()).isEqualTo("maria@example.com");
            assertThat(result.getNombres()).isEqualTo("María");
            verify(clienteRepository).existsByEmail("maria@example.com");
            verify(clienteRepository).save(any(Cliente.class));
        }

        @Test
        @DisplayName("email ya existente lanza EmailDuplicadoException")
        void emailExists_throwsEmailDuplicadoException() {
            ClienteRequest request = new ClienteRequest();
            request.setNombres("María");
            request.setApellidos("García");
            request.setEmail("existente@example.com");

            when(clienteRepository.existsByEmail("existente@example.com")).thenReturn(true);

            assertThatThrownBy(() -> clienteService.crearCliente(request))
                    .isInstanceOf(EmailDuplicadoException.class)
                    .hasMessageContaining("existente@example.com");

            verify(clienteRepository).existsByEmail("existente@example.com");
            verify(clienteRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("actualizarCliente")
    class ActualizarCliente {

        @Test
        @DisplayName("id inexistente lanza ClienteNotFoundException")
        void idNotExists_throwsClienteNotFoundException() {
            when(clienteRepository.findById(999L)).thenReturn(Optional.empty());
            ClienteUpdateRequest request = new ClienteUpdateRequest();
            request.setNombres("A");
            request.setApellidos("B");
            request.setEmail("nuevo@example.com");
            request.setTelefonoCelular("+5491100000000");

            assertThatThrownBy(() -> clienteService.actualizarCliente(999L, request))
                    .isInstanceOf(ClienteNotFoundException.class);

            verify(clienteRepository).findById(999L);
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("email cambiado y ya usado lanza EmailDuplicadoException")
        void emailChangedAndInUse_throwsEmailDuplicadoException() {
            Cliente existente = clienteEntity(1L);
            existente.setEmail("viejo@example.com");
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.existsByEmail("otro@example.com")).thenReturn(true);

            ClienteUpdateRequest request = new ClienteUpdateRequest();
            request.setNombres("Juan");
            request.setApellidos("Pérez");
            request.setEmail("otro@example.com");
            request.setTelefonoCelular("+5491123456789");

            assertThatThrownBy(() -> clienteService.actualizarCliente(1L, request))
                    .isInstanceOf(EmailDuplicadoException.class)
                    .hasMessageContaining("otro@example.com");

            verify(clienteRepository).findById(1L);
            verify(clienteRepository).existsByEmail("otro@example.com");
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("datos válidos actualiza y devuelve response")
        void validData_updatesAndReturnsResponse() {
            Cliente existente = clienteEntity(1L);
            when(clienteRepository.findById(1L)).thenReturn(Optional.of(existente));
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

            ClienteUpdateRequest request = new ClienteUpdateRequest();
            request.setNombres("Juan Actualizado");
            request.setApellidos("Pérez");
            request.setEmail("juan@example.com");
            request.setTelefonoCelular("+5491123456789");

            ClienteResponse result = clienteService.actualizarCliente(1L, request);

            assertThat(result.getNombres()).isEqualTo("Juan Actualizado");
            verify(clienteRepository).findById(1L);
            verify(clienteRepository).save(any(Cliente.class));
        }
    }

    @Nested
    @DisplayName("eliminarCliente")
    class EliminarCliente {

        @Test
        @DisplayName("id inexistente lanza ClienteNotFoundException")
        void idNotExists_throwsClienteNotFoundException() {
            when(clienteRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> clienteService.eliminarCliente(999L))
                    .isInstanceOf(ClienteNotFoundException.class)
                    .hasMessageContaining("999");

            verify(clienteRepository).existsById(999L);
            verify(clienteRepository, never()).deleteById(any());
        }

        @Test
        @DisplayName("id existente llama deleteById")
        void idExists_callsDeleteById() {
            when(clienteRepository.existsById(1L)).thenReturn(true);
            doNothing().when(clienteRepository).deleteById(1L);

            clienteService.eliminarCliente(1L);

            verify(clienteRepository).existsById(1L);
            verify(clienteRepository).deleteById(1L);
        }
    }
}

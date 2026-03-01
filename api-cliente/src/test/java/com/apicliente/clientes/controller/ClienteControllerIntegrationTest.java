package com.apicliente.clientes.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("ClienteController (integración)")
class ClienteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("GET /api/v1/clientes/buscar")
    class GetBuscar {

        @Test
        @DisplayName("sin query devuelve 200 y lista (puede estar vacía o con datos)")
        void sinQuery_returns200() throws Exception {
            mockMvc.perform(get("/api/v1/clientes/buscar"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("con query devuelve 200 y lista")
        void conQuery_returns200() throws Exception {
            mockMvc.perform(get("/api/v1/clientes/buscar").param("query", "Juan"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/clientes/{id}")
    class GetById {

        @Test
        @DisplayName("id existente (1) devuelve 200 y cuerpo con cliente")
        void idExistente_returns200() throws Exception {
            mockMvc.perform(get("/api/v1/clientes/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.nombres").exists())
                    .andExpect(jsonPath("$.email").exists());
        }

        @Test
        @DisplayName("id inexistente devuelve 404 y ErrorResponse")
        void idInexistente_returns404() throws Exception {
            mockMvc.perform(get("/api/v1/clientes/99999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.codigo").value("CLIENTE_NO_ENCONTRADO"))
                    .andExpect(jsonPath("$.status").value(404));
        }
    }

    @Nested
    @DisplayName("POST /api/v1/clientes/crear")
    class PostCrear {

        @Test
        @DisplayName("body válido devuelve 201 y cliente creado")
        void bodyValido_returns201() throws Exception {
            String body = """
                    {
                        "nombres": "Test",
                        "apellidos": "Integración",
                        "email": "test.integracion@example.com",
                        "telefonoCelular": "+5491199999999",
                        "cuit": "20-99999999-9",
                        "razonSocial": "Test S.A."
                    }
                    """;
            mockMvc.perform(post("/api/v1/clientes/crear")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.email").value("test.integracion@example.com"))
                    .andExpect(jsonPath("$.nombres").value("Test"));
        }

        @Test
        @DisplayName("email duplicado devuelve 409")
        void emailDuplicado_returns409() throws Exception {
            String body = """
                    {
                        "nombres": "Otro",
                        "apellidos": "Cliente",
                        "email": "juan.perez@example.com",
                        "telefonoCelular": "+5491123456789"
                    }
                    """;
            mockMvc.perform(post("/api/v1/clientes/crear")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.codigo").value("EMAIL_DUPLICADO"))
                    .andExpect(jsonPath("$.status").value(409));
        }

        @Test
        @DisplayName("body inválido (sin nombres) devuelve 400 y detalles")
        void bodyInvalido_returns400() throws Exception {
            String body = """
                    {
                        "apellidos": "Solo",
                        "email": "invalido@example.com"
                    }
                    """;
            mockMvc.perform(post("/api/v1/clientes/crear")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.codigo").value("VALIDACION_FALLIDA"))
                    .andExpect(jsonPath("$.detalles").exists());
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/clientes/actualizar/{id}")
    class PutActualizar {

        @Test
        @DisplayName("id inexistente devuelve 404")
        void idInexistente_returns404() throws Exception {
            String body = """
                    {
                        "nombres": "Actualizado",
                        "apellidos": "Pérez",
                        "email": "nuevo@example.com",
                        "telefonoCelular": "+5491123456789"
                    }
                    """;
            mockMvc.perform(put("/api/v1/clientes/actualizar/99999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.codigo").value("CLIENTE_NO_ENCONTRADO"));
        }

        @Test
        @DisplayName("id existente y body válido devuelve 200")
        void idExistenteBodyValido_returns200() throws Exception {
            String body = """
                    {
                        "nombres": "María Actualizada",
                        "apellidos": "González",
                        "email": "maria.gonzalez@example.com",
                        "telefonoCelular": "+5491198765432"
                    }
                    """;
            mockMvc.perform(put("/api/v1/clientes/actualizar/2")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(2))
                    .andExpect(jsonPath("$.nombres").value("María Actualizada"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/v1/clientes/eliminar/{id}")
    class DeleteEliminar {

        @Test
        @DisplayName("id inexistente devuelve 404")
        void idInexistente_returns404() throws Exception {
            mockMvc.perform(delete("/api/v1/clientes/eliminar/99999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.codigo").value("CLIENTE_NO_ENCONTRADO"));
        }

        @Test
        @DisplayName("id existente devuelve 204 sin cuerpo")
        void idExistente_returns204() throws Exception {
            mockMvc.perform(delete("/api/v1/clientes/eliminar/5"))
                    .andExpect(status().isNoContent());
        }
    }
}

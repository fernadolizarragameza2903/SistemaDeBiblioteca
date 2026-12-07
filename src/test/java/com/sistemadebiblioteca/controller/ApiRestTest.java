package com.sistemadebiblioteca.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pruebas de la capa REST: documentacion OpenAPI y codigos HTTP ante datos incorrectos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiRestTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void laEspecificacionOpenApiDocumentaTodosLosModulos() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Sistema de Biblioteca - API REST"))
                .andExpect(content().string(containsString("/api/libros")))
                .andExpect(content().string(containsString("/api/categorias")))
                .andExpect(content().string(containsString("/api/usuarios")))
                .andExpect(content().string(containsString("/api/prestamos")));
    }

    @Test
    void swaggerUiEstaDisponible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void crearLibroConDatosInvalidosDevuelve400ConErrorPorCampo() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\": \"\", \"autor\": \"\", \"isbn\": \"\", \"stock\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.titulo").value("El titulo es obligatorio"))
                .andExpect(jsonPath("$.isbn").value("El ISBN es obligatorio"))
                .andExpect(jsonPath("$.stock").value("El stock no puede ser negativo"));
    }

    @Test
    void jsonMalFormadoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\": \"Libro\", \"stock\": \"diez\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void idConFormatoIncorrectoDevuelve400() throws Exception {
        mockMvc.perform(get("/api/libros/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("id")));
    }

    @Test
    void libroInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/libros/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void prestamoSinUsuarioNiLibroDevuelve400() throws Exception {
        mockMvc.perform(post("/api/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dias\": 60}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.usuarioId").value("El usuario es obligatorio"))
                .andExpect(jsonPath("$.libroId").value("El libro es obligatorio"))
                .andExpect(jsonPath("$.dias").value("El prestamo no puede superar 30 dias"));
    }
}

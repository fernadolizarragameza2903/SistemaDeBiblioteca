package com.sistemadebiblioteca.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

/**
 * Documentacion OpenAPI 3 de la API REST.
 * La especificacion se genera en cada arranque a partir de los controladores,
 * los DTOs y sus validaciones, por lo que siempre coincide con el codigo desplegado.
 *   Swagger UI:  /swagger-ui.html
 *   JSON:        /v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sistemaBibliotecaOpenApi(@Value("${info.app.version:dev}") String version) {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Biblioteca - API REST")
                        .version(version)
                        .description("""
                                Gestion de libros, categorias, usuarios y prestamos.

                                Codigos de respuesta: 200/201 exito, 400 datos invalidos, \
                                404 recurso no encontrado, 409 duplicado (ISBN, email, nombre), \
                                422 regla de negocio incumplida (sin stock, limite de prestamos).""")
                        .contact(new Contact()
                                .name("Grupo 04 - Herramientas de Desarrollo")
                                .url("https://github.com/fernadolizarragameza2903/SistemaDeBiblioteca"))
                        .license(new License().name("Uso academico")));
    }
}

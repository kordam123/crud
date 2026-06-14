package com.lab.estudantes;

import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.Set;

/**
 * Liga o JAX-RS e define o prefixo de todas as rotas REST: /api
 * Resultado: http://localhost:8080/estudantes/api/...
 *
 * A anotação @OpenAPIDefinition preenche o cabeçalho da documentação Swagger.
 */
@OpenAPIDefinition(
    info = @Info(
        title = "API de Estudantes",
        version = "1.0",
        description = "CRUD de estudantes (Jakarta EE + JPA + MySQL).",
        contact = @Contact(name = "Lab CRUD")
    ),
    // Informa o contexto da aplicação (nome do .war) para o Swagger montar
    // a URL correta: http://localhost:8080/estudantes + /api/estudantes
    servers = @Server(url = "/estudantes")
)
@ApplicationPath("/api")
public class RestApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
            EstudanteResource.class, // nossos endpoints CRUD
            OpenApiResource.class    // gera /api/openapi.json e /api/openapi.yaml
        );
    }
}
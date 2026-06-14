package com.lab.estudantes;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Liga o JAX-RS e define o prefixo de todas as rotas REST: /api
 * Resultado: http://localhost:8080/estudantes/api/...
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
}
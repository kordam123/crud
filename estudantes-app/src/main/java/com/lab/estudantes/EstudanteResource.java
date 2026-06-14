package com.lab.estudantes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Endpoints REST do CRUD de estudantes.
 * URL base: http://localhost:8080/estudantes/api/estudantes
 */
@Path("/estudantes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Estudantes", description = "Operações de CRUD de estudantes")
public class EstudanteResource {

    @Inject
    private EstudanteRepository repository;

    // GET /api/estudantes  -> lista todos
    @GET
    @Operation(summary = "Lista todos os estudantes")
    public List<Estudante> listar() {
        return repository.listarTodos();
    }

    // GET /api/estudantes/{id}  -> busca um
    @GET
    @Path("/{id}")
    @Operation(summary = "Busca um estudante pelo id")
    public Response buscar(@PathParam("id") Long id) {
        Estudante estudante = repository.buscarPorId(id);
        if (estudante == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Estudante " + id + " não encontrado").build();
        }
        return Response.ok(estudante).build();
    }

    // POST /api/estudantes  -> cria
    @POST
    @Operation(summary = "Cria um novo estudante")
    public Response criar(Estudante estudante) {
        Estudante criado = repository.criar(estudante);
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    // PUT /api/estudantes/{id}  -> atualiza
    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualiza um estudante existente")
    public Response atualizar(@PathParam("id") Long id, Estudante dados) {
        Estudante atualizado = repository.atualizar(id, dados);
        if (atualizado == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Estudante " + id + " não encontrado").build();
        }
        return Response.ok(atualizado).build();
    }

    // DELETE /api/estudantes/{id}  -> apaga
    @DELETE
    @Path("/{id}")
    @Operation(summary = "Remove um estudante")
    public Response remover(@PathParam("id") Long id) {
        boolean removido = repository.remover(id);
        if (!removido) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Estudante " + id + " não encontrado").build();
        }
        return Response.noContent().build();
    }
}
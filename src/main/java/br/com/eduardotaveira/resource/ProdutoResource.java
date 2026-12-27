package br.com.eduardotaveira.resource;

import java.net.URI;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;

import br.com.eduardotaveira.dto.ProdutoRequest;
import br.com.eduardotaveira.dto.ProdutoResponse;
import br.com.eduardotaveira.service.ProdutoService;

@Path("/products")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ProdutoResource {

    @Inject
    ProdutoService service;

    // POST - Cadastrar produto
    @POST
    @Operation(
        summary = "Cadastrar produto",
        description = "Cadastra um novo produto no DynamoDB."
    )
    @APIResponse(
        responseCode = "201",
        description = "Produto cadastrado com sucesso",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(
                implementation = ProdutoResponse.class
            )
        )
    )
    @APIResponse(
        responseCode = "400",
        description = "Dados do produto invalidos"
    )
    public Response cadastrar(
            @NotNull @Valid ProdutoRequest request,
            @Context UriInfo uriInfo) {

        ProdutoResponse produto = service.cadastrar(request);

        URI location = uriInfo
                .getAbsolutePathBuilder()
                .path(produto.getId())
                .build();

        return Response.created(location)
                .entity(produto)
                .build();
    }

    // GET - Listar todos os produtos
    @GET
    @Operation(
        summary = "Listar produtos",
        description = "Retorna todos os produtos cadastrados no DynamoDB."
    )
    @APIResponse(
        responseCode = "200",
        description = "Produtos consultados com sucesso",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(
                type = SchemaType.ARRAY,
                implementation = ProdutoResponse.class
            )
        )
    )
    public List<ProdutoResponse> listarTodos() {

        return service.listarTodos();
    }

    // GET - Buscar produto por ID
    @GET
    @Path("/{id}")
    @Operation(
        summary = "Buscar produto por ID",
        description = "Retorna um produto especifico pelo seu identificador."
    )
    @APIResponse(
        responseCode = "200",
        description = "Produto encontrado com sucesso",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(
                implementation = ProdutoResponse.class
            )
        )
    )
    @APIResponse(
        responseCode = "404",
        description = "Produto nao encontrado",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON
        )
    )
    public ProdutoResponse buscarPorId(
            @PathParam("id") String id) {

        return service.buscarPorId(id);
    }

    // PUT - Atualizar produto
    @PUT
    @Path("/{id}")
    @Operation(
        summary = "Atualizar produto",
        description = "Atualiza os dados de um produto existente."
    )
    @APIResponse(
        responseCode = "200",
        description = "Produto atualizado com sucesso",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON,
            schema = @Schema(
                implementation = ProdutoResponse.class
            )
        )
    )
    @APIResponse(
        responseCode = "400",
        description = "Dados do produto invalidos"
    )
    @APIResponse(
        responseCode = "404",
        description = "Produto nao encontrado",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON
        )
    )
    public ProdutoResponse atualizar(
            @PathParam("id") String id,
            @NotNull @Valid ProdutoRequest request) {

        return service.atualizar(id, request);
    }

    // DELETE - Excluir produto
    @DELETE
    @Path("/{id}")
    @Operation(
        summary = "Excluir produto",
        description = "Exclui um produto do DynamoDB pelo seu identificador."
    )
    @APIResponse(
        responseCode = "204",
        description = "Produto excluido com sucesso"
    )
    @APIResponse(
        responseCode = "404",
        description = "Produto nao encontrado",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON
        )
    )
    public Response excluir(@PathParam("id") String id) {

        service.excluir(id);

        return Response.noContent().build();
    }
}
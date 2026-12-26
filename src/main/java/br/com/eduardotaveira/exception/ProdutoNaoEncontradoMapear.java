package br.com.eduardotaveira.exception;

import java.util.Map;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ProdutoNaoEncontradoMapear
        implements ExceptionMapper<ProdutoNaoEncontrado> {

    @Override
    public Response toResponse(ProdutoNaoEncontrado exception) {

        return Response
                .status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "status", 404,
                        "erro", "Produto nao encontrado",
                        "mensagem", exception.getMessage()
                ))
                .build();
    }
}
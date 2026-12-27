package br.com.eduardotaveira.service;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import br.com.eduardotaveira.dto.ProdutoRequest;
import br.com.eduardotaveira.dto.ProdutoResponse;
import br.com.eduardotaveira.exception.ProdutoNaoEncontrado;
import br.com.eduardotaveira.model.Produto;
import br.com.eduardotaveira.repository.ProdutoRepository;

@ApplicationScoped
public class ProdutoService {

    @Inject
    ProdutoRepository repository;

    // Cadastrar produto
    public ProdutoResponse cadastrar(ProdutoRequest request) {

        Produto produto = new Produto(
                UUID.randomUUID().toString(),
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getAmount()
        );

        repository.salvar(produto);

        return converterParaResponse(produto);
    }

    // Listar todos os produtos
    public List<ProdutoResponse> listarTodos() {

        return repository.listarTodos()
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    // Buscar produto por ID
    public ProdutoResponse buscarPorId(String id) {

        Produto produto = repository.buscarPorId(id)
                .orElseThrow(() -> new ProdutoNaoEncontrado(id));

        return converterParaResponse(produto);
    }

    // Atualizar produto
    public ProdutoResponse atualizar(
            String id, ProdutoRequest request) {

        Produto produto = new Produto(
                id,
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getAmount()
        );

        Produto produtoAtualizado = repository.atualizar(produto)
                .orElseThrow(() -> new ProdutoNaoEncontrado(id));

        return converterParaResponse(produtoAtualizado);
    }

    // Excluir produto por ID
    public void excluir(String id) {

        boolean excluido = repository.excluir(id);

        if (!excluido) {

            throw new ProdutoNaoEncontrado(id);
        }
    }

    // Converter entidade para DTO de resposta
    private ProdutoResponse converterParaResponse(Produto produto) {

        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getQuantidade()
        );
    }
}
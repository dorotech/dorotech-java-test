package br.com.eduardotaveira.service;

import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import br.com.eduardotaveira.dto.ProdutoRequest;
import br.com.eduardotaveira.dto.ProdutoResponse;
import br.com.eduardotaveira.model.Produto;
import br.com.eduardotaveira.repository.ProdutoRepository;

@ApplicationScoped
public class ProdutoService {

    @Inject
    ProdutoRepository repository;

    public ProdutoResponse cadastrar(ProdutoRequest request) {

        String id = UUID.randomUUID().toString();

        Produto produto = new Produto(
                id,
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getAmount()
        );

        repository.salvar(produto);

        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getQuantidade()
        );
    }
}
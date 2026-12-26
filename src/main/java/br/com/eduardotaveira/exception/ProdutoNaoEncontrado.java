package br.com.eduardotaveira.exception;

public class ProdutoNaoEncontrado extends RuntimeException {

    public ProdutoNaoEncontrado(String id) {

        super("Produto nao encontrado com o ID: " + id);
    }
}
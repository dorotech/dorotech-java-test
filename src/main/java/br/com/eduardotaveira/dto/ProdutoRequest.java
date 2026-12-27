package br.com.eduardotaveira.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class ProdutoRequest {

    @JsonAlias("nome")
    @NotBlank(message = "O nome do produto e obrigatorio")
    private String name;

    @JsonAlias("descricao")
    @NotBlank(message = "A descricao do produto e obrigatoria")
    private String description;

    @JsonAlias("preco")
    @NotNull(message = "O preco do produto e obrigatorio")
    @Positive(message = "O preco deve ser maior que zero")
    private BigDecimal price;

    @JsonAlias("quantidade")
    @NotNull(message = "A quantidade do produto e obrigatoria")
    @PositiveOrZero(message = "A quantidade nao pode ser negativa")
    private Integer amount;

    public ProdutoRequest() {
    }

    public ProdutoRequest(String name, String description,
                          BigDecimal price, Integer amount) {

        this.name = name;
        this.description = description;
        this.price = price;
        this.amount = amount;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return this.price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getAmount() {
        return this.amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }
}
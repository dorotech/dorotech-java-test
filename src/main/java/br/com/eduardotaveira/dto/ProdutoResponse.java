package br.com.eduardotaveira.dto;

import java.math.BigDecimal;

public class ProdutoResponse {

    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private int amount;

    public ProdutoResponse() {
    }

    public ProdutoResponse(String id, String name,
                           String description, BigDecimal price,
                           int amount) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.amount = amount;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getAmount() {
        return this.amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
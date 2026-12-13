package com.cutoptimizer.domain.model;

public class BarStock {

    private final int length;
    private final int quantity;


    public BarStock(int length, int quantity) {

        if (length <= 0){
            throw new IllegalArgumentException("O comprimento da barra deve ser maior que zero.");
        }

        if (quantity <= 0){
            throw new IllegalArgumentException("A quantidade de barras deve ser maior que zero.");
        }
        this.length = length;
        this.quantity = quantity;
    }

    public int getLength() {
        return length;
    }

    public int getQuantity() {
        return quantity;
    }
}

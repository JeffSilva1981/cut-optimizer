package com.cutoptimizer.domain.model;

public class PieceDemand {

    private final int length;
    private final int quantity;
    private final String label;


    public PieceDemand(int length, int quantity, String label) {

        if (length <= 0){
            throw new IllegalArgumentException("O comprimento da peça deve ser maior que zero.");
        }

        if (quantity <= 0){
            throw new IllegalArgumentException("A quantidade da peça deve ser maior que zero.");
        }

        if (label == null || label.isBlank()){
            throw new IllegalArgumentException("A identificação da peça é obrigatória.");
        }

        this.length = length;
        this.quantity = quantity;
        this.label = label;
    }

    public int getLength() {
        return length;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getLabel() {
        return label;
    }
}

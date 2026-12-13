package com.cutoptimizer.domain.model;

public class CutPiece {

    private final int length;
    private final String label;

    public CutPiece(int length, String label) {

        if (length <= 0){
            throw new IllegalArgumentException("O comprimento da peça deve ser maior que zero.");
        }

        if (label == null || label.isBlank()){
            throw new IllegalArgumentException("A identificação da peça é obrigatória.");
        }

        this.length = length;
        this.label = label;
    }

    public int getLength() {
        return length;
    }

    public String getLabel() {
        return label;
    }
}

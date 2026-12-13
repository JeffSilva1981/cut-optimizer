package com.cutoptimizer.domain.model;

import java.util.List;

public class BarCutPlan {

    private final int originalBarLength;
    private final List<CutPiece> pieces;
    private final int cutCount;
    private final int remainingLength;

    public BarCutPlan(int originalBarLength, List<CutPiece> pieces, int cutCount, int remainingLength) {

        if (originalBarLength <= 0) {
            throw new IllegalArgumentException("O comprimento da barra deve ser maior que zero.");
        }

        if (cutCount < 0) {
            throw new IllegalArgumentException("A quantidade de cortes não pode ser negativa.");
        }

        if (remainingLength < 0 || remainingLength >= originalBarLength) {
            throw new IllegalArgumentException(
                    "A sobra deve ser maior ou igual a zero e menor que o comprimento da barra."
            );
        }

        this.originalBarLength = originalBarLength;
        this.pieces = List.copyOf(pieces);
        this.cutCount = cutCount;
        this.remainingLength = remainingLength;
    }

    public int getOriginalBarLength() {
        return originalBarLength;
    }

    public List<CutPiece> getPieces() {
        return pieces;
    }

    public int getCutCount() {
        return cutCount;
    }

    public int getRemainingLength() {
        return remainingLength;
    }
}

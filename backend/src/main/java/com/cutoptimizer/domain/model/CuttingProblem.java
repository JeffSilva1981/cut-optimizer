package com.cutoptimizer.domain.model;

import java.util.List;

public class CuttingProblem {

    private final List<BarStock> bars;
    private final List<PieceDemand> pieces;
    private final int kerf;

    public CuttingProblem(List<BarStock> bars, List<PieceDemand> pieces, int kerf) {

        if (bars == null || bars.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos um grupo de barras.");
        }

        if (pieces == null || pieces.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos um grupo de peças.");
        }

        if (kerf < 0) {
            throw new IllegalArgumentException("A largura do corte não pode ser negativa.");
        }

        this.bars = List.copyOf(bars);
        this.pieces = List.copyOf(pieces);
        this.kerf = kerf;
    }


    public List<BarStock> getBars() {
        return bars;
    }

    public List<PieceDemand> getPieces() {
        return pieces;
    }

    public int getKerf() {
        return kerf;
    }
}

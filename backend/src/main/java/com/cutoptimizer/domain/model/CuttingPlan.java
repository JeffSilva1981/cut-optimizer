package com.cutoptimizer.domain.model;

import java.util.List;

public class CuttingPlan {

    // Plano de cada barra usada, inclusive das barras aproveitadas sem corte.
    private final List<BarCutPlan> barPlans;

    // Grupos de barras que ficaram inteiras e disponíveis para um próximo plano.
    private final List<BarStock> unusedBars;

    // Grupos de peças pedidas que ficaram sem alocação, com a quantidade pendente.
    private final List<PieceDemand> uncutPieces;


    public CuttingPlan(List<BarCutPlan> barPlans, List<BarStock> unusedBars, List<PieceDemand> uncutPieces) {
        this.barPlans = List.copyOf(barPlans);
        this.unusedBars = List.copyOf(unusedBars);
        this.uncutPieces = List.copyOf(uncutPieces);
    }

    public List<BarCutPlan> getBarPlans() {
        return barPlans;
    }

    public List<BarStock> getUnusedBars() {
        return unusedBars;
    }

    public List<PieceDemand> getUncutPieces() {
        return uncutPieces;
    }

    public int getTotalBarsUsed(){
        return barPlans.size();
    }

    // Soma as sobras físicas das barras usadas, em milímetros.
    public long getTotalRemainingLength(){

        long totalRemainingLength = 0;

        for (BarCutPlan cutPlan : barPlans){
            totalRemainingLength += cutPlan.getRemainingLength();
        }

        return totalRemainingLength;
    }

    // Soma o comprimento das peças não alocadas, considerando a quantidade de cada grupo.
    public long getTotalUncutLength(){

        long totalUncutLength = 0;

        for (PieceDemand piece : uncutPieces){
           totalUncutLength += (long) piece.getLength() * piece.getQuantity();
        }

        return totalUncutLength;
    }
}

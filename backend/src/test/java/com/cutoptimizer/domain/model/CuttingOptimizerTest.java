package com.cutoptimizer.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CuttingOptimizerTest {

    private final CuttingOptimizer optimizer = new CuttingOptimizer();

    @Test
    void optimizeUsesWholeBarWithoutCutsWhenPieceMatchesBarLength() {
        // Arrange
        CuttingProblem problem = new CuttingProblem(
                List.of(new BarStock(6000, 1)),
                List.of(new PieceDemand(6000, 1, "Longarina")),
                2
        );

        // Act
        CuttingPlan result = optimizer.optimize(problem);

        // Assert
        assertThat(result.getBarPlans()).hasSize(1);
        BarCutPlan barPlan = result.getBarPlans().get(0);

        assertThat(barPlan.getCutCount()).isZero();
        assertThat(barPlan.getRemainingLength()).isZero();
        assertThat(barPlan.getPieces()).hasSize(1);

        CutPiece piece = barPlan.getPieces().get(0);
        assertThat(piece.getLength()).isEqualTo(6000);
        assertThat(piece.getLabel()).isEqualTo("Longarina");
        assertThat(result.getUnusedBars()).isEmpty();
        assertThat(result.getUncutPieces()).isEmpty();
    }

    @Test
    void optimizeSubtractsKerfForEachCut() {
        // Arrange
        CuttingProblem problem = new CuttingProblem(
                List.of(new BarStock(6000, 1)),
                List.of(new PieceDemand(2500, 2, "Travessa")),
                2
        );

        // Act
        CuttingPlan result = optimizer.optimize(problem);

        // Assert
        assertThat(result.getBarPlans()).hasSize(1);
        BarCutPlan barPlan = result.getBarPlans().get(0);

        assertThat(barPlan.getPieces()).hasSize(2);
        assertThat(barPlan.getCutCount()).isEqualTo(2);
        assertThat(barPlan.getRemainingLength()).isEqualTo(996);
        assertThat(result.getTotalRemainingLength()).isEqualTo(996);
        assertThat(result.getUncutPieces()).isEmpty();
    }

    @Test
    void optimizeFindsCombinationThatUsesTwoBarsWithNoRemainingLength() {
        // Arrange
        CuttingProblem problem = new CuttingProblem(
                List.of(new BarStock(10, 3)),
                List.of(
                        new PieceDemand(6, 1, "Peça A"),
                        new PieceDemand(5, 1, "Peça B"),
                        new PieceDemand(3, 1, "Peça C"),
                        new PieceDemand(2, 3, "Peça D")
                ),
                0
        );

        // Act
        CuttingPlan result = optimizer.optimize(problem);

        // Assert
        assertThat(result.getTotalBarsUsed()).isEqualTo(2);
        assertThat(result.getTotalRemainingLength()).isZero();
        assertThat(result.getUncutPieces()).isEmpty();
        assertThat(result.getUnusedBars()).hasSize(1);
        assertThat(result.getUnusedBars().get(0).getLength()).isEqualTo(10);
        assertThat(result.getUnusedBars().get(0).getQuantity()).isEqualTo(1);
    }

    @Test
    void optimizeUsesAnotherBarToCompleteTheOrderEvenWhenItAddsRemainingLength() {
        // Arrange
        CuttingProblem problem = new CuttingProblem(
                List.of(new BarStock(6000, 2)),
                List.of(
                        new PieceDemand(6000, 1, "Longarina"),
                        new PieceDemand(2000, 1, "Suporte")
                ),
                2
        );

        // Act
        CuttingPlan result = optimizer.optimize(problem);

        // Assert
        assertThat(result.getTotalBarsUsed()).isEqualTo(2);
        assertThat(result.getTotalRemainingLength()).isEqualTo(3998);
        assertThat(result.getUnusedBars()).isEmpty();
        assertThat(result.getUncutPieces()).isEmpty();
    }

    @Test
    void optimizeReportsPendingPiecesWhenStockIsInsufficient() {
        // Arrange
        CuttingProblem problem = new CuttingProblem(
                List.of(new BarStock(6000, 1)),
                List.of(new PieceDemand(2500, 3, "Travessa")),
                2
        );

        // Act
        CuttingPlan result = optimizer.optimize(problem);

        // Assert
        assertThat(result.getBarPlans()).hasSize(1);
        assertThat(result.getBarPlans().get(0).getPieces()).hasSize(2);
        assertThat(result.getUncutPieces()).hasSize(1);

        PieceDemand pending = result.getUncutPieces().get(0);
        assertThat(pending.getLabel()).isEqualTo("Travessa");
        assertThat(pending.getLength()).isEqualTo(2500);
        assertThat(pending.getQuantity()).isEqualTo(1);
        assertThat(result.getTotalUncutLength()).isEqualTo(2500);
    }
}
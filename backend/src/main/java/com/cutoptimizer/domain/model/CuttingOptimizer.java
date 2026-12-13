package com.cutoptimizer.domain.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class CuttingOptimizer {

    public CuttingPlan optimize(CuttingProblem problem) {
        Search search = new Search(problem);
        search.explore(0, 0, 0L);
        return search.bestPlan;
    }

    private static boolean fitsInAvailableLength(
            int availableLength, int pieceLength, int kerf
    ) {
        if (pieceLength == availableLength) {
            return true;
        }

        return pieceLength <= availableLength - kerf;
    }

    private static final class Search {

        private final List<BarStock> stocks;
        private final List<PieceDemand> demands;
        private final List<RequestedPiece> requestedPieces;
        private final int kerf;

        private final int[] availableBars;
        private final int[] pendingQuantities;
        private final List<WorkingBar> usedBars = new ArrayList<>();

        private int bestAllocatedCount = -1;
        private long bestRemainingLength = Long.MAX_VALUE;
        private CuttingPlan bestPlan;

        private Search(CuttingProblem problem) {
            this.stocks = problem.getBars();
            this.demands = problem.getPieces();
            this.kerf = problem.getKerf();
            this.availableBars = new int[stocks.size()];
            this.pendingQuantities = new int[demands.size()];
            this.requestedPieces = new ArrayList<>();

            Arrays.setAll(availableBars, index -> stocks.get(index).getQuantity());

            for (int index = 0; index < demands.size(); index++) {
                PieceDemand demand = demands.get(index);
                CutPiece piece = new CutPiece(demand.getLength(), demand.getLabel());

                for (int quantity = 0; quantity < demand.getQuantity(); quantity++) {
                    requestedPieces.add(new RequestedPiece(index, piece));
                }
            }

            requestedPieces.sort(Comparator.comparingInt(
                    (RequestedPiece requested) -> requested.piece().getLength()
            ).reversed());
        }

        private void explore(int pieceIndex, int allocatedCount, long totalRemainingLength) {
            int piecesStillToConsider = requestedPieces.size() - pieceIndex;

            // Um plano completo com sobra zero já atingiu o melhor resultado possível.
            if (bestAllocatedCount == requestedPieces.size() && bestRemainingLength == 0) {
                return;
            }

            // Mesmo alocando todas as peças restantes, este caminho não superaria o melhor.
            if (allocatedCount + piecesStillToConsider < bestAllocatedCount) {
                return;
            }

            if (pieceIndex == requestedPieces.size()) {
                savePlanIfBetter(allocatedCount, totalRemainingLength);
                return;
            }

            RequestedPiece requested = requestedPieces.get(pieceIndex);
            CutPiece piece = requested.piece();

            // Tenta usar o espaço restante de cada barra já aberta.
            for (int index = 0; index < usedBars.size(); index++) {
                WorkingBar bar = usedBars.get(index);
                if (fitsInAvailableLength(bar.remainingLength, piece.getLength(), kerf)) {
                    explorePlacement(bar, piece, pieceIndex, allocatedCount, totalRemainingLength);
                }
            }

            // Tenta abrir uma barra nova de cada grupo que ainda tem estoque.
            for (int index = 0; index < stocks.size(); index++) {
                int barLength = stocks.get(index).getLength();

                if (availableBars[index] > 0
                        && fitsInAvailableLength(barLength, piece.getLength(), kerf)) {
                    WorkingBar bar = new WorkingBar(barLength);
                    availableBars[index]--;
                    usedBars.add(bar);

                    explorePlacement(
                            bar, piece, pieceIndex, allocatedCount,
                            totalRemainingLength + barLength
                    );

                    usedBars.remove(usedBars.size() - 1);
                    availableBars[index]++;
                }
            }

            // Avalia planos parciais quando o estoque não atende ao pedido inteiro.
            pendingQuantities[requested.demandIndex()]++;
            explore(pieceIndex + 1, allocatedCount, totalRemainingLength);
            pendingQuantities[requested.demandIndex()]--;
        }

        private void explorePlacement(
                WorkingBar bar, CutPiece piece, int pieceIndex,
                int allocatedCount, long totalRemainingLength
        ) {
            boolean needsCut = piece.getLength() < bar.remainingLength;
            int consumedLength = piece.getLength() + (needsCut ? kerf : 0);

            bar.pieces.add(piece);
            bar.remainingLength -= consumedLength;
            if (needsCut) {
                bar.cutCount++;
            }

            explore(
                    pieceIndex + 1,
                    allocatedCount + 1,
                    totalRemainingLength - consumedLength
            );

            // Restaura o estado para que a próxima combinação comece do mesmo ponto.
            if (needsCut) {
                bar.cutCount--;
            }
            bar.remainingLength += consumedLength;
            bar.pieces.remove(bar.pieces.size() - 1);
        }

        private void savePlanIfBetter(int allocatedCount, long totalRemainingLength) {
            boolean allocatesMorePieces = allocatedCount > bestAllocatedCount;
            boolean sameCountWithLessRemaining = allocatedCount == bestAllocatedCount
                    && totalRemainingLength < bestRemainingLength;

            if (allocatesMorePieces || sameCountWithLessRemaining) {
                bestPlan = buildPlan();
                bestAllocatedCount = allocatedCount;
                bestRemainingLength = totalRemainingLength;
            }
        }

        private CuttingPlan buildPlan() {
            List<BarCutPlan> barPlans = new ArrayList<>();
            for (WorkingBar bar : usedBars) {
                barPlans.add(new BarCutPlan(
                        bar.originalLength, bar.pieces, bar.cutCount, bar.remainingLength
                ));
            }

            List<BarStock> unusedBars = new ArrayList<>();
            for (int index = 0; index < stocks.size(); index++) {
                if (availableBars[index] > 0) {
                    unusedBars.add(new BarStock(
                            stocks.get(index).getLength(), availableBars[index]
                    ));
                }
            }

            List<PieceDemand> uncutPieces = new ArrayList<>();
            for (int index = 0; index < demands.size(); index++) {
                if (pendingQuantities[index] > 0) {
                    PieceDemand demand = demands.get(index);
                    uncutPieces.add(new PieceDemand(
                            demand.getLength(), pendingQuantities[index], demand.getLabel()
                    ));
                }
            }

            return new CuttingPlan(barPlans, unusedBars, uncutPieces);
        }
    }

    private record RequestedPiece(int demandIndex, CutPiece piece) {
    }

    private static final class WorkingBar {

        private final int originalLength;
        private final List<CutPiece> pieces = new ArrayList<>();
        private int remainingLength;
        private int cutCount;

        private WorkingBar(int originalLength) {
            this.originalLength = originalLength;
            this.remainingLength = originalLength;
        }
    }
}
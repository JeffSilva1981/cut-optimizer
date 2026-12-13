package com.cutoptimizer.service;

import com.cutoptimizer.domain.model.*;
import com.cutoptimizer.dto.request.BarInput;
import com.cutoptimizer.dto.request.CuttingPlanRequest;
import com.cutoptimizer.dto.request.PieceInput;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CuttingPlanService {

    private final CuttingOptimizer optimizer = new CuttingOptimizer();

    public CuttingPlan generate(CuttingPlanRequest request){
        List<BarStock> barStocks = new ArrayList<>();

        for (BarInput input : request.bars()){
            barStocks.add(new BarStock(input.length(), input.quantity()));
        }

        List<PieceDemand> pieceDemands = new ArrayList<>();

        for (PieceInput input : request.pieces()){
            pieceDemands.add(new PieceDemand(
                    input.length(), input.quantity(), input.label()
            ));
        }

        CuttingProblem cuttingProblem = new CuttingProblem(barStocks, pieceDemands, request.kerf());

        return optimizer.optimize(cuttingProblem);
    }
}

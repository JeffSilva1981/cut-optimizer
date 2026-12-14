package com.cutoptimizer.controller;

import com.cutoptimizer.domain.model.CuttingPlan;
import com.cutoptimizer.dto.request.CuttingPlanRequest;
import com.cutoptimizer.infrastructure.pdf.PdfGenerator;
import com.cutoptimizer.service.CuttingPlanService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cutting-plans")
public class CuttingPlanController {

    private final CuttingPlanService service;
    private final PdfGenerator pdfGenerator;

    public CuttingPlanController(CuttingPlanService service, PdfGenerator pdfGenerator) {
        this.service = service;
        this.pdfGenerator = pdfGenerator;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generatePlan(@Valid @RequestBody CuttingPlanRequest request) {
        CuttingPlan plan = service.generate(request);
        byte[] pdf = pdfGenerator.generate(plan);

        ContentDisposition disposition = ContentDisposition
                .attachment()
                .filename("plano-de-corte.pdf")
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(pdf);
    }

    @PostMapping(
            path = "/preview",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CuttingPlan> previewPlan(
            @Valid @RequestBody CuttingPlanRequest request
    ) {
        CuttingPlan plan = service.generate(request);
        return ResponseEntity.ok(plan);
    }
}
package com.cutoptimizer.infrastructure.pdf;

import com.cutoptimizer.domain.model.CuttingPlan;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

@Component
public class PdfGenerator {

    public byte[] generate(CuttingPlan plan) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, output);
            document.open();

            document.add(new Paragraph("Plano de corte"));
            document.add(new Paragraph("Barras usadas: " + plan.getTotalBarsUsed()));
            document.add(new Paragraph(
                    "Sobra física total: " + plan.getTotalRemainingLength() + " mm"
            ));
            document.add(new Paragraph(
                    "Comprimento total das peças pendentes: "
                            + plan.getTotalUncutLength() + " mm"
            ));
        } catch (DocumentException exception) {
            throw new IllegalStateException("Não foi possível gerar o PDF do plano.", exception);
        } finally {
            document.close();
        }

        return output.toByteArray();
    }
}
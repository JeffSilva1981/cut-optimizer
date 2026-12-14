package com.cutoptimizer.infrastructure.pdf;

import com.cutoptimizer.domain.model.BarCutPlan;
import com.cutoptimizer.domain.model.BarStock;
import com.cutoptimizer.domain.model.CutPiece;
import com.cutoptimizer.domain.model.CuttingPlan;
import com.cutoptimizer.domain.model.PieceDemand;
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

            addBarPlans(document, plan);
            addUnusedBars(document, plan);
            addUncutPieces(document, plan);
        } catch (DocumentException exception) {
            throw new IllegalStateException("Não foi possível gerar o PDF do plano.", exception);
        } finally {
            document.close();
        }

        return output.toByteArray();
    }

    private void addBarPlans(Document document, CuttingPlan plan) throws DocumentException {
        Paragraph heading = new Paragraph("Barras usadas");
        heading.setSpacingBefore(12);
        document.add(heading);

        if (plan.getBarPlans().isEmpty()) {
            document.add(new Paragraph("Nenhuma barra usada."));
            return;
        }

        int barNumber = 1;
        for (BarCutPlan bar : plan.getBarPlans()) {
            Paragraph barSummary = new Paragraph(
                    "Barra " + barNumber + " | " + bar.getOriginalBarLength() + " mm"
                            + " | Cortes: " + bar.getCutCount()
                            + " | Sobra: " + bar.getRemainingLength() + " mm"
            );
            barSummary.setSpacingBefore(6);
            document.add(barSummary);

            for (CutPiece piece : bar.getPieces()) {
                document.add(new Paragraph(
                        "- " + piece.getLabel() + ": " + piece.getLength() + " mm"
                ));
            }
            barNumber++;
        }
    }

    private void addUnusedBars(Document document, CuttingPlan plan) throws DocumentException {
        Paragraph heading = new Paragraph("Barras inteiras disponíveis");
        heading.setSpacingBefore(12);
        document.add(heading);

        if (plan.getUnusedBars().isEmpty()) {
            document.add(new Paragraph("Nenhuma barra inteira disponível."));
            return;
        }

        for (BarStock bar : plan.getUnusedBars()) {
            document.add(new Paragraph(
                    "- " + bar.getQuantity() + " × " + bar.getLength() + " mm"
            ));
        }
    }

    private void addUncutPieces(Document document, CuttingPlan plan) throws DocumentException {
        Paragraph heading = new Paragraph("Peças pendentes");
        heading.setSpacingBefore(12);
        document.add(heading);

        if (plan.getUncutPieces().isEmpty()) {
            document.add(new Paragraph("Nenhuma peça pendente."));
            return;
        }

        for (PieceDemand piece : plan.getUncutPieces()) {
            document.add(new Paragraph(
                    "- " + piece.getLabel() + ": "
                            + piece.getQuantity() + " × " + piece.getLength() + " mm"
            ));
        }
    }
}
package com.cutoptimizer.infrastructure.pdf;

import com.cutoptimizer.domain.model.BarCutPlan;
import com.cutoptimizer.domain.model.BarStock;
import com.cutoptimizer.domain.model.CutPiece;
import com.cutoptimizer.domain.model.CuttingPlan;
import com.cutoptimizer.domain.model.PieceDemand;
import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

@Component
public class PdfGenerator {
    private static final Color NAVY = new Color(23, 43, 66);
    private static final Color BLUE = new Color(217, 232, 246);
    private static final Color GRAY = new Color(230, 234, 238);

    public byte[] generate(CuttingPlan plan) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 44, 48);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, output);
            writer.setPageEvent(new PdfPageEventHelper() {
                @Override
                public void onEndPage(PdfWriter writer, Document document) {
                    ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_RIGHT,
                            new Phrase("Página " + writer.getPageNumber(), font(9, Font.NORMAL)),
                            document.right(), 27, 0);
                }
            });
            document.addTitle("Plano de corte - Cut Optimizer");
            document.open();

            document.add(new Paragraph("Cut Optimizer", font(12, Font.BOLD)));
            document.add(new Paragraph("Plano de corte", font(27, Font.BOLD)));

            long allocated = plan.getBarPlans().stream().mapToLong(bar -> bar.getPieces().size()).sum();
            long pending = plan.getUncutPieces().stream().mapToLong(PieceDemand::getQuantity).sum();

            PdfPTable summary = new PdfPTable(3);
            summary.setWidthPercentage(100);
            summary.setSpacingBefore(18);
            addMetric(summary, "Barras usadas", number(plan.getTotalBarsUsed()));
            addMetric(summary, "Peças alocadas", number(allocated) + " / " + number(allocated + pending));
            addMetric(summary, "Sobra física", mm(plan.getTotalRemainingLength()));
            document.add(summary);

            heading(document, "Barras usadas");
            if (plan.getBarPlans().isEmpty()) {
                line(document, "Nenhuma barra usada.");
            }

            int barNumber = 1;
            for (BarCutPlan bar : plan.getBarPlans()) {
                addBar(document, bar, barNumber++);
            }

            heading(document, "Barras inteiras disponíveis");
            if (plan.getUnusedBars().isEmpty()) {
                line(document, "Nenhuma barra inteira disponível.");
            }
            for (BarStock bar : plan.getUnusedBars()) {
                line(document, number(bar.getQuantity()) + " × " + mm(bar.getLength()));
            }

            heading(document, "Peças pendentes");
            if (plan.getUncutPieces().isEmpty()) {
                line(document, "Nenhuma peça pendente.");
            } else {
                line(document, "Comprimento total pendente: " + mm(plan.getTotalUncutLength()));
            }
            for (PieceDemand piece : plan.getUncutPieces()) {
                line(document, piece.getLabel() + "  |  " + number(piece.getQuantity()) + " × " + mm(piece.getLength()));
            }
        } catch (DocumentException exception) {
            throw new IllegalStateException("Não foi possível gerar o PDF do plano.", exception);
        } finally {
            document.close();
        }

        return output.toByteArray();
    }

    private void addBar(Document document, BarCutPlan bar, int barNumber) throws DocumentException {
        var widths = new ArrayList<Float>();
        long pieceLength = bar.getPieces().stream().mapToLong(CutPiece::getLength).sum();
        long remaining = bar.getRemainingLength();
        long kerfLength = bar.getOriginalBarLength() - pieceLength - remaining;
        float cutWidth = bar.getCutCount() > 0 ? (float) kerfLength / bar.getCutCount() : 0;

        for (int index = 0; index < bar.getPieces().size(); index++) {
            widths.add((float) bar.getPieces().get(index).getLength());
            if (cutWidth > 0 && index < bar.getCutCount()) {
                widths.add(cutWidth);
            }
        }
        if (remaining > 0) {
            widths.add((float) remaining);
        }

        float[] proportions = new float[widths.size()];
        for (int index = 0; index < widths.size(); index++) {
            proportions[index] = widths.get(index);
        }

        PdfPTable diagram = new PdfPTable(proportions);
        diagram.setWidthPercentage(100);
        float availableWidth = document.right() - document.left();
        int pieceNumber = 1;
        for (CutPiece piece : bar.getPieces()) {
            String marker = number(pieceNumber);
            String measure = mm(piece.getLength());
            float segmentWidth = availableWidth * piece.getLength() / bar.getOriginalBarLength();
            String caption = fits(piece.getLabel(), segmentWidth) && fits(measure, segmentWidth)
                    ? piece.getLabel() + "\n" + measure
                    : marker;
            diagram.addCell(segment(fits(caption, segmentWidth) || caption.contains("\n") ? caption : "", BLUE));
            if (cutWidth > 0 && pieceNumber <= bar.getCutCount()) {
                diagram.addCell(segment("", Color.WHITE));
            }
            pieceNumber++;
        }
        if (remaining > 0) {
            String caption = "Sobra " + mm(remaining);
            float segmentWidth = availableWidth * remaining / bar.getOriginalBarLength();
            diagram.addCell(segment(fits(caption, segmentWidth) ? caption : "", GRAY));
        }

        PdfPTable barBlock = new PdfPTable(1);
        barBlock.setWidthPercentage(100);
        barBlock.setSpacingBefore(11);
        PdfPCell title = new PdfPCell(new Phrase("Barra " + barNumber + "  |  " + mm(bar.getOriginalBarLength())
                + "  |  Cortes: " + bar.getCutCount() + "  |  Sobra: " + mm(remaining), font(11, Font.BOLD)));
        title.setBorder(PdfPCell.NO_BORDER);
        title.setPaddingBottom(6);
        barBlock.addCell(title);
        PdfPCell diagramCell = new PdfPCell(diagram);
        diagramCell.setBorder(PdfPCell.NO_BORDER);
        barBlock.addCell(diagramCell);
        barBlock.setKeepTogether(true);
        document.add(barBlock);

        pieceNumber = 1;
        for (CutPiece piece : bar.getPieces()) {
            line(document, pieceNumber++ + ". " + piece.getLabel() + "  |  " + mm(piece.getLength()));
        }
    }

    private static PdfPCell segment(String text, Color color) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font(9, Font.NORMAL)));
        cell.setFixedHeight(35);
        cell.setPadding(0);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(color);
        cell.setBorderColor(Color.WHITE);
        return cell;
    }

    private static boolean fits(String text, float width) {
        return !text.contains("\n") && !text.contains("\r")
                && new Chunk(text, font(9, Font.NORMAL)).getWidthPoint() + 8 <= width;
    }

    private static void addMetric(PdfPTable table, String label, String value) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(11);
        cell.setBackgroundColor(new Color(242, 246, 250));
        cell.setBorderColor(Color.WHITE);
        cell.addElement(new Paragraph(label, font(10, Font.NORMAL)));
        cell.addElement(new Paragraph(value, font(15, Font.BOLD)));
        table.addCell(cell);
    }

    private static void heading(Document document, String text) throws DocumentException {
        Paragraph paragraph = new Paragraph(text, font(14, Font.BOLD));
        paragraph.setSpacingBefore(16);
        paragraph.setKeepTogether(true);
        document.add(paragraph);
    }

    private static void line(Document document, String text) throws DocumentException {
        document.add(new Paragraph(text, font(10, Font.NORMAL)));
    }

    private static Font font(float size, int style) {
        return FontFactory.getFont(FontFactory.HELVETICA, size, style, NAVY);
    }

    private static String mm(long value) {
        return number(value) + " mm";
    }

    private static String number(long value) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(value);
    }
}

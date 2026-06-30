package com.transportes.backendguias.service;

import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.transportes.backendguias.model.Guia;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PdfGenerationService {

    public byte[] generarGuiaPdf(Guia guia) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            document.add(new Paragraph("GUÍA DE DESPACHO")
                .setFont(PdfFontFactory.createFont("Helvetica-Bold"))
                .setFontSize(18)
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER)
                .setMarginBottom(20));

            document.add(new Paragraph("N° Guía: " + guia.getNumeroGuia())
                .setFont(PdfFontFactory.createFont("Helvetica-Bold"))
                .setFontSize(12)
                .setMarginBottom(10));

            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 7}));
            table.setWidth(UnitValue.createPercentValue(100));

            addTableRow(table, "Transportista:", guia.getTransportista());
            addTableRow(table, "RUT Transportista:", guia.getRutTransportista());
            addTableRow(table, "Fecha:", guia.getFecha());
            addTableRow(table, "Origen:", guia.getOrigen());
            addTableRow(table, "Destino:", guia.getDestino());
            addTableRow(table, "Remitente:", guia.getRemitente());
            addTableRow(table, "Destinatario:", guia.getDestinatario());
            addTableRow(table, "Peso (kg):", String.valueOf(guia.getPeso()));
            addTableRow(table, "Bultos:", String.valueOf(guia.getBultos()));
            addTableRow(table, "Descripción:", guia.getDescripcion());

            document.add(table);

            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("_________________________________")
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));
            document.add(new Paragraph("Firma Remitente")
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));
            
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("_________________________________")
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));
            document.add(new Paragraph("Firma Transportista")
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error al generar el PDF de la guía de despacho", e);
        }
    }

    private void addTableRow(Table table, String label, String value) {
        try {
            Cell labelCell = new Cell().add(new Paragraph(label).setFont(PdfFontFactory.createFont("Helvetica-Bold")));
            Cell valueCell = new Cell().add(new Paragraph(value != null ? value : ""));
            table.addCell(labelCell);
            table.addCell(valueCell);
        } catch (IOException e) {
            // Si falla la fuente, usar la fuente por defecto
            Cell labelCell = new Cell().add(new Paragraph(label));
            Cell valueCell = new Cell().add(new Paragraph(value != null ? value : ""));
            table.addCell(labelCell);
            table.addCell(valueCell);
        }
    }
}
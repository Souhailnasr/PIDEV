package com.souhail.events.service;

import com.souhail.events.model.Reservation;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Billet PDF pour une reservation, avec QR integre. */
    public byte[] generateTicket(Reservation r, byte[] qrPng) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf)) {

            doc.add(new Paragraph("SOUHAIL EVENTS")
                .setFontSize(26).setBold()
                .setFontColor(new DeviceRgb(33, 150, 243))
                .setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("BILLET DE RESERVATION")
                .setFontSize(14).setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("\n"));

            Table info = new Table(UnitValue.createPercentArray(new float[]{1, 2}))
                .useAllAvailableWidth();
            info.addCell(labelCell("Reservation #"));
            info.addCell(valueCell(String.valueOf(r.getId())));
            info.addCell(labelCell("Evenement"));
            info.addCell(valueCell(r.getEvenementTitre()));
            info.addCell(labelCell("Date"));
            info.addCell(valueCell(r.getEvenementDate() != null ? r.getEvenementDate().format(FMT) : "-"));
            info.addCell(labelCell("Client"));
            info.addCell(valueCell(r.getUserNom() + " (" + r.getUserEmail() + ")"));
            info.addCell(labelCell("Nombre de places"));
            info.addCell(valueCell(String.valueOf(r.getNbPlaces())));
            info.addCell(labelCell("Statut"));
            info.addCell(valueCell(r.getStatut()));
            doc.add(info);

            doc.add(new Paragraph("\n").setTextAlignment(TextAlignment.CENTER));
            Image qr = new Image(ImageDataFactory.create(qrPng));
            qr.setWidth(180).setHeight(180);
            qr.setHorizontalAlignment(com.itextpdf.layout.properties.HorizontalAlignment.CENTER);
            doc.add(qr);

            doc.add(new Paragraph("Presentez ce QR code a l'entree de l'evenement.")
                .setFontSize(10).setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER));
        }
        return baos.toByteArray();
    }

    /** Rapport admin : liste des reservations en tableau. */
    public byte[] generateReservationsReport(List<Reservation> reservations) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf)) {

            doc.add(new Paragraph("Rapport des reservations")
                .setFontSize(20).setBold()
                .setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("Genere le " + java.time.LocalDateTime.now().format(FMT))
                .setFontSize(10).setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER));
            doc.add(new Paragraph("\n"));

            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 3, 3, 2, 1, 2}))
                .useAllAvailableWidth();
            headerCell(table, "#");
            headerCell(table, "Client");
            headerCell(table, "Evenement");
            headerCell(table, "Date");
            headerCell(table, "Places");
            headerCell(table, "Statut");

            for (Reservation r : reservations) {
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getId()))));
                table.addCell(new Cell().add(new Paragraph(nullSafe(r.getUserNom()))));
                table.addCell(new Cell().add(new Paragraph(nullSafe(r.getEvenementTitre()))));
                table.addCell(new Cell().add(new Paragraph(r.getEvenementDate() != null ? r.getEvenementDate().format(FMT) : "-")));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(r.getNbPlaces()))));
                table.addCell(new Cell().add(new Paragraph(nullSafe(r.getStatut()))));
            }
            doc.add(table);
        }
        return baos.toByteArray();
    }

    private static Cell labelCell(String txt) {
        return new Cell().add(new Paragraph(txt).setBold()).setBackgroundColor(new DeviceRgb(245, 245, 245));
    }
    private static Cell valueCell(String txt) { return new Cell().add(new Paragraph(nullSafe(txt))); }
    private static void headerCell(Table t, String txt) {
        t.addHeaderCell(new Cell().add(new Paragraph(txt).setBold().setFontColor(ColorConstants.WHITE))
            .setBackgroundColor(new DeviceRgb(33, 150, 243)));
    }
    private static String nullSafe(String s) { return s == null ? "" : s; }
}

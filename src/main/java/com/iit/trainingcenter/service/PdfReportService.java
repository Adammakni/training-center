package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Grade;
import com.iit.trainingcenter.entity.Student;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfReportService {

    public byte[] generateStudentTranscript(Student student) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Header
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Optimization Training Center - Official Transcript", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(Chunk.NEWLINE);

            // Student Info
            document.add(new Paragraph("Name: " + student.getFullName()));
            document.add(new Paragraph("Matricule: " + student.getMatricule()));
            document.add(new Paragraph("Email: " + student.getEmail()));
            document.add(Chunk.NEWLINE);

            // Grade Table
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new int[] { 4, 2, 2 });

            addTableHeader(table);

            for (Grade grade : student.getGrades()) {
                table.addCell(grade.getCourse().getTitle());
                // FIX: Use getValue() instead of getGradeValue()
                table.addCell(String.valueOf(grade.getValue()));
                table.addCell(grade.getValue() >= 10 ? "PASS" : "FAIL");
            }

            document.add(table);
            document.add(Chunk.NEWLINE);

            // Summary / GPA section
            double total = 0;
            int count = 0;
            for (Grade grade : student.getGrades()) {
                total += grade.getValue();
                count++;
            }
            double gpa = count > 0 ? total / count : 0.0;

            Font summaryFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Paragraph summary = new Paragraph("GENERAL AVERAGE (GPA): " + String.format("%.2f", gpa) + " / 20.00",
                    summaryFont);
            summary.setAlignment(Element.ALIGN_RIGHT);
            document.add(summary);

            document.close();

        } catch (DocumentException e) {
            throw new RuntimeException("Error generating PDF", e);
        }

        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table) {
        List<String> headers = List.of("Course", "Grade", "Status");
        for (String header : headers) {
            PdfPCell headerCell = new PdfPCell();
            headerCell.setPhrase(new Phrase(header));
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(headerCell);
        }
    }
}

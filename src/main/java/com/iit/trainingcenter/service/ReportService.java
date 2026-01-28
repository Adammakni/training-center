package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.repository.CourseRepository;
import com.iit.trainingcenter.repository.EnrollmentRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public byte[] generateEnrollmentReport() throws DocumentException {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph title = new Paragraph("Enrollment Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell(createHeaderCell("Student ID"));
        table.addCell(createHeaderCell("Student Name"));
        table.addCell(createHeaderCell("Course"));
        table.addCell(createHeaderCell("Date"));

        enrollmentRepository.findAll().forEach(enrollment -> {
            table.addCell(enrollment.getStudent().getMatricule());
            table.addCell(enrollment.getStudent().getFullName());
            table.addCell(enrollment.getCourse().getTitle());
            table.addCell(enrollment.getEnrollmentDate().toString());
        });

        document.add(table);
        document.close();

        return out.toByteArray();
    }

    private PdfPCell createHeaderCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
        return cell;
    }
}

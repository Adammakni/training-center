package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.service.PdfReportService;
import com.iit.trainingcenter.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class
ReportController {

    private final PdfReportService pdfReportService;
    private final StudentService studentService;

    @GetMapping("/transcript/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<byte[]> downloadTranscript(@PathVariable Long studentId) {
        Student student = studentService.getStudentById(studentId);
        byte[] pdfBytes = pdfReportService.generateStudentTranscript(student);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=transcript_" + student.getMatricule() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}

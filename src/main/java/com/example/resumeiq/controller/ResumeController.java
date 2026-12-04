package com.example.resumeiq.controller;

import com.example.resumeiq.dto.ExtractedText;
import com.example.resumeiq.service.PdfTextService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {

    private final PdfTextService pdfTextService;

    public ResumeController(PdfTextService pdfTextService) {
        this.pdfTextService = pdfTextService;
    }

    // The PDF is read in memory and thrown away. Only the text is returned, nothing is stored.
    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ExtractedText extract(@RequestParam("file") MultipartFile file) {
        String text = pdfTextService.extractText(file);
        return new ExtractedText(text, text.length());
    }
}

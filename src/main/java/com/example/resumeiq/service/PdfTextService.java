package com.example.resumeiq.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@Service
public class PdfTextService {

    private static final int MAX_PAGES = 10;
    private static final int MAX_CHARS = 12000; // same limit as the analysis request

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw bad("Please choose a PDF file");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw bad("Could not read the uploaded file");
        }

        // Check the file really is a PDF (they start with "%PDF"), not just named .pdf
        if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F') {
            throw bad("This file is not a valid PDF");
        }

        // try-with-resources closes the document even if something fails
        try (PDDocument doc = Loader.loadPDF(bytes)) {
            if (doc.getNumberOfPages() > MAX_PAGES) {
                throw bad("PDF has too many pages (maximum " + MAX_PAGES + ")");
            }

            String text = new PDFTextStripper().getText(doc).trim();
            if (text.length() < 50) {
                throw bad("Could not read text from this PDF. It may be a scanned image. Please paste your resume text instead.");
            }
            return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;

        } catch (InvalidPasswordException e) {
            throw bad("Password-protected PDFs are not supported");
        } catch (IOException e) {
            throw bad("Could not read this PDF. Try another file or paste the text instead.");
        }
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}

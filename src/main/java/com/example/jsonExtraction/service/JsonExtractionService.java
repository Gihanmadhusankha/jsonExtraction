package com.example.jsonExtraction.service;

import com.example.jsonExtraction.dto.FileProcessResult;
import com.opencsv.exceptions.CsvException;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.opencsv.CSVReader;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Service
public class JsonExtractionService {

    public FileProcessResult process(MultipartFile file) {
        String original = file.getOriginalFilename();
        String ext = FilenameUtils.getExtension(original == null ? "" : original).toLowerCase();

        try {
            String content;
            switch (ext) {
                case "pdf":
                    content = extractTextFromPdf(file.getInputStream());
                    break;
                case "docx":
                    content = extractTextFromDocx(file.getInputStream());
                    break;
                case "csv":
                    content = extractTextFromCsv(file.getInputStream());
                    break;
                case "txt":
                default:
                    // fall back to reading as plain text for txt or unknown
                    content = readStreamAsText(file.getInputStream());
                    break;
            }

            // Prepare a safe snippet for the response
            String snippet = content.length() <= 1000 ? content : content.substring(0, 1000);
            return new FileProcessResult(original, snippet, content.length(), ext.isEmpty() ? "unknown" : ext, "ok");

        } catch (Exception e) {
            String msg = "Failed to process file: " + e.getMessage();
            return new FileProcessResult(original, "", 0, ext.isEmpty() ? "unknown" : ext, msg);
        }
    }

    private String extractTextFromPdf(InputStream in) throws IOException {
        try (PDDocument doc = PDDocument.load(in)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(doc);
        }
    }

    private String extractTextFromDocx(InputStream in) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(in)) {
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph p : doc.getParagraphs()) {
                sb.append(p.getText()).append("\n");
            }
            return sb.toString();
        }
    }

    private String extractTextFromCsv(InputStream in) throws IOException, CsvException {
        try (InputStreamReader isr = new InputStreamReader(in, StandardCharsets.UTF_8);
             CSVReader reader = new CSVReader(isr)) {
            return reader.readAll()
                    .stream()
                    .map(row -> String.join(",", row))
                    .collect(Collectors.joining("\n"));
        }
    }

    private String readStreamAsText(InputStream in) throws IOException {
        return IOUtils.toString(in, StandardCharsets.UTF_8);
    }
}


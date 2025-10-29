package com.example.sensitive.service;

import com.example.sensitive.model.MatchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class FileProcessorService {

    @Autowired private TextExtractor textExtractor;
    @Autowired private OcrService ocrService;
    @Autowired private SensitiveWordMatcher matcher;
    @Autowired
    private PdfHighlighter pdfHighlighter;

    public void processFile(String inputPath) throws Exception {
        File file = new File(inputPath);
        String text;

        if (inputPath.endsWith(".jpg") || inputPath.endsWith(".png")) {
            text = ocrService.ocrImage(file);
        } else {
            text = textExtractor.extractText(file);
            if (text.trim().isEmpty() && inputPath.endsWith(".pdf")) {
                text = ocrService.ocrImage(file);
            }
        }

        List<MatchResult> matches = matcher.findSensitiveWords(text);
        System.out.println("Matched " + matches.size() + " sensitive words.");

        if (inputPath.endsWith(".pdf")) {
            String outputPath = inputPath.replace(".pdf", "_highlighted.pdf");
            pdfHighlighter.highlightToNewPdf(file, matches, outputPath);
            System.out.println("Output written: " + outputPath);
        }
    }
}

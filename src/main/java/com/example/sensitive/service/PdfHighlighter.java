package com.example.sensitive.service;

import com.example.sensitive.model.MatchResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationTextMarkup;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class PdfHighlighter {

    public void highlightToNewPdf(File pdfFile, List<MatchResult> matches, String outputPath) throws Exception {
        PDDocument document = PDDocument.load(pdfFile);
        PDFTextStripper stripper = new PDFTextStripper();

        for (int page = 1; page <= document.getNumberOfPages(); page++) {
            stripper.setStartPage(page);
            stripper.setEndPage(page);
            String pageText = stripper.getText(document);

            for (MatchResult match : matches) {
                if (pageText.contains(match.getWord())) {
                    PDPage pdPage = document.getPage(page - 1);
                    PDAnnotationTextMarkup highlight = new PDAnnotationTextMarkup(PDAnnotationTextMarkup.SUB_TYPE_HIGHLIGHT);
                    highlight.setRectangle(new PDRectangle(50, 700, 200, 50));
                    highlight.setColor(new PDColor(new float[]{1, 1, 0}, PDDeviceRGB.INSTANCE));
                    highlight.setContents("Sensitive: " + match.getWord());
                    pdPage.getAnnotations().add(highlight);

                }
            }
        }

        document.save(outputPath);
        document.close();
    }
}

package com.example.sensitive.service;

import com.example.sensitive.model.MatchResult;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.Word;
import net.sourceforge.tess4j.ITessAPI;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationTextMarkup;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.springframework.beans.factory.annotation.Autowired;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PdfHighlighterDemo {


    public static void main(String[] args) throws Exception {
        String inputPdf = "C:/Users/Administrator/Desktop/TEST/new三国.pdf";
        String outputPdf = "C:/Users/Administrator/Desktop/TEST/new三国_highlighted.pdf";
        AppProperties appProperties = new AppProperties();

        // 假设敏感词列表
        String sensitiveWords = appProperties.getSensitiveWordsFile();

        PDDocument document = PDDocument.load(new File(inputPdf));
        PDType0Font font = PDType0Font.load(document, new File("E:/IdeaProjects/sensitive-doc-demo/src/main/resources/微软雅黑.ttf"));

        // 初始化书签
        PDDocumentOutline outline = new PDDocumentOutline();
        document.getDocumentCatalog().setDocumentOutline(outline);

        // 初始化 OCR
        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath("src/main/resources/tessdata");
        tesseract.setLanguage("chi_sim+eng");

        PDFRenderer renderer = new PDFRenderer(document);

        for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
            PDPage page = document.getPage(pageIndex);

            // 1. 渲染 PDF 页面为图片
            BufferedImage image = renderer.renderImageWithDPI(pageIndex, 300);

            // 2. OCR 识别整页文字
            List<Word> words = tesseract.getWords(image, ITessAPI.TessPageIteratorLevel.RIL_WORD);

            // 3. 找出敏感词
            List<Word> matchedWords = new ArrayList<>();
            for (Word word : words) {
                if (sensitiveWords.contains(word.getText())) {
                    matchedWords.add(word);
                }
            }

            // 4. 高亮敏感词
            for (Word word : matchedWords) {
                Rectangle rect = word.getBoundingBox();

                // 坐标转换：OCR 左上原点 -> PDF 左下原点
                float x = rect.x;
                float y = page.getMediaBox().getHeight() - rect.y - rect.height;

                PDAnnotationTextMarkup highlight = new PDAnnotationTextMarkup(PDAnnotationTextMarkup.SUB_TYPE_HIGHLIGHT);
                highlight.setColor(new PDColor(new float[]{1, 1, 0}, org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB.INSTANCE));
                highlight.setRectangle(new PDRectangle(x, y, rect.width, rect.height));
                // 设置高亮四角坐标
                float[] quads = {
                        x, y + rect.height,       // 左上
                        x + rect.width, y + rect.height, // 右上
                        x, y,                     // 左下
                        x + rect.width, y          // 右下
                };
                highlight.setQuadPoints(quads);
                page.getAnnotations().add(highlight);

                // 添加书签
                PDOutlineItem bookmark = new PDOutlineItem();
                bookmark.setTitle(word.getText());
                bookmark.setDestination(page);
                outline.addLast(bookmark);

                // 可选：在页面写出文字标记调试
                try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true)) {
                    contentStream.beginText();
                    contentStream.setFont(font, 12);
                    contentStream.newLineAtOffset(x, y);
                    contentStream.showText("[敏感词] " + word.getText());
                    contentStream.endText();
                }
            }
        }

        outline.openNode(); // 展开书签
        document.save(outputPdf);
        document.close();

        System.out.println("PDF生成完成: " + outputPdf);
    }
}

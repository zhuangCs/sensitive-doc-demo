package com.example.sensitive;

import com.example.sensitive.service.AppProperties;
import net.sourceforge.tess4j.ITessAPI;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.Word;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.interactive.annotation.PDAnnotationTextMarkup;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
public class SensitiveApplication implements CommandLineRunner {

    @Autowired
    private AppProperties appProperties;

    public static void main(String[] args) {
        SpringApplication.run(SensitiveApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("输入目录：" + appProperties.getInputDir());
        System.out.println("输出目录：" + appProperties.getOutputDir());

        // 测试文件
        String inputPdf = appProperties.getInputDir() + "/new三国.pdf";
        String outputPdf = appProperties.getOutputDir() + "/new三国_highlighted.pdf";

        // 假设敏感词列表，可以从文件读取
        List<String> sensitiveWords = Arrays.asList("三国", "人工", "手", "图片");

        PDDocument document = PDDocument.load(new File(inputPdf));
        PDType0Font font = PDType0Font.load(document, new File("src/main/resources/微软雅黑.ttf"));

        // 初始化书签
        PDDocumentOutline outline = new PDDocumentOutline();
        document.getDocumentCatalog().setDocumentOutline(outline);

        // 初始化 OCR
        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath("src/main/resources/tessdata"); // 上级目录
        tesseract.setLanguage("chi_sim+eng");

        PDFRenderer renderer = new PDFRenderer(document);

        for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
            PDPage page = document.getPage(pageIndex);

            // 1. 渲染 PDF 页面为图片
            BufferedImage image = renderer.renderImageWithDPI(pageIndex, 300);

            // 2. OCR 识别整页文字（按字符）
            List<Word> words = tesseract.getWords(image, ITessAPI.TessPageIteratorLevel.RIL_SYMBOL);

            // 3. 按字符序列匹配敏感词
            List<Word> allWords = words;
            for (int i = 0; i < allWords.size(); i++) {
                for (String sensitive : sensitiveWords) {
                    if (i + sensitive.length() > allWords.size()) {
                        continue;
                    }

                    boolean match = true;
                    List<Rectangle> matchedRects = new ArrayList<>();
                    for (int j = 0; j < sensitive.length(); j++) {
                        String c = String.valueOf(sensitive.charAt(j));
                        Word w = allWords.get(i + j);
                        if (!w.getText().equals(c)) {
                            match = false;
                            break;
                        }
                        matchedRects.add(w.getBoundingBox());
                    }

                    if (match) {

                        if (!matchedRects.isEmpty()) {
                            // 合并矩形生成高亮
                            int minX = matchedRects.stream().mapToInt(r -> r.x).min().getAsInt();
                            int minY = matchedRects.stream().mapToInt(r -> r.y).min().getAsInt();
                            int maxX = matchedRects.stream().mapToInt(r -> r.x + r.width).max().getAsInt();
                            int maxY = matchedRects.stream().mapToInt(r -> r.y + r.height).max().getAsInt();

                            float x = minX;
                            float y = page.getMediaBox().getHeight() - maxY;
                            float width = maxX - minX;
                            float height = maxY - minY;

                            PDAnnotationTextMarkup highlight = new PDAnnotationTextMarkup(PDAnnotationTextMarkup.SUB_TYPE_HIGHLIGHT);
                            highlight.setColor(new PDColor(new float[]{1, 1, 0}, org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB.INSTANCE));
                            highlight.setRectangle(new PDRectangle(x, y, width, height));

                            float[] quads = {
                                    x, y + height,
                                    x + width, y + height,
                                    x, y,
                                    x + width, y
                            };
                            highlight.setQuadPoints(quads);
                            page.getAnnotations().add(highlight);

                            // 添加书签
                            PDOutlineItem bookmark = new PDOutlineItem();
                            bookmark.setTitle(sensitive);
                            bookmark.setDestination(page);
                            outline.addLast(bookmark);

                            // 可选调试文字
                            try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true)) {
                                contentStream.beginText();
                                contentStream.setFont(font, 12);
                                contentStream.newLineAtOffset(x, y);
                                contentStream.showText("[敏感词] " + sensitive);
                                contentStream.endText();
                            }
                        }
                    }
                }
            }
        }

        outline.openNode(); // 展开书签
        document.save(outputPdf);
        document.close();

        System.out.println("PDF生成完成: " + outputPdf);
    }
}

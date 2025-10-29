package com.example.sensitive.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String inputDir;
    private String outputDir;
    private String sensitiveWordsFile;

    public String getInputDir() { return inputDir; }
    public void setInputDir(String inputDir) { this.inputDir = inputDir; }

    public String getOutputDir() { return outputDir; }
    public void setOutputDir(String outputDir) { this.outputDir = outputDir; }

    public String getSensitiveWordsFile() { return sensitiveWordsFile; }
    public void setSensitiveWordsFile(String sensitiveWordsFile) { this.sensitiveWordsFile = sensitiveWordsFile; }
}

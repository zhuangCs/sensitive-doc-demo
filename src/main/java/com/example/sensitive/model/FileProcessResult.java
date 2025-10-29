package com.example.sensitive.model;


import java.util.List;

public class FileProcessResult {
    /**
     * 原文件路径
     */
    private String inputFilePath;
    /**
     * 生成的高亮PDF路径
     */
    private String outputFilePath;
    /**
     * 命中总数
     */
    private int totalMatches;
    /**
     * 命中详情
     */
    private List<MatchResult> matchResults;
    /**
     * 处理耗时
     */
    private long processTimeMs;

    public FileProcessResult() {}

    public FileProcessResult(String inputFilePath, String outputFilePath,
                             int totalMatches, List<MatchResult> matchResults, long processTimeMs) {
        this.inputFilePath = inputFilePath;
        this.outputFilePath = outputFilePath;
        this.totalMatches = totalMatches;
        this.matchResults = matchResults;
        this.processTimeMs = processTimeMs;
    }

    public String getInputFilePath() {
        return inputFilePath;
    }

    public void setInputFilePath(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }

    public String getOutputFilePath() {
        return outputFilePath;
    }

    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public List<MatchResult> getMatchResults() {
        return matchResults;
    }

    public void setMatchResults(List<MatchResult> matchResults) {
        this.matchResults = matchResults;
    }

    public long getProcessTimeMs() {
        return processTimeMs;
    }

    public void setProcessTimeMs(long processTimeMs) {
        this.processTimeMs = processTimeMs;
    }

    @Override
    public String toString() {
        return "FileProcessResult{" +
                "inputFilePath='" + inputFilePath + '\'' +
                ", outputFilePath='" + outputFilePath + '\'' +
                ", totalMatches=" + totalMatches +
                ", processTimeMs=" + processTimeMs +
                ", matchResults=" + (matchResults != null ? matchResults.size() : 0) +
                '}';
    }
}

package com.example.sensitive.model;


public class MatchResult {
    private String word;        // 命中的敏感词
    private int startIndex;     // 在整篇文本中的起始位置
    private int endIndex;       // 在整篇文本中的结束位置
    private int pageNumber;     // 可选：所在页码（后续用于高亮）
    private String context;     // 附近的上下文（用于生成报告或调试）

    public MatchResult(String word, int startIndex, int endIndex) {
        this.word = word;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    public MatchResult(String word, int startIndex, int endIndex, int pageNumber, String context) {
        this.word = word;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.pageNumber = pageNumber;
        this.context = context;
    }

    // Getter / Setter
    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "word='" + word + '\'' +
                ", startIndex=" + startIndex +
                ", endIndex=" + endIndex +
                ", pageNumber=" + pageNumber +
                ", context='" + context + '\'' +
                '}';
    }
}
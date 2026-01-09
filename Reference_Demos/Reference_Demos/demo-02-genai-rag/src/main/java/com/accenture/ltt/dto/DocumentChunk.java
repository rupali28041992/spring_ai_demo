package com.accenture.ltt.dto;

public class DocumentChunk {
    private final String source;
    private final int number;
    private final String content;

    public DocumentChunk(String source, int number, String content) {
        this.source = source;
        this.number = number;
        this.content = content;
    }

    public String getSource() {
        return source;
    }

    public int getNumber() {
        return number;
    }

    public String getContent() {
        return content;
    }
}


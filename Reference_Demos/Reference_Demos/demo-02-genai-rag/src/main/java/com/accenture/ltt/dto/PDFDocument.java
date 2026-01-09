package com.accenture.ltt.dto;

import java.util.List;

public class PDFDocument {

	private final List<DocumentChunk> documentChunks;

	public PDFDocument(List<DocumentChunk> knowledgeBaseChunks) {		
		this.documentChunks = knowledgeBaseChunks;
	}

	public List<DocumentChunk> getDocumentChunks() {
		return documentChunks;
	}
	
	
}

package com.accenture.ltt.service.rag;

import java.util.List;

import org.springframework.ai.document.Document;

public interface VectorStoreService {
	void accept(List<Document> docs);
	String retrieveSimilarInfo(String query);

}

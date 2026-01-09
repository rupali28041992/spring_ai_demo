package com.accenture.ltt.service.rag;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;


/**
 * Implementation of the VectorStoreService interface.
 * This class handles storing documents in a vector database and retrieving similar documents based on a query.
 */

@Component
public class VectorStoreServiceImpl implements VectorStoreService {

    private final VectorStore vectorStore;

    public VectorStoreServiceImpl(VectorStore vectorStore) {    	
        this.vectorStore = vectorStore;        
    }


    /**
     * Retrieves similar documents from the vector store based on the input query.
     * Uses a similarity threshold and returns the top 3 most relevant documents.
     *
     * @param query The input query string to search for similar content.
     * @return A concatenated string of the text content from the most similar documents.
     */

    @Override
    public String retrieveSimilarInfo(String query) {
    	
    	SearchRequest searchRequest = SearchRequest.builder()
    		    .query(query)
    		    .topK(3)
    		    .similarityThreshold(0.5)	//  determines how close the returned docs must be to be considered a match.
    		    .build();
    	
    	List<Document> similarDocuments =  
    			vectorStore.similaritySearch(searchRequest);
    	
    	String information = similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));
    	
    	return information;
    }

	@Override
	public void accept(List<Document> docs) {
		vectorStore.accept(docs);		
	}
}


package com.accenture.ltt;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.accenture.ltt.service.knowledgebuilding.DocumentUtils;
import com.accenture.ltt.service.rag.VectorStoreService;

@SpringBootTest
@ActiveProfiles("test")
public class VectorStoreTests {
 
	@Autowired
	private VectorStoreService vectorStoreService;
 
    @Test
    @Transactional
    void testIfSimilarDocsAreFound() {
       
    	String [] texts = {
    			"I love programming",
    			"I enjoy writing code",
    			"The weather is sunny today"
    	};
    	
    	for(String text : texts) {
    		
	        Document doc = new Document(
	        		DocumentUtils.generateDocumentId("test", text.hashCode()),
	        	    text,
	        	    Map.of()
	        	);
	        
	        // Will generate embeddings for the document 
	        // and store it in the vector database
	        vectorStoreService.accept(List.of(doc));
    	}
    	
        // Test retrieval of similar documents
        String queryText = "I like coding";
		String similarDocs = vectorStoreService.retrieveSimilarInfo(queryText);				
		
		Assertions.assertTrue(
				similarDocs.contains("I love programming") 
					&& similarDocs.contains("I enjoy writing code"));			
    	
		Assertions.assertFalse(
				similarDocs.contains("The weather is sunny today"));
    }        
}
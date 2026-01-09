package com.accenture.ltt.service.knowledgebuilding;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.accenture.ltt.dto.DocumentChunk;
import com.accenture.ltt.dto.PDFDocument;
import com.accenture.ltt.service.rag.VectorStoreService;

/*
 *
 * This component runs only when the 'ingest' Spring profile is active.
 * It loads PDF documents, cleans their content, and stores them in a vector store.
 * 
 */
@Component
@Profile("ingest")
public class KnowledgeBaseBuilder implements ApplicationRunner {

	@Autowired
	DocumentLoaderService documentLoaderService;
	
	@Autowired
	private VectorStoreService vectorStoreService;    
	
	@Autowired
	private ChatClient.Builder chatClientBuilder;
	
	private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseBuilder.class);
	

	/**
     * Entry point when the application starts with 'ingest' profile.
     * Loads documents, processes each page, and stores cleaned content in the vector store.
     */
	@Override
	public void run(ApplicationArguments args) throws Exception {
		
		logger.info("Injesting process in progress...");
		List<PDFDocument> pdfDocuments = documentLoaderService.load();
		for(PDFDocument document : pdfDocuments) {
			for(DocumentChunk pdfPage : document.getDocumentChunks()) {				
				addChunkToVectorStore(pdfPage);
			}
		}
		logger.info("Injesting process finished.");
	}


	/**
     * Cleans a document chunk using LLM and stores it in the vector store.
     */
	private void addChunkToVectorStore(DocumentChunk chunk) {					
		String cleanedText =cleanTextWithLLM(chunk.getSource(), chunk.getNumber(), chunk.getContent());                          		
		sleep();
        Document doc = new Document(
        		DocumentUtils.generateDocumentId(chunk.getSource(), chunk.getNumber()),
        	    cleanedText,
        	    Map.of(
        	        "filename", chunk.getSource(),
        	        "pageNumber", chunk.getNumber()        	        
        	    )
        	);
        
    	vectorStoreService.accept(List.of(doc));
    	sleep();
	}

	private void sleep() {
		try {
			Thread.sleep(2500);
		} catch (InterruptedException e) {			
			e.printStackTrace();
		}
	}
	

	/**
     * Uses an LLM to clean and format raw text(possibly OCR'd) from a document page.
     * Applies a structured prompt to ensure consistent formatting and quality.
     * 
     */
	private String cleanTextWithLLM(String filename, int pageNumber, String rawText) {
    	String promptTemplate = """
    	You are given a scanned document page. Your task is to clean and format the content for use in a vector database.

        Guidelines:
        - Remove headers, footers, and page numbers from the content.
        - Correct spelling and OCR errors, but do not paraphrase or change the meaning.
        - Preserve the logical structure and enhance readability.
        - Do not add or invent content.
        - Output should be professional and concise.
        - Extract a relevant title from the main content. If none is found, write 'Untitled'.

        Filename: {filename}
        Page Number: {page}

        Raw Text:
        {text}

        Output Format (plain text, not JSON):

		Filename: <filename>
		Page Number: <page number>
		Title: <title or 'Untitled'>
		
		Content:
		<cleaned content here>
        """;

        
        PromptTemplate template = new PromptTemplate(promptTemplate);

        Map<String, Object> variables = new HashMap<>();
        variables.put("filename", filename);
        variables.put("page", pageNumber);        
        variables.put("text", rawText);
        
        Prompt prompt = template.create(variables);
        ChatClient chatClient = chatClientBuilder.build();
        return chatClient.prompt(prompt).call().content();
    }
	
}

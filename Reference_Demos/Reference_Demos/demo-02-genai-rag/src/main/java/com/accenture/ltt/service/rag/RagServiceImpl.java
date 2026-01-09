package com.accenture.ltt.service.rag;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.stereotype.Service;


/**
 * Service implementation for RAG (Retrieval-Augmented Generation).
 * This class retrieves relevant context from a vector store and uses an LLM to generate a response.
 */

@Service
public class RagServiceImpl implements RagService {

    private final VectorStoreService vectorStoreService;
    private final ChatClient chatClient;
    
    public RagServiceImpl(ChatClient.Builder chatClientBuilder, VectorStoreService retriever) {
        this.vectorStoreService = retriever;
        this.chatClient = chatClientBuilder.build();        
    }


    /**
     * Main method to handle a user question using the RAG approach.
     * 1. Retrieves similar information from the vector store.
     * 2. Constructs a prompt combining the retrieved info and the user query.
     * 3. Sends the prompt to the LLM and returns the generated answer.
     *
     * @param userQuestion The user's input question.
     * @return The AI-generated answer based on retrieved context.
     */

    public String getAnswer(String userQuestion) {
    	
    	// Retrieval
    	String infoFromKnowledgeBase = vectorStoreService.retrieveSimilarInfo(userQuestion);
    	
    	// Augmentation
        var prompt = createPrompt(userQuestion, infoFromKnowledgeBase);  
        
        // Generation
        return chatClient.prompt(prompt).call().content();   
    }
    

    /**
     * Constructs a prompt with system and user messages for the LLM.
     * The system message provides formatting and behavior instructions.
     *
     * @param userQuestion The original user query.
     * @param infoFromKnowledgeBase Retrieved context to be used in the answer.
     * @return A Prompt object ready to be sent to the LLM.
     */

	private Prompt createPrompt(String userQuestion, String infoFromKnowledgeBase) {
		String systemPromptText = """
		        You are a helpful assistant.
		        Use only the following information to answer the question. 
		        Always use HTML tags to nicely format the answer.
		        Explain using bullet points (•).
		        Do not use any other information. 
		        If you do not know, simply answer: Sorry, I do not have enough information.		       		       
		        
		        {information}
		        """;
		
		var systemPromptTemplate = new SystemPromptTemplate(systemPromptText);
        var userPromptTemplate = new PromptTemplate("{query}");
        
        var systemMessage = systemPromptTemplate.createMessage(Map.of("information", infoFromKnowledgeBase));        
        var userMessage = userPromptTemplate.createMessage(Map.of("query", userQuestion));
        
        var prompt = new Prompt(List.of(systemMessage, userMessage));
		return prompt;
	}
}
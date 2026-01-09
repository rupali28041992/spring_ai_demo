package com.accenture.ltt.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.accenture.ltt.dto.Answer;

@RestController
public class AssistantController {
	
	// ChatClient is used to interact with the LLM
	private ChatClient chatClient;
	
	public AssistantController(ChatClient.Builder chatClientBuilder) {
		chatClient = chatClientBuilder.build();        
	}

	@GetMapping("/ask")
	public ResponseEntity<Answer> askAssistant(@RequestParam String query) {	
		
		// Sends the query to the AI model and wraps the response in an Answer object
		return ResponseEntity.ok(
				new Answer(chatClient.prompt(query).call().content()));
	}
	
}

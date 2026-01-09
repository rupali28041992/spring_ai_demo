package com.accenture.ltt.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.accenture.ltt.dto.Answer;
import com.accenture.ltt.dto.UserQuery;
import com.accenture.ltt.service.rag.RagService;


/**
 * REST controller that exposes an endpoint to interact with the AI assistant.
 * It receives user queries and returns AI-generated answers using the RAG service.
 */

@RestController
public class AssistantController {

	private final RagService ragService;

	public AssistantController(RagService ragService) {
		this.ragService = ragService;

	}


	/**
     * Endpoint to handle user questions.
     * Accepts a POST request with a UserQuery object and returns an AI-generated answer.
     *
     * @param userQuery The user's question wrapped in a UserQuery DTO.
     * @return A ResponseEntity containing the generated answer.
     */
	@PostMapping("/ask")
	public ResponseEntity<Answer> askAssistant(@RequestBody UserQuery userQuery) {
		String answer = ragService.getAnswer(userQuery.getQuestionText());
		return ResponseEntity.ok(new Answer(answer));
	}

}


This demo showcases how to integrate and use Spring AI's ChatClient API within a Spring Boot application.
Import the project in an IDE such as Eclipse.

Note that in pom.xml we've added spring-ai-starter-model-openai dependency. We’re able to use this dependency with the Gemini API by simply updating the base URL and endpoint in application.properties, thanks to Gemini’s OpenAI-compatible design.

Observe how ChatClient API has been used in AssistantController to send prompts to the LLM  model and return responses.


Steps to run the application - 

1. Either run Main.java or use command - mvn spring-boot:run
2. Open a browser window and type URL with your query such as: http://localhost:8080/ask?query=Tell me about the solar system in short


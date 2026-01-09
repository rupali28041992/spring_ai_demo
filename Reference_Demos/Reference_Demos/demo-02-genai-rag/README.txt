This demo showcases how to build an intelligent, context-aware chatbot that leverages Retrieval-Augmented Generation (RAG) with Spring AI.

Import the project in an IDE such as Eclipse.

Steps to run - 

1. First we need to start the MariaDB Server (used as Vector Store by Spring AI). Goto mariadb-server-11.7.2 folder and run the launch batch file (launch-mariadb.bat). Do go through the mariadb-server-11.7.2/README.txt file before running launch-mariadb.bat file.


2. There are 2 modes the application can run in – 

a. Ingestion Mode – This mode is responsible for building the knowledge base. PDF documents(from src/main/resources/public/pdf/) are read and the extracted text is split into manageable chunks. These chunks are then embedded into vector representations and stored in a vector database. Depending on the number and size of PDFs, this process can take several minutes, especially during initial setup or bulk ingestion

Initial run of the application should be in this mode. So ensure that the ingest profile is active in application.properties.

Run the application using Main class. You will see an entry in logs – “KnowledgeBaseBuilder  : Injesting process in progress...”. Wait for sometime. You will finally see “Injesting process finished.” message. 

Use any database client such as DBeaver, HeidiSQL, or MySQL Workbench to connect to the MariaDB server running on localhost at port 3307. Use root as both the username and password. Once connected, check for a database named knowledge_base, which should have been automatically created by Spring AI. Inside it, there should be a single table named documents. Verify that this table contains document chunks, indicating successful data ingestion.

You can now terminate the application and run it in the "Query Mode" explained next.


b. Query Mode – In this mode, the application operates as a Retrieval-Augmented Generation (RAG) chatbot, enabling users to ask questions and receive contextually accurate responses. Think of this as the default operational mode of the application - optimized for real-time interaction, intelligent retrieval, and natural language generation.

To run the application in this mode, ensure that the ingest mode is turned off in application.properties file. To do that  comment out the line that sets the active Spring profile: 

# spring.profiles.active=ingest


Run the application using Main class. Once the application is up and running, open a browser and navigate to http://localhost:8080. You’ll be greeted with a chatbot-style interface designed for interactive querying.

You can now start asking questions based on the content previously ingested from the PDF. The application will retrieve relevant information and generate responses using its RAG-based architecture.


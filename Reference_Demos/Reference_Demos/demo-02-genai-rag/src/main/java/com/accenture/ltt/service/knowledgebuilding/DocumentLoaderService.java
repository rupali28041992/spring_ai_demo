package com.accenture.ltt.service.knowledgebuilding;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import com.accenture.ltt.dto.PDFDocument;
import com.accenture.ltt.dto.DocumentChunk;


/**
 * This service is responsible for loading PDF documents from the classpath,
 * extracting text content from each page, and converting them into structured chunks.
 * It is only active when the 'ingest' Spring profile is enabled.
 */

@Component
@Profile("ingest")
public class DocumentLoaderService {

	// Injects all PDF files located in the classpath under /public/pdf/
	@Value("classpath:public/pdf/*.pdf")
	private List<Resource> availableResources;


	/**
     * Loads all available PDF resources, extracts text from each page,
     * and returns a list of PDFDocument objects containing structured chunks.
     *
     * @return List of parsed PDF documents with their respective chunks.
     */
	public List<PDFDocument> load() {

		List<PDFDocument> documents = new ArrayList<PDFDocument>();
		
		for (Resource source : availableResources) {
			List<DocumentChunk> chunks = new ArrayList<>();
			try (PDDocument document = PDDocument.load(source.getInputStream())) {
				PDFTextStripper textStripper = new PDFTextStripper();
				int totalPages = document.getNumberOfPages();
				String sourceName = source.getFilename();

				// Extract text from each page 
				for (int i = 1; i <= totalPages; i++) {
					textStripper.setStartPage(i);
					textStripper.setEndPage(i);
					String content = textStripper.getText(document);
					
					// Skip empty or whitespace-only pages
					if (content == null || content.trim().isEmpty()) {
						continue;
					}

					// Create a chunk for each non-empty page
					chunks.add(new DocumentChunk(sourceName, i, content));					
				}
				
				// Wrap the chunks into a PDFDocument and add to the result list
				documents.add(new PDFDocument(chunks));
				
			} catch (IOException ioEx) {
				throw new RuntimeException(ioEx);
			}
		}

		return documents;

	}
}

package com.accenture.ltt.service.knowledgebuilding;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class DocumentUtils {

    public static String generateDocumentId(String filename, int pageNumber) {
    	String input = filename + "-" + pageNumber;
        UUID uuid = UUID.nameUUIDFromBytes(input.getBytes(StandardCharsets.UTF_8));
        return uuid.toString();
    }
}


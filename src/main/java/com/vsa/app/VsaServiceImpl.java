package com.vsa.app;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class VsaServiceImpl implements VsaService{

    private final WebClient webClient;
    private final String apiKey;

    public VsaServiceImpl(WebClient.Builder webClientBuilder,
                                @Value("${gemini.api.key}") String geminiApiKey,
                                @Value("${gemini.api.url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = geminiApiKey;
    }


    @Override
    public String generateResponse(ProductRequest productRequest) {
        // 1. Build the prompt.
        String prompt = buildPrompt(productRequest);
        // 2. Craft a request .
        Map<String, Object> requestBody = Map.of(
                "contents",new Object[] {
                        Map.of("parts",new Object[]{
                                Map.of("text",prompt)
                        })
                }
        );
        // 3. Do Request and get the response
        String response = webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1beta/models/gemini-2.5-flash:generateContent")
                        .queryParam("key", apiKey)
                        .build())
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        // 4. Extract Response and Return
        return extractResponseContent(response);
    }

    private String extractResponseContent(String response) {
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            return  "Error processing request: "+e.getMessage();
        }
    }

    private String buildPrompt(ProductRequest productRequest) {
        return """
        Act as a high-end shopping assistant. Recommend three specific (Premium, Value, Unique) 
        items solving this: %s in %s with %s.Also give the link to purchase the mentioned recommendations.
        """.formatted(productRequest.getProduct(),
                productRequest.getCategory(),
                productRequest.getSpecifications());
    }
}

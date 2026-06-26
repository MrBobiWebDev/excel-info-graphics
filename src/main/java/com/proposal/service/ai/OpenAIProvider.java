package com.proposal.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.proposal.service.ai.dto.ProposalGenerationRequest;
import com.proposal.service.ai.dto.ProposalGenerationResponse;
import com.proposal.service.ai.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OpenAIProvider implements AIProvider {
    private static final Logger logger = LoggerFactory.getLogger(OpenAIProvider.class);

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-3.5-turbo}")
    private String model;

    @Value("${openai.timeout-seconds:60}")
    private int timeoutSeconds;

    @Value("${openai.max-tokens:3000}")
    private int maxTokens;

    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ProposalGenerationResponse generateProposalDraft(ProposalGenerationRequest request) throws AIException {
        if (!isConfigured()) {
            throw new AIConfigurationException("OpenAI API key is not configured. Set OPENAI_API_KEY environment variable.");
        }

        try {
            String prompt = buildPrompt(request);
            Map<String, Object> requestBody = buildRequestBody(prompt);

            HttpHeaders headers = buildHeaders();
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            logger.debug("Sending request to OpenAI API for proposal generation");

            long startTime = System.currentTimeMillis();
            String response = restTemplate.postForObject(OPENAI_API_URL, entity, String.class);
            long duration = System.currentTimeMillis() - startTime;

            logger.debug("Received response from OpenAI API in {} ms", duration);

            return parseResponse(response);

        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new AIRateLimitException("Rate limited by OpenAI API. Please try again later.", e);
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new AIConfigurationException("Invalid OpenAI API key", e);
        } catch (HttpServerErrorException e) {
            throw new AIException("OpenAI API server error: " + e.getStatusCode(), e);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof java.net.SocketTimeoutException) {
                throw new AITimeoutException("OpenAI API request timed out after " + timeoutSeconds + " seconds", e);
            }
            throw new AIException("Network error communicating with OpenAI API", e);
        } catch (AIMalformedResponseException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error during AI proposal generation", e);
            throw new AIException("Unexpected error during proposal generation: " + e.getMessage(), e);
        }
    }

    @Override
    public String getProviderName() {
        return "OpenAI";
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty() && !apiKey.equals("${OPENAI_API_KEY:}");
    }

    private String buildPrompt(ProposalGenerationRequest request) {
        PromptBuilder builder = new PromptBuilder();
        return builder.buildPrompt(request);
    }

    private Map<String, Object> buildRequestBody(String prompt) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("temperature", 0.7);
        body.put("max_tokens", maxTokens);
        body.put("messages", List.of(
                Map.of("role", "user", "content", prompt)
        ));

        return body;
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);
        return headers;
    }

    private ProposalGenerationResponse parseResponse(String jsonResponse) throws AIMalformedResponseException {
        try {
            Map<String, Object> responseMap = objectMapper.readValue(jsonResponse, Map.class);

            if (!responseMap.containsKey("choices")) {
                throw new AIMalformedResponseException("Response missing 'choices' field");
            }

            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new AIMalformedResponseException("Response has empty choices array");
            }

            Map<String, Object> choice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) choice.get("message");
            String content = (String) message.get("content");

            // Extract JSON from content (in case it has markdown or extra formatting)
            String jsonContent = extractJsonFromContent(content);

            // Parse the generated proposal JSON
            ProposalGenerationResponse proposal = objectMapper.readValue(jsonContent, ProposalGenerationResponse.class);

            // Extract token usage
            Map<String, Object> usage = (Map<String, Object>) responseMap.get("usage");
            if (usage != null) {
                proposal.setPromptTokens(((Number) usage.get("prompt_tokens")).intValue());
                proposal.setCompletionTokens(((Number) usage.get("completion_tokens")).intValue());
                proposal.setTotalTokens(((Number) usage.get("total_tokens")).intValue());
            }

            logger.debug("Successfully parsed proposal response. Tokens used: {}", proposal.getTotalTokens());

            return proposal;

        } catch (IOException e) {
            logger.error("Failed to parse OpenAI response", e);
            throw new AIMalformedResponseException("Failed to parse AI response: " + e.getMessage(), e);
        }
    }

    private String extractJsonFromContent(String content) {
        // Remove markdown code blocks if present
        content = content.trim();

        if (content.startsWith("```json")) {
            content = content.substring(7); // Remove ```json
        } else if (content.startsWith("```")) {
            content = content.substring(3); // Remove ```
        }

        if (content.endsWith("```")) {
            content = content.substring(0, content.length() - 3); // Remove trailing ```
        }

        return content.trim();
    }
}

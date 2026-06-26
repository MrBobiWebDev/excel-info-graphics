package com.proposal.service.ai;

import com.proposal.service.ai.dto.ProposalGenerationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {
    private static final Logger logger = LoggerFactory.getLogger(PromptBuilder.class);

    @Value("${generation.max-context-size:100000}")
    private int maxContextSize;

    private static final String SYSTEM_PROMPT = """
            You are an expert business proposal writer for Russian recruitment and consulting firms (SQN Executive Search).
            Generate a professional commercial proposal (коммерческое предложение) based on the provided context.
            Follow Russian business writing conventions and professional tone.
            Do not invent facts not present in the context. If information is missing, indicate it as "Требует уточнения" (Requires clarification).

            Return ONLY valid JSON (no markdown, no extra text) with exactly this structure:
            {
              "salutation": "Уважаемый/ая [Client Name],",
              "introductionParagraph": "Introduction paragraph text",
              "taskDescription": "Description of the task/role",
              "transitionPhrase": "Transition phrase to stages",
              "stages": [
                {
                  "title": "Stage 1 title",
                  "subtitle": "Subtitle or description",
                  "content": "Detailed content of the stage"
                }
              ],
              "timeline": "Timeline text",
              "cost": "Cost/pricing text",
              "paymentConditions": "Payment conditions",
              "additionalConditions": "Additional conditions",
              "conclusion": "Conclusion paragraph"
            }
            """;

    public String buildPrompt(ProposalGenerationRequest request) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("SYSTEM:\n").append(SYSTEM_PROMPT).append("\n\n");

        prompt.append("CONTEXT FOR PROPOSAL GENERATION:\n\n");

        if (request.getClientName() != null && !request.getClientName().trim().isEmpty()) {
            prompt.append("CLIENT NAME: ").append(request.getClientName()).append("\n");
        }

        if (request.getIndustry() != null && !request.getIndustry().trim().isEmpty()) {
            prompt.append("INDUSTRY: ").append(request.getIndustry()).append("\n");
        }

        if (request.getServiceType() != null && !request.getServiceType().trim().isEmpty()) {
            prompt.append("SERVICE TYPE: ").append(request.getServiceType()).append("\n");
        }

        prompt.append("\n");

        if (request.getSummary() != null && !request.getSummary().trim().isEmpty()) {
            prompt.append("EXECUTIVE SUMMARY:\n").append(request.getSummary()).append("\n\n");
        }

        if (request.getTranscript() != null && !request.getTranscript().trim().isEmpty()) {
            String truncatedTranscript = truncateText(request.getTranscript(), maxContextSize / 3);
            prompt.append("MEETING TRANSCRIPT:\n").append(truncatedTranscript).append("\n\n");
        }

        if (request.getNotes() != null && !request.getNotes().trim().isEmpty()) {
            String truncatedNotes = truncateText(request.getNotes(), maxContextSize / 3);
            prompt.append("MEETING NOTES:\n").append(truncatedNotes).append("\n\n");
        }

        if (request.getAdditionalContext() != null && !request.getAdditionalContext().trim().isEmpty()) {
            String truncatedContext = truncateText(request.getAdditionalContext(), maxContextSize / 3);
            prompt.append("ADDITIONAL CONTEXT:\n").append(truncatedContext).append("\n\n");
        }

        if (request.getBestPracticeTemplate() != null && !request.getBestPracticeTemplate().trim().isEmpty()) {
            prompt.append("REFERENCE BEST PRACTICE TEMPLATE:\n").append(request.getBestPracticeTemplate()).append("\n\n");
        }

        prompt.append("Generate the commercial proposal now. Return ONLY the JSON object, no other text.");

        int totalSize = prompt.toString().length();
        if (totalSize > maxContextSize) {
            logger.warn("Prompt size {} exceeds max context size {}. Truncating.", totalSize, maxContextSize);
        }

        return prompt.toString();
    }

    public String buildSystemPrompt() {
        return SYSTEM_PROMPT;
    }

    public int calculateContextSize(ProposalGenerationRequest request) {
        return request.calculateContextSize();
    }

    public ProposalGenerationRequest truncateContext(ProposalGenerationRequest request, int maxSize) {
        int currentSize = request.calculateContextSize();

        if (currentSize <= maxSize) {
            return request;
        }

        logger.warn("Context size {} exceeds max {}. Truncating.", currentSize, maxSize);

        ProposalGenerationRequest truncated = new ProposalGenerationRequest();
        truncated.setServiceType(request.getServiceType());
        truncated.setIndustry(request.getIndustry());
        truncated.setClientName(request.getClientName());
        truncated.setBestPracticeTemplate(request.getBestPracticeTemplate());

        // Preserve summary as it's most important
        if (request.getSummary() != null) {
            truncated.setSummary(request.getSummary());
        }

        // Then add notes
        int remainingSize = maxSize - truncated.calculateContextSize();
        if (request.getNotes() != null && remainingSize > 0) {
            truncated.setNotes(truncateText(request.getNotes(), remainingSize));
        }

        // Then add transcript
        remainingSize = maxSize - truncated.calculateContextSize();
        if (request.getTranscript() != null && remainingSize > 0) {
            truncated.setTranscript(truncateText(request.getTranscript(), remainingSize));
        }

        // Finally add additional context
        remainingSize = maxSize - truncated.calculateContextSize();
        if (request.getAdditionalContext() != null && remainingSize > 0) {
            truncated.setAdditionalContext(truncateText(request.getAdditionalContext(), remainingSize));
        }

        return truncated;
    }

    private String truncateText(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }

        // Try to truncate at a sentence boundary
        String truncated = text.substring(0, maxLength);
        int lastPeriod = truncated.lastIndexOf('.');
        int lastNewline = truncated.lastIndexOf('\n');

        int cutPoint = Math.max(lastPeriod, lastNewline);
        if (cutPoint > maxLength * 0.8) { // Only if we can cut off more than 20%
            truncated = truncated.substring(0, cutPoint + 1);
        }

        return truncated + "...[truncated]";
    }
}

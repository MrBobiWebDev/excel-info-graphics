package com.proposal.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.proposal.model.*;
import com.proposal.repository.ProposalContextRepository;
import com.proposal.repository.ProposalGenerationLogRepository;
import com.proposal.service.ai.AIProvider;
import com.proposal.service.ai.dto.ProposalGenerationRequest;
import com.proposal.service.ai.dto.ProposalGenerationResponse;
import com.proposal.service.ai.exception.AIException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProposalGenerationService {
    private static final Logger logger = LoggerFactory.getLogger(ProposalGenerationService.class);

    @Autowired
    private AIProvider aiProvider;

    @Autowired
    private ProposalService proposalService;

    @Autowired
    private ProposalContextRepository contextRepository;

    @Autowired
    private ProposalGenerationLogRepository logRepository;

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public GenerationResult generateDraftSync(Long proposalId, Long bestPracticeTemplateId) {
        ProposalGenerationLog log = new ProposalGenerationLog(proposalId);
        log.setStatus(GenerationStatus.STARTED);

        try {
            logger.info("Starting proposal generation for proposal ID: {}", proposalId);

            // Fetch proposal
            CommercialProposal proposal = proposalService.getProposalById(proposalId);
            if (proposal == null) {
                throw new IllegalArgumentException("Proposal not found: " + proposalId);
            }

            // Fetch or create context
            ProposalContext context = contextRepository.findByProposalId(proposalId)
                    .orElseThrow(() -> new IllegalArgumentException("No context found for proposal: " + proposalId));

            if (!context.hasContent()) {
                throw new IllegalArgumentException("Context is empty for proposal: " + proposalId);
            }

            // Build AI request
            ProposalGenerationRequest request = buildRequest(proposal, context, bestPracticeTemplateId);

            // Call AI
            log.setStatus(GenerationStatus.IN_PROGRESS);
            logRepository.save(log);

            logger.debug("Calling AI provider to generate proposal draft");
            ProposalGenerationResponse response = aiProvider.generateProposalDraft(request);

            // Update proposal sections
            log.setStatus(GenerationStatus.IN_PROGRESS);
            int sectionsUpdated = updateProposalSections(proposal, response);

            // Mark context as processed
            context.setProcessed(true);
            context.setBestPracticeTemplateId(bestPracticeTemplateId);
            contextRepository.save(context);

            // Update proposal
            proposalService.saveProposal(proposal);

            // Log success
            log.setStatus(GenerationStatus.SUCCESS);
            log.setCompletedAt(LocalDateTime.now());
            log.setTokensUsed(response.getTotalTokens());
            log.setPromptTokens(response.getPromptTokens());
            log.setCompletionTokens(response.getCompletionTokens());
            logRepository.save(log);

            logger.info("Successfully generated proposal draft for proposal ID: {} ({} sections updated, {} tokens used)",
                    proposalId, sectionsUpdated, response.getTotalTokens());

            return new GenerationResult(true, "Черновик успешно создан", sectionsUpdated, response.getTotalTokens());

        } catch (AIException e) {
            logger.error("AI error during proposal generation for proposal ID: {}", proposalId, e);

            log.setStatus(GenerationStatus.FAILED);
            log.setCompletedAt(LocalDateTime.now());
            log.setErrorMessage(e.getMessage());
            logRepository.save(log);

            return new GenerationResult(false, "Ошибка генерации: " + e.getMessage(), 0, 0);

        } catch (Exception e) {
            logger.error("Unexpected error during proposal generation for proposal ID: {}", proposalId, e);

            log.setStatus(GenerationStatus.FAILED);
            log.setCompletedAt(LocalDateTime.now());
            log.setErrorMessage(e.getMessage());
            logRepository.save(log);

            return new GenerationResult(false, "Ошибка: " + e.getMessage(), 0, 0);
        }
    }

    private ProposalGenerationRequest buildRequest(CommercialProposal proposal, ProposalContext context, Long bestPracticeTemplateId) {
        ProposalGenerationRequest request = new ProposalGenerationRequest();

        request.setTranscript(context.getTranscript());
        request.setNotes(context.getNotes());
        request.setSummary(context.getSummary());
        request.setAdditionalContext(context.getAdditionalContext());

        request.setClientName(proposal.getClientName());
        if (proposal.getIndustry() != null) {
            request.setIndustry(proposal.getIndustry().getLabel());
        }
        if (proposal.getServiceType() != null) {
            request.setServiceType(proposal.getServiceType().getLabel());
        }

        // Include best practice template if specified
        if (bestPracticeTemplateId != null) {
            CommercialProposal template = proposalService.getProposalById(bestPracticeTemplateId);
            if (template != null) {
                String templateContent = formatTemplateForPrompt(template);
                request.setBestPracticeTemplate(templateContent);
            }
        }

        return request;
    }

    private String formatTemplateForPrompt(CommercialProposal template) {
        StringBuilder sb = new StringBuilder();
        sb.append("CLIENT: ").append(template.getClientName()).append("\n");
        sb.append("INDUSTRY: ").append(template.getIndustry()).append("\n");
        sb.append("SERVICE: ").append(template.getServiceType()).append("\n");
        sb.append("\n");
        sb.append("SALUTATION:\n").append(template.getSalutation()).append("\n\n");
        sb.append("INTRODUCTION:\n").append(template.getIntroductionParagraph()).append("\n\n");
        sb.append("TASK DESCRIPTION:\n").append(template.getTaskDescription()).append("\n\n");

        if (!template.getStages().isEmpty()) {
            sb.append("STAGES:\n");
            for (ProposalStage stage : template.getStages()) {
                sb.append("- ").append(stage.getTitle()).append(": ").append(stage.getContent()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("CONCLUSION:\n").append(template.getConclusion()).append("\n");

        return sb.toString();
    }

    private int updateProposalSections(CommercialProposal proposal, ProposalGenerationResponse response) {
        int sectionsUpdated = 0;

        if (response.getSalutation() != null && !response.getSalutation().isEmpty()) {
            proposal.setSalutation(response.getSalutation());
            sectionsUpdated++;
        }

        if (response.getIntroductionParagraph() != null && !response.getIntroductionParagraph().isEmpty()) {
            proposal.setIntroductionParagraph(response.getIntroductionParagraph());
            sectionsUpdated++;
        }

        if (response.getTaskDescription() != null && !response.getTaskDescription().isEmpty()) {
            proposal.setTaskDescription(response.getTaskDescription());
            sectionsUpdated++;
        }

        if (response.getTransitionPhrase() != null && !response.getTransitionPhrase().isEmpty()) {
            proposal.setTransitionPhrase(response.getTransitionPhrase());
            sectionsUpdated++;
        }

        if (response.getTimeline() != null && !response.getTimeline().isEmpty()) {
            proposal.setTimeline(response.getTimeline());
            sectionsUpdated++;
        }

        if (response.getCost() != null && !response.getCost().isEmpty()) {
            proposal.setCost(response.getCost());
            sectionsUpdated++;
        }

        if (response.getPaymentConditions() != null && !response.getPaymentConditions().isEmpty()) {
            proposal.setPaymentConditions(response.getPaymentConditions());
            sectionsUpdated++;
        }

        if (response.getAdditionalConditions() != null && !response.getAdditionalConditions().isEmpty()) {
            proposal.setAdditionalConditions(response.getAdditionalConditions());
            sectionsUpdated++;
        }

        if (response.getConclusion() != null && !response.getConclusion().isEmpty()) {
            proposal.setConclusion(response.getConclusion());
            sectionsUpdated++;
        }

        // Update stages
        if (response.getStages() != null && !response.getStages().isEmpty()) {
            proposal.getStages().clear();
            for (ProposalGenerationResponse.StageData stageData : response.getStages()) {
                ProposalStage stage = new ProposalStage(
                        proposal.getStages().size() + 1,
                        stageData.getTitle(),
                        stageData.getSubtitle(),
                        stageData.getContent()
                );
                stage.setProposal(proposal);
                proposal.getStages().add(stage);
            }
            sectionsUpdated++;
        }

        return sectionsUpdated;
    }

    public ProposalContext getOrCreateContext(Long proposalId) {
        return contextRepository.findByProposalId(proposalId)
                .orElseGet(() -> {
                    CommercialProposal proposal = proposalService.getProposalById(proposalId);
                    if (proposal == null) {
                        throw new IllegalArgumentException("Proposal not found: " + proposalId);
                    }
                    ProposalContext context = new ProposalContext();
                    context.setProposal(proposal);
                    return contextRepository.save(context);
                });
    }

    @Transactional
    public void saveContext(Long proposalId, ProposalContext context) {
        ProposalContext existing = getOrCreateContext(proposalId);
        existing.setTranscript(context.getTranscript());
        existing.setNotes(context.getNotes());
        existing.setSummary(context.getSummary());
        existing.setAdditionalContext(context.getAdditionalContext());
        contextRepository.save(existing);
    }

    public ProposalContext getContext(Long proposalId) {
        return contextRepository.findByProposalId(proposalId).orElse(null);
    }

    public static class GenerationResult {
        private final boolean success;
        private final String message;
        private final int sectionsUpdated;
        private final int tokensUsed;

        public GenerationResult(boolean success, String message, int sectionsUpdated, int tokensUsed) {
            this.success = success;
            this.message = message;
            this.sectionsUpdated = sectionsUpdated;
            this.tokensUsed = tokensUsed;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public int getSectionsUpdated() {
            return sectionsUpdated;
        }

        public int getTokensUsed() {
            return tokensUsed;
        }
    }
}

package com.proposal.service.ai;

import com.proposal.service.ai.dto.ProposalGenerationRequest;
import com.proposal.service.ai.dto.ProposalGenerationResponse;
import com.proposal.service.ai.exception.AIException;

public interface AIProvider {
    ProposalGenerationResponse generateProposalDraft(ProposalGenerationRequest request) throws AIException;

    String getProviderName();

    boolean isConfigured();
}

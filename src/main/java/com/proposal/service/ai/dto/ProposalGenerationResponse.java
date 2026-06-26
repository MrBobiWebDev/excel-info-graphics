package com.proposal.service.ai.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProposalGenerationResponse {
    private String salutation;
    private String introductionParagraph;
    private String taskDescription;
    private String transitionPhrase;
    private List<StageData> stages;
    private String timeline;
    private String cost;
    private String paymentConditions;
    private String additionalConditions;
    private String conclusion;
    private int promptTokens;
    private int completionTokens;
    private int totalTokens;

    public static class StageData {
        private String title;
        private String subtitle;
        private String content;

        public StageData() {
        }

        public StageData(String title, String subtitle, String content) {
            this.title = title;
            this.subtitle = subtitle;
            this.content = content;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public void setSubtitle(String subtitle) {
            this.subtitle = subtitle;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    public ProposalGenerationResponse() {
    }

    public String getSalutation() {
        return salutation;
    }

    public void setSalutation(String salutation) {
        this.salutation = salutation;
    }

    public String getIntroductionParagraph() {
        return introductionParagraph;
    }

    public void setIntroductionParagraph(String introductionParagraph) {
        this.introductionParagraph = introductionParagraph;
    }

    public String getTaskDescription() {
        return taskDescription;
    }

    public void setTaskDescription(String taskDescription) {
        this.taskDescription = taskDescription;
    }

    public String getTransitionPhrase() {
        return transitionPhrase;
    }

    public void setTransitionPhrase(String transitionPhrase) {
        this.transitionPhrase = transitionPhrase;
    }

    public List<StageData> getStages() {
        return stages;
    }

    public void setStages(List<StageData> stages) {
        this.stages = stages;
    }

    public String getTimeline() {
        return timeline;
    }

    public void setTimeline(String timeline) {
        this.timeline = timeline;
    }

    public String getCost() {
        return cost;
    }

    public void setCost(String cost) {
        this.cost = cost;
    }

    public String getPaymentConditions() {
        return paymentConditions;
    }

    public void setPaymentConditions(String paymentConditions) {
        this.paymentConditions = paymentConditions;
    }

    public String getAdditionalConditions() {
        return additionalConditions;
    }

    public void setAdditionalConditions(String additionalConditions) {
        this.additionalConditions = additionalConditions;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public int getPromptTokens() {
        return promptTokens;
    }

    public void setPromptTokens(int promptTokens) {
        this.promptTokens = promptTokens;
    }

    public int getCompletionTokens() {
        return completionTokens;
    }

    public void setCompletionTokens(int completionTokens) {
        this.completionTokens = completionTokens;
    }

    public int getTotalTokens() {
        return totalTokens;
    }

    public void setTotalTokens(int totalTokens) {
        this.totalTokens = totalTokens;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("salutation", salutation);
        map.put("introductionParagraph", introductionParagraph);
        map.put("taskDescription", taskDescription);
        map.put("transitionPhrase", transitionPhrase);
        map.put("stages", stages);
        map.put("timeline", timeline);
        map.put("cost", cost);
        map.put("paymentConditions", paymentConditions);
        map.put("additionalConditions", additionalConditions);
        map.put("conclusion", conclusion);
        return map;
    }
}

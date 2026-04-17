package com.example.txdxsecurewifi.onboarding.model;

public class ProvisioningStep {

    private final String title;
    private final String description;
    private ProvisioningStepState state;

    public ProvisioningStep(String title, String description, ProvisioningStepState state) {
        this.title = title;
        this.description = description;
        this.state = state;
    }

    public ProvisioningStep(ProvisioningStep other) {
        this.title = other.title;
        this.description = other.description;
        this.state = other.state;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProvisioningStepState getState() {
        return state;
    }

    public void setState(ProvisioningStepState state) {
        this.state = state;
    }
}

package com.example.txdxsecurewifi.onboarding.ui;

import com.example.txdxsecurewifi.onboarding.model.AccessMethod;
import com.example.txdxsecurewifi.onboarding.model.MockNetworkConfig;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStep;

import java.util.ArrayList;
import java.util.List;

public class OnboardingUiState {

    private OnboardingScreen screen;
    private AccessMethod selectedMethod;
    private MockNetworkConfig networkConfig;
    private List<ProvisioningStep> provisioningSteps;
    private int provisioningProgress;
    private String statusMessage;
    private boolean provisioningInProgress;

    public OnboardingUiState() {
        screen = OnboardingScreen.SPLASH;
        provisioningSteps = new ArrayList<>();
        statusMessage = "";
    }

    public OnboardingUiState(OnboardingUiState other) {
        this.screen = other.screen;
        this.selectedMethod = other.selectedMethod;
        this.networkConfig = other.networkConfig;
        this.provisioningSteps = new ArrayList<>();
        for (ProvisioningStep step : other.provisioningSteps) {
            this.provisioningSteps.add(new ProvisioningStep(step));
        }
        this.provisioningProgress = other.provisioningProgress;
        this.statusMessage = other.statusMessage;
        this.provisioningInProgress = other.provisioningInProgress;
    }

    public static OnboardingUiState initial() {
        return new OnboardingUiState();
    }

    public OnboardingScreen getScreen() {
        return screen;
    }

    public void setScreen(OnboardingScreen screen) {
        this.screen = screen;
    }

    public AccessMethod getSelectedMethod() {
        return selectedMethod;
    }

    public void setSelectedMethod(AccessMethod selectedMethod) {
        this.selectedMethod = selectedMethod;
    }

    public MockNetworkConfig getNetworkConfig() {
        return networkConfig;
    }

    public void setNetworkConfig(MockNetworkConfig networkConfig) {
        this.networkConfig = networkConfig;
    }

    public List<ProvisioningStep> getProvisioningSteps() {
        return provisioningSteps;
    }

    public void setProvisioningSteps(List<ProvisioningStep> provisioningSteps) {
        this.provisioningSteps = provisioningSteps;
    }

    public int getProvisioningProgress() {
        return provisioningProgress;
    }

    public void setProvisioningProgress(int provisioningProgress) {
        this.provisioningProgress = provisioningProgress;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public boolean isProvisioningInProgress() {
        return provisioningInProgress;
    }

    public void setProvisioningInProgress(boolean provisioningInProgress) {
        this.provisioningInProgress = provisioningInProgress;
    }
}

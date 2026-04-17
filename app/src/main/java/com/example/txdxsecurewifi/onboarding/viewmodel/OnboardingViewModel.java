package com.example.txdxsecurewifi.onboarding.viewmodel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.txdxsecurewifi.onboarding.data.OnboardingRepository;
import com.example.txdxsecurewifi.onboarding.model.AccessMethod;
import com.example.txdxsecurewifi.onboarding.model.MockNetworkConfig;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStep;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStepState;
import com.example.txdxsecurewifi.onboarding.ui.OnboardingScreen;
import com.example.txdxsecurewifi.onboarding.ui.OnboardingUiState;

import java.util.ArrayList;
import java.util.List;

public class OnboardingViewModel extends ViewModel {

    private final OnboardingRepository repository;
    private final MutableLiveData<OnboardingUiState> uiState = new MutableLiveData<>(OnboardingUiState.initial());
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int currentProvisioningIndex = -1;

    public OnboardingViewModel(OnboardingRepository repository) {
        this.repository = repository;
    }

    public LiveData<OnboardingUiState> getUiState() {
        return uiState;
    }

    public void completeSplash() {
        OnboardingUiState state = new OnboardingUiState(requireState());
        state.setScreen(OnboardingScreen.WELCOME);
        uiState.setValue(state);
    }

    public void continueFromWelcome() {
        OnboardingUiState state = new OnboardingUiState(requireState());
        state.setScreen(OnboardingScreen.ACCESS_METHODS);
        uiState.setValue(state);
    }

    public void resolveWithQr() {
        pushSummary(repository.resolveFromQr(), AccessMethod.QR);
    }

    public void resolveWithMicrosoft(String email) {
        pushSummary(repository.resolveFromMicrosoft(email), AccessMethod.MICROSOFT);
    }

    public void resolveWithCompanyCode(String code) {
        pushSummary(repository.resolveFromCompanyCode(code), AccessMethod.COMPANY_CODE);
    }

    public void resolveWithEmail(String email) {
        pushSummary(repository.resolveFromEmail(email), AccessMethod.CORPORATE_EMAIL);
    }

    public void changeAccessMethod() {
        cancelProvisioning();
        OnboardingUiState state = new OnboardingUiState(requireState());
        state.setScreen(OnboardingScreen.ACCESS_METHODS);
        state.setProvisioningInProgress(false);
        state.setStatusMessage("");
        uiState.setValue(state);
    }

    public void startProvisioning() {
        cancelProvisioning();

        OnboardingUiState current = requireState();
        MockNetworkConfig config = current.getNetworkConfig();
        if (config == null) {
            return;
        }

        List<ProvisioningStep> steps = repository.buildProvisioningPlan(config);
        if (!steps.isEmpty()) {
            steps.get(0).setState(ProvisioningStepState.ACTIVE);
        }

        OnboardingUiState state = new OnboardingUiState(current);
        state.setScreen(OnboardingScreen.PROVISIONING);
        state.setProvisioningSteps(steps);
        state.setProvisioningProgress(12);
        state.setProvisioningInProgress(true);
        state.setStatusMessage("Preparando " + config.getCompanyName());
        uiState.setValue(state);

        currentProvisioningIndex = 0;
        handler.postDelayed(this::advanceProvisioning, 900L);
    }

    public void restartDemo() {
        cancelProvisioning();
        OnboardingUiState state = new OnboardingUiState(requireState());
        state.setScreen(OnboardingScreen.WELCOME);
        state.setNetworkConfig(null);
        state.setSelectedMethod(null);
        state.setProvisioningSteps(new ArrayList<>());
        state.setProvisioningProgress(0);
        state.setProvisioningInProgress(false);
        state.setStatusMessage("");
        uiState.setValue(state);
    }

    public boolean navigateBack() {
        OnboardingUiState state = requireState();
        switch (state.getScreen()) {
            case ACCESS_METHODS:
                restartDemo();
                return true;
            case CONFIG_SUMMARY:
                changeAccessMethod();
                return true;
            case PROVISIONING:
                changeAccessMethod();
                return true;
            case SUCCESS:
                changeAccessMethod();
                return true;
            case SPLASH:
                return false;
            case WELCOME:
            default:
                return false;
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        cancelProvisioning();
    }

    private void pushSummary(MockNetworkConfig config, AccessMethod method) {
        cancelProvisioning();

        OnboardingUiState state = new OnboardingUiState(requireState());
        state.setSelectedMethod(method);
        state.setNetworkConfig(config);
        state.setProvisioningProgress(0);
        state.setProvisioningSteps(new ArrayList<>());
        state.setProvisioningInProgress(false);
        state.setStatusMessage(config.getCompanyName());
        state.setScreen(OnboardingScreen.CONFIG_SUMMARY);
        uiState.setValue(state);
    }

    private void advanceProvisioning() {
        OnboardingUiState current = requireState();
        List<ProvisioningStep> steps = copySteps(current.getProvisioningSteps());
        if (steps.isEmpty() || currentProvisioningIndex < 0) {
            return;
        }

        if (currentProvisioningIndex < steps.size()) {
            steps.get(currentProvisioningIndex).setState(ProvisioningStepState.COMPLETE);
        }

        currentProvisioningIndex++;

        if (currentProvisioningIndex < steps.size()) {
            steps.get(currentProvisioningIndex).setState(ProvisioningStepState.ACTIVE);
            OnboardingUiState next = new OnboardingUiState(current);
            next.setProvisioningSteps(steps);
            next.setProvisioningProgress(Math.min(92, 12 + (currentProvisioningIndex * 16)));
            next.setStatusMessage(steps.get(currentProvisioningIndex).getTitle());
            next.setProvisioningInProgress(true);
            uiState.setValue(next);
            handler.postDelayed(this::advanceProvisioning, 850L);
            return;
        }

        OnboardingUiState finished = new OnboardingUiState(current);
        finished.setProvisioningSteps(steps);
        finished.setProvisioningProgress(100);
        finished.setProvisioningInProgress(false);
        finished.setStatusMessage("Listo");
        finished.setScreen(OnboardingScreen.SUCCESS);
        uiState.setValue(finished);
    }

    private List<ProvisioningStep> copySteps(List<ProvisioningStep> source) {
        List<ProvisioningStep> copy = new ArrayList<>();
        for (ProvisioningStep step : source) {
            copy.add(new ProvisioningStep(step));
        }
        return copy;
    }

    private void cancelProvisioning() {
        handler.removeCallbacksAndMessages(null);
        currentProvisioningIndex = -1;
    }

    private OnboardingUiState requireState() {
        OnboardingUiState state = uiState.getValue();
        return state == null ? OnboardingUiState.initial() : state;
    }
}

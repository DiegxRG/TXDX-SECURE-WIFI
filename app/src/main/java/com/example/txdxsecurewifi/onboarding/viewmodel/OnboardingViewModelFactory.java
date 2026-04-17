package com.example.txdxsecurewifi.onboarding.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.txdxsecurewifi.onboarding.data.OnboardingRepository;

public class OnboardingViewModelFactory implements ViewModelProvider.Factory {

    private final OnboardingRepository repository;

    public OnboardingViewModelFactory(OnboardingRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(OnboardingViewModel.class)) {
            return (T) new OnboardingViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}

package com.example.txdxsecurewifi.onboarding.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.txdxsecurewifi.R;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModel;

public class SuccessFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_success, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OnboardingViewModel viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        TextView companyValue = view.findViewById(R.id.textSuccessCompany);
        TextView networkValue = view.findViewById(R.id.textSuccessNetwork);
        TextView domainValue = view.findViewById(R.id.textSuccessDomain);

        viewModel.getUiState().observe(getViewLifecycleOwner(), uiState -> {
            if (uiState == null || uiState.getNetworkConfig() == null) {
                return;
            }

            companyValue.setText(uiState.getNetworkConfig().getCompanyName());
            networkValue.setText(uiState.getNetworkConfig().getSsid());
            domainValue.setText(uiState.getNetworkConfig().getDomainSuffix());
        });

        view.findViewById(R.id.buttonRestartDemo).setOnClickListener(v -> viewModel.restartDemo());
        view.findViewById(R.id.buttonTryAnotherMethod).setOnClickListener(v -> viewModel.changeAccessMethod());
    }
}

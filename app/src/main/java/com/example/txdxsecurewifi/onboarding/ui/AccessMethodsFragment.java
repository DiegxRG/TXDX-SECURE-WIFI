package com.example.txdxsecurewifi.onboarding.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.txdxsecurewifi.R;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class AccessMethodsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_access_methods, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OnboardingViewModel viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        TextInputEditText microsoftAccountInput = view.findViewById(R.id.inputMicrosoftAccount);
        TextInputEditText companyCodeInput = view.findViewById(R.id.inputCompanyCode);

        microsoftAccountInput.setText("diego@aenza.com");
        companyCodeInput.setText("AENZA");

        view.findViewById(R.id.buttonUseMicrosoft).setOnClickListener(v ->
                viewModel.resolveWithMicrosoft(String.valueOf(microsoftAccountInput.getText()))
        );
        view.findViewById(R.id.buttonUseQr).setOnClickListener(v -> viewModel.resolveWithQr());
        view.findViewById(R.id.buttonUseCompanyCode).setOnClickListener(v ->
                viewModel.resolveWithCompanyCode(String.valueOf(companyCodeInput.getText()))
        );
        view.findViewById(R.id.buttonBackFromMethods).setOnClickListener(v -> viewModel.restartDemo());
    }
}

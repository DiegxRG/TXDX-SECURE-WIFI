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
import com.example.txdxsecurewifi.onboarding.model.MockNetworkConfig;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModel;

public class ConfigSummaryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_config_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OnboardingViewModel viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        TextView resolverValue = view.findViewById(R.id.valueResolver);
        TextView methodValue = view.findViewById(R.id.valueMethod);
        TextView companyValue = view.findViewById(R.id.valueCompany);
        TextView ssidValue = view.findViewById(R.id.valueSsid);
        TextView eapValue = view.findViewById(R.id.valueEap);
        TextView domainValue = view.findViewById(R.id.valueDomain);
        TextView certificateValue = view.findViewById(R.id.valueCertificate);
        TextView tlsValue = view.findViewById(R.id.valueTls);
        TextView identityValue = view.findViewById(R.id.valueIdentity);
        TextView supportValue = view.findViewById(R.id.valueSupport);

        viewModel.getUiState().observe(getViewLifecycleOwner(), uiState -> {
            if (uiState == null || uiState.getNetworkConfig() == null || uiState.getSelectedMethod() == null) {
                return;
            }

            MockNetworkConfig config = uiState.getNetworkConfig();
            resolverValue.setText(config.getResolverDetail());
            methodValue.setText(uiState.getSelectedMethod().getLabel());
            companyValue.setText(config.getCompanyName());
            ssidValue.setText(config.getSsid());
            eapValue.setText(config.getEapMethod());
            domainValue.setText(config.getDomainSuffix());
            certificateValue.setText(config.getCertificateAuthority());
            tlsValue.setText(config.getTlsVersion());
            identityValue.setText(config.getIdentityHint());
            supportValue.setText(config.getSupportHint());
        });

        view.findViewById(R.id.buttonStartProvisioning).setOnClickListener(v -> viewModel.startProvisioning());
        view.findViewById(R.id.buttonChangeMethod).setOnClickListener(v -> viewModel.changeAccessMethod());
        view.findViewById(R.id.buttonBackFromSummary).setOnClickListener(v -> viewModel.changeAccessMethod());
    }
}

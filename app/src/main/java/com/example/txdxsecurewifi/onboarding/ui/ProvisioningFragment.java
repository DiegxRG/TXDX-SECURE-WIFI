package com.example.txdxsecurewifi.onboarding.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.txdxsecurewifi.R;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStep;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStepState;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModel;

public class ProvisioningFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_provisioning, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        OnboardingViewModel viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        ProgressBar progressBar = view.findViewById(R.id.provisioningProgressBar);
        TextView progressValue = view.findViewById(R.id.textProvisioningProgress);
        TextView statusValue = view.findViewById(R.id.textProvisioningStatus);
        LinearLayout stepsContainer = view.findViewById(R.id.stepsContainer);

        viewModel.getUiState().observe(getViewLifecycleOwner(), uiState -> {
            if (uiState == null) {
                return;
            }

            progressBar.setProgress(uiState.getProvisioningProgress());
            progressValue.setText(uiState.getProvisioningProgress() + "%");
            statusValue.setText(uiState.getStatusMessage());
            renderSteps(stepsContainer, uiState);
        });
    }

    private void renderSteps(LinearLayout container, OnboardingUiState uiState) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(container.getContext());

        for (ProvisioningStep step : uiState.getProvisioningSteps()) {
            View itemView = inflater.inflate(R.layout.item_provisioning_step, container, false);
            View statusIndicator = itemView.findViewById(R.id.stepStatusIndicator);
            TextView title = itemView.findViewById(R.id.textStepTitle);
            TextView description = itemView.findViewById(R.id.textStepDescription);

            title.setText(step.getTitle());
            description.setText(step.getDescription());

            int backgroundRes;
            int indicatorColor;
            if (step.getState() == ProvisioningStepState.COMPLETE) {
                backgroundRes = R.drawable.bg_step_complete;
                indicatorColor = R.color.txdx_orange;
            } else if (step.getState() == ProvisioningStepState.ACTIVE) {
                backgroundRes = R.drawable.bg_step_active;
                indicatorColor = R.color.txdx_orange;
            } else {
                backgroundRes = R.drawable.bg_step_pending;
                indicatorColor = R.color.txdx_muted;
            }

            itemView.setBackgroundResource(backgroundRes);
            DrawableCompat.setTint(statusIndicator.getBackground(), ContextCompat.getColor(requireContext(), indicatorColor));
            container.addView(itemView);
        }
    }
}

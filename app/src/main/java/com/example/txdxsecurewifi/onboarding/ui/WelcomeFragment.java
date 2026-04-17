package com.example.txdxsecurewifi.onboarding.ui;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.txdxsecurewifi.R;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WelcomeFragment extends Fragment {

    private static final long INTRO_DELAY_MS = 300L;
    private static final long STEP_DURATION_MS = 1200L;
    private static final long STEP_GAP_MS = 150L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final boolean[] completedStates = new boolean[4];
    private final List<ObjectAnimator> animators = new ArrayList<>();

    private SignalFlowView signalFlowView;
    private TextView statusMain;
    private TextView statusSub;
    private TextView stepLabel;
    private TextView stepNumber;
    private View progressFill;
    private MaterialButton buttonStart;
    private View scanline;
    private View scanlineContainer;

    private View[] nodeViews;
    private TextView[] nodeLabels;
    private TextView[] nodeTicks;
    private ImageView[] nodeIcons;
    private View[] stepPips;

    private OnboardingViewModel viewModel;
    private boolean readyToContinue = false;
    private int currentStep = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        signalFlowView = view.findViewById(R.id.signalFlowView);
        statusMain = view.findViewById(R.id.textStatusMain);
        statusSub = view.findViewById(R.id.textStatusSub);
        stepLabel = view.findViewById(R.id.textStepLabel);
        stepNumber = view.findViewById(R.id.textStepNumber);
        progressFill = view.findViewById(R.id.progressFill);
        buttonStart = view.findViewById(R.id.buttonStartDemo);
        scanline = view.findViewById(R.id.scanline);
        scanlineContainer = view.findViewById(R.id.homeViz);

        nodeViews = new View[]{
                view.findViewById(R.id.nodeCompany),
                view.findViewById(R.id.nodeConfig),
                view.findViewById(R.id.nodeCertificate),
                view.findViewById(R.id.nodeProfile)
        };
        nodeLabels = new TextView[]{
                view.findViewById(R.id.textNodeCompany),
                view.findViewById(R.id.textNodeConfig),
                view.findViewById(R.id.textNodeCertificate),
                view.findViewById(R.id.textNodeProfile)
        };
        nodeTicks = new TextView[]{
                view.findViewById(R.id.textNodeCompanyTick),
                view.findViewById(R.id.textNodeConfigTick),
                view.findViewById(R.id.textNodeCertificateTick),
                view.findViewById(R.id.textNodeProfileTick)
        };
        nodeIcons = new ImageView[]{
                view.findViewById(R.id.iconCompany),
                view.findViewById(R.id.iconConfig),
                view.findViewById(R.id.iconCertificate),
                view.findViewById(R.id.iconProfile)
        };
        stepPips = new View[]{
                view.findViewById(R.id.pip1),
                view.findViewById(R.id.pip2),
                view.findViewById(R.id.pip3),
                view.findViewById(R.id.pip4)
        };

        progressFill.setPivotX(0f);

        buttonStart.setOnClickListener(v -> {
            if (readyToContinue) {
                viewModel.continueFromWelcome();
            }
        });

        updateButtonState(false);
        startOrbAnimations(view);
        startNodeAnimations();
        startScanlineAnimation();
        resetSequence();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
        for (ObjectAnimator animator : animators) {
            animator.cancel();
        }
        animators.clear();
    }

    private void resetSequence() {
        handler.removeCallbacksAndMessages(null);
        Arrays.fill(completedStates, false);
        currentStep = 0;
        readyToContinue = false;

        updateStatus(
                getString(R.string.welcome_status_intro),
                getString(R.string.welcome_status_intro_sub),
                false
        );
        stepNumber.setText("1");
        stepLabel.setText(R.string.welcome_step_chip_1);
        updateProgress(0f, false);
        updateStepPips(-1);
        updateButtonState(false);
        updateNodeVisuals();
        signalFlowView.setSignalState(0, completedStates);

        handler.postDelayed(() -> showStep(0), INTRO_DELAY_MS);
    }

    private void showStep(int stepIndex) {
        currentStep = stepIndex;
        signalFlowView.setSignalState(stepIndex, completedStates);
        updateStepCopy(stepIndex);
        updateStatus(getMainText(stepIndex), getSubText(stepIndex), false);
        updateProgress((stepIndex + 1) / 4f, true);
        updateStepPips(stepIndex);
        updateNodeVisuals();

        handler.postDelayed(() -> completeStep(stepIndex), STEP_DURATION_MS);
    }

    private void completeStep(int stepIndex) {
        completedStates[stepIndex] = true;
        updateNodeVisuals();

        if (stepIndex >= completedStates.length - 1) {
            finishSequence();
            return;
        }

        signalFlowView.setSignalState(stepIndex + 1, completedStates);
        handler.postDelayed(() -> showStep(stepIndex + 1), STEP_GAP_MS);
    }

    private void finishSequence() {
        currentStep = completedStates.length - 1;
        signalFlowView.setCompletedState();
        stepNumber.setText("4");
        stepLabel.setText(R.string.welcome_step_complete);
        updateStepPips(completedStates.length);
        updateProgress(1f, true);
        updateStatus(
                getString(R.string.welcome_status_ready),
                getString(R.string.welcome_status_ready_sub),
                true
        );
        updateNodeVisuals();
        readyToContinue = true;
        updateButtonState(true);
    }

    private void updateStepCopy(int stepIndex) {
        stepNumber.setText(String.valueOf(stepIndex + 1));
        int[] labels = new int[]{
                R.string.welcome_step_chip_1,
                R.string.welcome_step_chip_2,
                R.string.welcome_step_chip_3,
                R.string.welcome_step_chip_4
        };
        stepLabel.setText(labels[stepIndex]);
    }

    private String getMainText(int stepIndex) {
        int[] labels = new int[]{
                R.string.welcome_status_company,
                R.string.welcome_status_config,
                R.string.welcome_status_certificate,
                R.string.welcome_status_profile
        };
        return getString(labels[stepIndex]);
    }

    private String getSubText(int stepIndex) {
        int[] labels = new int[]{
                R.string.welcome_status_company_sub,
                R.string.welcome_status_config_sub,
                R.string.welcome_status_certificate_sub,
                R.string.welcome_status_profile_sub
        };
        return getString(labels[stepIndex]);
    }

    private void updateStatus(String main, String sub, boolean completed) {
        statusMain.setText(main);
        statusSub.setText(sub);
        statusMain.setTextColor(ContextCompat.getColor(
                requireContext(),
                completed ? R.color.home_cyber_success : R.color.home_cyber_primary
        ));
    }

    private void updateProgress(float progress, boolean animated) {
        float bounded = Math.max(0f, Math.min(progress, 1f));
        if (animated) {
            progressFill.animate()
                    .scaleX(bounded)
                    .setDuration(700L)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
            return;
        }
        progressFill.setScaleX(bounded);
    }

    private void updateStepPips(int activeIndex) {
        for (int i = 0; i < stepPips.length; i++) {
            if (i < activeIndex) {
                stepPips[i].setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.home_cyber_success));
            } else if (i == activeIndex && activeIndex < stepPips.length) {
                stepPips[i].setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.home_cyber_cyan));
            } else {
                stepPips[i].setBackgroundColor(0x19FFFFFF);
            }
        }
    }

    private void updateButtonState(boolean ready) {
        buttonStart.setEnabled(ready);
        buttonStart.setBackgroundResource(ready ? R.drawable.bg_home_cta_ready : R.drawable.bg_home_cta_disabled);
        buttonStart.setText(ready ? R.string.welcome_cta_ready : R.string.welcome_cta_wait);
        buttonStart.setTextColor(ContextCompat.getColor(
                requireContext(),
                ready ? R.color.home_cyber_primary : R.color.home_cyber_secondary
        ));
    }

    private void updateNodeVisuals() {
        for (int i = 0; i < nodeViews.length; i++) {
            boolean isCompleted = completedStates[i];
            boolean isActive = !isCompleted && i == currentStep && !readyToContinue;

            int backgroundRes = isCompleted
                    ? R.drawable.bg_home_node_cyber_done
                    : isActive ? R.drawable.bg_home_node_cyber_active : R.drawable.bg_home_node_cyber_idle;

            int textColor = isCompleted
                    ? R.color.home_cyber_success
                    : isActive ? R.color.home_cyber_cyan : R.color.home_cyber_secondary;

            int iconColor = isCompleted
                    ? R.color.home_cyber_success
                    : isActive ? R.color.home_cyber_cyan : R.color.home_cyber_primary;

            nodeViews[i].setBackgroundResource(backgroundRes);
            nodeLabels[i].setTextColor(ContextCompat.getColor(requireContext(), textColor));
            nodeIcons[i].setColorFilter(ContextCompat.getColor(requireContext(), iconColor));
            nodeTicks[i].animate()
                    .alpha(isCompleted ? 1f : 0f)
                    .setDuration(220L)
                    .start();

            float scale = isActive ? 1.06f : 1f;
            nodeViews[i].animate()
                    .scaleX(scale)
                    .scaleY(scale)
                    .setDuration(260L)
                    .start();
        }
    }

    private void startOrbAnimations(View root) {
        startPulseRing(root.findViewById(R.id.pulseRingOne), 0L);
        startPulseRing(root.findViewById(R.id.pulseRingTwo), 900L);
        startPulseRing(root.findViewById(R.id.pulseRingThree), 1800L);
        startRotation(root.findViewById(R.id.rotRingInner), 0f, 360f, 2800L);
        startRotation(root.findViewById(R.id.rotRingOuter), 0f, -360f, 4200L);
        startRotation(root.findViewById(R.id.rotRingDashed), 0f, 360f, 7600L);
        startPulse(root.findViewById(R.id.coreShield), 0.98f, 1.04f, 2400L);
    }

    private void startNodeAnimations() {
        startFloating(nodeViews[0], 6f, 2800L);
        startFloating(nodeViews[1], 8f, 3100L);
        startFloating(nodeViews[2], 7f, 2900L);
        startFloating(nodeViews[3], 9f, 3200L);
    }

    private void startScanlineAnimation() {
        scanlineContainer.post(() -> {
            ObjectAnimator animator = ObjectAnimator.ofFloat(
                    scanline,
                    View.TRANSLATION_Y,
                    -24f,
                    scanlineContainer.getHeight() + 24f
            );
            animator.setDuration(7000L);
            animator.setRepeatCount(ObjectAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());
            animator.start();
            animators.add(animator);
        });
    }

    private void startPulseRing(View target, long delay) {
        target.setAlpha(0f);
        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(
                target,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 2.9f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 2.9f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 0.55f, 0f)
        );
        animator.setDuration(3000L);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setStartDelay(delay);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
        animators.add(animator);
    }

    private void startRotation(View target, float from, float to, long duration) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(target, View.ROTATION, from, to);
        animator.setDuration(duration);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.start();
        animators.add(animator);
    }

    private void startPulse(View target, float start, float end, long duration) {
        ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(
                target,
                PropertyValuesHolder.ofFloat(View.SCALE_X, start, end, start),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, start, end, start)
        );
        animator.setDuration(duration);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
        animators.add(animator);
    }

    private void startFloating(View target, float distance, long duration) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, 0f, -distance, 0f);
        animator.setDuration(duration);
        animator.setRepeatCount(ObjectAnimator.INFINITE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
        animators.add(animator);
    }
}

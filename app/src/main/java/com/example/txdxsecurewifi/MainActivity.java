package com.example.txdxsecurewifi;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.txdxsecurewifi.onboarding.data.MockOnboardingRepository;
import com.example.txdxsecurewifi.onboarding.ui.AccessMethodsFragment;
import com.example.txdxsecurewifi.onboarding.ui.ConfigSummaryFragment;
import com.example.txdxsecurewifi.onboarding.ui.OnboardingScreen;
import com.example.txdxsecurewifi.onboarding.ui.ProvisioningFragment;
import com.example.txdxsecurewifi.onboarding.ui.SplashFragment;
import com.example.txdxsecurewifi.onboarding.ui.SuccessFragment;
import com.example.txdxsecurewifi.onboarding.ui.WelcomeFragment;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModel;
import com.example.txdxsecurewifi.onboarding.viewmodel.OnboardingViewModelFactory;

public class MainActivity extends AppCompatActivity {

    private OnboardingViewModel onboardingViewModel;
    private OnboardingScreen currentScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        applyWindowInsets();

        onboardingViewModel = new ViewModelProvider(
                this,
                new OnboardingViewModelFactory(new MockOnboardingRepository())
        ).get(OnboardingViewModel.class);

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!onboardingViewModel.navigateBack()) {
                    finish();
                }
            }
        });

        onboardingViewModel.getUiState().observe(this, uiState -> {
            if (uiState == null) {
                return;
            }
            if (currentScreen != uiState.getScreen()) {
                currentScreen = uiState.getScreen();
                renderScreen(currentScreen);
            }
        });

        if (savedInstanceState == null) {
            renderScreen(OnboardingScreen.SPLASH);
        }
    }

    private void renderScreen(@NonNull OnboardingScreen screen) {
        applyScreenChrome(screen);

        Fragment fragment;
        switch (screen) {
            case SPLASH:
                fragment = new SplashFragment();
                break;
            case ACCESS_METHODS:
                fragment = new AccessMethodsFragment();
                break;
            case CONFIG_SUMMARY:
                fragment = new ConfigSummaryFragment();
                break;
            case PROVISIONING:
                fragment = new ProvisioningFragment();
                break;
            case SUCCESS:
                fragment = new SuccessFragment();
                break;
            case WELCOME:
            default:
                fragment = new WelcomeFragment();
                break;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void applyScreenChrome(@NonNull OnboardingScreen screen) {
        View mainRoot = findViewById(R.id.main);
        View fragmentContainer = findViewById(R.id.fragment_container);
        Window window = getWindow();

        int backgroundRes = R.drawable.bg_home_cyber_gradient;
        boolean darkBars = false;

        mainRoot.setBackgroundResource(backgroundRes);
        fragmentContainer.setBackgroundResource(backgroundRes);

        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setStatusBarContrastEnforced(false);
        window.setNavigationBarContrastEnforced(false);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(darkBars);
            controller.setAppearanceLightNavigationBars(darkBars);
        }
    }

    private void applyWindowInsets() {
        View fragmentContainer = findViewById(R.id.fragment_container);
        ViewCompat.setOnApplyWindowInsetsListener(fragmentContainer, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });
    }
}

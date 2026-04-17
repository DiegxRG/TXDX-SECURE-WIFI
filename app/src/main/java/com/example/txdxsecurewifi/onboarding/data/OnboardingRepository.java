package com.example.txdxsecurewifi.onboarding.data;

import com.example.txdxsecurewifi.onboarding.model.MockNetworkConfig;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStep;

import java.util.List;

public interface OnboardingRepository {
    MockNetworkConfig resolveFromMicrosoft(String accountEmail);

    MockNetworkConfig resolveFromQr();

    MockNetworkConfig resolveFromCompanyCode(String companyCode);

    MockNetworkConfig resolveFromEmail(String corporateEmail);

    List<ProvisioningStep> buildProvisioningPlan(MockNetworkConfig config);
}

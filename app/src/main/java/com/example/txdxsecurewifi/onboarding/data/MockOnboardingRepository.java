package com.example.txdxsecurewifi.onboarding.data;

import com.example.txdxsecurewifi.onboarding.model.MockNetworkConfig;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStep;
import com.example.txdxsecurewifi.onboarding.model.ProvisioningStepState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MockOnboardingRepository implements OnboardingRepository {

    @Override
    public MockNetworkConfig resolveFromMicrosoft(String accountEmail) {
        String email = accountEmail == null ? "" : accountEmail.trim().toLowerCase(Locale.US);
        if (email.endsWith("@nexa.pe")) {
            return buildNexaConfig("Tenant Microsoft validado: nexa.pe");
        }
        if (email.endsWith("@andescorp.com")) {
            return buildAndesConfig("Tenant Microsoft validado: andescorp.com");
        }
        return buildAenzaConfig("Tenant Microsoft validado: aenza.com");
    }

    @Override
    public MockNetworkConfig resolveFromQr() {
        return buildAenzaConfig("QR seguro emitido por TI");
    }

    @Override
    public MockNetworkConfig resolveFromCompanyCode(String companyCode) {
        String sanitized = companyCode == null ? "" : companyCode.trim().toUpperCase(Locale.US);
        if (sanitized.contains("NEX")) {
            return buildNexaConfig("Codigo " + sanitized);
        }
        if (sanitized.contains("AND")) {
            return buildAndesConfig("Codigo " + sanitized);
        }
        return buildAenzaConfig("Codigo " + (sanitized.isEmpty() ? "AENZA" : sanitized));
    }

    @Override
    public MockNetworkConfig resolveFromEmail(String corporateEmail) {
        String email = corporateEmail == null ? "" : corporateEmail.trim().toLowerCase(Locale.US);
        if (email.endsWith("@nexa.pe")) {
            return buildNexaConfig("Dominio detectado: nexa.pe");
        }
        if (email.endsWith("@andescorp.com")) {
            return buildAndesConfig("Dominio detectado: andescorp.com");
        }
        return buildAenzaConfig("Dominio detectado: aenza.com");
    }

    @Override
    public List<ProvisioningStep> buildProvisioningPlan(MockNetworkConfig config) {
        List<ProvisioningStep> steps = new ArrayList<>();
        steps.add(new ProvisioningStep(
                "Validar tenant y politica",
                "Comprobando tenant y reglas del perfil.",
                ProvisioningStepState.PENDING
        ));
        steps.add(new ProvisioningStep(
                "Descargar perfil seguro",
                "Recibiendo configuracion desde backend.",
                ProvisioningStepState.PENDING
        ));
        steps.add(new ProvisioningStep(
                "Verificar CA-ROOT",
                "Validando certificado de confianza.",
                ProvisioningStepState.PENDING
        ));
        steps.add(new ProvisioningStep(
                "Preparar KeyChain",
                "Preparando instalacion del certificado.",
                ProvisioningStepState.PENDING
        ));
        steps.add(new ProvisioningStep(
                "Configurar WiFi 802.1X",
                "Aplicando perfil " + config.getEapMethod() + ".",
                ProvisioningStepState.PENDING
        ));
        steps.add(new ProvisioningStep(
                "Listo para autenticacion",
                "Dejando todo listo para el acceso.",
                ProvisioningStepState.PENDING
        ));
        return steps;
    }

    private MockNetworkConfig buildAenzaConfig(String resolverDetail) {
        return new MockNetworkConfig(
                "AENZA",
                resolverDetail,
                "CorpWiFi",
                "EAP-TTLS",
                "PAP",
                "eap.meraki.com",
                "AENZA-Root-2026",
                "TLS 1.2",
                "usuario@aenza.com",
                "Mesa de ayuda corporativa"
        );
    }

    private MockNetworkConfig buildNexaConfig(String resolverDetail) {
        return new MockNetworkConfig(
                "Nexa Mining",
                resolverDetail,
                "Nexa-Secure",
                "EAP-TTLS",
                "MSCHAPV2",
                "radius.nexa.pe",
                "Nexa-Corp-Root",
                "TLS 1.3",
                "usuario@nexa.pe",
                "Soporte identidad y conectividad"
        );
    }

    private MockNetworkConfig buildAndesConfig(String resolverDetail) {
        return new MockNetworkConfig(
                "Andes Corp",
                resolverDetail,
                "Andes-Enterprise",
                "EAP-TLS",
                "N/A",
                "wifi.andescorp.com",
                "Andes-Device-CA",
                "TLS 1.3",
                "certificado administrado",
                "Equipo de movilidad empresarial"
        );
    }
}

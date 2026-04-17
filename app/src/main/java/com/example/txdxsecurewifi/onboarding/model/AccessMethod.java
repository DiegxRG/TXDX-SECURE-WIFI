package com.example.txdxsecurewifi.onboarding.model;

public enum AccessMethod {
    MICROSOFT("Microsoft / Entra ID"),
    QR("QR corporativo"),
    COMPANY_CODE("Codigo de empresa"),
    CORPORATE_EMAIL("Correo corporativo");

    private final String label;

    AccessMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}

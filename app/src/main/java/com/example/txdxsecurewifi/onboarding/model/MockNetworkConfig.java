package com.example.txdxsecurewifi.onboarding.model;

public class MockNetworkConfig {

    private final String companyName;
    private final String resolverDetail;
    private final String ssid;
    private final String eapMethod;
    private final String phase2Method;
    private final String domainSuffix;
    private final String certificateAuthority;
    private final String tlsVersion;
    private final String identityHint;
    private final String supportHint;

    public MockNetworkConfig(
            String companyName,
            String resolverDetail,
            String ssid,
            String eapMethod,
            String phase2Method,
            String domainSuffix,
            String certificateAuthority,
            String tlsVersion,
            String identityHint,
            String supportHint
    ) {
        this.companyName = companyName;
        this.resolverDetail = resolverDetail;
        this.ssid = ssid;
        this.eapMethod = eapMethod;
        this.phase2Method = phase2Method;
        this.domainSuffix = domainSuffix;
        this.certificateAuthority = certificateAuthority;
        this.tlsVersion = tlsVersion;
        this.identityHint = identityHint;
        this.supportHint = supportHint;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getResolverDetail() {
        return resolverDetail;
    }

    public String getSsid() {
        return ssid;
    }

    public String getEapMethod() {
        return eapMethod;
    }

    public String getPhase2Method() {
        return phase2Method;
    }

    public String getDomainSuffix() {
        return domainSuffix;
    }

    public String getCertificateAuthority() {
        return certificateAuthority;
    }

    public String getTlsVersion() {
        return tlsVersion;
    }

    public String getIdentityHint() {
        return identityHint;
    }

    public String getSupportHint() {
        return supportHint;
    }
}

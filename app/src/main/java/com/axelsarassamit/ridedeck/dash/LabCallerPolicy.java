package com.axelsarassamit.ridedeck.dash;

/** Lab entry requires both the exact package and its expected signer. */
final class LabCallerPolicy {
    static final String LAB_PACKAGE = "app.yamahalab";
    static final String LAB_CERT = "ce1eaec35ba8ba0a17505953ddb880c7ca87ce4ad63c88d8ded1c263ccb0d2df";

    static boolean isTrusted(String packageName, String certificate, boolean debugDash, String dashCertificate) {
        if (!LAB_PACKAGE.equals(packageName) || certificate == null || certificate.isEmpty()) return false;
        return LAB_CERT.equals(certificate) || (debugDash && certificate.equals(dashCertificate));
    }

    private LabCallerPolicy() { }
}

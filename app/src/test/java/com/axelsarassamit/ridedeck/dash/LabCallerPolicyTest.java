package com.axelsarassamit.ridedeck.dash;

import org.junit.Test;
import static org.junit.Assert.*;

public class LabCallerPolicyTest {
    @Test public void requiresPinnedLabPackageAndCertificate() {
        assertTrue(LabCallerPolicy.isTrusted("app.yamahalab", LabCallerPolicy.LAB_CERT, false, null));
        assertFalse(LabCallerPolicy.isTrusted("other.app", LabCallerPolicy.LAB_CERT, true, LabCallerPolicy.LAB_CERT));
        assertFalse(LabCallerPolicy.isTrusted("app.yamahalab", "wrong", false, null));
        assertFalse(LabCallerPolicy.isTrusted("app.yamahalab", null, false, null));
    }

    @Test public void debugDashMayTrustOnlyItsOwnMatchingLabDebugSigner() {
        assertTrue(LabCallerPolicy.isTrusted("app.yamahalab", "local-debug", true, "local-debug"));
        assertFalse(LabCallerPolicy.isTrusted("app.yamahalab", "other-debug", true, "local-debug"));
        assertFalse(LabCallerPolicy.isTrusted("app.yamahalab", "local-debug", false, "local-debug"));
    }
}

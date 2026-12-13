package com.axelsarassamit.ridedeck.dash;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.os.Build;
import java.security.MessageDigest;
import java.util.Locale;

/** Foreground handoff from the workshop app to Dash-owned camera and audio capture. */
public final class DashLabActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        RideAppearance.prepare(this);
        super.onCreate(state);
        if (!trustedLabCaller()) {
            finish();
            return;
        }
        launched = state != null && state.getBoolean("launched");
        if (launched) return;
        switch (getIntent().getAction() == null ? "" : getIntent().getAction()) {
            case "app.yamahalab.action.DASH_REVIEW":
                launch(new Intent(this, CalibrationActivity.class));
                break;
            case "app.yamahalab.action.DASH_AUDIO":
                launch(new Intent(this, AudioCheckActivity.class));
                break;
            case "app.yamahalab.action.DASH_SAMPLE":
                confirmSample();
                break;
            default:
                finish();
        }
    }

    private boolean trustedLabCaller() {
        String caller = getCallingPackage();
        if (caller == null) return false;
        try {
            String cert = certificate(caller);
            String own = BuildConfig.DEBUG ? certificate(getPackageName()) : null;
            return LabCallerPolicy.isTrusted(caller, cert, BuildConfig.DEBUG, own);
        } catch (Exception ignored) {
            return false;
        }
    }

    private String certificate(String packageName) throws Exception {
        PackageInfo info = getPackageManager().getPackageInfo(packageName, Build.VERSION.SDK_INT >= 28
                ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES);
        Signature[] signatures = Build.VERSION.SDK_INT >= 28
                ? (info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners()) : info.signatures;
        if (signatures == null || signatures.length != 1) return null;
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(signatures[0].toByteArray());
        StringBuilder hex = new StringBuilder();
        for (byte value : digest) hex.append(String.format(Locale.ROOT, "%02x", value & 255));
        return hex.toString();
    }

    private boolean launched;

    private void confirmSample() {
        String profile = getIntent().getStringExtra("profile");
        int seconds = getIntent().getIntExtra("seconds", 0);
        boolean hybrid = "hybrid_sample".equals(profile);
        if ((!hybrid && !"native_sample".equals(profile)) ||
                (seconds != 30 && seconds != 120 && seconds != 300)) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(hybrid ? "Record hybrid sample" : "Record native reference")
                .setMessage("Start while parked. Dash will stop this rear-camera sample after " + seconds +
                        " seconds. " + (hybrid ? "Native stabilization is disabled for this sample." :
                        "This sample uses your configured native stabilization."))
                .setNegativeButton("Cancel", (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish())
                .setPositiveButton("Start sample", (dialog, which) -> launch(new Intent(this, DashboardActivity.class)
                        .putExtra("sampleProfile", profile).putExtra("sampleSeconds", seconds)))
                .show();
    }

    private void launch(Intent intent) {
        launched = true;
        startActivityForResult(intent, 1);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("launched", launched);
        super.onSaveInstanceState(state);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 1) finish();
    }
}

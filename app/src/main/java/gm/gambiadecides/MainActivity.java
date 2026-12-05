package gm.gambiadecides;

import android.Manifest;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {
    // The Standard's public results feed (the same file their results page reads).
    static final String FEED =
            "https://standard.gm/wp-content/uploads/standard-elections/results.json";
    private static final int MAX_BYTES = 5 * 1024 * 1024;

    private WebView web;
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private static final int REQ_NOTIFY = 7;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("gd", MODE_PRIVATE);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // keeps the last results for offline start
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.addJavascriptInterface(new Bridge(), "Native");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if ("file".equals(u.getScheme())) return false;
                // Web links (e.g. The Standard's page) open in the phone's browser.
                startActivity(new Intent(Intent.ACTION_VIEW, u));
                return true;
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        if (prefs.getBoolean("notify", false)) ResultsWorker.schedule(this);
    }

    private boolean hasNotifyPermission() {
        return Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    private void setNotifyState(boolean on) {
        prefs.edit().putBoolean("notify", on).apply();
        if (on) ResultsWorker.schedule(this); else ResultsWorker.cancel(this);
        final String js = "window.onNotifyState&&window.onNotifyState(" + on + ")";
        runOnUiThread(() -> web.evaluateJavascript(js, null));
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_NOTIFY) {
            setNotifyState(results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED);
        }
    }

    /** Called from the page's JavaScript as Native.requestResults(). */
    private class Bridge {
        @JavascriptInterface
        public boolean notifyAvailable() { return true; }

        @JavascriptInterface
        public boolean notifyEnabled() { return prefs.getBoolean("notify", false) && hasNotifyPermission(); }

        @JavascriptInterface
        public void setNotify(boolean on) {
            if (on && !hasNotifyPermission()) {
                runOnUiThread(() -> requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFY));
                return;
            }
            setNotifyState(on);
        }

        @JavascriptInterface
        public void requestResults() {
            if (!busy.compareAndSet(false, true)) return;
            new Thread(() -> {
                String js;
                try {
                    String body = download(FEED + "?v=" + System.currentTimeMillis());
                    js = "window.onResults(" + JSONObject.quote(body) + ")";
                } catch (Exception e) {
                    String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                    js = "window.onResultsError(" + JSONObject.quote(msg) + ")";
                } finally {
                    busy.set(false);
                }
                final String call = js;
                runOnUiThread(() -> web.evaluateJavascript(call, null));
            }).start();
        }
    }

    static String download(String address) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(address).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setUseCaches(false);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("Cache-Control", "no-cache");
        c.setRequestProperty("User-Agent", "GambiaDecides/1.1 (Android)");
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new Exception("HTTP " + code);
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                    if (out.size() > MAX_BYTES) throw new Exception("feed too large");
                }
                return new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            c.disconnect();
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}

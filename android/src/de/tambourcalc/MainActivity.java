package de.tambourcalc;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import java.util.Locale;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    /** Sprachausgabe für die Web-App: window.AndroidTTS.speak(text, lang) / stop(); meldet das Ende über window.ttsDone(). */
    public class TtsBridge {
        @JavascriptInterface
        public void speak(final String text, final String lang) {
            runOnUiThread(() -> {
                if (!ttsReady) { done(); return; }
                Locale loc = Locale.forLanguageTag(lang == null ? "de-DE" : lang);
                if (tts.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE) tts.setLanguage(loc);
                String[] parts = text.split("\\n+|(?<=[^\\d][.!?])\\s+");
                tts.stop();
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    tts.speak(p.isEmpty() ? " " : p, i == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, i == parts.length - 1 ? "last" : "p" + i);
                }
            });
        }
        @JavascriptInterface
        public void stop() { runOnUiThread(() -> { if (tts != null) tts.stop(); }); }
    }
    private void done() { web.post(() -> web.evaluateJavascript("window.ttsDone&&window.ttsDone()", null)); }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                   WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
        w.setStatusBarColor(Color.parseColor("#161e27"));
        w.setNavigationBarColor(Color.parseColor("#161e27"));
        requestHighestRefreshRate(w);

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#1c2530"));
        web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);   // localStorage: Eingaben bleiben gespeichert
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);   // Vorlesen: Audio kommt nach dem Laden vom Server
        web.setWebViewClient(new WebViewClient() {
            // Links ins Internet (z. B. GitHub) im Browser öffnen statt die App zu ersetzen
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String sch = u.getScheme();
                if ("http".equals(sch) || "https".equals(sch)) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { /* kein Browser */ }
                    return true;
                }
                return false;
            }
        });
        web.setWebChromeClient(new WebChromeClient()); // für confirm()-Dialoge
        tts = new TextToSpeech(this, status -> ttsReady = status == TextToSpeech.SUCCESS);
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { }
            @Override public void onDone(String id) { if ("last".equals(id)) done(); }
            @Override public void onError(String id) { done(); }
            @Override public void onStop(String id, boolean interrupted) { if ("last".equals(id)) done(); }
        });
        web.addJavascriptInterface(new TtsBridge(), "AndroidTTS");
        setContentView(web);
        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("file:///android_asset/index.html");
    }

    /** Wählt den Display-Modus mit der höchsten Bildrate (z. B. 90/120 Hz) bei gleicher Auflösung. */
    private void requestHighestRefreshRate(Window w) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        Display d = getWindowManager().getDefaultDisplay();
        Display.Mode cur = d.getMode();
        Display.Mode best = cur;
        for (Display.Mode m : d.getSupportedModes()) {
            if (m.getPhysicalWidth() == cur.getPhysicalWidth()
                    && m.getPhysicalHeight() == cur.getPhysicalHeight()
                    && m.getRefreshRate() > best.getRefreshRate()) {
                best = m;
            }
        }
        WindowManager.LayoutParams lp = w.getAttributes();
        lp.preferredDisplayModeId = best.getModeId();
        lp.preferredRefreshRate = best.getRefreshRate();
        w.setAttributes(lp);
    }

    @Override
    protected void onPause() { super.onPause(); if (tts != null) tts.stop(); }

    @Override
    protected void onDestroy() { if (tts != null) tts.shutdown(); super.onDestroy(); }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }
}

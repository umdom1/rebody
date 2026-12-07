package ru.twoden.rebody;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebChromeClient;
import android.view.Window;
import android.util.Log;
import android.webkit.ConsoleMessage;
public class MainActivity extends Activity {
    private WebView view;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        view = new WebView(this);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        view.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(ConsoleMessage message) {
                if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR) Log.e("ReBodyWeb", "JavaScript error at line " + message.lineNumber());
                return true;
            }
        });
        view.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView w, String url) {
                w.evaluateJavascript("(function(){return !!document.getElementById('home') && typeof transferSheet === 'function' && typeof s === 'object' && (s.started || document.getElementById('overlay').classList.contains('open'));})()", result -> Log.i("ReBodyWeb", "GameReady=" + result));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest request) {
                return !request.getUrl().toString().startsWith("file:///android_asset/");
            }
            @Override public boolean shouldOverrideUrlLoading(WebView w, String url) {
                return !url.startsWith("file:///android_asset/");
            }
        });
        setContentView(view);
        view.loadUrl("file:///android_asset/index.html");
    }
    @Override public void onBackPressed() {
        view.evaluateJavascript("(function(){var e=document.getElementById('overlay');if(e&&e.classList.contains('open')){var c=e.querySelector('.close');if(c){c.click();return true;}}return false;})()", result -> {if(!"true".equals(result)) super.onBackPressed();});
    }
}

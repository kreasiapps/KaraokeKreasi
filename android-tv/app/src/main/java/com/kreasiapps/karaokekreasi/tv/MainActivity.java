package com.kreasiapps.karaokekreasi.tv;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

/**
 * KaraokeKreasi TV — WebView layar penuh ke situs live KaraokeKreasi.
 * Remote TV: D-pad untuk navigasi fokus, Back menutup modal dulu,
 * tombol media (play/pause/next) diteruskan ke player web.
 * Cari lagu paling enak lewat QR Remote dari HP.
 */
public class MainActivity extends Activity {

    private static final String HOME_URL = "https://kreasiapps.github.io/KaraokeKreasi/";

    private WebView webView;
    private ProgressBar progress;
    private LinearLayout errorBox;
    private View customView;
    private WebChromeClient.CustomViewCallback customCallback;
    private FrameLayout root;
    private long lastBackAt = 0;
    private PermissionRequest pendingMicRequest;
    private static final int REQ_RECORD_AUDIO = 77;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#17100C"));

        webView = new WebView(this);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        webView.setBackgroundColor(Color.parseColor("#17100C"));
        root.addView(webView);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5), Gravity.TOP);
        progress.setLayoutParams(pp);
        progress.setMax(100);
        root.addView(progress);

        errorBox = buildErrorBox();
        errorBox.setVisibility(View.GONE);
        root.addView(errorBox);

        setContentView(root);
        setupWebView();
        webView.loadUrl(HOME_URL);
        webView.requestFocus();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout buildErrorBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(Color.parseColor("#17100C"));
        box.setPadding(dp(40), dp(40), dp(40), dp(40));
        box.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(this);
        title.setText("KaraokeKreasi belum bisa dimuat");
        title.setTextColor(Color.parseColor("#FFF7ED"));
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        box.addView(title);

        TextView msg = new TextView(this);
        msg.setText("Cek koneksi internet TV, lalu coba lagi.\nSitusnya: kreasiapps.github.io/KaraokeKreasi");
        msg.setTextColor(Color.parseColor("#CBB59F"));
        msg.setTextSize(17);
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(0, dp(14), 0, dp(26));
        box.addView(msg);

        Button retry = new Button(this);
        retry.setText("Coba lagi");
        retry.setTextSize(18);
        retry.setOnClickListener(v -> {
            errorBox.setVisibility(View.GONE);
            webView.setVisibility(View.VISIBLE);
            webView.reload();
            webView.requestFocus();
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(260), dp(60));
        bp.gravity = Gravity.CENTER_HORIZONTAL;
        retry.setLayoutParams(bp);
        box.addView(retry);
        return box;
    }

    private void setupWebView() {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // Penanda untuk situs: aktifkan mode APK TV (fokus D-pad besar).
        s.setUserAgentString(s.getUserAgentString() + " KaraokeKreasiTV/1.0");
        if (Build.VERSION.SDK_INT >= 26) {
            s.setSafeBrowsingEnabled(true);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progress.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progress.setVisibility(View.GONE);
                view.requestFocus();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (request.isForMainFrame()) {
                    progress.setVisibility(View.GONE);
                    webView.setVisibility(View.GONE);
                    errorBox.setVisibility(View.VISIBLE);
                    errorBox.requestFocus();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                // Mic colokan/USB dari halaman KaraokeKreasi: hanya audio,
                // hanya origin situs kita, dan tetap lewat izin Android.
                boolean wantsAudio = false;
                for (String r : request.getResources()) {
                    if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) wantsAudio = true;
                }
                String origin = request.getOrigin() == null ? "" : request.getOrigin().toString();
                if (!wantsAudio || !origin.startsWith("https://kreasiapps.github.io")) {
                    request.deny();
                    return;
                }
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED) {
                    request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                } else {
                    pendingMicRequest = request;
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},
                            REQ_RECORD_AUDIO);
                }
            }

            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                // Video YouTube layar penuh.
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customView = view;
                customCallback = callback;
                webView.setVisibility(View.GONE);
                root.addView(customView, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                immersive();
            }

            @Override
            public void onHideCustomView() {
                if (customView == null) return;
                root.removeView(customView);
                customView = null;
                if (customCallback != null) customCallback.onCustomViewHidden();
                customCallback = null;
                webView.setVisibility(View.VISIBLE);
                webView.requestFocus();
                immersive();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_RECORD_AUDIO || pendingMicRequest == null) return;
        boolean granted = grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            pendingMicRequest.grant(
                    new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
        } else {
            pendingMicRequest.deny();
            Toast.makeText(this,
                    "Izin mikrofon ditolak — mic colokan belum bisa dipakai",
                    Toast.LENGTH_LONG).show();
        }
        pendingMicRequest = null;
    }

    private void immersive() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    private void js(String code) {
        webView.evaluateJavascript(code, null);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            switch (event.getKeyCode()) {
                case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                case KeyEvent.KEYCODE_HEADSETHOOK:
                    js("window.togglePlay&&togglePlay()");
                    return true;
                case KeyEvent.KEYCODE_MEDIA_PLAY:
                    js("if(window.togglePlay&&!isPlaying)togglePlay()");
                    return true;
                case KeyEvent.KEYCODE_MEDIA_PAUSE:
                    js("if(window.togglePlay&&isPlaying)togglePlay()");
                    return true;
                case KeyEvent.KEYCODE_MEDIA_NEXT:
                    js("window.nextSong&&nextSong()");
                    return true;
                case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                    js("var b=document.getElementById('restartBtn');if(b)b.click()");
                    return true;
                case KeyEvent.KEYCODE_MENU:
                case KeyEvent.KEYCODE_PROG_GREEN:
                    js("window.openRemoteModal&&openRemoteModal()");
                    return true;
                case KeyEvent.KEYCODE_SEARCH:
                case KeyEvent.KEYCODE_PROG_RED:
                    js("window.kkSearch&&kkSearch('queue')");
                    return true;
                case KeyEvent.KEYCODE_PROG_YELLOW:
                    js("window.kkSearch&&kkSearch('priority')");
                    return true;
                case KeyEvent.KEYCODE_PROG_BLUE:
                    js("window.kkBook&&kkBook()");
                    return true;
                case KeyEvent.KEYCODE_INFO:
                    js("window.kkAudio&&kkAudio()");
                    return true;
                default:
                    break;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public void onBackPressed() {
        if (customView != null) {
            webView.getWebChromeClient().onHideCustomView();
            return;
        }
        if (errorBox.getVisibility() == View.VISIBLE) {
            finish();
            return;
        }
        // Tutup modal/skor di web dulu; kalau tidak ada, Back dua kali untuk keluar.
        webView.evaluateJavascript("(window.kkBack&&window.kkBack())?'1':'0'", value -> {
            if ("\"1\"".equals(value)) return;
            long now = System.currentTimeMillis();
            if (now - lastBackAt < 2500) {
                finish();
            } else {
                lastBackAt = now;
                Toast.makeText(this, "Tekan Back sekali lagi untuk keluar", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
        immersive();
    }

    @Override
    protected void onPause() {
        webView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            root.removeView(webView);
            webView.destroy();
        }
        super.onDestroy();
    }
}

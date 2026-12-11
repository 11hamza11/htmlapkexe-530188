package com.cortex.htmlapkexe5301;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Message;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private WebView webView;
    private ValueCallback<Uri[]> fileUploadCallback;
    private static final int FILE_CHOOSER_REQ = 1001;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            java.util.ArrayList<String> reqs = new java.util.ArrayList<>();
            
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) reqs.add("android.permission.POST_NOTIFICATIONS");
            if (!reqs.isEmpty()) requestPermissions(reqs.toArray(new String[0]), 2002);
        }
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            NotifyHelper.showWelcomeOnce(this, "أهلاً بك! 🎉", "تم تثبيت التطبيق بنجاح — نتمنى لك تجربة رائعة!");
        }

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        );

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#0b1120"));
        android.widget.FrameLayout rootBox = new android.widget.FrameLayout(this);
        rootBox.addView(webView, new android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        final android.widget.LinearLayout splashOverlay = new android.widget.LinearLayout(this);
        splashOverlay.setOrientation(android.widget.LinearLayout.VERTICAL);
        splashOverlay.setGravity(android.view.Gravity.CENTER);
        splashOverlay.setBackgroundColor(Color.parseColor("#0b1120"));
        float dens = getResources().getDisplayMetrics().density;
        android.widget.ImageView logoImg = new android.widget.ImageView(this);
        logoImg.setImageResource(R.mipmap.ic_launcher);
        int logoPx = (int) (112 * dens);
        android.widget.LinearLayout.LayoutParams lpLogo = new android.widget.LinearLayout.LayoutParams(logoPx, logoPx);
        lpLogo.bottomMargin = (int) (18 * dens);
        splashOverlay.addView(logoImg, lpLogo);
        android.widget.TextView titleTv = new android.widget.TextView(this);
        titleTv.setText(getString(R.string.app_name));
        titleTv.setTextColor(Color.WHITE);
        titleTv.setTextSize(22f);
        titleTv.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        titleTv.setGravity(android.view.Gravity.CENTER);
        splashOverlay.addView(titleTv);
        rootBox.addView(splashOverlay, new android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(rootBox);
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            splashOverlay.animate().alpha(0f).setDuration(350).withEndAction(() -> rootBox.removeView(splashOverlay)).start();
        }, 2000);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url != null && (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("tg://"))) {
                    openExternalInBrowser(url);
                    return true;
                }
                return false;
            }
        });
        webView.setDownloadListener((url, ua, cd, mime, len) -> {
            if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) openExternalInBrowser(url);
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final android.webkit.PermissionRequest request) {
                runOnUiThread(() -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        request.grant(request.getResources());
                    }
                });
            }
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView.HitTestResult hit = view.getHitTestResult();
                String url = hit != null ? hit.getExtra() : null;
                if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                    openExternalInBrowser(url);
                }
                return false;
            }
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (fileUploadCallback != null) fileUploadCallback.onReceiveValue(null);
                fileUploadCallback = filePathCallback;
                try {
                    startActivityForResult(fileChooserParams.createIntent(), FILE_CHOOSER_REQ);
                } catch (Exception e) {
                    Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
                    fallback.addCategory(Intent.CATEGORY_OPENABLE);
                    fallback.setType("*/*");
                    startActivityForResult(Intent.createChooser(fallback, "اختر ملفاً"), FILE_CHOOSER_REQ);
                }
                return true;
            }
        });
        IntegrityGuard.harden(this);
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        try {
            String html = IntegrityGuard.decryptBundledAsset(this, "app.enc");
            webView.loadDataWithBaseURL("https://app.local/", html, "text/html", "UTF-8", null);
        } catch (Exception e) {
            webView.loadData("<h3>Security verification failed</h3>", "text/html", "UTF-8");
        }
    }

    private void openExternalInBrowser(String url) {
        runOnUiThread(() -> {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "تعذر فتح الرابط في المتصفح", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class AndroidBridge {
        @JavascriptInterface
        public String saveBase64File(String filename, String mimeType, String base64Data) {
            try {
                byte[] bytes = Base64.decode(base64Data, Base64.DEFAULT);
                String safeName = (filename == null || filename.trim().isEmpty())
                    ? "download.bin"
                    : filename.replaceAll("[^a-zA-Z0-9._-]", "_");
                String mime = (mimeType == null || mimeType.isEmpty()) ? "application/octet-stream" : mimeType;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.MediaColumns.DISPLAY_NAME, safeName);
                    cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                    cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    ContentResolver resolver = getContentResolver();
                    Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri != null) {
                        try (OutputStream os = resolver.openOutputStream(uri)) {
                            if (os != null) os.write(bytes);
                        }
                    }
                } else {
                    File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if (dir == null) dir = getFilesDir();
                    if (!dir.exists()) dir.mkdirs();
                    File out = new File(dir, safeName);
                    try (FileOutputStream fos = new FileOutputStream(out)) {
                        fos.write(bytes);
                    }
                }
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "تم حفظ الملف في التنزيلات: " + safeName, Toast.LENGTH_LONG).show());
                return "OK";
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "تعذر الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show());
                return "ERR";
            }
        }

        @JavascriptInterface
        public void openInChrome(String url) {
            if (url != null && !url.isEmpty()) openExternalInBrowser(url);
        }

        @JavascriptInterface
        public void notify(String title, String body) {
            NotifyHelper.show(MainActivity.this, title, body);
        }

        @JavascriptInterface
        public void scheduleNotification(String title, String body, int delayMinutes) {
            NotifyHelper.scheduleOnce(MainActivity.this, title, body, delayMinutes);
        }

        @JavascriptInterface
        public void schedulePeriodicNotification(String title, String body, int intervalHours) {
            NotifyHelper.schedulePeriodic(MainActivity.this, title, body, intervalHours);
        }

        @JavascriptInterface
        public long getRemainingDays() {
            return getSharedPreferences("cx_clock_guard", MODE_PRIVATE).getLong("rem_days", -1L);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_CHOOSER_REQ) {
            if (fileUploadCallback != null) {
                Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
                if (results == null && resultCode == RESULT_OK && data != null && data.getData() != null) {
                    results = new Uri[]{ data.getData() };
                }
                fileUploadCallback.onReceiveValue(results);
                fileUploadCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 2002 && (Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == android.content.pm.PackageManager.PERMISSION_GRANTED)) {
            NotifyHelper.showWelcomeOnce(this, "أهلاً بك! 🎉", "تم تثبيت التطبيق بنجاح — نتمنى لك تجربة رائعة!");
        }
    }
}

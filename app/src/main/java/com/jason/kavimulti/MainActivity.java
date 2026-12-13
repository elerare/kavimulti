package com.jason.kavimulti;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.provider.MediaStore;
import android.util.Base64;
import android.net.http.SslError;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.MimeTypeMap;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.webkit.ProfileStore;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Kavi Multi - clean-room personal multi-account container for muse.ai.
 * Original code written for Thoriq's personal use. Not an official Meta app.
 * No JavaScript bridge is exposed to web pages; quota/badge detection uses
 * evaluateJavascript() read-only DOM scans on muse.ai pages only.
 */
public class MainActivity extends Activity {
    static final String BASE_URL = "https://muse.ai";
    // Ruang Tim: grup web Thoriq + Kavi + Gesho + Gemini. Profil cookie
    // khusus "ruang-tim", terpisah dari profil akun muse.ai mana pun.
    static final String TIM_URL = "https://ruang-tim.elerare.workers.dev";
    static final String TIM_HOST = "ruang-tim.elerare.workers.dev";
    static final String TIM_PROFILE = "ruang-tim";
    static final int MAX_WARM = 3;
    static final int FILE_CHOOSER = 41;
    static final int CURRENT_VERSION_CODE = 12;
    static final String CURRENT_VERSION_NAME = "1.3.0";
    static final long MAX_DOWNLOAD_BYTES = 100L * 1024 * 1024;
    static final int BLOB_CHUNK_BYTES = 256 * 1024;

    static final int[][] PALETTES = {
        {0xFF2563EB, 0xFF38BDF8}, {0xFF059669, 0xFF22C55E},
        {0xFF7C3AED, 0xFFDB2777},
        {0xFFB45309, 0xFFF59E0B}, {0xFF1D4ED8, 0xFF38BDF8},
        {0xFFBE123C, 0xFFF97316}, {0xFF365314, 0xFF84CC16},
        {0xFF334155, 0xFF94A3B8}, {0xFF86198F, 0xFFEC4899}
    };

    // ---------- token tema (satu tempat; peran Material 3) ----------
    // Terang: mockup Model 2 Daftar Inbox. Gelap: varian A Kokpit Gelap.
    static class Tema {
        final boolean gelap;
        final int latar, permukaan, wadah, wadahTinggi, teks, teksRedup;
        final int primer, diPrimer, wadahPrimer, diWadahPrimer;
        final int garis, garisRedup, galat, diGalat, wadahGalat, diWadahGalat;
        final int peringatan, wadahPeringatan, sukses;
        Tema(boolean gelap) {
            this.gelap = gelap;
            if (gelap) {
                latar = 0xFF020617; permukaan = 0xFF0E1223;
                wadah = 0xFF1A1E2F; wadahTinggi = 0xFF23283D;
                teks = 0xFFF8FAFC; teksRedup = 0xFF94A3B8;
                primer = 0xFF22C55E; diPrimer = 0xFF052E16;
                wadahPrimer = 0xFF14532D; diWadahPrimer = 0xFFBBF7D0;
                garis = 0xFF475569; garisRedup = 0xFF1E293B;
                galat = 0xFFDC2626; diGalat = 0xFFFFFFFF;
                wadahGalat = 0xFF450A0A; diWadahGalat = 0xFFFECACA;
                peringatan = 0xFFFCD34D; wadahPeringatan = 0xFF451A03;
                sukses = 0xFF22C55E;
            } else {
                latar = 0xFFF1F5FD; permukaan = 0xFFFFFFFF;
                wadah = 0xFFE4ECFC; wadahTinggi = 0xFFD7E3F8;
                teks = 0xFF0F172A; teksRedup = 0xFF475569;
                primer = 0xFF2563EB; diPrimer = 0xFFFFFFFF;
                wadahPrimer = 0xFFDBEAFE; diWadahPrimer = 0xFF1D4ED8;
                garis = 0xFF94A3B8; garisRedup = 0xFFD7E0EE;
                galat = 0xFFDC2626; diGalat = 0xFFFFFFFF;
                wadahGalat = 0xFFFEE2E2; diWadahGalat = 0xFFB91C1C;
                peringatan = 0xFF92400E; wadahPeringatan = 0xFFFEF3C7;
                sukses = 0xFF059669;
            }
        }
    }

    Tema tema = new Tema(true);
    String filterAkun = "semua";
    String cariAkun = "";

    void muatTema() {
        String mode = prefs.getString("temaMode", "sistem");
        boolean gelap;
        if ("gelap".equals(mode)) gelap = true;
        else if ("terang".equals(mode)) gelap = false;
        else {
            int ui = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
            gelap = ui == Configuration.UI_MODE_NIGHT_YES;
        }
        tema = new Tema(gelap);
    }

    void terapkanTema() {
        if (root != null) root.setBackgroundColor(tema.latar);
        try {
            getWindow().setStatusBarColor(tema.latar);
            getWindow().setNavigationBarColor(tema.permukaan);
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (tema.gelap) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 27)
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 27)
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        } catch (Exception ignored) {}
    }

    @Override public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (!"sistem".equals(prefs.getString("temaMode", "sistem"))) return;
        boolean sebelum = tema.gelap;
        muatTema();
        if (tema.gelap == sebelum) return;
        terapkanTema();
        if ("sessions".equals(screen)) showSessions();
        else if ("monitor".equals(screen)) showMonitor();
        else if ("settings".equals(screen)) showSettings();
        else if ("home".equals(screen)) showHome();
        // workspace/tim: isi WebView tidak diubah; bar/nav menyusul saat
        // layar digambar ulang berikutnya.
    }

    AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(this, tema.gelap
            ? android.R.style.Theme_Material_Dialog_Alert
            : android.R.style.Theme_Material_Light_Dialog_Alert);
    }

    static class Account {
        String id, label;
        int color, unread, approvals;
        String detectedName = "", vmStatus = "", scheduledTasks = "";
        boolean expired;
        long createdAt;
        int weeklyPct = -1, addPct = -1;
        String weeklyReset = "", addLeft = "", lastOpened = "Belum dibuka";
        Account(String id, String label, int color) {
            this.id = id; this.label = label; this.color = color;
        }
        String initial() {
            String s = label == null ? "" : label.trim();
            return s.isEmpty() ? "?" : s.substring(0, 1).toUpperCase(Locale.ROOT);
        }
        String quotaText() {
            if (weeklyPct < 0 && addPct < 0) return "Kuota: belum terbaca";
            StringBuilder b = new StringBuilder();
            if (weeklyPct >= 0) {
                b.append("Weekly ").append(weeklyPct).append("% terpakai");
                if (!weeklyReset.isEmpty()) b.append(" • reset ").append(weeklyReset);
            }
            if (addPct >= 0) {
                if (b.length() > 0) b.append("\n");
                b.append("Additional ").append(addPct).append("% terpakai");
                if (!addLeft.isEmpty()) b.append(" (").append(addLeft).append(")");
            } else if (!addLeft.isEmpty()) {
                if (b.length() > 0) b.append("\n");
                b.append("Additional: ").append(addLeft);
            }
            return b.toString();
        }
    }

    final List<Account> accounts = new ArrayList<>();
    final LinkedHashMap<String, WebView> warm = new LinkedHashMap<>(4, 0.75f, true);
    final Map<String, Integer> baseLen = new HashMap<>();
    final Map<String, String> baseTail = new HashMap<>();
    final Handler handler = new Handler(Looper.getMainLooper());
    boolean blobDownloadActive = false;

    SharedPreferences prefs;
    FrameLayout root;
    LinearLayout content;
    int frontIndex = 0;
    String workspaceId = null;
    String screen = "home";
    ValueCallback<Uri[]> fileCallback;
    ProgressBar progress;
    WebView timWebView;
    ProgressBar timProgress;
    FrameLayout workspaceHolder;
    final List<WebView> childWindows = new ArrayList<>();
    final Map<WebView, View> childOverlays = new HashMap<>();
    String childAccountId = null;
    boolean multiProfile;
    String monitorExtra = "";
    String sessionFilter = "all";
    String updateStatus = "";
    boolean updateChecking;
    final List<String> webLog = new ArrayList<>();

    final Runnable poller = new Runnable() {
        @Override public void run() {
            if (prefs.getBoolean("bgMonitor", true)) {
                for (Map.Entry<String, WebView> e : new ArrayList<>(warm.entrySet())) {
                    boolean active = "workspace".equals(screen) && e.getKey().equals(workspaceId);
                    scan(e.getKey(), e.getValue(), !active);
                }
            }
            handler.postDelayed(this, 5000);
        }
    };

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences("kavi_multi", MODE_PRIVATE);
        muatTema();
        loadWebLog();
        multiProfile = WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE);
        loadAccounts();
        createChannel();
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
        root = new FrameLayout(this);
        root.setBackgroundColor(tema.latar);
        setContentView(root);
        terapkanTema();
        showHome();
        handler.postDelayed(poller, 5000);
        handleDeepLink(getIntent());
        if (prefs.getBoolean("autoUpdateCheck", false)
                && !prefs.getString("updateUrl", "").trim().isEmpty()) {
            handler.postDelayed(() -> checkForUpdate(true), 3000);
        }
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleDeepLink(intent);
    }

    void handleDeepLink(Intent intent) {
        if (intent == null) return;
        String id = intent.getStringExtra("accountId");
        if (id == null) return;
        Account a = byId(id);
        if (a != null) handler.post(() -> openWorkspace(a));
    }

    @Override protected void onDestroy() {
        closeChildWindows();
        handler.removeCallbacks(poller);
        for (WebView w : warm.values()) { try { w.destroy(); } catch (Exception ignored) {} }
        warm.clear();
        if (timWebView != null) { try { timWebView.destroy(); } catch (Exception ignored) {} timWebView = null; }
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (!childWindows.isEmpty()) {
            WebView child = childWindows.get(childWindows.size() - 1);
            if (child.canGoBack()) { child.goBack(); return; }
            closeChildWindow(child); return;
        }
        if ("workspace".equals(screen)) {
            WebView w = warm.get(workspaceId);
            if (w != null && w.canGoBack()) { w.goBack(); return; }
            showHome(); return;
        }
        if ("tim".equals(screen)) {
            if (timWebView != null && timWebView.canGoBack()) { timWebView.goBack(); return; }
            showHome(); return;
        }
        if (!"home".equals(screen)) { showHome(); return; }
        super.onBackPressed();
    }

    // ---------- persistence ----------
    void loadAccounts() {
        accounts.clear();
        String raw = prefs.getString("accounts", null);
        if (raw == null) {
            accounts.add(new Account("profile_1", "Akun 1", 0));
            saveAccounts(); return;
        }
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Account a = new Account(o.getString("id"), o.optString("label", "Akun"), o.optInt("color", 0));
                a.unread = o.optInt("unread", 0);
                a.weeklyPct = o.optInt("weeklyPct", -1);
                a.addPct = o.optInt("addPct", -1);
                a.weeklyReset = o.optString("weeklyReset", "");
                a.addLeft = o.optString("addLeft", "");
                a.lastOpened = o.optString("lastOpened", "Belum dibuka");
                a.approvals = o.optInt("approvals", 0);
                a.detectedName = o.optString("detectedName", "");
                a.vmStatus = o.optString("vmStatus", "");
                a.scheduledTasks = o.optString("scheduledTasks", "");
                a.expired = o.optBoolean("expired", false);
                a.createdAt = o.optLong("createdAt", 0);
                accounts.add(a);
            }
        } catch (Exception ignored) {}
        if (accounts.isEmpty()) accounts.add(new Account("profile_1", "Akun 1", 0));
        frontIndex = Math.min(prefs.getInt("front", 0), accounts.size() - 1);
        if (frontIndex < 0) frontIndex = 0;
    }

    void saveAccounts() {
        try {
            JSONArray arr = new JSONArray();
            for (Account a : accounts) {
                JSONObject o = new JSONObject();
                o.put("id", a.id); o.put("label", a.label); o.put("color", a.color);
                o.put("unread", a.unread); o.put("weeklyPct", a.weeklyPct); o.put("addPct", a.addPct);
                o.put("weeklyReset", a.weeklyReset); o.put("addLeft", a.addLeft);
                o.put("lastOpened", a.lastOpened);
                o.put("approvals", a.approvals);
                o.put("detectedName", a.detectedName);
                o.put("vmStatus", a.vmStatus);
                o.put("scheduledTasks", a.scheduledTasks);
                o.put("expired", a.expired);
                o.put("createdAt", a.createdAt);
                arr.put(o);
            }
            prefs.edit().putString("accounts", arr.toString()).putInt("front", frontIndex).apply();
        } catch (Exception ignored) {}
    }

    Account byId(String id) {
        for (Account a : accounts) if (a.id.equals(id)) return a;
        return null;
    }

    // ---------- UI helpers ----------
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    TextView tv(String text, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(sp); t.setTextColor(color);
        t.setLineSpacing(0, 1.15f);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    Button btn(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text); b.setTextColor(fg); b.setAllCaps(false); b.setTextSize(14);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg); g.setCornerRadius(dp(24));
        if (bg == tema.permukaan) g.setStroke(dp(1), tema.garis);
        b.setBackground(g);
        b.setMinHeight(dp(48));
        b.setPadding(dp(16), dp(8), dp(16), dp(8));
        return b;
    }

    GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius));
        g.setStroke(dp(1), tema.garisRedup);
        return g;
    }

    GradientDrawable kotak(int color, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    // Ikon tab digambar sendiri (garis 2dp), bukan emoji.
    BitmapDrawable ikonTab(String key, int color) {
        int px = dp(24) * 2;
        Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float u = px / 24f;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f * u);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        if ("home".equals(key)) {
            c.drawCircle(12*u, 8*u, 3.6f*u, paint);
            c.drawArc(new RectF(5*u, 13*u, 19*u, 24*u), 180, 180, false, paint);
        } else if ("sessions".equals(key)) {
            c.drawRoundRect(new RectF(6*u, 4*u, 18*u, 20*u), 2*u, 2*u, paint);
            c.drawLine(6*u, 9*u, 18*u, 9*u, paint);
        } else if ("tim".equals(key)) {
            c.drawCircle(9*u, 9*u, 3f*u, paint);
            c.drawArc(new RectF(3.5f*u, 13*u, 14.5f*u, 23*u), 180, 180, false, paint);
            c.drawCircle(16.5f*u, 10*u, 2.5f*u, paint);
            c.drawArc(new RectF(12.5f*u, 14*u, 20.5f*u, 23*u), 180, 180, false, paint);
        } else if ("monitor".equals(key)) {
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(4*u, 17*u); path.lineTo(9*u, 11*u);
            path.lineTo(13*u, 14*u); path.lineTo(20*u, 6*u);
            c.drawPath(path, paint);
            c.drawLine(4*u, 20*u, 20*u, 20*u, paint);
        } else {
            c.drawCircle(12*u, 12*u, 3.4f*u, paint);
            for (int i = 0; i < 8; i++) {
                double ang = Math.PI * i / 4;
                float x1 = (float) (12 + 5.6 * Math.cos(ang)) * u;
                float y1 = (float) (12 + 5.6 * Math.sin(ang)) * u;
                float x2 = (float) (12 + 7.6 * Math.cos(ang)) * u;
                float y2 = (float) (12 + 7.6 * Math.sin(ang)) * u;
                c.drawLine(x1, y1, x2, y2, paint);
            }
        }
        BitmapDrawable d = new BitmapDrawable(getResources(), bmp);
        d.setBounds(0, 0, dp(24), dp(24));
        return d;
    }

    LinearLayout column(int pad) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(pad), dp(pad), dp(pad), dp(pad));
        return l;
    }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    void setScreen(String name, View body) {
        if (!"workspace".equals(name)) closeChildWindows();
        screen = name;
        root.removeAllViews();
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        shell.addView(body, bodyLp);
        shell.addView(bottomNav());
        root.addView(shell, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    View bottomNav() {
        LinearLayout nav = row();
        nav.setBackgroundColor(tema.permukaan);
        nav.setPadding(dp(8), dp(6), dp(8), dp(8));
        String[][] items = {{"home", "Akun"}, {"sessions", "Sesi"}, {"tim", "Tim"},
            {"monitor", "Monitor"}, {"settings", "Setelan"}};
        int totalBadge = 0;
        for (Account a : accounts) totalBadge += a.unread + a.approvals;
        for (String[] it : items) {
            boolean sel = it[0].equals(screen)
                || ("workspace".equals(screen) && "home".equals(it[0]));
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(56));
            item.setContentDescription("tim".equals(it[0]) ? "Ruang Tim" : it[1]);
            item.setClickable(true);
            item.setFocusable(true);
            FrameLayout ikonBox = new FrameLayout(this);
            TextView ikon = new TextView(this);
            ikon.setCompoundDrawables(ikonTab(it[0],
                sel ? tema.diWadahPrimer : tema.teksRedup), null, null, null);
            ikon.setGravity(Gravity.CENTER);
            FrameLayout.LayoutParams ikonLp = new FrameLayout.LayoutParams(dp(24), dp(24));
            ikonLp.gravity = Gravity.CENTER;
            ikon.setLayoutParams(ikonLp);
            ikonBox.addView(ikon);
            if ("home".equals(it[0]) && totalBadge > 0) {
                View titik = new View(this);
                GradientDrawable tg = new GradientDrawable();
                tg.setShape(GradientDrawable.OVAL);
                tg.setColor(tema.galat);
                titik.setBackground(tg);
                FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(dp(9), dp(9));
                tlp.gravity = Gravity.TOP | Gravity.END;
                titik.setLayoutParams(tlp);
                ikonBox.addView(titik);
            }
            LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(dp(56), dp(32));
            ikonBox.setLayoutParams(boxLp);
            if (sel) ikonBox.setBackground(kotak(tema.wadahPrimer, 16, 0));
            item.addView(ikonBox);
            TextView label = tv(it[1], 12, sel ? tema.teks : tema.teksRedup, sel);
            label.setGravity(Gravity.CENTER);
            item.addView(label);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            item.setLayoutParams(lp);
            final String target = it[0];
            item.setOnClickListener(v -> {
                if ("home".equals(target)) showHome();
                else if ("sessions".equals(target)) showSessions();
                else if ("tim".equals(target)) showTim();
                else if ("monitor".equals(target)) showMonitor();
                else showSettings();
            });
            nav.addView(item);
        }
        return nav;
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    void cardFeedback() {
        if (!prefs.getBoolean("sound", true)) return;
        try {
            ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 35);
            tg.startTone(ToneGenerator.TONE_PROP_BEEP, 70);
            handler.postDelayed(tg::release, 250);
        } catch (Exception ignored) {}
        if (root != null) root.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
    }

    // ---------- home: daftar inbox (Model 2) ----------
    void showHome() {
        workspaceId = null;
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(tema.latar);
        LinearLayout page = column(16);
        scroll.addView(page);

        LinearLayout header = row();
        header.addView(tv("Akun", 28, tema.teks, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button plus = btn("+", tema.wadahPrimer, tema.diWadahPrimer);
        plus.setTextSize(22);
        plus.setContentDescription("Tambah akun");
        plus.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        plus.setOnClickListener(v -> addAccountDialog());
        header.addView(plus);
        page.addView(header);
        page.addView(tv("Banyak akun muse.ai, sesi terpisah per profil. Bukan aplikasi resmi Meta.",
            13, tema.teksRedup, false));

        if (!multiProfile) {
            TextView warn = tv("Peringatan: WebView di HP ini tidak mendukung isolasi profil. "
                + "Demi keamanan, hanya akun pertama yang boleh dibuka agar sesi tidak tercampur.",
                14, tema.peringatan, true);
            warn.setBackground(round(tema.wadahPeringatan, 12));
            warn.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.topMargin = dp(12);
            warn.setLayoutParams(wlp);
            page.addView(warn);
        }

        EditText cari = new EditText(this);
        cari.setHint("Cari akun atau sesi");
        cari.setText(cariAkun);
        cari.setSelection(cari.getText().length());
        cari.setSingleLine(true);
        cari.setTextSize(15);
        cari.setTextColor(tema.teks);
        cari.setHintTextColor(tema.teksRedup);
        cari.setBackground(kotak(tema.permukaan, 16, tema.garisRedup));
        cari.setPadding(dp(16), dp(12), dp(16), dp(12));
        cari.setMinHeight(dp(52));
        LinearLayout.LayoutParams cariLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cariLp.topMargin = dp(16);
        cari.setLayoutParams(cariLp);
        page.addView(cari);

        LinearLayout chips = row();
        chips.setPadding(0, dp(12), 0, dp(4));
        String[][] fs = {{"semua", "Semua"}, {"aktif", "Aktif"},
            {"persetujuan", "Ada persetujuan"}};
        for (String[] f : fs) {
            boolean sel = f[0].equals(filterAkun);
            Button b = btn(f[1], sel ? tema.primer : tema.permukaan,
                sel ? tema.diPrimer : tema.teksRedup);
            b.setTextSize(14);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(48));
            lp.setMargins(0, 0, dp(8), 0);
            b.setLayoutParams(lp);
            final String key = f[0];
            b.setOnClickListener(v -> { filterAkun = key; showHome(); });
            chips.addView(b);
        }
        page.addView(chips);

        LinearLayout daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams daftarLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        daftarLp.topMargin = dp(8);
        daftar.setLayoutParams(daftarLp);
        page.addView(daftar);
        isiDaftarAkun(daftar);
        cari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence t, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence t, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable t) {
                cariAkun = t.toString();
                isiDaftarAkun(daftar);
            }
        });

        TextView hint = tv("Ketuk akun untuk membuka • tahan untuk menu "
            + "(ganti nama/warna, reset sesi, hapus akun)",
            12, tema.teksRedup, false);
        hint.setPadding(dp(4), dp(10), dp(4), 0);
        page.addView(hint);

        TextView sesiTitle = tv("Sesi terakhir", 18, tema.teks, true);
        sesiTitle.setPadding(0, dp(24), 0, dp(4));
        page.addView(sesiTitle);
        boolean adaSesi = false;
        for (Account a : accounts) {
            boolean pernah = warm.containsKey(a.id)
                || !"Belum dibuka".equals(a.lastOpened);
            if (!pernah) continue;
            adaSesi = true;
            LinearLayout r = row();
            r.setMinimumHeight(dp(56));
            r.setPadding(dp(4), dp(8), dp(4), dp(8));
            View titik = new View(this);
            GradientDrawable tg = new GradientDrawable();
            tg.setShape(GradientDrawable.OVAL);
            tg.setColor(a.expired ? tema.galat : tema.sukses);
            titik.setBackground(tg);
            LinearLayout.LayoutParams titikLp = new LinearLayout.LayoutParams(dp(10), dp(10));
            titikLp.setMargins(dp(4), 0, dp(14), 0);
            titik.setLayoutParams(titikLp);
            r.addView(titik);
            LinearLayout texts = column(2);
            texts.addView(tv(a.label, 16, tema.teks, true));
            String sub = a.lastOpened;
            if (warm.containsKey(a.id)) sub += " • sesi hangat di RAM";
            if (a.expired) sub += " • sesi kedaluwarsa, login lagi";
            else if (!a.vmStatus.isEmpty()) sub += " • VM: " + a.vmStatus;
            texts.addView(tv(sub, 13, tema.teksRedup, false));
            r.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            r.setOnClickListener(v -> openWorkspace(a));
            page.addView(r);
        }
        if (!adaSesi) {
            TextView kosong = tv("Belum ada sesi dibuka. Ketuk akun di atas untuk mulai.",
                14, tema.teksRedup, false);
            kosong.setPadding(dp(4), dp(6), dp(4), 0);
            page.addView(kosong);
        }

        Button add = btn("Tambah akun", tema.permukaan, tema.primer);
        add.setTextSize(16);
        add.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        alp.topMargin = dp(20);
        add.setLayoutParams(alp);
        add.setOnClickListener(v -> addAccountDialog());
        page.addView(add);

        setScreen("home", scroll);
    }

    void isiDaftarAkun(LinearLayout daftar) {
        daftar.removeAllViews();
        daftar.setBackground(kotak(tema.permukaan, 16, tema.garisRedup));
        String q = cariAkun.trim().toLowerCase(Locale.ROOT);
        int shown = 0;
        for (int i = 0; i < accounts.size(); i++) {
            Account a = accounts.get(i);
            boolean aktif = warm.containsKey(a.id) || i == frontIndex;
            if ("aktif".equals(filterAkun) && !aktif) continue;
            if ("persetujuan".equals(filterAkun) && a.approvals <= 0) continue;
            if (!q.isEmpty()
                    && !a.label.toLowerCase(Locale.ROOT).contains(q)
                    && !a.detectedName.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (shown > 0) {
                View garis = new View(this);
                garis.setBackgroundColor(tema.garisRedup);
                LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
                glp.setMargins(dp(84), 0, 0, 0);
                garis.setLayoutParams(glp);
                daftar.addView(garis);
            }
            shown++;
            daftar.addView(barisAkun(a, i));
        }
        if (shown == 0) {
            TextView kosong = tv("Tidak ada akun yang cocok. "
                + "Coba kata lain atau ganti filter di atas.",
                14, tema.teksRedup, false);
            kosong.setPadding(dp(16), dp(18), dp(16), dp(18));
            daftar.addView(kosong);
        }
    }

    View barisAkun(Account a, int idx) {
        LinearLayout r = row();
        r.setPadding(dp(16), dp(14), dp(16), dp(14));
        r.setMinimumHeight(dp(88));
        r.setClickable(true);
        r.setFocusable(true);
        r.setContentDescription("Buka akun " + a.label);
        r.addView(avatar(a, 56));

        LinearLayout tengah = column(2);
        tengah.setPadding(dp(14), 0, dp(8), 0);
        LinearLayout namaRow = row();
        namaRow.addView(tv(a.label, 18, tema.teks, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (a.unread > 0) {
            TextView badge = tv(String.valueOf(a.unread), 12, tema.diGalat, true);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(kotak(tema.galat, 12, 0));
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            badge.setContentDescription(a.unread + " pesan belum dibaca");
            namaRow.addView(badge);
        }
        if (a.approvals > 0) {
            TextView pill = tv(a.approvals + " persetujuan", 12,
                tema.diWadahGalat, true);
            pill.setGravity(Gravity.CENTER);
            pill.setBackground(kotak(tema.wadahGalat, 12, 0));
            pill.setPadding(dp(10), dp(4), dp(10), dp(4));
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (a.unread > 0) pillLp.leftMargin = dp(6);
            pill.setLayoutParams(pillLp);
            namaRow.addView(pill);
        }
        tengah.addView(namaRow);

        String status;
        if (a.expired) status = "Sesi kedaluwarsa — login lagi";
        else if (idx == frontIndex) status = "Aktif sekarang";
        else if (warm.containsKey(a.id)) status = "Sesi hangat di RAM";
        else status = a.lastOpened;
        String sub = (!a.detectedName.isEmpty()
                && !a.detectedName.equalsIgnoreCase(a.label))
            ? a.detectedName + " • " + status : status;
        tengah.addView(tv(sub, 13, a.expired ? tema.peringatan : tema.teksRedup,
            a.expired));

        // Bar kuota tipis + persen + reset (angka tidak hanya dibedakan warna).
        LinearLayout kuotaRow = row();
        kuotaRow.setPadding(0, dp(8), 0, 0);
        LinearLayout track = new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackground(kotak(tema.wadah, 3, 0));
        int pct = Math.max(0, Math.min(100, a.weeklyPct));
        if (a.weeklyPct >= 0 && pct > 0) {
            View isi = new View(this);
            isi.setBackground(kotak(
                PALETTES[Math.abs(a.color) % PALETTES.length][0], 3, 0));
            track.addView(isi, new LinearLayout.LayoutParams(0, dp(6), pct));
        }
        View sisa = new View(this);
        track.addView(sisa, new LinearLayout.LayoutParams(0, dp(6),
            a.weeklyPct >= 0 ? Math.max(0, 100 - pct) : 100));
        kuotaRow.addView(track, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView persen = tv(a.weeklyPct >= 0 ? a.weeklyPct + "%" : "—",
            16, tema.teks, true);
        persen.setPadding(dp(12), 0, 0, 0);
        kuotaRow.addView(persen);
        tengah.addView(kuotaRow);

        String reset = a.weeklyPct >= 0
            ? (a.weeklyReset.isEmpty() ? "Kuota mingguan terpakai"
                : "Reset " + a.weeklyReset)
            : "Kuota belum terbaca — buka akun lalu Sync";
        if (a.addPct >= 0) reset += " • Additional " + a.addPct + "%";
        tengah.addView(tv(reset, 12, tema.teksRedup, false));

        r.addView(tengah, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.setOnClickListener(v -> {
            frontIndex = idx; saveAccounts(); cardFeedback(); openWorkspace(a);
        });
        r.setOnLongClickListener(v -> { accountMenu(a); return true; });
        return r;
    }

    TextView avatar(Account a, int size) {
        TextView av = tv(a.initial(), size / 2, 0xFFFFFFFF, true);
        av.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(PALETTES[Math.abs(a.color) % PALETTES.length][0]);
        av.setBackground(g);
        av.setLayoutParams(new LinearLayout.LayoutParams(dp(size), dp(size)));
        return av;
    }

    void quotaDialog(Account a) {
        dialog()
            .setTitle(a.label)
            .setMessage(a.quotaText() + "\n\n" + a.lastOpened
                + "\n\nKuota dibaca best-effort dari halaman muse.ai akun ini. "
                + "Kalau belum terbaca, buka akun lalu tekan Sync saat panel Usage terlihat.")
            .setPositiveButton("Buka akun", (d, w) -> openWorkspace(a))
            .setNeutralButton("Sync", (d, w) -> {
                WebView wv = warm.get(a.id);
                if (wv == null) toast("Buka akun dulu untuk sync kuota");
                else { scan(a.id, wv, false); toast("Menyinkronkan…"); }
            })
            .setNegativeButton("Tutup", null)
            .show();
    }

    void addAccountDialog() {
        EditText input = new EditText(this);
        input.setHint("Nama akun");
        input.setText("Akun " + (accounts.size() + 1));
        input.setSelection(input.getText().length());
        dialog()
            .setTitle("Tambah akun")
            .setView(input)
            .setPositiveButton("Tambah", (d, w) -> {
                String label = input.getText().toString().trim();
                if (label.isEmpty()) label = "Akun " + (accounts.size() + 1);
                String id = "profile_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
                Account na = new Account(id, label, accounts.size() % PALETTES.length);
                na.createdAt = System.currentTimeMillis();
                accounts.add(na);
                frontIndex = accounts.size() - 1;
                saveAccounts(); showHome();
            })
            .setNegativeButton("Batal", null)
            .show();
    }

    void accountMenu(Account a) {
        String[] items = {"Buka akun", "Ganti nama", "Ganti warna", "Reset sesi", "Hapus akun"};
        dialog()
            .setTitle(a.label)
            .setItems(items, (d, which) -> {
                if (which == 0) openWorkspace(a);
                else if (which == 1) renameDialog(a);
                else if (which == 2) {
                    a.color = (a.color + 1) % PALETTES.length;
                    saveAccounts(); showHome();
                } else if (which == 3) resetSessionDialog(a);
                else deleteDialog(a);
            })
            .show();
    }

    void renameDialog(Account a) {
        EditText input = new EditText(this);
        input.setText(a.label);
        input.setSelection(input.getText().length());
        dialog()
            .setTitle("Ganti nama")
            .setView(input)
            .setPositiveButton("Simpan", (d, w) -> {
                String s = input.getText().toString().trim();
                if (!s.isEmpty()) { a.label = s; saveAccounts(); showHome(); }
            })
            .setNegativeButton("Batal", null)
            .show();
    }

    void deleteDialog(Account a) {
        dialog()
            .setTitle("Hapus " + a.label + "?")
            .setMessage("Profil WebView akun ini, termasuk cookie loginnya, akan dihapus dari HP ini.")
            .setPositiveButton("Hapus", (d, w) -> {
                destroyWebView(a.id);
                if (multiProfile) {
                    try { ProfileStore.getInstance().deleteProfile(a.id); } catch (Exception ignored) {}
                }
                accounts.remove(a);
                if (accounts.isEmpty()) accounts.add(new Account("profile_1", "Akun 1", 0));
                frontIndex = Math.min(frontIndex, accounts.size() - 1);
                baseLen.remove(a.id); baseTail.remove(a.id);
                saveAccounts(); showHome();
            })
            .setNegativeButton("Batal", null)
            .show();
    }

    // ---------- local activity stats (7-day graph) ----------
    String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    void recordStat(String kind) {
        try {
            JSONObject all = new JSONObject(prefs.getString("stats", "{}"));
            String day = todayKey();
            JSONObject d = all.optJSONObject(day);
            if (d == null) d = new JSONObject();
            d.put(kind, d.optInt(kind, 0) + 1);
            all.put(day, d);
            // keep only last 14 days
            Calendar cut = Calendar.getInstance();
            cut.add(Calendar.DAY_OF_YEAR, -14);
            String cutKey = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cut.getTime());
            List<String> drop = new ArrayList<>();
            java.util.Iterator<String> it = all.keys();
            while (it.hasNext()) { String k = it.next(); if (k.compareTo(cutKey) < 0) drop.add(k); }
            for (String k : drop) all.remove(k);
            prefs.edit().putString("stats", all.toString()).apply();
        } catch (Exception ignored) {}
    }

    boolean hasCookie(Account a) {
        try {
            String c;
            if (multiProfile) {
                if (ProfileStore.getInstance().getProfile(a.id) == null) return false;
                c = ProfileStore.getInstance().getProfile(a.id).getCookieManager().getCookie(BASE_URL);
            } else {
                c = CookieManager.getInstance().getCookie(BASE_URL);
            }
            return c != null && !c.trim().isEmpty();
        } catch (Exception e) { return false; }
    }

    void resetSessionDialog(Account a) {
        dialog()
            .setTitle("Reset sesi " + a.label + "?")
            .setMessage("Cookie dan storage profil akun ini dihapus, jadi kamu harus login lagi. "
                + "Kartu akunnya tetap ada.")
            .setPositiveButton("Reset sesi", (d, w) -> resetSession(a))
            .setNegativeButton("Batal", null)
            .show();
    }

    void resetSession(Account a) {
        destroyWebView(a.id);
        try {
            if (multiProfile) {
                ProfileStore.getInstance().deleteProfile(a.id);
                ProfileStore.getInstance().getOrCreateProfile(a.id);
            } else if (accounts.indexOf(a) == 0) {
                CookieManager.getInstance().removeAllCookies(null);
                CookieManager.getInstance().flush();
            }
        } catch (Exception ignored) {}
        a.unread = 0; a.approvals = 0; a.weeklyPct = -1; a.addPct = -1;
        a.weeklyReset = ""; a.addLeft = ""; a.detectedName = "";
        a.vmStatus = ""; a.scheduledTasks = ""; a.expired = false;
        a.lastOpened = "Sesi direset — login lagi";
        baseLen.remove(a.id); baseTail.remove(a.id);
        cancelNotification(a.id); cancelApprovalNotification(a.id);
        saveAccounts();
        toast("Sesi " + a.label + " direset");
        if ("sessions".equals(screen)) showSessions(); else showHome();
    }

    // ---------- workspace / WebView ----------
    void openWorkspace(Account a) {
        if (!multiProfile && accounts.indexOf(a) != 0) {
            dialog()
                .setTitle("Isolasi sesi tidak didukung")
                .setMessage("WebView di HP ini tidak mendukung profil terpisah, jadi akun selain "
                    + "akun pertama tidak dibuka agar cookie/login tidak tercampur.")
                .setPositiveButton("Mengerti", null)
                .show();
            return;
        }
        closeChildWindows();
        workspaceId = a.id;
        a.unread = 0;
        recordStat("opens");
        a.lastOpened = "Terakhir dibuka barusan";
        frontIndex = accounts.indexOf(a);
        saveAccounts();
        cancelNotification(a.id);
        cancelApprovalNotification(a.id);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(tema.latar);

        LinearLayout bar = row();
        bar.setBackgroundColor(tema.permukaan);
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));
        Button home = btn("Home", tema.wadah, tema.teks);
        home.setOnClickListener(v -> showHome());
        bar.addView(home);
        Button switcher = btn(a.label + " ▾", tema.primer, tema.diPrimer);
        switcher.setOnClickListener(v -> {
            String[] labels = new String[accounts.size()];
            for (int i = 0; i < accounts.size(); i++)
                labels[i] = accounts.get(i).label
                    + (accounts.get(i).unread > 0 ? "  ●" + accounts.get(i).unread : "");
            dialog().setTitle("Ganti akun")
                .setItems(labels, (d, which) -> openWorkspace(accounts.get(which)))
                .show();
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        swLp.setMargins(dp(6), 0, dp(6), 0);
        switcher.setLayoutParams(swLp);
        bar.addView(switcher);
        Button reload = btn("Reload", tema.wadah, tema.teks);
        reload.setOnClickListener(v -> {
            WebView w = warm.get(a.id);
            if (w != null) w.reload();
        });
        bar.addView(reload);
        Button sync = btn("Sync", tema.wadah, tema.teks);
        sync.setOnClickListener(v -> {
            WebView w = warm.get(a.id);
            if (w != null) { scan(a.id, w, false); toast("Sync kuota…"); }
        });
        LinearLayout.LayoutParams syLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        syLp.leftMargin = dp(6);
        sync.setLayoutParams(syLp);
        bar.addView(sync);
        page.addView(bar);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(ColorStateList.valueOf(tema.primer));
        page.addView(progress, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        FrameLayout holder = new FrameLayout(this);
        workspaceHolder = holder;
        WebView wv = getOrCreateWebView(a);
        if (wv.getParent() instanceof ViewGroup) ((ViewGroup) wv.getParent()).removeView(wv);
        holder.addView(wv, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        page.addView(holder, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setScreen("workspace", page);
        wv.onResume();
        wv.resumeTimers();
        handler.postDelayed(() -> scan(a.id, wv, false), 2500);
    }

    WebView getOrCreateWebView(Account a) {
        WebView existing = warm.get(a.id);
        if (existing != null) return existing;
        while (warm.size() >= MAX_WARM) {
            String victim = null;
            for (String id : warm.keySet()) if (!id.equals(workspaceId)) { victim = id; break; }
            if (victim == null) break;
            destroyWebView(victim);
        }
        WebView wv = new WebView(this);
        configureWebView(wv, a, null, false);
        warm.put(a.id, wv);
        wv.loadUrl(BASE_URL);
        return wv;
    }

    // ---------- Ruang Tim (grup web Thoriq + Kavi + Gesho + Gemini) ----------
    void showTim() {
        workspaceId = null;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(tema.latar);

        LinearLayout bar = row();
        bar.setBackgroundColor(tema.permukaan);
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));
        TextView title = tv("Ruang Tim", 16, tema.teks, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMargins(dp(6), 0, dp(6), 0);
        title.setLayoutParams(tlp);
        bar.addView(title);
        Button reload = btn("Muat ulang", tema.wadah, tema.teks);
        reload.setTextSize(13);
        reload.setOnClickListener(v -> { if (timWebView != null) timWebView.reload(); });
        bar.addView(reload);
        Button browser = btn("Buka di browser", tema.wadah, tema.teks);
        browser.setTextSize(13);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.leftMargin = dp(6);
        browser.setLayoutParams(blp);
        browser.setOnClickListener(v -> {
            String url = timWebView != null && timWebView.getUrl() != null
                ? timWebView.getUrl() : TIM_URL;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception e) {
                toast("Tidak ada browser untuk membuka Ruang Tim");
            }
        });
        bar.addView(browser);
        page.addView(bar);

        timProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        timProgress.setMax(100);
        timProgress.setProgressTintList(ColorStateList.valueOf(tema.primer));
        page.addView(timProgress, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        WebView wv = getOrCreateTimWebView();
        if (wv.getParent() instanceof ViewGroup) ((ViewGroup) wv.getParent()).removeView(wv);
        page.addView(wv, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setScreen("tim", page);
        wv.onResume();
        wv.resumeTimers();
    }

    WebView getOrCreateTimWebView() {
        if (timWebView != null) return timWebView;
        WebView wv = new WebView(this);
        configureTimWebView(wv);
        timWebView = wv;
        wv.loadUrl(TIM_URL);
        return wv;
    }

    void configureTimWebView(WebView wv) {
        // Profil cookie khusus Ruang Tim, terpisah dari profil akun muse.ai.
        // Bila perangkat tidak mendukung multi-profil, WebView ini memakai
        // cookie jar default aplikasi (domainnya beda dari muse.ai, jadi
        // sesi login ruang tidak tercampur sesi akun).
        if (multiProfile) {
            try {
                ProfileStore.getInstance().getOrCreateProfile(TIM_PROFILE);
                WebViewCompat.setProfile(wv, TIM_PROFILE);
            } catch (Exception ignored) {}
        }
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setAllowFileAccess(false);
        // Perlu true agar file pilihan pemilih Android (content://) bisa
        // dibaca WebView saat diunggah lewat tombol lampiran Ruang Tim.
        s.setAllowContentAccess(true);
        // Ruang Tim murni https satu host: mixed content ditolak penuh.
        // Cleartext di manifest tetap mati.
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        try {
            String ua = s.getUserAgentString();
            if (ua != null && ua.contains("; wv")) {
                s.setUserAgentString(ua.replace("; wv", "")
                    .replaceAll("Version/[0-9.]+ ", ""));
            }
        } catch (Exception ignored) {}
        // Cookie pihak pertama saja (login Jason di ruang tersimpan di profil
        // Tim); cookie pihak ketiga tidak diizinkan di tab ini.
        try {
            CookieManager cm = null;
            if (multiProfile) {
                try {
                    if (ProfileStore.getInstance().getProfile(TIM_PROFILE) != null)
                        cm = ProfileStore.getInstance().getProfile(TIM_PROFILE).getCookieManager();
                } catch (Exception ignored) {}
            }
            if (cm != null) {
                cm.setAcceptCookie(true);
                cm.setAcceptThirdPartyCookies(wv, false);
            } else {
                CookieManager global = CookieManager.getInstance();
                global.setAcceptCookie(true);
                global.setAcceptThirdPartyCookies(wv, false);
            }
        } catch (Exception ignored) {}

        wv.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri uri = req.getUrl();
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
                String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
                if ("https".equals(scheme)) {
                    if (TIM_HOST.equals(host)) return false;
                    // Tautan keluar dari Ruang Tim dibuka di browser eksternal.
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception e) {
                        toast("Tidak ada browser untuk membuka tautan itu");
                    }
                    return true;
                }
                if ("blob".equals(scheme) || "data".equals(scheme)) {
                    // Sama seperti workspace: navigasi blob/data bukan unduhan,
                    // biarkan WebView memuatnya; unduhan sebenarnya lewat
                    // DownloadListener.
                    addWebLog("[tim/navigasi] " + scheme + ": dibiarkan dimuat WebView"
                        + " main=" + req.isForMainFrame());
                    return false;
                }
                if ("http".equals(scheme)) {
                    Uri upgraded = uri.buildUpon().scheme("https").build();
                    if (TIM_HOST.equals(host)) {
                        view.loadUrl(upgraded.toString());
                    } else {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, upgraded));
                        } catch (Exception e) {
                            toast("Tidak ada browser untuk membuka tautan itu");
                        }
                    }
                    return true;
                }
                if ("intent".equals(scheme) || "file".equals(scheme)
                        || "content".equals(scheme) || "javascript".equals(scheme)) {
                    toast("Tautan " + scheme + " ditolak demi keamanan");
                    return true;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception e) {
                    toast("Tidak ada aplikasi untuk membuka tautan " + scheme);
                }
                return true;
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest req,
                                                  WebResourceError err) {
                addWebLog("[tim/error] kode=" + err.getErrorCode() + " " + err.getDescription()
                    + " main=" + req.isForMainFrame() + " " + safeUrl(req.getUrl().toString()));
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest req,
                                                      WebResourceResponse resp) {
                addWebLog("[tim/http] " + resp.getStatusCode() + " " + resp.getReasonPhrase()
                    + " main=" + req.isForMainFrame() + " " + safeUrl(req.getUrl().toString()));
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler,
                                                     SslError err) {
                addWebLog("[tim/ssl] kode=" + err.getPrimaryError() + " " + safeUrl(err.getUrl()));
                handler.cancel();
            }
        });
        wv.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(ConsoleMessage cm) {
                addWebLog("[tim/konsol/" + cm.messageLevel() + "] "
                    + safeConsoleText(cm.message())
                    + " @" + safeUrl(cm.sourceId()) + ":" + cm.lineNumber());
                return true;
            }
            @Override public void onProgressChanged(WebView view, int p) {
                if (timProgress != null && "tim".equals(screen)) {
                    timProgress.setProgress(p);
                    timProgress.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
                }
            }
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb,
                                                       FileChooserParams params) {
                return showFileChooser(cb, params);
            }
        });
        wv.setDownloadListener((url, ua, disposition, mime, len) ->
            enqueueDownload(TIM_PROFILE, wv, url, ua, disposition, mime));
    }


    // ---------- log web diagnostik (tanpa cookie/token/query) ----------
    void loadWebLog() {
        webLog.clear();
        try {
            JSONArray arr = new JSONArray(prefs.getString("webLog", "[]"));
            for (int i = 0; i < arr.length(); i++) webLog.add(arr.optString(i, ""));
        } catch (Exception ignored) {}
        while (webLog.size() > 50) webLog.remove(0);
    }

    void addWebLog(String entry) {
        try {
            String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
            webLog.add(time + " " + entry);
            while (webLog.size() > 50) webLog.remove(0);
            JSONArray arr = new JSONArray();
            for (String e : webLog) arr.put(e);
            if (prefs != null) prefs.edit().putString("webLog", arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    // URL untuk log: cukup scheme+host+path. Query/fragment (bisa berisi
    // token) dan userinfo tidak pernah dicatat.
    static String safeUrl(String raw) {
        if (raw == null || raw.isEmpty()) return "(tanpa URL)";
        try {
            Uri u = Uri.parse(raw);
            String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase(Locale.ROOT);
            if (!"https".equals(scheme) && !"http".equals(scheme)) return scheme + ":…";
            String host = u.getHost() == null ? "?" : u.getHost();
            String path = u.getPath() == null ? "" : u.getPath();
            if (path.length() > 120) path = path.substring(0, 120) + "…";
            return scheme + "://" + host + path;
        } catch (Exception e) {
            return "(URL tidak terbaca)";
        }
    }

    // Pesan konsol bisa memuat URL ber-token: sanitasi URL di dalamnya,
    // lalu potong agar log tetap ringkas.
    static String safeConsoleText(String msg) {
        if (msg == null) return "";
        String out = msg.replaceAll("https?://[^\\s'\"\\)\\]]+", "URL");
        out = out.replaceAll("[A-Za-z0-9_\\-]{40,}", "[panjang]");
        if (out.length() > 300) out = out.substring(0, 300) + "…";
        return out;
    }

    String webLogText() {
        if (webLog.isEmpty()) return "(log kosong — buka Space dulu, lalu kembali ke sini)";
        StringBuilder b = new StringBuilder();
        for (String e : webLog) b.append(e).append("\n");
        return b.toString().trim();
    }

    void configureWebView(WebView wv, Account a, ProgressBar childProgress, boolean isChild) {
        if (multiProfile) {
            try {
                ProfileStore.getInstance().getOrCreateProfile(a.id);
                WebViewCompat.setProfile(wv, a.id);
            } catch (Exception ignored) {}
        }
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        // COMPATIBILITY (bukan ALWAYS_ALLOW): sebagian subresource pasif
        // http (mis. gambar) diizinkan seperti browser modern, script/
        // fetch http tetap diblokir. Cleartext di manifest tetap mati.
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        // Space/tautan muse.ai sering dibuka via window.open/target=_blank.
        // Tanpa multiple windows, ketukan itu tidak terjadi apa-apa.
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        // UA default WebView mengandung penanda "; wv" (dan "Version/4.0")
        // yang kadang ditolak API/iframe Space. Buang penanda itu saja;
        // sisa UA tetap Chrome Android asli perangkat ini.
        try {
            String ua = s.getUserAgentString();
            if (ua != null && ua.contains("; wv")) {
                s.setUserAgentString(ua.replace("; wv", "")
                    .replaceAll("Version/[0-9.]+ ", ""));
            }
        } catch (Exception ignored) {}
        // Space muse.ai memuat iframe/API dari origin lain yang butuh
        // cookie sesi; WebView menolak cookie pihak ketiga secara default,
        // yang muncul sebagai "Failed to fetch" di dalam Space. Izinkan
        // per WebView ini (jalur utama dan child popup sama-sama lewat
        // configureWebView), memakai CookieManager profil akun bila ada.
        try {
            CookieManager cm = null;
            if (multiProfile) {
                try {
                    if (ProfileStore.getInstance().getProfile(a.id) != null)
                        cm = ProfileStore.getInstance().getProfile(a.id).getCookieManager();
                } catch (Exception ignored) {}
            }
            if (cm != null) {
                cm.setAcceptCookie(true);
                cm.setAcceptThirdPartyCookies(wv, true);
            }
            CookieManager global = CookieManager.getInstance();
            global.setAcceptCookie(true);
            global.setAcceptThirdPartyCookies(wv, true);
        } catch (Exception ignored) {}

        wv.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri uri = req.getUrl();
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
                if ("https".equals(scheme)) return false;
                if ("blob".equals(scheme) || "data".equals(scheme)) {
                    // Space muse.ai dibuka lewat navigasi blob:/data: (iframe/
                    // halaman). Itu BUKAN unduhan lampiran: biarkan WebView
                    // memuatnya seperti browser biasa agar Space tampil.
                    // Unduhan blob/data yang sebenarnya tetap masuk lewat
                    // DownloadListener -> enqueueDownload di bawah.
                    addWebLog("[navigasi] " + scheme + ": dibiarkan dimuat WebView"
                        + " main=" + req.isForMainFrame());
                    return false;
                }
                if ("http".equals(scheme)) {
                    view.loadUrl(uri.buildUpon().scheme("https").build().toString());
                    return true;
                }
                if ("intent".equals(scheme) || "file".equals(scheme)
                        || "content".equals(scheme) || "javascript".equals(scheme)) {
                    toast("Tautan " + scheme + " ditolak demi keamanan");
                    return true;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception e) {
                    toast("Tidak ada aplikasi untuk membuka tautan " + scheme);
                }
                return true;
            }
            @Override public void onPageFinished(WebView view, String url) {
                if (!isChild && url != null && url.contains("muse.ai")) scan(a.id, view, false);
            }
            @Override public void onReceivedError(WebView view, WebResourceRequest req,
                                                  WebResourceError err) {
                addWebLog("[error] kode=" + err.getErrorCode() + " " + err.getDescription()
                    + " main=" + req.isForMainFrame() + " " + safeUrl(req.getUrl().toString()));
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest req,
                                                      WebResourceResponse resp) {
                addWebLog("[http] " + resp.getStatusCode() + " " + resp.getReasonPhrase()
                    + " main=" + req.isForMainFrame() + " " + safeUrl(req.getUrl().toString()));
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler,
                                                     SslError err) {
                // Dicatat saja; sertifikat bermasalah tetap ditolak, tidak di-bypass.
                addWebLog("[ssl] kode=" + err.getPrimaryError() + " " + safeUrl(err.getUrl()));
                handler.cancel();
            }
        });
        wv.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(ConsoleMessage cm) {
                addWebLog("[konsol/" + cm.messageLevel() + "] "
                    + safeConsoleText(cm.message())
                    + " @" + safeUrl(cm.sourceId()) + ":" + cm.lineNumber());
                return true;
            }
            @Override public void onProgressChanged(WebView view, int p) {
                ProgressBar pb = isChild ? childProgress : progress;
                if (pb != null && (isChild || a.id.equals(workspaceId))) {
                    pb.setProgress(p);
                    pb.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
                }
            }
            @Override public boolean onCreateWindow(WebView view, boolean isDialog,
                                                      boolean isUserGesture, Message resultMsg) {
                return createChildWindow(a, resultMsg);
            }
            @Override public void onCloseWindow(WebView window) {
                closeChildWindow(window);
            }
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> cb,
                                                       FileChooserParams params) {
                return showFileChooser(cb, params);
            }
        });
        wv.setDownloadListener((url, ua, disposition, mime, len) ->
            enqueueDownload(a.id, wv, url, ua, disposition, mime));
    }

    // Popup/new window (mis. Space muse.ai): child WebView dengan profil
    // akun yang sama, ditampilkan sebagai overlay penuh di workspace.
    boolean createChildWindow(Account a, Message resultMsg) {
        if (workspaceHolder == null || !"workspace".equals(screen)
                || !a.id.equals(workspaceId)) return false;
        if (childWindows.size() >= 3) {
            toast("Terlalu banyak jendela terbuka, tutup dulu salah satu");
            return false;
        }
        WebView child = new WebView(this);
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        configureWebView(child, a, pb, true);

        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setBackgroundColor(tema.latar);
        LinearLayout bar = row();
        bar.setBackgroundColor(tema.permukaan);
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));
        Button close = btn("✕ Tutup", tema.primer, tema.diPrimer);
        close.setOnClickListener(v -> closeChildWindow(child));
        bar.addView(close);
        TextView title = tv("Ruang / jendela baru — " + a.label, 14, tema.teks, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMargins(dp(10), 0, dp(6), 0);
        title.setLayoutParams(tlp);
        bar.addView(title);
        overlay.addView(bar);
        overlay.addView(pb, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));
        overlay.addView(child, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        workspaceHolder.addView(overlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        childWindows.add(child);
        childOverlays.put(child, overlay);
        childAccountId = a.id;
        WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
        transport.setWebView(child);
        resultMsg.sendToTarget();
        return true;
    }

    void closeChildWindow(WebView child) {
        if (child == null) return;
        childWindows.remove(child);
        View overlay = childOverlays.remove(child);
        if (childWindows.isEmpty()) childAccountId = null;
        try {
            if (overlay != null && overlay.getParent() instanceof ViewGroup)
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            if (child.getParent() instanceof ViewGroup)
                ((ViewGroup) child.getParent()).removeView(child);
            child.stopLoading();
            child.loadUrl("about:blank");
            child.clearHistory();
            child.removeAllViews();
            child.destroy();
        } catch (Exception ignored) {}
    }

    void closeChildWindows() {
        for (WebView child : new ArrayList<>(childWindows)) closeChildWindow(child);
        childAccountId = null;
    }

    // Pemilih file Android untuk <input type=file> di semua WebView
    // (akun Muse, popup, dan tab Tim/Ruang Tim). Tanpa onShowFileChooser,
    // tombol lampiran halaman web tidak bereaksi sama sekali di WebView.
    // Satu file; tipe mengikuti atribut accept halaman (gambar/video/file
    // umum), tanpa accept berarti semua tipe boleh dipilih.
    boolean showFileChooser(ValueCallback<Uri[]> cb, WebChromeClient.FileChooserParams params) {
        if (fileCallback != null) fileCallback.onReceiveValue(null);
        fileCallback = cb;
        try {
            Intent intent = params.createIntent();
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            String[] accept = params.getAcceptTypes();
            java.util.List<String> mimes = new ArrayList<>();
            if (accept != null) {
                for (String a : accept) {
                    if (a == null) continue;
                    for (String part : a.split(",")) {
                        String t = part.trim().toLowerCase(Locale.ROOT);
                        if (t.contains("/")) mimes.add(t);
                    }
                }
            }
            if (!mimes.isEmpty()) {
                intent.setType(mimes.size() == 1 ? mimes.get(0) : "*/*");
                if (mimes.size() > 1)
                    intent.putExtra(Intent.EXTRA_MIME_TYPES,
                        mimes.toArray(new String[0]));
            } else if (intent.getType() == null) {
                intent.setType("*/*");
            }
            startActivityForResult(
                Intent.createChooser(intent, "Pilih file"), FILE_CHOOSER);
            return true;
        } catch (Exception e) {
            addWebLog("[file] pemilih gagal dibuka: " + e.getClass().getSimpleName());
            toast("Pemilih file tidak bisa dibuka");
            if (fileCallback != null) fileCallback.onReceiveValue(null);
            fileCallback = null;
            return false;
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER && fileCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    result = new Uri[data.getClipData().getItemCount()];
                    for (int i = 0; i < result.length; i++)
                        result[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
            }
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    // ---------- downloads (https / blob / data) ----------
    void enqueueDownload(String accountId, WebView wv, String url, String ua,
                         String disposition, String mime) {
        try {
            if (url == null || url.isEmpty()) { toast("Tautan unduhan kosong"); return; }
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            switch (scheme) {
                case "https":
                    enqueueHttpsDownload(accountId, url, ua, disposition, mime);
                    break;
                case "http": {
                    String upgraded = uri.buildUpon().scheme("https").build().toString();
                    toast("Unduhan http dialihkan ke https");
                    enqueueHttpsDownload(accountId, upgraded, ua, disposition, mime);
                    break;
                }
                case "blob":
                    startBlobDownload(wv, url, disposition, mime);
                    break;
                case "data":
                    startDataDownload(url, disposition, mime);
                    break;
                case "intent":
                case "file":
                case "content":
                case "javascript":
                case "about":
                    toast("Unduhan " + scheme + " ditolak demi keamanan");
                    break;
                default:
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                        toast("Membuka tautan " + scheme + " di aplikasi eksternal");
                    } catch (Exception e) {
                        toast("Skema unduhan " + scheme + " tidak didukung");
                    }
                    break;
            }
        } catch (Exception e) {
            toast("Gagal memulai unduhan");
        }
    }

    void enqueueHttpsDownload(String accountId, String url, String ua,
                              String disposition, String mime) {
        String fileName = sanitizeFileName(URLUtil.guessFileName(url, disposition, mime), mime);
        DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
        req.setMimeType(mime);
        String cookie = null;
        try {
            if (multiProfile && ProfileStore.getInstance().getProfile(accountId) != null)
                cookie = ProfileStore.getInstance().getProfile(accountId).getCookieManager().getCookie(url);
            else cookie = CookieManager.getInstance().getCookie(url);
        } catch (Exception ignored) {}
        if (cookie != null && !cookie.isEmpty()) req.addRequestHeader("Cookie", cookie);
        if (ua != null && !ua.isEmpty()) req.addRequestHeader("User-Agent", ua);
        req.setTitle(fileName);
        req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
        DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        dm.enqueue(req);
        toast("Mengunduh " + fileName);
    }

    String sanitizeFileName(String name, String mime) {
        if (name == null) name = "";
        name = name.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        name = name.replaceAll("[\\x00-\\x1F\\x7F<>:\"|?*]", "_").trim();
        while (name.startsWith(".")) name = name.substring(1).trim();
        String ext = null;
        if (mime != null && !mime.isEmpty()) {
            String cleanMime = mime.split(";")[0].trim().toLowerCase(Locale.ROOT);
            ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(cleanMime);
            if (ext == null && "application/vnd.android.package-archive".equals(cleanMime)) ext = "apk";
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (name.isEmpty() || lower.equals("downloadfile") || lower.equals("downloadfile.bin")
                || lower.equals("bin")) {
            name = "unduhan-muse" + (ext != null ? "." + ext : "");
        } else if (!name.contains(".") && ext != null) {
            name = name + "." + ext;
        }
        if (name.length() > 120) {
            int dot = name.lastIndexOf('.');
            String suffix = (dot > 0 && name.length() - dot <= 10) ? name.substring(dot) : "";
            name = name.substring(0, 120 - suffix.length()) + suffix;
        }
        return name;
    }

    static class DownloadSink {
        OutputStream out;
        Uri uri;
        File file;
        String displayName;
        boolean publicDownloads;
    }

    DownloadSink openDownloadSink(String fileName, String mime) throws Exception {
        DownloadSink sink = new DownloadSink();
        sink.displayName = fileName;
        String cleanMime = (mime == null || mime.isEmpty())
            ? "application/octet-stream" : mime.split(";")[0].trim();
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            cv.put(MediaStore.Downloads.MIME_TYPE, cleanMime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            cv.put(MediaStore.Downloads.IS_PENDING, 1);
            sink.uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (sink.uri == null) throw new java.io.IOException("MediaStore menolak file unduhan");
            sink.out = getContentResolver().openOutputStream(sink.uri, "w");
            if (sink.out == null) throw new java.io.IOException("Tidak bisa membuka file unduhan");
            sink.publicDownloads = true;
        } else {
            // Android 8-9 tanpa izin storage: simpan di folder aplikasi.
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir == null) dir = new File(getFilesDir(), "Downloads");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, fileName);
            int dot = fileName.lastIndexOf('.');
            String base = dot > 0 ? fileName.substring(0, dot) : fileName;
            String suffix = dot > 0 ? fileName.substring(dot) : "";
            int n = 1;
            while (f.exists()) {
                sink.displayName = base + " (" + n + ")" + suffix;
                f = new File(dir, sink.displayName);
                n++;
            }
            sink.file = f;
            sink.out = new FileOutputStream(f);
        }
        return sink;
    }

    void commitDownloadSink(DownloadSink sink) throws Exception {
        sink.out.flush();
        sink.out.close();
        sink.out = null;
        if (sink.uri != null && Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.IS_PENDING, 0);
            getContentResolver().update(sink.uri, cv, null, null);
        }
    }

    void abortDownloadSink(DownloadSink sink) {
        if (sink == null) return;
        try { if (sink.out != null) sink.out.close(); } catch (Exception ignored) {}
        sink.out = null;
        try { if (sink.uri != null) getContentResolver().delete(sink.uri, null, null); }
        catch (Exception ignored) {}
        try { if (sink.file != null) sink.file.delete(); } catch (Exception ignored) {}
    }

    String savedToast(DownloadSink sink) {
        return sink.publicDownloads
            ? "Tersimpan di Downloads: " + sink.displayName
            : "Tersimpan di folder aplikasi Downloads: " + sink.displayName;
    }

    void startDataDownload(String url, String disposition, String mimeHint) {
        int comma = url.indexOf(',');
        if (comma < 0) { toast("URL data tidak valid"); return; }
        String header = url.substring(5, comma);
        String payload = url.substring(comma + 1);
        boolean base64 = header.toLowerCase(Locale.ROOT).endsWith(";base64");
        String mime = mimeHint;
        String headerMime = header.replaceAll("(?i);base64$", "").split(";")[0].trim();
        if (headerMime.contains("/")) mime = headerMime;
        if (mime == null || mime.isEmpty()) mime = "text/plain";
        long estimated = base64 ? (long) payload.length() * 3 / 4 : payload.length();
        if (estimated > MAX_DOWNLOAD_BYTES) {
            toast("Unduhan terlalu besar (maks " + humanBytes(MAX_DOWNLOAD_BYTES) + ")");
            return;
        }
        String fileName = sanitizeFileName(URLUtil.guessFileName(url, disposition, mime), mime);
        toast("Mengunduh " + fileName);
        final String finalMime = mime;
        new Thread(() -> {
            DownloadSink sink = null;
            try {
                byte[] bytes = base64
                    ? Base64.decode(payload, Base64.DEFAULT)
                    : percentDecode(payload);
                if (bytes.length > MAX_DOWNLOAD_BYTES)
                    throw new java.io.IOException("Unduhan terlalu besar (maks "
                        + humanBytes(MAX_DOWNLOAD_BYTES) + ")");
                sink = openDownloadSink(fileName, finalMime);
                sink.out.write(bytes);
                commitDownloadSink(sink);
                final DownloadSink done = sink;
                handler.post(() -> toast(savedToast(done)));
            } catch (Exception e) {
                abortDownloadSink(sink);
                handler.post(() -> toast("Unduhan gagal: " + e.getMessage()));
            }
        }).start();
    }

    byte[] percentDecode(String s) throws Exception {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '%' && i + 2 < s.length()) {
                int hi = Character.digit(s.charAt(i + 1), 16);
                int lo = Character.digit(s.charAt(i + 2), 16);
                if (hi >= 0 && lo >= 0) {
                    out.write((hi << 4) + lo);
                    i += 2;
                    continue;
                }
            }
            byte[] b = String.valueOf(c).getBytes("UTF-8");
            out.write(b, 0, b.length);
        }
        return out.toByteArray();
    }

    boolean isMuseHost(String host) {
        return host != null && (host.equals("muse.ai") || host.endsWith(".muse.ai"));
    }

    void startBlobDownload(WebView wv, String url, String disposition, String mime) {
        if (blobDownloadActive) {
            toast("Tunggu unduhan blob sebelumnya selesai");
            return;
        }
        String inner = url.length() > 5 ? url.substring(5) : "";
        String blobHost = Uri.parse(inner).getHost();
        String pageHost = (wv != null && wv.getUrl() != null)
            ? Uri.parse(wv.getUrl()).getHost() : null;
        if (wv == null || !inner.toLowerCase(Locale.ROOT).startsWith("https://")
                || !isMuseHost(blobHost) || !isMuseHost(pageHost)) {
            toast("Unduhan blob ditolak: bukan dari halaman muse.ai");
            return;
        }
        blobDownloadActive = true;
        new BlobDownloadJob(wv, url, disposition, mime).start();
    }

    class BlobDownloadJob {
        final WebView wv;
        final String blobUrl, disposition, mimeHint;
        final long deadline = System.currentTimeMillis() + 5 * 60 * 1000L;
        DownloadSink sink;
        AlertDialog dialog;
        ProgressBar bar;
        TextView label;
        String fileName, mime;
        long total = -1, written = 0;
        boolean finished = false;

        BlobDownloadJob(WebView wv, String blobUrl, String disposition, String mimeHint) {
            this.wv = wv;
            this.blobUrl = blobUrl;
            this.disposition = disposition;
            this.mimeHint = mimeHint;
        }

        void start() {
            bar = new ProgressBar(MainActivity.this, null,
                android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);
            label = tv("Menyiapkan unduhan…", 14, tema.teks, false);
            LinearLayout box = column(16);
            box.addView(label);
            box.addView(bar);
            dialog = dialog()
                .setTitle("Mengunduh file")
                .setView(box)
                .setCancelable(false)
                .setNegativeButton("Batal", (d, w) -> cancel())
                .create();
            dialog.show();
            String js = "(function(){try{"
                + "if(!location.hostname||!(location.hostname==='muse.ai'"
                + "||location.hostname.endsWith('.muse.ai')))return 'blocked';"
                + "var d={state:'loading',offset:0,size:0,type:'',chunk:'',chunkLen:0,msg:''};"
                + "window.__kaviDl=d;"
                + "fetch(" + JSONObject.quote(blobUrl) + ")"
                + ".then(function(r){return r.blob();})"
                + ".then(function(b){d.blob=b;d.size=b.size;d.type=b.type||'';d.state='ready';})"
                + ".catch(function(e){d.state='error';d.msg=String(e&&e.message||e);});"
                + "return 'started';}catch(e){return 'error';}})()";
            try {
                wv.evaluateJavascript(js, value -> {
                    if (value != null && value.contains("blocked"))
                        fail("bukan dari halaman muse.ai");
                    else pollDelayed(200);
                });
            } catch (Exception e) {
                fail(e.getMessage());
            }
        }

        void pollDelayed(long ms) {
            handler.postDelayed(this::poll, ms);
        }

        void poll() {
            if (finished) return;
            if (System.currentTimeMillis() > deadline) {
                fail("waktu habis menunggu data file");
                return;
            }
            String js = "(function(){var d=window.__kaviDl;"
                + "if(!d)return JSON.stringify({state:'none'});"
                + "if(d.state==='chunkReady'){"
                + "var out={state:'chunk',data:d.chunk,len:d.chunkLen,size:d.size,"
                + "type:d.type,offset:d.offset};"
                + "d.offset+=d.chunkLen;d.chunk='';"
                + "d.state=(d.offset>=d.size)?'done':'ready';"
                + "return JSON.stringify(out);}"
                + "return JSON.stringify({state:d.state,size:d.size||0,type:d.type||'',"
                + "offset:d.offset||0,msg:d.msg||''});})()";
            try {
                wv.evaluateJavascript(js, this::handlePoll);
            } catch (Exception e) {
                fail(e.getMessage());
            }
        }

        void handlePoll(String value) {
            if (finished) return;
            try {
                if (value == null || "null".equals(value)) { pollDelayed(200); return; }
                Object parsed = new JSONTokener(value).nextValue();
                if (!(parsed instanceof String)) { pollDelayed(200); return; }
                JSONObject o = new JSONObject((String) parsed);
                String state = o.optString("state", "");
                switch (state) {
                    case "loading":
                    case "chunking":
                        pollDelayed(150);
                        break;
                    case "ready":
                        if (!openSinkIfNeeded(o)) return;
                        if (total == 0) { finish(); return; }
                        requestChunk();
                        pollDelayed(100);
                        break;
                    case "chunk": {
                        if (!openSinkIfNeeded(o)) return;
                        byte[] bytes = Base64.decode(o.optString("data", ""), Base64.DEFAULT);
                        if (bytes.length != o.optInt("len", -1))
                            throw new java.io.IOException("potongan file rusak");
                        sink.out.write(bytes);
                        written += bytes.length;
                        if (written > MAX_DOWNLOAD_BYTES)
                            throw new java.io.IOException("unduhan terlalu besar (maks "
                                + humanBytes(MAX_DOWNLOAD_BYTES) + ")");
                        updateProgress();
                        if (written >= total) { finish(); return; }
                        requestChunk();
                        pollDelayed(50);
                        break;
                    }
                    case "done":
                        if (!openSinkIfNeeded(o)) return;
                        if (written < total)
                            throw new java.io.IOException("file tidak lengkap");
                        finish();
                        break;
                    case "error":
                        fail(o.optString("msg", "gagal membaca blob"));
                        break;
                    default:
                        fail("data blob tidak ditemukan di halaman");
                        break;
                }
            } catch (Exception e) {
                fail(e.getMessage());
            }
        }

        boolean openSinkIfNeeded(JSONObject o) throws Exception {
            if (sink != null) return true;
            total = o.optLong("size", -1);
            if (total < 0) throw new java.io.IOException("ukuran file tidak diketahui");
            if (total > MAX_DOWNLOAD_BYTES) {
                fail("file " + humanBytes(total) + " melebihi batas "
                    + humanBytes(MAX_DOWNLOAD_BYTES));
                return false;
            }
            mime = o.optString("type", "");
            if (mime.isEmpty()) mime = mimeHint;
            fileName = sanitizeFileName(
                URLUtil.guessFileName(blobUrl, disposition, mime), mime);
            sink = openDownloadSink(fileName, mime);
            label.setText("Mengunduh " + fileName + "… 0%");
            return true;
        }

        void requestChunk() {
            String js = "(function(){var d=window.__kaviDl;"
                + "if(!d||d.state!=='ready')return d?d.state:'none';"
                + "if(d.offset>=d.size){d.state='done';return 'done';}"
                + "d.state='chunking';"
                + "var end=Math.min(d.size,d.offset+" + BLOB_CHUNK_BYTES + ");"
                + "d.blob.slice(d.offset,end).arrayBuffer().then(function(buf){"
                + "var bytes=new Uint8Array(buf),bin='',i;"
                + "for(i=0;i<bytes.length;i+=8192){"
                + "bin+=String.fromCharCode.apply(null,"
                + "bytes.subarray(i,Math.min(bytes.length,i+8192)));}"
                + "d.chunk=btoa(bin);d.chunkLen=bytes.length;d.state='chunkReady';})"
                + ".catch(function(e){d.state='error';d.msg=String(e&&e.message||e);});"
                + "return 'chunking';})()";
            try { wv.evaluateJavascript(js, null); } catch (Exception ignored) {}
        }

        void updateProgress() {
            int pct = total > 0 ? (int) (written * 100 / total) : 100;
            bar.setProgress(pct);
            label.setText("Mengunduh " + fileName + "… " + pct + "% ("
                + humanBytes(written) + " / " + humanBytes(total) + ")");
        }

        void cleanupJs() {
            try { wv.evaluateJavascript("window.__kaviDl=null;", null); }
            catch (Exception ignored) {}
        }

        void finish() {
            if (finished) return;
            finished = true;
            blobDownloadActive = false;
            cleanupJs();
            try {
                commitDownloadSink(sink);
                if (dialog != null) dialog.dismiss();
                toast(savedToast(sink));
            } catch (Exception e) {
                abortDownloadSink(sink);
                if (dialog != null) dialog.dismiss();
                toast("Unduhan gagal disimpan: " + e.getMessage());
            }
        }

        void fail(String msg) {
            if (finished) return;
            finished = true;
            blobDownloadActive = false;
            cleanupJs();
            abortDownloadSink(sink);
            if (dialog != null) dialog.dismiss();
            toast("Unduhan gagal: " + (msg == null || msg.isEmpty() ? "tidak diketahui" : msg));
        }

        void cancel() {
            if (finished) return;
            finished = true;
            blobDownloadActive = false;
            cleanupJs();
            abortDownloadSink(sink);
            toast("Unduhan dibatalkan");
        }
    }

    void destroyWebView(String id) {
        if (id != null && id.equals(childAccountId)) closeChildWindows();
        WebView w = warm.remove(id);
        if (w == null) return;
        try {
            if (w.getParent() instanceof ViewGroup) ((ViewGroup) w.getParent()).removeView(w);
            w.stopLoading();
            w.loadUrl("about:blank");
            w.clearHistory();
            w.removeAllViews();
            w.destroy();
        } catch (Exception ignored) {}
    }

    void freeRam(boolean keepWorkspace) {
        List<String> ids = new ArrayList<>(warm.keySet());
        int freed = 0;
        for (String id : ids) {
            if (keepWorkspace && id.equals(workspaceId) && "workspace".equals(screen)) continue;
            destroyWebView(id); freed++;
        }
        if (timWebView != null && !(keepWorkspace && "tim".equals(screen))) {
            try {
                if (timWebView.getParent() instanceof ViewGroup)
                    ((ViewGroup) timWebView.getParent()).removeView(timWebView);
                timWebView.stopLoading();
                timWebView.loadUrl("about:blank");
                timWebView.clearHistory();
                timWebView.removeAllViews();
                timWebView.destroy();
            } catch (Exception ignored) {}
            timWebView = null;
            freed++;
        }
        System.gc();
        toast(freed > 0 ? "WebView latar belakang dibebaskan (" + freed + "), login tetap tersimpan"
                        : "Tidak ada WebView latar belakang");
    }

    // ---------- quota + badge scan (read-only, muse.ai only) ----------
    static final String SCAN_JS =
        "(function(){try{"
        + "if(!location.hostname||location.hostname.indexOf('muse.ai')===-1)return JSON.stringify({skip:1});"
        // Kick off a same-origin session fetch (own account only); result is
        // picked up by the next scan. Nothing leaves muse.ai.
        + "try{if(!window.__kaviFetchAt||Date.now()-window.__kaviFetchAt>60000){window.__kaviFetchAt=Date.now();"
        + "fetch('/api/session',{credentials:'same-origin',headers:{'Accept':'application/json'}})"
        + ".then(function(r){return r.text();}).then(function(x){window.__kaviSession=x.slice(0,20000);})"
        + ".catch(function(){});}}catch(e){}"
        + "var t=(document.body?document.body.innerText:'')||'';"
        + "var sess=window.__kaviSession||'';"
        + "var all=t+'\\n'+sess;"
        + "var pcts=[],re=/(\\d{1,3})\\s*%\\s*used/gi,m;"
        + "while((m=re.exec(all))&&pcts.length<4)pcts.push(parseInt(m[1],10));"
        + "var reset='',rm=all.match(/weekly limit resets?(?: on)?\\s+([^\\n\"]+)/i);"
        + "if(rm)reset=rm[1].trim();"
        + "var left='',lm=all.match(/\\(([^)]*(?:left|tokens)[^)]*)\\)/i);"
        + "if(lm)left=lm[1].trim();"
        + "var approvals=0,am=t.match(/(\\d+)\\s+(?:pending\\s+)?(?:approvals?|persetujuan)/i);"
        + "if(am)approvals=parseInt(am[1],10);"
        + "else{var btns=document.querySelectorAll('button,[role=button]'),c=0;"
        + "for(var i=0;i<btns.length;i++){var bt=(btns[i].innerText||'').trim().toLowerCase();"
        + "if(bt==='approve'||bt==='setujui')c++;}approvals=c;}"
        + "var vm='',vmm=sess.match(/\"vm(?:State|Status)?\"\\s*:\\s*\"([^\"]+)\"/i);"
        + "if(vmm)vm=vmm[1];"
        + "var expired=/\"expired\"\\s*:\\s*true/i.test(sess)||/session (?:has )?expired|sesi (?:telah )?kedaluwarsa/i.test(t);"
        + "var tasks=[],lines=t.split('\\n');"
        + "for(var j=0;j<lines.length&&tasks.length<6;j++){var ln=lines[j].trim();"
        + "if(ln.length>3&&ln.length<140&&/scheduled task|tugas terjadwal|jadwal:/i.test(ln))tasks.push(ln);}"
        + "var title=(document.title||'').trim();"
        + "var detected='';"
        + "var nm=sess.match(/\"(?:displayName|companionName|name)\"\\s*:\\s*\"([^\"]{1,60})\"/);"
        + "if(nm)detected=nm[1];"
        + "return JSON.stringify({len:t.length,tail:t.slice(-160),pcts:pcts,reset:reset,left:left,"
        + "approvals:approvals,vm:vm,expired:expired,tasks:tasks.join('\\n'),title:title,detected:detected});"
        + "}catch(e){return JSON.stringify({error:String(e)});}})()";

    void scan(String accountId, WebView wv, boolean background) {
        if (wv == null) return;
        try {
            wv.evaluateJavascript(SCAN_JS, value -> {
                try {
                    if (value == null || "null".equals(value)) return;
                    Object parsed = new JSONTokener(value).nextValue();
                    if (!(parsed instanceof String)) return;
                    JSONObject o = new JSONObject((String) parsed);
                    if (o.optInt("skip", 0) == 1 || o.has("error")) return;
                    Account a = byId(accountId);
                    if (a == null) return;
                    JSONArray pcts = o.optJSONArray("pcts");
                    boolean changed = false;
                    if (pcts != null && pcts.length() > 0) {
                        int w = Math.max(0, Math.min(100, pcts.optInt(0, -1)));
                        if (w != a.weeklyPct) { a.weeklyPct = w; changed = true; }
                        if (pcts.length() > 1) {
                            int ad = Math.max(0, Math.min(100, pcts.optInt(1, -1)));
                            if (ad != a.addPct) { a.addPct = ad; changed = true; }
                        }
                    }
                    String reset = o.optString("reset", "");
                    if (!reset.isEmpty() && !reset.equals(a.weeklyReset)) { a.weeklyReset = reset; changed = true; }
                    String left = o.optString("left", "");
                    if (!left.isEmpty() && !left.equals(a.addLeft)) { a.addLeft = left; changed = true; }

                    // detected name (subtitle only; manual label is never overwritten)
                    String detected = o.optString("detected", "").trim();
                    if (detected.isEmpty()) {
                        String title = o.optString("title", "").trim();
                        if (!title.isEmpty() && !title.equalsIgnoreCase("Muse")
                                && title.length() <= 60 && !title.toLowerCase(Locale.ROOT).contains("muse.ai"))
                            detected = title;
                    }
                    if (!detected.isEmpty() && !detected.equals(a.detectedName)) {
                        a.detectedName = detected; changed = true;
                    }
                    String vm = o.optString("vm", "").trim();
                    if (!vm.isEmpty() && !vm.equals(a.vmStatus)) { a.vmStatus = vm; changed = true; }
                    boolean expired = o.optBoolean("expired", false);
                    if (expired != a.expired) { a.expired = expired; changed = true; }
                    String tasks = o.optString("tasks", "").trim();
                    if (!tasks.isEmpty() && !tasks.equals(a.scheduledTasks)) {
                        a.scheduledTasks = tasks; changed = true;
                    }
                    int approvals = Math.max(0, o.optInt("approvals", 0));
                    boolean approvalGrew = approvals > a.approvals;
                    if (approvals != a.approvals) { a.approvals = approvals; changed = true; }
                    boolean activeHere = "workspace".equals(screen) && accountId.equals(workspaceId);
                    if (approvalGrew && !activeHere && prefs.getBoolean("bgMonitor", true))
                        notifyApproval(a);

                    int len = o.optInt("len", 0);
                    String tail = o.optString("tail", "");
                    if (!background) {
                        baseLen.put(accountId, len);
                        baseTail.put(accountId, tail);
                    } else if (prefs.getBoolean("bgMonitor", true)) {
                        Integer bl = baseLen.get(accountId);
                        String bt = baseTail.get(accountId);
                        if (bl == null) {
                            baseLen.put(accountId, len); baseTail.put(accountId, tail);
                        } else if (len - bl >= 20 && !tail.equals(bt)) {
                            baseLen.put(accountId, len); baseTail.put(accountId, tail);
                            a.unread++;
                            recordStat("messages");
                            changed = true;
                            notifyUnread(a);
                        }
                    }
                    if (changed) {
                        saveAccounts();
                        if ("home".equals(screen)) showHome();
                    }
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel(
                "messages", "Pesan masuk", NotificationManager.IMPORTANCE_DEFAULT));
            nm.createNotificationChannel(new NotificationChannel(
                "approvals", "Persetujuan Muse", NotificationManager.IMPORTANCE_HIGH));
        }
    }

    int notifId(String accountId) { return 1000 + Math.abs(accountId.hashCode() % 100000); }

    void notifyUnread(Account a) {
        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("accountId", a.id);
            PendingIntent pi = PendingIntent.getActivity(this, notifId(a.id), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "messages")
                : new Notification.Builder(this);
            Notification n = b.setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("Pesan baru — " + a.label)
                .setContentText(a.unread + " pesan belum dibaca di Kavi Multi")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.notify(notifId(a.id), n);
        } catch (Exception ignored) {}
    }

    int approvalNotifId(String accountId) { return 200000 + Math.abs(accountId.hashCode() % 100000); }

    void notifyApproval(Account a) {
        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.putExtra("accountId", a.id);
            PendingIntent pi = PendingIntent.getActivity(this, approvalNotifId(a.id), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "approvals")
                : new Notification.Builder(this);
            Notification n = b.setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Approval menunggu — " + a.label)
                .setContentText(a.approvals + " permintaan persetujuan di Kavi Multi")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.notify(approvalNotifId(a.id), n);
        } catch (Exception ignored) {}
    }

    void cancelApprovalNotification(String accountId) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.cancel(approvalNotifId(accountId));
        } catch (Exception ignored) {}
    }

    void cancelNotification(String accountId) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.cancel(notifId(accountId));
        } catch (Exception ignored) {}
    }

    // ---------- sessions page ----------
    void showSessions() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(tema.latar);
        LinearLayout page = column(16);
        scroll.addView(page);
        page.addView(tv("Sesi", 28, tema.teks, true));
        page.addView(tv("WebView hangat di RAM dan profil yang cookie-nya tersimpan.",
            13, tema.teksRedup, false));

        LinearLayout filters = row();
        filters.setPadding(0, dp(14), 0, dp(6));
        String[][] fs = {{"all", "Semua"}, {"active", "Aktif"}, {"new", "Baru"}};
        for (String[] f : fs) {
            boolean sel = f[0].equals(sessionFilter);
            Button b = btn(f[1], sel ? tema.primer : tema.wadah, sel ? tema.diPrimer : tema.teks);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            b.setLayoutParams(lp);
            final String key = f[0];
            b.setOnClickListener(v -> { sessionFilter = key; showSessions(); });
            filters.addView(b);
        }
        page.addView(filters);

        Runtime rt = Runtime.getRuntime();
        long heapUsedMb = (rt.totalMemory() - rt.freeMemory()) / 1048576;
        long perWarmMb = warm.isEmpty() ? 0 : Math.max(1, heapUsedMb / warm.size());
        long weekAgo = System.currentTimeMillis() - 7L * 24 * 3600 * 1000;
        int shown = 0;
        for (Account a : accounts) {
            boolean isWarm = warm.containsKey(a.id);
            boolean isNew = a.createdAt > weekAgo || "Belum dibuka".equals(a.lastOpened);
            if ("active".equals(sessionFilter) && !isWarm) continue;
            if ("new".equals(sessionFilter) && !isNew) continue;
            shown++;
            LinearLayout card = column(14);
            card.setBackground(round(tema.permukaan, 16));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(10);
            card.setLayoutParams(clp);
            LinearLayout top = row();
            top.addView(avatar(a, 44));
            LinearLayout names = column(4);
            names.addView(tv(a.label, 18, tema.teks, true));
            if (!a.detectedName.isEmpty())
                names.addView(tv(a.detectedName, 13, tema.teksRedup, false));
            top.addView(names, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(top);
            StringBuilder info = new StringBuilder();
            info.append(isWarm ? "RAM aktif (estimasi ~" + perWarmMb + " MB dari heap aplikasi)"
                               : "Tidak hangat di RAM").append("\n");
            info.append("Cookie tersimpan: ").append(hasCookie(a) ? "ya" : "tidak / belum login").append("\n");
            info.append(a.lastOpened);
            if (a.expired) info.append("\nSESI KEDALUWARSA — login lagi");
            else if (!a.vmStatus.isEmpty()) info.append("\nVM: ").append(a.vmStatus);
            if (a.unread > 0) info.append("\n").append(a.unread).append(" pesan belum dibaca");
            if (a.approvals > 0) info.append("\n").append(a.approvals).append(" approval menunggu");
            TextView infoTv = tv(info.toString(), 14, tema.teks, false);
            infoTv.setPadding(0, dp(10), 0, dp(10));
            card.addView(infoTv);
            LinearLayout actions = row();
            Button open = btn("Buka", tema.primer, tema.diPrimer);
            open.setOnClickListener(v -> openWorkspace(a));
            actions.addView(open, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button reset = btn("Reset sesi", tema.wadahPeringatan, tema.peringatan);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            rlp.leftMargin = dp(8);
            reset.setLayoutParams(rlp);
            reset.setOnClickListener(v -> resetSessionDialog(a));
            actions.addView(reset);
            card.addView(actions);
            page.addView(card);
        }
        if (shown == 0) {
            TextView empty = tv("Tidak ada akun pada filter ini.", 15, tema.teksRedup, false);
            empty.setPadding(0, dp(18), 0, 0);
            page.addView(empty);
        }
        TextView note = tv("RAM per akun adalah estimasi kasar (heap aplikasi dibagi sesi hangat), "
            + "bukan pengukuran per WebView. Reset sesi menghapus cookie/storage profil itu saja; kartu akun tetap ada.",
            12, tema.teksRedup, false);
        note.setPadding(0, dp(16), 0, 0);
        page.addView(note);
        setScreen("sessions", scroll);
    }

    // ---------- monitor ----------
    void showMonitor() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(tema.latar);
        LinearLayout page = column(16);
        scroll.addView(page);
        page.addView(tv("Monitor", 28, tema.teks, true));

        android.app.ActivityManager am =
            (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
        android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        double totalGb = mi.totalMem / 1073741824.0;
        double usedGb = (mi.totalMem - mi.availMem) / 1073741824.0;
        int ramPct = mi.totalMem > 0 ? (int) ((mi.totalMem - mi.availMem) * 100 / mi.totalMem) : 0;
        Runtime rt = Runtime.getRuntime();
        long heapUsed = (rt.totalMemory() - rt.freeMemory()) / 1048576;
        long heapMax = rt.maxMemory() / 1048576;
        String wvVersion = "tidak diketahui";
        try {
            if (WebView.getCurrentWebViewPackage() != null)
                wvVersion = WebView.getCurrentWebViewPackage().versionName;
        } catch (Exception ignored) {}

        StringBuilder info = new StringBuilder();
        info.append("RAM perangkat: ").append(String.format(Locale.US, "%.1f / %.1f GB (%d%%)", usedGb, totalGb, ramPct)).append("\n");
        info.append("Heap aplikasi: ").append(heapUsed).append(" / ").append(heapMax).append(" MB\n");
        info.append("Storage aplikasi: ").append(humanBytes(dirSize(new File(getApplicationInfo().dataDir)))).append("\n");
        info.append("Versi WebView: ").append(wvVersion).append("\n");
        info.append("Isolasi profil: ").append(multiProfile ? "didukung" : "TIDAK didukung di HP ini").append("\n");
        info.append("Sesi hangat: ").append(warm.size()).append(" / ").append(MAX_WARM).append("\n");
        for (String id : warm.keySet()) {
            Account a = byId(id);
            info.append("  • ").append(a == null ? id : a.label)
                .append(id.equals(workspaceId) && "workspace".equals(screen) ? " (aktif)" : " (latar belakang)")
                .append("\n");
        }
        if (!monitorExtra.isEmpty()) info.append("\n").append(monitorExtra);

        TextView card = tv(info.toString(), 15, tema.teks, false);
        card.setBackground(round(tema.permukaan, 16));
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(16);
        card.setLayoutParams(clp);
        page.addView(card);

        int totalUnread = 0, totalApprovals = 0, expiredCount = 0;
        for (Account a : accounts) {
            totalUnread += a.unread;
            totalApprovals += a.approvals;
            if (a.expired) expiredCount++;
        }
        String ops = "MUSE OPS (best-effort dari halaman akun sendiri)\n"
            + "Total pesan belum dibaca: " + totalUnread + "\n"
            + "Total approval menunggu: " + totalApprovals + "\n"
            + "Akun sesi kedaluwarsa: " + expiredCount + "\n"
            + "Sesi hangat: " + warm.size() + " / " + MAX_WARM;
        TextView opsCard = tv(ops, 15, tema.teks, false);
        opsCard.setBackground(round(tema.permukaan, 16));
        opsCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        olp.topMargin = dp(12);
        opsCard.setLayoutParams(olp);
        page.addView(opsCard);

        // 7-day local activity graph (opens + incoming messages recorded locally)
        TextView graphTitle = tv("Aktivitas 7 hari (lokal)", 17, tema.teks, true);
        graphTitle.setPadding(0, dp(20), 0, dp(4));
        page.addView(graphTitle);
        page.addView(tv("Buka akun + pesan masuk yang tercatat aplikasi ini di HP ini.",
            12, tema.teksRedup, false));
        try {
            JSONObject stats = new JSONObject(prefs.getString("stats", "{}"));
            SimpleDateFormat keyFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", new Locale("id", "ID"));
            int[] values = new int[7];
            String[] labels = new String[7];
            int max = 1;
            for (int i = 6; i >= 0; i--) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_YEAR, -i);
                JSONObject d = stats.optJSONObject(keyFmt.format(cal.getTime()));
                int v = d == null ? 0 : d.optInt("opens", 0) + d.optInt("messages", 0);
                values[6 - i] = v;
                labels[6 - i] = dayFmt.format(cal.getTime());
                if (v > max) max = v;
            }
            for (int i = 0; i < 7; i++) {
                LinearLayout r = row();
                r.setPadding(0, dp(3), 0, dp(3));
                TextView day = tv(labels[i], 13, tema.teksRedup, false);
                day.setLayoutParams(new LinearLayout.LayoutParams(dp(44),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
                r.addView(day);
                FrameLayout track = new FrameLayout(this);
                track.setBackground(round(tema.wadah, 6));
                View bar = new View(this);
                bar.setBackground(round(tema.primer, 6));
                FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    Math.max(dp(4), (int) (dp(200) * (values[i] / (float) max))), dp(16));
                bar.setLayoutParams(blp);
                track.addView(bar);
                r.addView(track, new LinearLayout.LayoutParams(
                    dp(200), ViewGroup.LayoutParams.WRAP_CONTENT));
                TextView val = tv("  " + values[i], 13, tema.teks, true);
                r.addView(val);
                page.addView(r);
            }
        } catch (Exception ignored) {}

        StringBuilder taskText = new StringBuilder();
        for (Account a : accounts) {
            if (!a.scheduledTasks.isEmpty())
                taskText.append(a.label).append(":\n").append(a.scheduledTasks).append("\n");
        }
        TextView taskTitle = tv("Scheduled tasks", 17, tema.teks, true);
        taskTitle.setPadding(0, dp(20), 0, dp(8));
        page.addView(taskTitle);
        TextView taskCard = tv(taskText.length() == 0
                ? "Belum terbaca. Buka akun yang punya tugas terjadwal; teksnya dibaca best-effort dari halamannya."
                : taskText.toString().trim(),
            14, tema.teks, false);
        taskCard.setBackground(round(tema.permukaan, 16));
        taskCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        page.addView(taskCard);

        Button probe = btn("Cek koneksi muse.ai", tema.primer, tema.diPrimer);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = dp(14);
        probe.setLayoutParams(plp);
        probe.setOnClickListener(v -> {
            monitorExtra = "Mengecek muse.ai…";
            showMonitor();
            new Thread(() -> {
                long start = System.nanoTime();
                String result;
                try {
                    HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL).openConnection();
                    c.setRequestMethod("HEAD");
                    c.setConnectTimeout(5000); c.setReadTimeout(5000);
                    c.setInstanceFollowRedirects(true);
                    c.setRequestProperty("User-Agent", "KaviMulti/1.1");
                    int code = c.getResponseCode();
                    long ms = (System.nanoTime() - start) / 1000000;
                    result = "muse.ai: HTTP " + code + " • latensi " + ms + " ms";
                    c.disconnect();
                } catch (Exception e) {
                    result = "muse.ai: gagal dihubungi (" + e.getClass().getSimpleName() + ")";
                }
                final String r = result;
                handler.post(() -> { monitorExtra = r; if ("monitor".equals(screen)) showMonitor(); });
            }).start();
        });
        page.addView(probe);

        Button free = btn("Bebaskan RAM (tutup WebView latar belakang)", tema.wadah, tema.teks);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(10);
        free.setLayoutParams(flp);
        free.setOnClickListener(v -> { freeRam(true); showMonitor(); });
        page.addView(free);

        TextView note = tv("Membebaskan RAM menutup WebView latar belakang saja; cookie dan login tetap tersimpan.",
            13, tema.teksRedup, false);
        note.setPadding(0, dp(12), 0, 0);
        page.addView(note);
        setScreen("monitor", scroll);
    }

    long dirSize(File f) {
        if (f == null || !f.exists()) return 0;
        if (f.isFile()) return f.length();
        long total = 0;
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) total += dirSize(k);
        return total;
    }

    String humanBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1048576) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1073741824) return String.format(Locale.US, "%.1f MB", bytes / 1048576.0);
        return String.format(Locale.US, "%.2f GB", bytes / 1073741824.0);
    }

    // ---------- settings ----------
    void showSettings() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(tema.latar);
        LinearLayout page = column(16);
        scroll.addView(page);
        page.addView(tv("Setelan", 28, tema.teks, true));

        TextView temaTitle = tv("Tampilan", 18, tema.teks, true);
        temaTitle.setPadding(0, dp(18), 0, dp(4));
        page.addView(temaTitle);
        page.addView(tv("Mode malam untuk tampilan aplikasi ini. "
            + "Isi halaman muse.ai dan Ruang Tim tidak berubah.",
            13, tema.teksRedup, false));
        LinearLayout temaRow = row();
        temaRow.setPadding(0, dp(10), 0, dp(4));
        String[][] modes = {{"terang", "Terang"}, {"gelap", "Gelap"},
            {"sistem", "Ikut sistem"}};
        String modeAktif = prefs.getString("temaMode", "sistem");
        for (String[] m : modes) {
            boolean sel = m[0].equals(modeAktif);
            Button b = btn(m[1], sel ? tema.primer : tema.permukaan,
                sel ? tema.diPrimer : tema.teksRedup);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(48), 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            b.setLayoutParams(lp);
            final String key = m[0];
            b.setOnClickListener(v -> {
                prefs.edit().putString("temaMode", key).apply();
                muatTema();
                terapkanTema();
                showSettings();
            });
            temaRow.addView(b);
        }
        page.addView(temaRow);

        page.addView(settingSwitch("Bunyi & getar",
            "Bunyi kecil dan haptic saat membuka akun", "sound", true));
        page.addView(settingSwitch("Pantau pesan latar belakang",
            "WebView hangat (maks " + MAX_WARM + " akun) dipantau untuk badge dan notifikasi",
            "bgMonitor", true));

        // --- in-app updater (for the NEXT update; Android still asks to confirm) ---
        TextView upTitle = tv("Update aplikasi", 18, tema.teks, true);
        upTitle.setPadding(0, dp(22), 0, dp(4));
        page.addView(upTitle);
        page.addView(tv("Versi terinstal: " + CURRENT_VERSION_NAME + " (" + CURRENT_VERSION_CODE + "). "
            + "Isi URL repo GitHub milikmu, contoh https://github.com/USERNAME/kavimulti, "
            + "atau URL update.json HTTPS langsung, lalu cek update. Dari URL repo, aplikasi "
            + "membaca .../releases/latest/download/update.json. "
            + "APK unduhan diverifikasi SHA-256 dan tanda tangannya harus sama dengan aplikasi ini "
            + "sebelum installer Android dibuka. Android tetap meminta konfirmasi pemasangan; "
            + "update diam-diam tidak bisa untuk aplikasi sideload.",
            13, tema.teksRedup, false));
        EditText urlInput = new EditText(this);
        urlInput.setHint("https://github.com/USERNAME/kavimulti");
        urlInput.setText(prefs.getString("updateUrl", ""));
        urlInput.setTextColor(tema.teks);
        urlInput.setHintTextColor(tema.teksRedup);
        urlInput.setSingleLine(true);
        urlInput.setBackground(kotak(tema.permukaan, 16, tema.garisRedup));
        urlInput.setPadding(dp(16), dp(12), dp(16), dp(12));
        urlInput.setMinHeight(dp(52));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.topMargin = dp(10);
        urlInput.setLayoutParams(ulp);
        page.addView(urlInput);
        LinearLayout upRow = row();
        Button saveUrl = btn("Simpan URL", tema.wadah, tema.teks);
        saveUrl.setOnClickListener(v -> {
            String u = urlInput.getText().toString().trim();
            if (!u.isEmpty() && !u.toLowerCase(Locale.ROOT).startsWith("https://")) {
                toast("URL update harus HTTPS");
                return;
            }
            prefs.edit().putString("updateUrl", u).apply();
            updateStatus = u.isEmpty() ? "URL update dikosongkan." : "URL update tersimpan.";
            showSettings();
        });
        upRow.addView(saveUrl, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button checkBtn = btn(updateChecking ? "Mengecek…" : "Cek Update", tema.primer, tema.diPrimer);
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cblp.leftMargin = dp(8);
        checkBtn.setLayoutParams(cblp);
        checkBtn.setOnClickListener(v -> {
            String u = urlInput.getText().toString().trim();
            prefs.edit().putString("updateUrl", u).apply();
            checkForUpdate(false);
        });
        upRow.addView(checkBtn);
        LinearLayout.LayoutParams urLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        urLp.topMargin = dp(8);
        upRow.setLayoutParams(urLp);
        page.addView(upRow);
        page.addView(settingSwitch("Cek update otomatis saat dibuka",
            "Hanya bila URL update sudah diatur; tetap tidak memasang apa pun tanpa konfirmasimu",
            "autoUpdateCheck", false));
        if (!updateStatus.isEmpty()) {
            TextView st = tv(updateStatus, 13, tema.teks, false);
            st.setPadding(0, dp(10), 0, 0);
            page.addView(st);
        }

        Button free = btn("Bebaskan RAM", tema.wadah, tema.teks);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        free.setLayoutParams(flp);
        free.setOnClickListener(v -> freeRam(true));
        page.addView(free);

        // --- log web diagnostik + muat ulang bersih ---
        TextView logTitle = tv("Log web (diagnostik)", 18, tema.teks, true);
        logTitle.setPadding(0, dp(22), 0, dp(4));
        page.addView(logTitle);
        page.addView(tv("50 kejadian web terakhir (error jaringan/HTTP/SSL dan pesan konsol) "
            + "untuk mencari sebab Space gagal dimuat. URL dicatat tanpa query/token; "
            + "cookie dan isi halaman tidak dicatat. Buka Space dulu, lalu salin log ini "
            + "dan kirim ke chat KaviMulti.",
            13, tema.teksRedup, false));
        TextView logView = tv(webLogText(), 12, tema.teks, false);
        logView.setTextIsSelectable(true);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setBackground(round(tema.permukaan, 16));
        logView.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lglp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lglp.topMargin = dp(10);
        logView.setLayoutParams(lglp);
        page.addView(logView);
        LinearLayout logRow = row();
        Button copyLog = btn("Salin log", tema.primer, tema.diPrimer);
        copyLog.setOnClickListener(v -> {
            try {
                ClipboardManager cmgr = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cmgr.setPrimaryClip(ClipData.newPlainText("Log web KaviMulti", webLogText()));
                toast("Log tersalin, tempel di chat KaviMulti");
            } catch (Exception e) { toast("Gagal menyalin log"); }
        });
        logRow.addView(copyLog, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button clearLog = btn("Bersihkan log", tema.wadah, tema.teks);
        LinearLayout.LayoutParams cllp = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cllp.leftMargin = dp(8);
        clearLog.setLayoutParams(cllp);
        clearLog.setOnClickListener(v -> {
            webLog.clear();
            prefs.edit().remove("webLog").apply();
            showSettings();
        });
        logRow.addView(clearLog);
        LinearLayout.LayoutParams lrlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrlp.topMargin = dp(8);
        logRow.setLayoutParams(lrlp);
        page.addView(logRow);
        Button cleanReload = btn("Muat ulang bersih (hapus cache web)", tema.wadah, tema.teks);
        LinearLayout.LayoutParams crlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crlp.topMargin = dp(8);
        cleanReload.setLayoutParams(crlp);
        cleanReload.setOnClickListener(v -> {
            // Cache saja; cookie/login dan data situs tidak disentuh.
            for (WebView w : warm.values()) { try { w.clearCache(true); } catch (Exception ignored) {} }
            for (WebView w : childWindows) { try { w.clearCache(true); } catch (Exception ignored) {} }
            if (timWebView != null) { try { timWebView.clearCache(true); } catch (Exception ignored) {} }
            addWebLog("[aksi] cache web dibersihkan (cookie/login tetap)");
            toast("Cache web dibersihkan. Login tetap aman, coba buka Space lagi");
            showSettings();
        });
        page.addView(cleanReload);

        TextView about = tv("Kavi Multi v" + CURRENT_VERSION_NAME + "\n"
            + "Aplikasi pribadi untuk Thoriq. Bukan aplikasi resmi Meta dan tidak berafiliasi dengan Meta.\n\n"
            + "Keamanan: build release non-debug, backup aplikasi dimatikan, koneksi HTTP polos diblokir, "
            + "izin Internet, Notifikasi, dan Pasang Aplikasi Lain khusus untuk updater "
            + "yang kamu atur sendiri (hash + tanda tangan diverifikasi dulu). "
            + "Tidak ada bridge JavaScript yang diekspos ke situs; kuota dan badge dibaca best-effort "
            + "dari halaman muse.ai akunmu sendiri dan tidak dikirim ke server lain.\n\n"
            + "Isolasi profil WebView: " + (multiProfile ? "didukung di HP ini." : "TIDAK didukung di HP ini."),
            14, tema.teks, false);
        about.setBackground(round(tema.permukaan, 16));
        about.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(18);
        about.setLayoutParams(alp);
        page.addView(about);
        setScreen("settings", scroll);
    }

    // ---------- in-app updater (verified, installer confirmation still required) ----------
    // Accepts a direct HTTPS update.json URL, or a GitHub repo URL
    // (https://github.com/<user>/<repo>[.git][/]) which resolves to that
    // repo's latest-release update.json asset. Returns "" if invalid.
    static String resolveUpdateManifestUrl(String raw) {
        if (raw == null) return "";
        String u = raw.trim();
        if (!u.toLowerCase(Locale.ROOT).startsWith("https://")) return "";
        String lower = u.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://github.com/")) {
            String path = u.substring("https://github.com/".length());
            while (path.endsWith("/")) path = path.substring(0, path.length() - 1);
            if (path.toLowerCase(Locale.ROOT).endsWith(".git"))
                path = path.substring(0, path.length() - 4);
            String[] parts = path.split("/");
            if (parts.length == 2 && !parts[0].isEmpty() && !parts[1].isEmpty()
                    && !path.contains("?") && !path.contains("#") && !path.contains(" "))
                return "https://github.com/" + parts[0] + "/" + parts[1]
                    + "/releases/latest/download/update.json";
            // Already a releases/download URL or other github.com HTTPS URL: use as-is
            // only if it points at a .json file.
            if (lower.endsWith(".json")) return u;
            return "";
        }
        return u;
    }

    void checkForUpdate(boolean silent) {
        String manifestUrl = resolveUpdateManifestUrl(prefs.getString("updateUrl", ""));
        if (manifestUrl.isEmpty()) {
            if (!silent) {
                updateStatus = "URL update belum diatur. Isi URL repo GitHub "
                    + "(https://github.com/USERNAME/kavimulti) atau URL update.json HTTPS dulu.";
                if ("settings".equals(screen)) showSettings(); else toast(updateStatus);
            }
            return;
        }
        if (!manifestUrl.toLowerCase(Locale.ROOT).startsWith("https://")) {
            if (!silent) toast("URL update harus HTTPS");
            return;
        }
        if (updateChecking) return;
        updateChecking = true;
        if (!silent) { updateStatus = "Mengecek update…"; if ("settings".equals(screen)) showSettings(); }
        new Thread(() -> {
            try {
                String body = httpGetText(manifestUrl);
                JSONObject m = new JSONObject(body);
                int vc = m.optInt("versionCode", -1);
                String vn = m.optString("versionName", "");
                String apkUrl = m.optString("apkUrl", "");
                String sha = m.optString("sha256", "").trim().toLowerCase(Locale.ROOT);
                String notes = m.optString("notes", "");
                handler.post(() -> {
                    updateChecking = false;
                    if (vc <= CURRENT_VERSION_CODE) {
                        updateStatus = "Sudah versi terbaru (" + CURRENT_VERSION_NAME + ").";
                        if (!silent && "settings".equals(screen)) showSettings();
                        else if (!silent) toast(updateStatus);
                        return;
                    }
                    if (!apkUrl.toLowerCase(Locale.ROOT).startsWith("https://")
                            || !sha.matches("[0-9a-f]{64}")) {
                        updateStatus = "Manifest update tidak valid (apkUrl harus HTTPS dan sha256 wajib). Update ditolak.";
                        if ("settings".equals(screen)) showSettings(); else toast(updateStatus);
                        return;
                    }
                    updateStatus = "Update tersedia: v" + vn + " (" + vc + ").";
                    if ("settings".equals(screen)) showSettings();
                    dialog()
                        .setTitle("Update Kavi Multi v" + vn)
                        .setMessage((notes.isEmpty() ? "" : notes + "\n\n")
                            + "APK akan diunduh, lalu SHA-256 dan tanda tangannya diverifikasi "
                            + "terhadap aplikasi yang terinstal. Installer Android tetap meminta "
                            + "konfirmasimu sebelum memasang; data dan login tetap.")
                        .setPositiveButton("Unduh & pasang", (d, w) -> downloadUpdate(apkUrl, sha, vc, vn))
                        .setNegativeButton("Nanti", null)
                        .show();
                });
            } catch (Exception e) {
                handler.post(() -> {
                    updateChecking = false;
                    updateStatus = "Gagal cek update: " + e.getClass().getSimpleName()
                        + ". Periksa URL dan koneksi.";
                    if (!silent && "settings".equals(screen)) showSettings();
                    else if (!silent) toast(updateStatus);
                });
            }
        }).start();
    }

    String httpGetText(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000); c.setReadTimeout(10000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "KaviMulti/" + CURRENT_VERSION_NAME);
        int code = c.getResponseCode();
        if (code < 200 || code >= 300) throw new java.io.IOException("HTTP " + code);
        StringBuilder b = new StringBuilder();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(c.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                b.append(line);
                if (b.length() > 65536) throw new java.io.IOException("manifest terlalu besar");
            }
        } finally { c.disconnect(); }
        return b.toString();
    }

    void downloadUpdate(String apkUrl, String expectedSha, int versionCode, String versionName) {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        TextView label = tv("Mengunduh update v" + versionName + "… 0%", 14, tema.teks, false);
        LinearLayout box = column(16);
        box.addView(label);
        box.addView(bar);
        AlertDialog dialog = dialog()
            .setTitle("Update Kavi Multi")
            .setView(box)
            .setCancelable(false)
            .create();
        dialog.show();
        new Thread(() -> {
            try {
                File dir = new File(getCacheDir(), "updates");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "KaviMulti-update.apk");
                HttpURLConnection c = (HttpURLConnection) new URL(apkUrl).openConnection();
                c.setConnectTimeout(15000); c.setReadTimeout(30000);
                c.setInstanceFollowRedirects(true);
                c.setRequestProperty("User-Agent", "KaviMulti/" + CURRENT_VERSION_NAME);
                int code = c.getResponseCode();
                if (code < 200 || code >= 300) throw new java.io.IOException("HTTP " + code);
                long total = c.getContentLengthLong();
                long done = 0;
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                try (InputStream in = c.getInputStream();
                     FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        fos.write(buf, 0, n);
                        digest.update(buf, 0, n);
                        done += n;
                        final long d = done;
                        handler.post(() -> {
                            int pct = total > 0 ? (int) (d * 100 / total) : 0;
                            bar.setProgress(pct);
                            label.setText("Mengunduh update v" + versionName + "… "
                                + (total > 0 ? pct + "%" : humanBytes(d)));
                        });
                    }
                } finally { c.disconnect(); }

                String actualSha = hex(digest.digest());
                if (!actualSha.equals(expectedSha)) {
                    out.delete();
                    throw new SecurityException("SHA-256 tidak cocok. Update ditolak.");
                }
                verifyDownloadedApk(out, versionCode);
                handler.post(() -> {
                    dialog.dismiss();
                    updateStatus = "Update v" + versionName + " terverifikasi. Membuka installer Android…";
                    launchInstaller(out);
                });
            } catch (Exception e) {
                handler.post(() -> {
                    dialog.dismiss();
                    updateStatus = "Update gagal: " + e.getMessage();
                    dialog()
                        .setTitle("Update ditolak / gagal")
                        .setMessage(String.valueOf(e.getMessage()))
                        .setPositiveButton("Mengerti", null)
                        .show();
                    if ("settings".equals(screen)) showSettings();
                });
            }
        }).start();
    }

    String hex(byte[] bytes) {
        StringBuilder b = new StringBuilder();
        for (byte x : bytes) b.append(String.format(Locale.US, "%02x", x));
        return b.toString();
    }

    String signerDigest(Signature[] sigs) throws Exception {
        if (sigs == null || sigs.length == 0) throw new SecurityException("APK tanpa tanda tangan");
        MessageDigest d = MessageDigest.getInstance("SHA-256");
        // Single personal release signer is expected; digest the first cert.
        return hex(d.digest(sigs[0].toByteArray()));
    }

    Signature[] signaturesOf(PackageInfo info) {
        if (info == null) return null;
        if (Build.VERSION.SDK_INT >= 28) {
            SigningInfo si = info.signingInfo;
            if (si == null) return null;
            return si.hasMultipleSigners() ? si.getApkContentsSigners()
                                           : si.getSigningCertificateHistory();
        }
        @SuppressWarnings("deprecation") Signature[] legacy = info.signatures;
        return legacy;
    }

    void verifyDownloadedApk(File apk, int expectedVersionCode) throws Exception {
        PackageManager pm = getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28
            ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
        PackageInfo archive = pm.getPackageArchiveInfo(apk.getAbsolutePath(), flags);
        if (archive == null) throw new SecurityException("File unduhan bukan APK valid");
        if (!getPackageName().equals(archive.packageName))
            throw new SecurityException("Package APK unduhan berbeda. Update ditolak.");
        long archiveVc = Build.VERSION.SDK_INT >= 28
            ? archive.getLongVersionCode() : archive.versionCode;
        if (archiveVc <= CURRENT_VERSION_CODE || archiveVc != expectedVersionCode)
            throw new SecurityException("Versi APK unduhan tidak sesuai manifest. Update ditolak.");
        PackageInfo current = pm.getPackageInfo(getPackageName(), flags);
        String currentDigest = signerDigest(signaturesOf(current));
        String archiveDigest = signerDigest(signaturesOf(archive));
        if (!currentDigest.equals(archiveDigest))
            throw new SecurityException("Tanda tangan APK unduhan tidak sama dengan aplikasi terinstal. Update ditolak.");
    }

    void launchInstaller(File apk) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            dialog()
                .setTitle("Izinkan pasang aplikasi")
                .setMessage("Android butuh izin khusus agar Kavi Multi boleh membuka installer "
                    + "untuk update-nya sendiri. Aktifkan \"Izinkan dari sumber ini\" untuk "
                    + "Kavi Multi, lalu cek update lagi.")
                .setPositiveButton("Buka setelan", (d, w) -> {
                    try {
                        Intent i = new Intent(
                            android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:" + getPackageName()));
                        startActivity(i);
                    } catch (Exception e) {
                        try {
                            startActivity(new Intent(
                                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES));
                        } catch (Exception ignored) {}
                    }
                })
                .setNegativeButton("Nanti", null)
                .show();
            return;
        }
        try {
            Uri uri = Uri.parse("content://com.jason.kavimulti.fileprovider/" + apk.getName());
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            toast("Gagal membuka installer: " + e.getClass().getSimpleName());
        }
    }

    View settingSwitch(String title, String desc, String key, boolean def) {
        LinearLayout box = column(12);
        box.setBackground(round(tema.permukaan, 16));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(14);
        box.setLayoutParams(blp);
        LinearLayout r = row();
        r.setMinimumHeight(dp(48));
        LinearLayout texts = column(2);
        texts.addView(tv(title, 16, tema.teks, true));
        texts.addView(tv(desc, 13, tema.teksRedup, false));
        r.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(this);
        sw.setChecked(prefs.getBoolean(key, def));
        sw.setThumbTintList(ColorStateList.valueOf(tema.primer));
        sw.setTrackTintList(ColorStateList.valueOf(tema.wadahTinggi));
        sw.setOnCheckedChangeListener((button, checked) ->
            prefs.edit().putBoolean(key, checked).apply());
        r.addView(sw);
        box.addView(r);
        return box;
    }
}

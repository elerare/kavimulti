package com.jason.kavimulti;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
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
import android.graphics.BitmapFactory;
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
import android.webkit.PermissionRequest;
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
    static final int FOTO_CHOOSER = 42;
    // Foto profil bawaan dari Thoriq (192px): Kavi anime, Gesho.
    static final String AVATAR_KAVI_B64 = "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";
    static final String AVATAR_GESHO_B64 = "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";
    static final int CURRENT_VERSION_CODE = 14;
    static final String CURRENT_VERSION_NAME = "1.3.2";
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
        if ("monitor".equals(screen)) showMonitor();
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
        String foto = ""; // foto profil pilihan pengguna (base64 JPEG kecil)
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
    String lastWorkspaceId = null;
    String screen = "home";
    ValueCallback<Uri[]> fileCallback;
    ProgressBar progress;
    WebView timWebView;
    ProgressBar timProgress;
    FrameLayout workspaceHolder;
    final List<WebView> childWindows = new ArrayList<>();
    final Map<WebView, View> childOverlays = new HashMap<>();
    String childAccountId = null;
    PermissionRequest pendingMicRequest;
    boolean multiProfile;
    String monitorExtra = "";
    String updateStatus = "";
    boolean updateChecking;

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
        multiProfile = WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE);
        loadAccounts();
        lastWorkspaceId = prefs.getString("lastWorkspaceId", null);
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
            accounts.add(new Account("profile_1", "Kavi", 0));
            accounts.add(new Account("profile_gesho", "Gesho", 1));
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
                a.foto = o.optString("foto", "");
                accounts.add(a);
            }
        } catch (Exception ignored) {}
        if (accounts.isEmpty()) accounts.add(new Account("profile_1", "Kavi", 0));
        // Nama/urutan tetap dua akun pertama: Kavi, lalu Gesho.
        accounts.get(0).label = "Kavi";
        if (accounts.size() == 1)
            accounts.add(new Account("profile_gesho", "Gesho", 1));
        else accounts.get(1).label = "Gesho";
        frontIndex = Math.min(prefs.getInt("front", 0), accounts.size() - 1);
        if (frontIndex < 0) frontIndex = 0;
    }

    void saveAccounts() {
        try {
            JSONArray arr = new JSONArray();
            for (Account a : accounts) {
                JSONObject o = new JSONObject();
                o.put("id", a.id); o.put("label", a.label); o.put("color", a.color);
                o.put("foto", a.foto);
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
        } else if ("sesi".equals(key)) {
            c.drawRoundRect(new RectF(4*u, 5*u, 20*u, 16*u), 3*u, 3*u, paint);
            android.graphics.Path ekor = new android.graphics.Path();
            ekor.moveTo(8*u, 16*u); ekor.lineTo(8*u, 20*u); ekor.lineTo(13*u, 16*u);
            c.drawPath(ekor, paint);
            c.drawLine(8*u, 10.5f*u, 16*u, 10.5f*u, paint);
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
        String[][] items = {{"home", "Akun"}, {"sesi", "Sesi"}, {"tim", "Tim"},
            {"monitor", "Monitor"}, {"settings", "Setelan"}};
        int totalBadge = 0;
        for (Account a : accounts) totalBadge += a.unread + a.approvals;
        for (String[] it : items) {
            boolean sel = it[0].equals(screen)
                || ("workspace".equals(screen) && "sesi".equals(it[0]));
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(56));
            item.setContentDescription("tim".equals(it[0]) ? "Ruang Tim"
                : "sesi".equals(it[0]) ? "Sesi chat Muse" : it[1]);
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
                else if ("sesi".equals(target)) showSesi();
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

    // ---------- sesi: chat Muse yang sedang dibuka ----------
    void showSesi() {
        Account terakhir = lastWorkspaceId == null ? null : byId(lastWorkspaceId);
        if (terakhir != null) { openWorkspace(terakhir); return; }
        workspaceId = null;
        LinearLayout page = column(24);
        page.setBackgroundColor(tema.latar);
        page.setGravity(Gravity.CENTER);
        TextView judul = tv("Belum ada sesi chat", 22, tema.teks, true);
        judul.setGravity(Gravity.CENTER);
        page.addView(judul);
        TextView isi = tv("Buka akun dari tab Akun dulu. Sesudah itu tab Sesi "
            + "langsung membuka chat terakhir kamu, tanpa klik akun lagi.",
            15, tema.teksRedup, false);
        isi.setGravity(Gravity.CENTER);
        isi.setPadding(0, dp(12), 0, dp(20));
        page.addView(isi);
        Button buka = btn("Buka dari Akun", tema.primer, tema.diPrimer);
        buka.setOnClickListener(v -> showHome());
        page.addView(buka);
        setScreen("sesi", page);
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

    View avatar(Account a, int size) {
        int idx = accounts.indexOf(a);
        String b64 = !a.foto.isEmpty() ? a.foto
            : (idx == 0 ? AVATAR_KAVI_B64 : idx == 1 ? AVATAR_GESHO_B64 : "");
        if (!b64.isEmpty()) {
            try {
                byte[] raw = android.util.Base64.decode(b64, android.util.Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(raw, 0, raw.length);
                if (bmp != null) {
                    android.widget.ImageView iv = new android.widget.ImageView(this);
                    iv.setImageBitmap(bulat(bmp));
                    iv.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                    iv.setContentDescription("Foto profil " + a.label);
                    iv.setLayoutParams(new LinearLayout.LayoutParams(dp(size), dp(size)));
                    return iv;
                }
            } catch (Exception ignored) {}
        }
        TextView av = tv(a.initial(), size / 2, 0xFFFFFFFF, true);
        av.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(PALETTES[Math.abs(a.color) % PALETTES.length][0]);
        av.setBackground(g);
        av.setLayoutParams(new LinearLayout.LayoutParams(dp(size), dp(size)));
        return av;
    }

    static Bitmap bulat(Bitmap src) {
        int n = Math.min(src.getWidth(), src.getHeight());
        Bitmap kotak = Bitmap.createBitmap(src,
            (src.getWidth() - n) / 2, (src.getHeight() - n) / 2, n, n);
        Bitmap out = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        c.drawCircle(n / 2f, n / 2f, n / 2f, paint);
        paint.setXfermode(new android.graphics.PorterDuffXfermode(
            android.graphics.PorterDuff.Mode.SRC_IN));
        c.drawBitmap(kotak, 0, 0, paint);
        return out;
    }

    String fotoAccountId = null;
    void pilihFoto(Account a) {
        fotoAccountId = a.id;
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(
                Intent.createChooser(intent, "Pilih foto profil " + a.label), FOTO_CHOOSER);
        } catch (Exception e) { toast("Galeri tidak bisa dibuka"); }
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
                else { scan(a.id, wv, false, 1); toast("Menyinkronkan…"); }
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
        String[] items = {"Buka akun", "Ganti nama", "Ganti foto profil", "Ganti warna", "Reset sesi", "Hapus akun"};
        dialog()
            .setTitle(a.label)
            .setItems(items, (d, which) -> {
                if (which == 0) openWorkspace(a);
                else if (which == 1) renameDialog(a);
                else if (which == 2) pilihFoto(a);
                else if (which == 3) {
                    a.color = (a.color + 1) % PALETTES.length;
                    saveAccounts(); showHome();
                } else if (which == 4) resetSessionDialog(a);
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
        showHome();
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
        lastWorkspaceId = a.id;
        prefs.edit().putString("lastWorkspaceId", a.id).apply();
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
            if (w != null) { scan(a.id, w, false, 1); toast("Sync kuota…"); }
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
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest req,
                                                      WebResourceResponse resp) {
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler,
                                                     SslError err) {
                handler.cancel();
            }
        });
        wv.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(ConsoleMessage cm) {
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


    // Mikrofon hanya untuk muse.ai (telepon/dikte). Kamera tidak
    // pernah diberikan. Izin Android diminta saat halaman memintanya.
    void tanganiIzinWeb(PermissionRequest request) {
        try {
            String host = request.getOrigin() == null ? ""
                : request.getOrigin().getHost();
            boolean muse = host != null && (host.equals("muse.ai")
                || host.endsWith(".muse.ai"));
            boolean mintaAudio = false;
            for (String r : request.getResources())
                if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) mintaAudio = true;
            if (!muse || !mintaAudio) { request.deny(); return; }
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
            } else {
                if (pendingMicRequest != null) pendingMicRequest.deny();
                pendingMicRequest = request;
                requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO}, 43);
            }
        } catch (Exception e) { try { request.deny(); } catch (Exception ignored) {} }
    }

    @Override public void onRequestPermissionsResult(int requestCode,
            String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != 43 || pendingMicRequest == null) return;
        PermissionRequest req = pendingMicRequest;
        pendingMicRequest = null;
        boolean ok = grantResults.length > 0
            && grantResults[0] == PackageManager.PERMISSION_GRANTED;
        try {
            if (ok) req.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
            else { req.deny(); toast("Izin mikrofon ditolak"); }
        } catch (Exception ignored) {}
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
            }
            @Override public void onReceivedHttpError(WebView view, WebResourceRequest req,
                                                      WebResourceResponse resp) {
            }
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler,
                                                     SslError err) {
                // Dicatat saja; sertifikat bermasalah tetap ditolak, tidak di-bypass.
                handler.cancel();
            }
        });
        wv.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onConsoleMessage(ConsoleMessage cm) {
                return true;
            }
            @Override public void onProgressChanged(WebView view, int p) {
                ProgressBar pb = isChild ? childProgress : progress;
                if (pb != null && (isChild || a.id.equals(workspaceId))) {
                    pb.setProgress(p);
                    pb.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
                }
            }
            @Override public void onPermissionRequest(PermissionRequest request) {
                tanganiIzinWeb(request);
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
        if (requestCode == FOTO_CHOOSER && resultCode == RESULT_OK
                && data != null && data.getData() != null && fotoAccountId != null) {
            Account a = byId(fotoAccountId);
            fotoAccountId = null;
            if (a != null) {
                try (java.io.InputStream in =
                        getContentResolver().openInputStream(data.getData())) {
                    Bitmap bmp = BitmapFactory.decodeStream(in);
                    if (bmp == null) { toast("Foto tidak terbaca"); return; }
                    int n = Math.min(bmp.getWidth(), bmp.getHeight());
                    Bitmap kotak = Bitmap.createBitmap(bmp,
                        (bmp.getWidth() - n) / 2, (bmp.getHeight() - n) / 2, n, n);
                    Bitmap kecil = Bitmap.createScaledBitmap(kotak, 192, 192, true);
                    java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                    kecil.compress(Bitmap.CompressFormat.JPEG, 82, bos);
                    a.foto = android.util.Base64.encodeToString(
                        bos.toByteArray(), android.util.Base64.NO_WRAP);
                    saveAccounts(); showHome();
                    toast("Foto profil " + a.label + " diganti");
                } catch (Exception e) { toast("Foto tidak terbaca"); }
            }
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
        // Kick off a same-origin session fetch (own account only); the manual
        // Sync path rescans after a delay so this result is picked up.
        // Nothing leaves muse.ai.
        + "try{if(!window.__kaviFetchAt||Date.now()-window.__kaviFetchAt>60000){window.__kaviFetchAt=Date.now();"
        + "fetch('/api/session',{credentials:'same-origin',headers:{'Accept':'application/json'}})"
        + ".then(function(r){return r.text();}).then(function(x){window.__kaviSession=x.slice(0,40000);})"
        + ".catch(function(){});}}catch(e){}"
        + "var t=(document.body?document.body.innerText:'')||'';"
        + "var sess=window.__kaviSession||'';"
        + "var all=t+'\\n'+sess;"
        + "var diag=[];"
        // --- weekly percent: explicit weekly-limit phrasing first ---
        + "var weekly=-1,wm=all.match(/(\\d{1,3})(?:\\.\\d+)?\\s*%\\s*of\\s+(?:the\\s+)?(?:free\\s+)?weekly\\s+limit/i)"
        + "||all.match(/weekly\\s+limit[^%\\n]{0,60}?(\\d{1,3})(?:\\.\\d+)?\\s*%/i)"
        + "||all.match(/(\\d{1,3})(?:\\.\\d+)?\\s*%\\s*(?:dari\\s+)?batas\\s+mingguan/i)"
        + "||all.match(/batas\\s+mingguan[^%\\n]{0,60}?(\\d{1,3})(?:\\.\\d+)?\\s*%/i);"
        + "if(wm){weekly=parseInt(wm[1],10);diag.push('weekly:teks');}"
        // --- additional tokens percent (kept separate from weekly) ---
        + "var add=-1,adm=all.match(/additional\\s+tokens?\\s*:?\\s*(\\d{1,3})(?:\\.\\d+)?\\s*%\\s*used/i)"
        + "||all.match(/(\\d{1,3})(?:\\.\\d+)?\\s*%\\s*used[^\\n]{0,40}additional\\s+tokens?/i)"
        + "||all.match(/token\\s+tambahan\\s*:?\\s*(\\d{1,3})(?:\\.\\d+)?\\s*%\\s*terpakai/i);"
        + "if(adm){add=parseInt(adm[1],10);diag.push('additional:teks');}"
        // --- generic % used / % terpakai, skipping additional-token context ---
        + "if(weekly<0){var re=/(\\d{1,3})(?:\\.\\d+)?\\s*%\\s*(?:used|terpakai)/gi,m;"
        + "while((m=re.exec(all))){var ctx=all.slice(Math.max(0,m.index-60),m.index+40).toLowerCase();"
        + "if(ctx.indexOf('additional')===-1&&ctx.indexOf('tambahan')===-1){weekly=parseInt(m[1],10);diag.push('weekly:generik');break;}}}"
        // --- JSON session fields: only keys whose path mentions weekly/quota/limit ---
        + "if(weekly<0&&sess){try{var root=JSON.parse(sess),found=-1;"
        + "var walk=function(o,path,depth){if(found>=0||depth>6||!o||typeof o!=='object')return;"
        + "for(var k in o){var v=o[k],np=path+'/'+k.toLowerCase();"
        + "if(typeof v==='number'&&/(weekly|quota|limit)/.test(np)&&/(percent|pct|usage|used|fraction)/.test(np)){"
        + "var n=(v>0&&v<=1)?Math.round(v*100):Math.round(v);if(n>=0&&n<=100){found=n;return;}}"
        + "if(v&&typeof v==='object')walk(v,np,depth+1);if(found>=0)return;}};"
        + "walk(root,'',0);if(found>=0){weekly=found;diag.push('weekly:json');}}catch(e){}}"
        + "if(weekly<0)diag.push('weekly:tidak-ketemu');"
        + "if(add<0)diag.push('additional:tidak-ketemu');"
        // --- reset text, English + Indonesian ---
        + "var reset='',rm=all.match(/weekly\\s+limit\\s+resets?(?:\\s+on)?\\s+([^\\n\"]{3,60})/i)"
        + "||all.match(/batas\\s+mingguan\\s+(?:di)?reset\\s+(?:pada\\s+)?([^\\n\"]{3,60})/i)"
        + "||all.match(/reset\\s+batas\\s+mingguan\\s*:?\\s*([^\\n\"]{3,60})/i);"
        + "if(rm){reset=rm[1].split(/\\.\\s|\\s+Additional|\\s+Token tambahan/i)[0].trim().replace(/[.\\u2022|]+$/,'').trim();diag.push('reset:ketemu');}"
        + "var left='',lm=all.match(/\\(([^)]*(?:left|tokens?\\s+tersisa)[^)]*)\\)/i);"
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
        + "return JSON.stringify({len:t.length,tail:t.slice(-160),weekly:weekly,add:add,reset:reset,left:left,"
        + "diag:diag.join(','),approvals:approvals,vm:vm,expired:expired,tasks:tasks.join('\\n'),title:title,detected:detected});"
        + "}catch(e){return JSON.stringify({error:String(e)});}})()";
    final Map<String, String> lastScanDiag = new HashMap<>();

    void scan(String accountId, WebView wv, boolean background) {
        scan(accountId, wv, background, 0);
    }

    // manualStage: 0 = otomatis, 1 = Sync ditekan (scan ulang tertunda
    // agar hasil fetch /api/session kebaca), 2 = hasil akhir Sync.
    void scan(String accountId, WebView wv, boolean background, int manualStage) {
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
                    boolean changed = false;
                    int w = o.optInt("weekly", -1);
                    if (w >= 0) {
                        w = Math.max(0, Math.min(100, w));
                        if (w != a.weeklyPct) { a.weeklyPct = w; changed = true; }
                    }
                    int ad = o.optInt("add", -1);
                    if (ad >= 0) {
                        ad = Math.max(0, Math.min(100, ad));
                        if (ad != a.addPct) { a.addPct = ad; changed = true; }
                    }
                    String diag = o.optString("diag", "");
                    if (!diag.isEmpty() && !diag.equals(lastScanDiag.get(accountId))) {
                        lastScanDiag.put(accountId, diag);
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
                    if (manualStage == 1) {
                        handler.postDelayed(() -> scan(accountId, wv, false, 2), 4000);
                    } else if (manualStage == 2) {
                        if (a.weeklyPct >= 0) {
                            toast("Kuota terbaca: " + a.weeklyPct + "% terpakai"
                                + (a.weeklyReset.isEmpty() ? "" : " · reset " + a.weeklyReset));
                            if ("home".equals(screen)) showHome();
                        } else {
                            toast("Kuota belum ketemu di halaman ini. Buka panel Usage/kuota "
                                + "di akun ini, lalu tekan Sync lagi.");
                        }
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

        // --- muat ulang bersih ---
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

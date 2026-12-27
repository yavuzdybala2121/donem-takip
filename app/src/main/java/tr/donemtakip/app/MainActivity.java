package tr.donemtakip.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Uygulamanın tek ekranı: assets/index.html dosyasını tam ekran gösterir. */
public class MainActivity extends Activity {
    // Kayıtlar bu adrese bağlıdır. Değiştirirsen kullanıcıların notları görünmez olur.
    private static final String ADRES = "https://appassets.androidplatform.net/assets/index.html";
    private WebView web;
    private FrameLayout kok;
    private SharedPreferences kayit;

    @Override
    protected void onCreate(Bundle durum) {
        super.onCreate(durum);
        kok = new FrameLayout(this);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true); // notların saklandığı yer
        web.addJavascriptInterface(new Telefon(), "Telefon");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest istek) {
                return true; // uygulama başka bir sayfa açmaz
            }
        });
        kok.addView(web, new FrameLayout.LayoutParams(-1, -1));

        // İçerik durum çubuğunun, gezinme çubuğunun ve klavyenin altında kalmasın
        kok.setOnApplyWindowInsetsListener((v, w) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets b = w.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
            }
            return w;
        });
        setContentView(kok);
        // Son seçilen temayla açıl, sayfa yüklenirken renk değişmesin
        kayit = getSharedPreferences("tema", MODE_PRIVATE);
        renkUygula(kayit.getString("serit", "#f9c6d8"), kayit.getString("zemin", "#ffffff"),
                kayit.getBoolean("koyu", false));
        try {
            web.loadDataWithBaseURL(ADRES, oku("index.html"), "text/html", "utf-8", null);
        } catch (IOException e) {
            throw new IllegalStateException("index.html okunamadı", e);
        }
    }

    private void renkUygula(String serit, String zemin, boolean koyu) {
        int s = Color.parseColor(serit);
        kok.setBackgroundColor(s);
        web.setBackgroundColor(Color.parseColor(zemin));
        getWindow().setStatusBarColor(s);
        getWindow().setNavigationBarColor(s);
        if (Build.VERSION.SDK_INT >= 30) {
            int m = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            WindowInsetsController k = getWindow().getInsetsController();
            if (k != null) k.setSystemBarsAppearance(koyu ? 0 : m, m);
        } else {
            kok.setSystemUiVisibility(koyu ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
    }

    private String oku(String ad) throws IOException {
        try (InputStream g = getAssets().open(ad)) {
            ByteArrayOutputStream c = new ByteArrayOutputStream();
            byte[] t = new byte[8192];
            int n;
            while ((n = g.read(t)) > 0) c.write(t, 0, n);
            return c.toString("UTF-8");
        }
    }

    /** Geri tuşu önce açık pencereyi kapatır, sonra Bugün ekranına döner, en son uygulamadan çıkar. */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("geriTusu()", s -> { if (!"true".equals(s)) finish(); });
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    private class Telefon {
        /** Sayfadaki tema değişince durum çubuğunu da aynı renge boyar. */
        @JavascriptInterface
        public void renk(String serit, String zemin, boolean koyu) {
            runOnUiThread(() -> {
                renkUygula(serit, zemin, koyu);
                kayit.edit().putString("serit", serit).putString("zemin", zemin)
                        .putBoolean("koyu", koyu).apply();
            });
        }

        @JavascriptInterface
        public void kopyala(String metin) {
            runOnUiThread(() -> ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("Dönem Takip yedeği", metin)));
        }
    }
}

package com.example.ledliquidremote;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ConsumerIrManager irManager;
    private TextView tvStatus;

    // Standart IR taşıyıcı frekansı (38 kHz)
    private static final int CARRIER_FREQUENCY = 38000;

    // Örnek IR mikrosaniye pals dizileri (kendi LED kumandan için güncelleyebilirsin)
    private static final int[] PATTERN_POWER_ON  = {9000, 4500, 560, 1690, 560, 560, 560, 1690};
    private static final int[] PATTERN_POWER_OFF = {9000, 4500, 560, 560, 560, 1690, 560, 560};
    private static final int[] PATTERN_RED       = {9000, 4500, 560, 1690, 560, 1690, 560, 560};
    private static final int[] PATTERN_GREEN     = {9000, 4500, 560, 560, 560, 560, 560, 1690};
    private static final int[] PATTERN_BLUE      = {9000, 4500, 560, 1690, 560, 560, 560, 560};
    private static final int[] PATTERN_WARM      = {9000, 4500, 560, 560, 560, 1690, 560, 1690};
    private static final int[] PATTERN_FLASH     = {9000, 4500, 1690, 560, 560, 1690, 560, 1690};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        irManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);

        // Ana Kök Katman (Koyu Derin Gece Mavisi / Siyah Zemin)
        FrameLayout rootLayout = new FrameLayout(this);
        rootLayout.setBackgroundColor(Color.parseColor("#080C14"));
        int pad = dp(20);
        rootLayout.setPadding(pad, pad, pad, pad);

        // Arka Planda Sıvı Cam Derinliği Veren Yumuşak Işık Küreleri
        View orbTop = new View(this);
        orbTop.setBackground(createGlassDrawable(0x334CC9F0, 0x00FFFFFF, 140, 0));
        FrameLayout.LayoutParams orbTopParams = new FrameLayout.LayoutParams(dp(260), dp(260));
        orbTopParams.gravity = Gravity.TOP | Gravity.START;
        orbTopParams.setMargins(-dp(60), -dp(40), 0, 0);
        rootLayout.addView(orbTop, orbTopParams);

        View orbBottom = new View(this);
        orbBottom.setBackground(createGlassDrawable(0x2EF72585, 0x00FFFFFF, 150, 0));
        FrameLayout.LayoutParams orbBottomParams = new FrameLayout.LayoutParams(dp(280), dp(280));
        orbBottomParams.gravity = Gravity.BOTTOM | Gravity.END;
        orbBottomParams.setMargins(0, 0, -dp(70), -dp(50));
        rootLayout.addView(orbBottom, orbBottomParams);

        // Ana Dikey Düzen
        LinearLayout mainColumn = new LinearLayout(this);
        mainColumn.setOrientation(LinearLayout.VERTICAL);
        mainColumn.setGravity(Gravity.CENTER_HORIZONTAL);

        // 1. Üst Liquid Glass Bilgi Kartı
        LinearLayout headerCard = createGlassCard(20);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headerParams.topMargin = dp(16);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("LED Liquid Remote");
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        tvTitle.setTypeface(null, Typeface.BOLD);

        tvStatus = new TextView(this);
        tvStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tvStatus.setTextColor(Color.parseColor("#B8C7E0"));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(6);

        if (irManager == null || !irManager.hasIrEmitter()) {
            tvStatus.setText("Cihazda IR verici bulunamadı (Simülasyon modu)");
        } else {
            tvStatus.setText("IR verici hazır • Liquid Glass aktif");
        }

        headerCard.addView(tvTitle);
        headerCard.addView(tvStatus, statusParams);
        mainColumn.addView(headerCard, headerParams);

        // 2. Güç Kontrolü Cam Paneli (AÇ / KAPAT)
        LinearLayout powerCard = createGlassCard(14);
        powerCard.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams powerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        powerParams.topMargin = dp(18);

        Button btnOn = createGlassButton("AÇ", "#7CFFB2", 0x267CFFB2, "LED Açıldı", PATTERN_POWER_ON);
        Button btnOff = createGlassButton("KAPAT", "#FF7A90", 0x26FF7A90, "LED Kapatıldı", PATTERN_POWER_OFF);

        LinearLayout.LayoutParams halfBtnParams = new LinearLayout.LayoutParams(0, dp(58), 1f);
        halfBtnParams.setMarginEnd(dp(6));
        powerCard.addView(btnOn, halfBtnParams);

        LinearLayout.LayoutParams halfBtnParams2 = new LinearLayout.LayoutParams(0, dp(58), 1f);
        halfBtnParams2.setMarginStart(dp(6));
        powerCard.addView(btnOff, halfBtnParams2);

        mainColumn.addView(powerCard, powerParams);

        // 3. Renkler ve Modlar Cam Paneli
        LinearLayout colorCard = createGlassCard(16);
        LinearLayout.LayoutParams colorParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        colorParams.topMargin = dp(18);

        TextView tvColors = new TextView(this);
        tvColors.setText("Renkler & Modlar");
        tvColors.setTextColor(Color.parseColor("#E2ECFF"));
        tvColors.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvColors.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams.bottomMargin = dp(12);
        colorCard.addView(tvColors, labelParams);

        // İlk Satır: Kırmızı, Yeşil, Mavi
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        Button btnRed = createGlassButton("Kırmızı", "#FF6B6B", 0x24FF6B6B, "Renk: Kırmızı", PATTERN_RED);
        Button btnGreen = createGlassButton("Yeşil", "#6BFFB8", 0x246BFFB8, "Renk: Yeşil", PATTERN_GREEN);
        Button btnBlue = createGlassButton("Mavi", "#6BB5FF", 0x246BB5FF, "Renk: Mavi", PATTERN_BLUE);

        row1.addView(btnRed, createRowItemParams(0, 4));
        row1.addView(btnGreen, createRowItemParams(4, 4));
        row1.addView(btnBlue, createRowItemParams(4, 0));
        colorCard.addView(row1);

        // İkinci Satır: Sıcak Beyaz, Mod / Flash
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row2Params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        row2Params.topMargin = dp(10);

        Button btnWarm = createGlassButton("Sıcak Beyaz", "#FFD580", 0x24FFD580, "Renk: Sıcak Beyaz", PATTERN_WARM);
        Button btnFlash = createGlassButton("Mod / Flash", "#E0AAFF", 0x24E0AAFF, "Mod Değiştirildi", PATTERN_FLASH);

        row2.addView(btnWarm, createRowItemParams(0, 5));
        row2.addView(btnFlash, createRowItemParams(5, 0));
        colorCard.addView(row2, row2Params);

        mainColumn.addView(colorCard, colorParams);
        rootLayout.addView(mainColumn);

        setContentView(rootLayout);
    }

    // Liquid Glass Kart Oluşturucu
    private LinearLayout createGlassCard(int paddingDp) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(paddingDp);
        card.setPadding(p, p, p, p);
        card.setBackground(createGlassDrawable(0x1EFFFFFF, 0x55FFFFFF, 24, 1));
        card.setElevation(dp(6));
        return card;
    }

    // Liquid Glass Buton Oluşturucu
    private Button createGlassButton(String text, String textColorHex, int tintFillColor,
                                     String statusMessage, int[] pattern) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor(textColorHex));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setBackground(createGlassDrawable(tintFillColor, 0x66FFFFFF, 18, 1));

        btn.setOnClickListener(v -> {
            animateLiquidPress(v);
            sendIrPattern(pattern, statusMessage);
        });
        return btn;
    }

    // Yarı Saydam Cam Dokusu ve Parlak Kenar Çizici
    private GradientDrawable createGlassDrawable(int fillColor, int strokeColor, int radiusDp, int strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        return drawable;
    }

    private LinearLayout.LayoutParams createRowItemParams(int marginStartDp, int marginEndDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(54), 1f);
        params.setMarginStart(dp(marginStartDp));
        params.setMarginEnd(dp(marginEndDp));
        return params;
    }

    // Sıvı Cam Esneme / Geri Sekme Animasyonu
    private void animateLiquidPress(View target) {
        target.animate()
                .scaleX(0.93f)
                .scaleY(0.93f)
                .alpha(0.72f)
                .setDuration(85)
                .withEndAction(() -> target.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .alpha(1.0f)
                        .setDuration(190)
                        .start())
                .start();
    }

    // Kızılötesi Sinyal Gönderimi
    private void sendIrPattern(int[] pattern, String statusMessage) {
        if (irManager != null && irManager.hasIrEmitter()) {
            irManager.transmit(CARRIER_FREQUENCY, pattern);
            tvStatus.setText(statusMessage);
        } else {
            tvStatus.setText("Simülasyon: " + statusMessage);
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
                               }

package com.rgtrader.live;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;

public class MainActivity extends Activity {
    private int green = Color.rgb(57, 255, 120);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5, 11, 19));
        getWindow().setNavigationBarColor(Color.rgb(5, 11, 19));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.rgb(5, 11, 19));

        TextView brand = new TextView(this);
        brand.setText("RG  TRADER");
        brand.setTextColor(green);
        brand.setTextSize(32);
        brand.setGravity(Gravity.CENTER);
        brand.setLetterSpacing(0.08f);
        root.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("LIVE WALLPAPER  •  CANDLES ANIMADOS");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 8;
        root.addView(subtitle, sp);

        ImageView preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try (InputStream in = getAssets().open("RG_Trader_Wallpaper_1080x2400.png")) {
            preview.setImageBitmap(BitmapFactory.decodeStream(in));
        } catch (Exception ignored) { }
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        imageParams.topMargin = 14;
        imageParams.bottomMargin = 14;
        root.addView(preview, imageParams);

        TextView info = new TextView(this);
        info.setText("Candles verdes e vermelhos em movimento contínuo. Escolha a versão animada ou aplique a imagem estática.");
        info.setTextColor(Color.WHITE);
        info.setTextSize(14);
        info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));

        Button animated = new Button(this);
        animated.setText("VISUALIZAR E APLICAR ANIMAÇÃO");
        animated.setTextColor(Color.BLACK);
        animated.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        LinearLayout.LayoutParams animatedParams = new LinearLayout.LayoutParams(-1, -2);
        animatedParams.topMargin = 18;
        root.addView(animated, animatedParams);
        animated.setOnClickListener(v -> {
            Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    new ComponentName(this, TraderWallpaperService.class));
            try { startActivity(intent); }
            catch (Exception e) { Toast.makeText(this, "Não foi possível abrir a prévia do papel de parede.", Toast.LENGTH_LONG).show(); }
        });

        Button still = new Button(this);
        still.setText("APLICAR IMAGEM ESTÁTICA");
        still.setTextColor(Color.WHITE);
        still.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(28, 43, 58)));
        LinearLayout.LayoutParams stillParams = new LinearLayout.LayoutParams(-1, -2);
        stillParams.topMargin = 8;
        root.addView(still, stillParams);
        still.setOnClickListener(v -> applyStaticWallpaper());

        setContentView(root);
    }

    private void applyStaticWallpaper() {
        try (InputStream in = getAssets().open("RG_Trader_Wallpaper_1080x2400.png")) {
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) throw new IllegalStateException("Imagem indisponível");
            WallpaperManager.getInstance(this).setBitmap(bitmap);
            bitmap.recycle();
            Toast.makeText(this, "Imagem RG Trader aplicada à tela inicial.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível aplicar a imagem: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}

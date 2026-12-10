package com.rgtrader.live;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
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
        brand.setText("RG  TRADER"); brand.setTextColor(green); brand.setTextSize(32);
        brand.setGravity(Gravity.CENTER); brand.setLetterSpacing(0.08f);
        root.addView(brand, new LinearLayout.LayoutParams(-1, -2));
        TextView subtitle = new TextView(this);
        subtitle.setText("LIVE WALLPAPER  •  MUSIC VISUALIZER");
        subtitle.setTextColor(Color.LTGRAY); subtitle.setTextSize(12); subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2); sp.topMargin = 8; root.addView(subtitle, sp);
        ImageView preview = new ImageView(this); preview.setAdjustViewBounds(true); preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try (InputStream in = getAssets().open("RG_Trader_Wallpaper_1080x2400.png")) { preview.setImageBitmap(BitmapFactory.decodeStream(in)); } catch (Exception ignored) { }
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        imageParams.topMargin = 14; imageParams.bottomMargin = 14; root.addView(preview, imageParams);
        TextView info = new TextView(this);
        info.setText("Papel de parede animado e protetor de tela musical com capa do álbum girando e espectro em tempo real.");
        info.setTextColor(Color.WHITE); info.setTextSize(14); info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        Button animated = button("VISUALIZAR PAPEL DE PAREDE", true);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,-2); bp.topMargin=16; root.addView(animated,bp);
        animated.setOnClickListener(v -> {
            Intent i=new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(this,TraderWallpaperService.class));
            try { startActivity(i); } catch(Exception e) { toast("Não foi possível abrir a prévia do papel de parede."); }
        });
        Button setup=button("CONFIGURAR PLAYER E PROTETOR DE TELA",true);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.topMargin=8; root.addView(setup,cp);
        setup.setOnClickListener(v -> configureMusicAccess());
        Button dreams=button("ABRIR CONFIGURAÇÕES DO PROTETOR",false);
        LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,-2); dp.topMargin=8; root.addView(dreams,dp);
        dreams.setOnClickListener(v -> { try { startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS)); } catch(Exception e) { toast("Abra Configurações > Tela > Protetor de tela."); } });
        Button still=button("APLICAR IMAGEM ESTÁTICA",false);
        LinearLayout.LayoutParams st=new LinearLayout.LayoutParams(-1,-2); st.topMargin=8; root.addView(still,st);
        still.setOnClickListener(v -> applyStaticWallpaper());
        setContentView(root);
    }
    private Button button(String label, boolean primary) {
        Button b=new Button(this); b.setText(label); b.setTextColor(primary?Color.BLACK:Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(primary?green:Color.rgb(28,43,58))); return b;
    }
    private void configureMusicAccess() {
        new AlertDialog.Builder(this)
            .setTitle("Acesso ao player e ao áudio")
            .setMessage("Para mostrar a música atual, o artista e a capa do álbum, o RG Trader precisa que você autorize o acesso às sessões de mídia nas configurações do Android. O aplicativo usa essas informações somente para o protetor de tela musical. Para tentar desenhar o espectro, também será solicitada a permissão de áudio. Você pode negar qualquer permissão; nesse caso, o recurso correspondente ficará indisponível.")
            .setNegativeButton("Agora não", (dialog, which) -> dialog.dismiss())
            .setPositiveButton("Continuar", (dialog, which) -> {
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 71);
                }
                try {
                    startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                } catch(Exception e) {
                    toast("Abra Configurações > Acesso a notificações e autorize o RG Trader.");
                }
            })
            .show();
    }
    private void applyStaticWallpaper() {
        try (InputStream in = getAssets().open("RG_Trader_Wallpaper_1080x2400.png")) {
            Bitmap bitmap=BitmapFactory.decodeStream(in); if(bitmap==null) throw new IllegalStateException("Imagem indisponível");
            WallpaperManager.getInstance(this).setBitmap(bitmap); bitmap.recycle();
            toast("Imagem RG Trader aplicada à tela inicial.");
        } catch(Exception e) { toast("Não foi possível aplicar a imagem: "+e.getMessage()); }
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}
package com.rgtrader.live;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.service.dreams.DreamService;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.AudioFormat;
import android.media.MediaMetadata;
import android.media.audiofx.Visualizer;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

public class TraderDreamService extends DreamService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ImageView cover;
    private TextView title, artist, status;
    private SpectrumView spectrum;
    private ObjectAnimator spin;
    private Visualizer visualizer;
    private MediaController activeController;
    private MediaController.Callback mediaCallback;
    private Bitmap currentArtwork;
    private boolean running;

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        buildScene();
    }

    private void buildScene() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(3, 8, 16));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(28, 34, 28, 30);

        TextView brand = new TextView(this);
        brand.setText("RG  TRADER");
        brand.setTextColor(Color.rgb(57,255,120));
        brand.setTextSize(25);
        brand.setLetterSpacing(.12f);
        brand.setGravity(Gravity.CENTER);
        content.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout discFrame = new FrameLayout(this);
        LinearLayout.LayoutParams discParams = new LinearLayout.LayoutParams(270, 270);
        discParams.topMargin = 28;
        discParams.bottomMargin = 20;
        content.addView(discFrame, discParams);

        cover = new ImageView(this);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setBackgroundColor(Color.rgb(15, 29, 42));
        cover.setClipToOutline(true);
        android.graphics.drawable.GradientDrawable circle = new android.graphics.drawable.GradientDrawable();
        circle.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        circle.setColor(Color.rgb(15, 29, 42));
        cover.setBackground(circle);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1,-1);
        cp.setMargins(14,14,14,14);
        discFrame.addView(cover, cp);

        View hub = new View(this);
        android.graphics.drawable.GradientDrawable hubBg = new android.graphics.drawable.GradientDrawable();
        hubBg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        hubBg.setColor(Color.rgb(57,255,120));
        hub.setBackground(hubBg);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(22,22,Gravity.CENTER);
        discFrame.addView(hub,hp);

        title = new TextView(this);
        title.setText("Aguardando música");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        content.addView(title, new LinearLayout.LayoutParams(-1,-2));
        artist = new TextView(this);
        artist.setText("Abra seu player de música");
        artist.setTextColor(Color.LTGRAY);
        artist.setTextSize(14);
        artist.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1,-2);
        ap.topMargin=6;
        content.addView(artist,ap);

        spectrum = new SpectrumView();
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1,150);
        vp.topMargin=34;
        content.addView(spectrum,vp);

        status = new TextView(this);
        status.setText("RG TRADER  •  MUSIC VISUALIZER");
        status.setTextColor(Color.rgb(57,255,120));
        status.setTextSize(10);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1,-2);
        stp.topMargin=22;
        content.addView(status,stp);

        root.addView(content, new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        spin = ObjectAnimator.ofFloat(cover, View.ROTATION, 0f, 360f);
        spin.setDuration(9000);
        spin.setRepeatCount(ObjectAnimator.INFINITE);
        spin.setInterpolator(new LinearInterpolator());
    }

    @Override public void onDreamingStarted() {
        super.onDreamingStarted();
        running = true;
        startSpectrum();
        handler.post(pollSessions);
    }

    @Override public void onDreamingStopped() {
        running = false;
        handler.removeCallbacks(pollSessions);
        stopSpectrum();
        detachController();
        if (spin != null) spin.cancel();
        super.onDreamingStopped();
    }

    private final Runnable pollSessions = new Runnable() {
        @Override public void run() {
            if (!running) return;
            refreshSession();
            handler.postDelayed(this, 1200);
        }
    };

    private void refreshSession() {
        try {
            MediaSessionManager manager = (MediaSessionManager)getSystemService(MEDIA_SESSION_SERVICE);
            List<MediaController> sessions = manager.getActiveSessions(new ComponentName(this, MusicNotificationListener.class));
            MediaController chosen = null;
            for (MediaController c : sessions) {
                if (c.getPlaybackState() != null && c.getPlaybackState().getState() == android.media.session.PlaybackState.STATE_PLAYING) { chosen=c; break; }
            }
            if (chosen == null && !sessions.isEmpty()) chosen=sessions.get(0);
            if (chosen == null) {
                title.setText("Aguardando música");
                artist.setText("Nenhum player ativo detectado");
                status.setText("Ative o acesso às notificações para reconhecer o player");
                setDiscPlaying(false);
                return;
            }
            if (activeController == null || !activeController.getSessionToken().equals(chosen.getSessionToken())) {
                detachController();
                activeController=chosen;
                mediaCallback=new MediaController.Callback() {
                    @Override public void onMetadataChanged(MediaMetadata metadata) { showMetadata(metadata); }
                    @Override public void onPlaybackStateChanged(android.media.session.PlaybackState state) {
                        setDiscPlaying(state != null && state.getState()==android.media.session.PlaybackState.STATE_PLAYING);
                    }
                };
                activeController.registerCallback(mediaCallback);
            }
            showMetadata(chosen.getMetadata());
            boolean playing=chosen.getPlaybackState()!=null && chosen.getPlaybackState().getState()==android.media.session.PlaybackState.STATE_PLAYING;
            if (playing) { setDiscPlaying(true); status.setText("TOCANDO AGORA  •  RG MUSIC VISUALIZER"); }
            else { setDiscPlaying(false); status.setText("PLAYER CONECTADO  •  PAUSADO"); }
        } catch (SecurityException e) {
            status.setText("Libere o acesso às notificações do RG Trader");
        } catch (Exception ignored) { }
    }

    private void showMetadata(MediaMetadata metadata) {
        if (metadata == null) return;
        String t=metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
        String a=metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
        title.setText(t == null ? "Música em reprodução" : t);
        artist.setText(a == null ? "Artista não informado" : a);
        Bitmap art=metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (art == null) art=metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (art != null) {
            cover.setImageBitmap(art);
            if (currentArtwork != null && currentArtwork != art && !currentArtwork.isRecycled()) currentArtwork.recycle();
            currentArtwork=art;
        }
    }

    private void setDiscPlaying(boolean playing) {
        if (spin == null) return;
        if (playing) {
            if (!spin.isStarted()) spin.start();
            else if (spin.isPaused()) spin.resume();
        } else if (spin.isStarted() && !spin.isPaused()) {
            spin.pause();
        }
    }

    private void detachController() {
        if (activeController != null && mediaCallback != null) {
            try { activeController.unregisterCallback(mediaCallback); } catch (Exception ignored) { }
        }
        activeController=null; mediaCallback=null;
    }

    private void startSpectrum() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            status.setText("Conceda permissão de áudio ao RG Trader para ativar o espectro");
            return;
        }
        try {
            visualizer=new Visualizer(0);
            visualizer.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
            visualizer.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                @Override public void onWaveFormDataCapture(Visualizer v, byte[] data, int rate) { }
                @Override public void onFftDataCapture(Visualizer v, byte[] data, int rate) {
                    float[] levels=new float[48];
                    for(int i=0;i<levels.length;i++) {
                        int index=2+i*2;
                        if(index+1<data.length) {
                            float re=data[index], im=data[index+1];
                            levels[i]=(float)Math.min(1.0, Math.sqrt(re*re+im*im)/180.0);
                        }
                    }
                    spectrum.setLevels(levels);
                }
            }, Visualizer.getMaxCaptureRate()/2, false, true);
            visualizer.setEnabled(true);
        } catch (Exception e) {
            status.setText("Espectro indisponível neste aparelho ou versão do sistema");
            stopSpectrum();
        }
    }

    private void stopSpectrum() {
        if (visualizer != null) {
            try { visualizer.setEnabled(false); visualizer.release(); } catch (Exception ignored) { }
            visualizer=null;
        }
    }

    private class SpectrumView extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private float[] levels=new float[48];
        SpectrumView() { super(TraderDreamService.this); }
        void setLevels(float[] values) { levels=values; postInvalidate(); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float gap=4f, bar=(getWidth()-gap*(levels.length-1))/levels.length;
            for(int i=0;i<levels.length;i++) {
                float h=Math.max(4,levels[i]*getHeight());
                float left=i*(bar+gap);
                p.setColor(i%3==0?Color.rgb(57,255,120):Color.rgb(0,190,255));
                c.drawRoundRect(new RectF(left,getHeight()-h,left+bar,getHeight()),bar/2,bar/2,p);
            }
        }
    }
}
package com.rgtrader.live;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Movie;
import android.graphics.Paint;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.io.InputStream;

public class TraderWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new TraderEngine(); }

    private class TraderEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private Movie movie;
        private Bitmap fallbackBitmap;
        private long startedAt;
        private boolean visible;
        private boolean destroyed;

        private final Runnable drawRunner = new Runnable() {
            @Override public void run() { drawFrame(); }
        };

        TraderEngine() {
            loadAssets();
            startedAt = SystemClock.uptimeMillis();
            setTouchEventsEnabled(false);
        }


        private void loadAssets() {
            try (InputStream in = getAssets().open("RG_Trader_Candles_Animated.gif")) {
                movie = Movie.decodeStream(in);
            } catch (Exception ignored) { movie = null; }
            // Keep the still image available as a fallback if GIF decoding fails later.
            try (InputStream in = getAssets().open("RG_Trader_Wallpaper_1080x2400.png")) {
                fallbackBitmap = BitmapFactory.decodeStream(in);
            } catch (Exception ignored) { fallbackBitmap = null; }
            if (movie != null && (movie.width() <= 0 || movie.height() <= 0)) movie = null;
        }

        @Override public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) { startedAt = SystemClock.uptimeMillis(); drawFrame(); }
            else handler.removeCallbacks(drawRunner);
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            if (visible) drawFrame();
        }

        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(drawRunner);
            super.onSurfaceDestroyed(holder);
        }

        @Override public void onDestroy() {
            destroyed = true;
            visible = false;
            handler.removeCallbacks(drawRunner);
            if (fallbackBitmap != null && !fallbackBitmap.isRecycled()) fallbackBitmap.recycle();
            super.onDestroy();
        }

        private void drawCover(Canvas canvas, Bitmap bitmap) {
            float scale = Math.max((float) canvas.getWidth() / bitmap.getWidth(),
                    (float) canvas.getHeight() / bitmap.getHeight());
            float width = bitmap.getWidth() * scale;
            float height = bitmap.getHeight() * scale;
            canvas.save();
            canvas.translate((canvas.getWidth() - width) / 2f, (canvas.getHeight() - height) / 2f);
            canvas.scale(scale, scale);
            canvas.drawBitmap(bitmap, 0, 0, paint);
            canvas.restore();
        }

        private void drawFrame() {
            if (destroyed) return;
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    canvas.drawColor(Color.rgb(3, 8, 16));
                    if (movie != null && movie.width() > 0 && movie.height() > 0) {
                        int duration = Math.max(1, movie.duration());
                        int frameTime = (int) ((SystemClock.uptimeMillis() - startedAt) % duration);
                        movie.setTime(frameTime);
                        float scale = Math.max((float) canvas.getWidth() / movie.width(),
                                (float) canvas.getHeight() / movie.height());
                        float width = movie.width() * scale;
                        float height = movie.height() * scale;
                        canvas.save();
                        canvas.translate((canvas.getWidth() - width) / 2f, (canvas.getHeight() - height) / 2f);
                        canvas.scale(scale, scale);
                        movie.draw(canvas, 0, 0);
                        canvas.restore();
                    } else if (fallbackBitmap != null && !fallbackBitmap.isRecycled()) {
                        drawCover(canvas, fallbackBitmap);
                    } else {
                        paint.setColor(Color.rgb(57, 255, 120));
                        paint.setTextSize(48);
                        canvas.drawText("RG TRADER", 40, 100, paint);
                    }
                }
            } catch (Exception ignored) {
                // A superfície pode ser destruída pelo sistema durante a troca de tela.
            } finally {
                if (canvas != null) {
                    try { holder.unlockCanvasAndPost(canvas); } catch (Exception ignored) { }
                }
            }
            handler.removeCallbacks(drawRunner);
            // A static fallback needs only one draw; avoid waking the CPU 30 times per second.
            if (visible && !destroyed && movie != null) handler.postDelayed(drawRunner, 33);
        }
    }
}

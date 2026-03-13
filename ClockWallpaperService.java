package com.clockcompass.wallpaper;

import android.graphics.*;
import android.os.Handler;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.util.Calendar;

public class ClockWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new ClockEngine();
    }

    class ClockEngine extends Engine {
        private final Handler handler = new Handler();
        private boolean visible = true;

        private Paint bgPaint, facePaint, handPaint, thinHandPaint,
                      secondPaint, textPaint, smallTextPaint,
                      compassPaint, dotPaint, jewelPaint, ringPaint;

        private final Runnable drawRunner = new Runnable() {
            @Override public void run() {
                draw();
                if (visible) handler.postDelayed(this, 50);
            }
        };

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            initPaints();
        }

        private void initPaints() {
            // Background
            bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            // Clock face
            facePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            // Hour/minute hand
            handPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            handPaint.setColor(Color.WHITE);
            handPaint.setStyle(Paint.Style.FILL);
            handPaint.setStrokeCap(Paint.Cap.BUTT);

            thinHandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            thinHandPaint.setColor(Color.WHITE);
            thinHandPaint.setStyle(Paint.Style.STROKE);
            thinHandPaint.setStrokeCap(Paint.Cap.BUTT);

            // Second hand
            secondPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            secondPaint.setColor(Color.argb(180, 190, 190, 190));
            secondPaint.setStyle(Paint.Style.STROKE);
            secondPaint.setStrokeCap(Paint.Cap.ROUND);

            // Hour numbers
            textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(Color.argb(235, 255, 255, 255));
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));

            // Date numbers
            smallTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            smallTextPaint.setColor(Color.argb(160, 255, 255, 255));
            smallTextPaint.setTextAlign(Paint.Align.CENTER);
            smallTextPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));

            // Compass letters
            compassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            compassPaint.setColor(Color.argb(140, 255, 255, 255));
            compassPaint.setTextAlign(Paint.Align.CENTER);
            compassPaint.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));

            // Dots
            dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setColor(Color.argb(180, 255, 255, 255));
            dotPaint.setStyle(Paint.Style.FILL);

            // Jewel
            jewelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            jewelPaint.setColor(Color.WHITE);
            jewelPaint.setStyle(Paint.Style.FILL);

            // Ring
            ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            ringPaint.setColor(Color.argb(46, 255, 255, 255));
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(1.5f);
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            this.visible = visible;
            if (visible) {
                handler.post(drawRunner);
            } else {
                handler.removeCallbacks(drawRunner);
            }
        }

        @Override
        public void onDestroy() {
            handler.removeCallbacks(drawRunner);
        }

        private void draw() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) drawClock(canvas);
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private void drawClock(Canvas canvas) {
            int W = canvas.getWidth();
            int H = canvas.getHeight();
            float cx = W / 2f;
            float cy = H / 2f;
            float radius = Math.min(W, H) * 0.42f;

            // ---- Background gradient ----
            RadialGradient bgGrad = new RadialGradient(
                W * 0.7f, H * 0.3f, W * 0.9f,
                new int[]{0xFF5a5a5a, 0xFF2a2a2a, 0xFF111111, 0xFF000000},
                new float[]{0f, 0.3f, 0.6f, 1f},
                Shader.TileMode.CLAMP
            );
            bgPaint.setShader(bgGrad);
            canvas.drawRect(0, 0, W, H, bgPaint);

            // ---- Outer bezel ----
            Paint bezelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bezelPaint.setColor(0xFF363636);
            bezelPaint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, radius, bezelPaint);

            // Bezel shadow
            Paint bezelShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
            bezelShadow.setColor(0x33000000);
            bezelShadow.setStyle(Paint.Style.STROKE);
            bezelShadow.setStrokeWidth(radius * 0.04f);
            canvas.drawCircle(cx, cy, radius - radius * 0.02f, bezelShadow);

            // ---- Date numbers on bezel ----
            int today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
            float bezelTextR = radius * 0.88f;
            float dateFontSize = radius * 0.07f;
            smallTextPaint.setTextSize(dateFontSize);

            for (int i = 1; i <= 31; i++) {
                double angleDeg = ((i - 1) / 31.0) * 360 - 90;
                double angleRad = Math.toRadians(angleDeg);
                float tx = cx + (float)(bezelTextR * Math.cos(angleRad));
                float ty = cy + (float)(bezelTextR * Math.sin(angleRad));

                canvas.save();
                canvas.translate(tx, ty);
                canvas.rotate((float)angleDeg + 90);

                if (i == today) {
                    Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    highlightPaint.setColor(0xFF8C8C91);
                    highlightPaint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(0, 0, dateFontSize * 0.75f, highlightPaint);
                    smallTextPaint.setColor(Color.WHITE);
                    smallTextPaint.setTextSize(dateFontSize * 1.1f);
                } else {
                    smallTextPaint.setColor(Color.argb(155, 255, 255, 255));
                    smallTextPaint.setTextSize(dateFontSize);
                }

                Paint.FontMetrics fm = smallTextPaint.getFontMetrics();
                canvas.drawText(String.valueOf(i), 0, -(fm.ascent + fm.descent) / 2f, smallTextPaint);
                canvas.restore();
            }

            // ---- Inner clock face ----
            float faceR = radius * 0.77f;
            RadialGradient faceGrad = new RadialGradient(
                cx - faceR * 0.2f, cy - faceR * 0.25f, faceR,
                new int[]{0xFF4a4a4a, 0xFF333333, 0xFF2a2a2a},
                new float[]{0f, 0.4f, 1f},
                Shader.TileMode.CLAMP
            );
            facePaint.setShader(faceGrad);
            canvas.drawCircle(cx, cy, faceR, facePaint);

            // Inner ring separator
            canvas.drawCircle(cx, cy, faceR, ringPaint);
            canvas.drawCircle(cx, cy, radius * 0.755f, ringPaint);

            // ---- Hour tick marks ----
            for (int i = 0; i < 60; i++) {
                double angle = (i / 60.0) * 2 * Math.PI - Math.PI / 2;
                boolean isHour = (i % 5 == 0);
                float outerR2 = faceR;
                float innerR2 = faceR - (isHour ? faceR * 0.08f : faceR * 0.03f);
                Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                tickPaint.setColor(isHour ? Color.argb(100, 255, 255, 255) : Color.argb(40, 255, 255, 255));
                tickPaint.setStrokeWidth(isHour ? 2f : 1f);
                tickPaint.setStyle(Paint.Style.STROKE);
                canvas.drawLine(
                    cx + (float)(outerR2 * Math.cos(angle)),
                    cy + (float)(outerR2 * Math.sin(angle)),
                    cx + (float)(innerR2 * Math.cos(angle)),
                    cy + (float)(innerR2 * Math.sin(angle)),
                    tickPaint
                );
            }

            // ---- Hour numbers ----
            float numR = faceR * 0.72f;
            float fontSize = faceR * 0.22f;
            textPaint.setTextSize(fontSize);
            int[] hours = {12,1,2,3,4,5,6,7,8,9,10,11};
            for (int i = 0; i < 12; i++) {
                double angle = (i / 12.0) * 2 * Math.PI - Math.PI / 2;
                float tx = cx + (float)(numR * Math.cos(angle));
                float ty = cy + (float)(numR * Math.sin(angle));
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                canvas.drawText(String.valueOf(hours[i]), tx, ty - (fm.ascent + fm.descent) / 2f, textPaint);
            }

            // ---- Compass letters & dots ----
            float compR = faceR * 0.52f;
            float compFontSize = faceR * 0.10f;
            compassPaint.setTextSize(compFontSize);
            float dotR = faceR * 0.60f;
            float dotRadius = faceR * 0.018f;

            // W - top
            Paint.FontMetrics cfm = compassPaint.getFontMetrics();
            canvas.drawText("W", cx, cy - compR - (cfm.ascent + cfm.descent) / 2f, compassPaint);
            canvas.drawCircle(cx, cy - dotR - dotRadius * 2, dotRadius, dotPaint);

            // E - bottom
            canvas.drawText("E", cx, cy + compR - (cfm.ascent + cfm.descent) / 2f, compassPaint);
            canvas.drawCircle(cx, cy + dotR + dotRadius * 2, dotRadius, dotPaint);

            // N - right
            canvas.drawText("N", cx + compR, cy - (cfm.ascent + cfm.descent) / 2f, compassPaint);
            canvas.drawCircle(cx + dotR + dotRadius * 2, cy, dotRadius, dotPaint);

            // S - left
            canvas.drawText("S", cx - compR, cy - (cfm.ascent + cfm.descent) / 2f, compassPaint);
            canvas.drawCircle(cx - dotR - dotRadius * 2, cy, dotRadius, dotPaint);

            // ---- Get time ----
            Calendar cal = Calendar.getInstance();
            int hour = cal.get(Calendar.HOUR);
            int minute = cal.get(Calendar.MINUTE);
            int second = cal.get(Calendar.SECOND);
            int millis = cal.get(Calendar.MILLISECOND);

            float secDeg   = (second + millis / 1000f) * 6f;
            float minDeg   = (minute + second / 60f) * 6f;
            float hourDeg  = (hour + minute / 60f) * 30f;

            // ---- Minute hand ----
            float minLen = faceR * 0.65f;
            float minTail = faceR * 0.18f;
            float minW = faceR * 0.022f;
            canvas.save();
            canvas.rotate(minDeg, cx, cy);
            thinHandPaint.setStrokeWidth(minW * 2);
            canvas.drawLine(cx, cy - minLen, cx, cy + minTail, thinHandPaint);
            canvas.restore();

            // ---- Hour hand (arrow shape) ----
            float hourLen = faceR * 0.48f;
            float hourTail = faceR * 0.20f;
            float hourW = faceR * 0.030f;
            canvas.save();
            canvas.rotate(hourDeg, cx, cy);
            Path hourPath = new Path();
            hourPath.moveTo(cx - hourW, cy);
            hourPath.lineTo(cx + hourW, cy);
            hourPath.lineTo(cx + hourW * 0.6f, cy - hourLen + hourW * 3);
            hourPath.lineTo(cx, cy - hourLen);
            hourPath.lineTo(cx - hourW * 0.6f, cy - hourLen + hourW * 3);
            hourPath.close();
            canvas.drawPath(hourPath, handPaint);
            thinHandPaint.setStrokeWidth(hourW * 2);
            canvas.drawLine(cx, cy, cx, cy + hourTail, thinHandPaint);
            canvas.restore();

            // ---- Second hand ----
            float secLen = faceR * 0.70f;
            float secTail = faceR * 0.22f;
            secondPaint.setStrokeWidth(faceR * 0.010f);
            canvas.save();
            canvas.rotate(secDeg, cx, cy);
            canvas.drawLine(cx, cy - secLen, cx, cy + secTail, secondPaint);
            // arrow tip
            Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            arrowPaint.setColor(Color.argb(180, 190, 190, 190));
            arrowPaint.setStyle(Paint.Style.FILL);
            Path arrowPath = new Path();
            float aw = faceR * 0.025f;
            arrowPath.moveTo(cx, cy - secLen - aw);
            arrowPath.lineTo(cx - aw, cy - secLen + aw * 3);
            arrowPath.lineTo(cx + aw, cy - secLen + aw * 3);
            arrowPath.close();
            canvas.drawPath(arrowPath, arrowPaint);
            canvas.restore();

            // ---- Center diamond jewel ----
            float jSize = faceR * 0.075f;
            Path jewel = new Path();
            jewel.moveTo(cx, cy - jSize);
            jewel.lineTo(cx + jSize * 0.7f, cy);
            jewel.lineTo(cx, cy + jSize);
            jewel.lineTo(cx - jSize * 0.7f, cy);
            jewel.close();
            canvas.drawPath(jewel, jewelPaint);
        }
    }
}

package com.kyaaadood.mictsdood;

import android.animation.*;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.view.animation.*;

public class FixButton extends View {
    private static final int MINT = 0xFF7CF5C4, GOLD = 0xFFFFD166, DARK = 0xFF17132B, PANEL = 0xFF241E42;
    private static final int IDLE = 0, LOADING = 1, DONE = 2;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final ValueAnimator clock = ValueAnimator.ofFloat(0, 1);
    private ValueAnimator anim;
    private int state = IDLE;
    private float value;
    private Boolean result;
    private Runnable end;

    public FixButton(Context c) {
        super(c);
        setClickable(true);
        setFocusable(true);
        setContentDescription(c.getString(R.string.fix_button));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        clock.setDuration(3200);
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(a -> invalidate());
    }

    @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); clock.start(); }
    @Override protected void onDetachedFromWindow() { clock.cancel(); super.onDetachedFromWindow(); }

    @Override protected void drawableStateChanged() {
        super.drawableStateChanged();
        float s = isPressed() ? 0.93f : 1f;
        animate().scaleX(s).scaleY(s).setDuration(120).start();
    }

    void start() {
        state = LOADING;
        result = null;
        setEnabled(false);
        play(2400, new AccelerateDecelerateInterpolator(), this::check);
    }

    /** El arreglo terminó; se celebra cuando el círculo llega al 100%. */
    void finish(boolean ok, Runnable done) {
        result = ok;
        end = done;
        check();
    }

    private void check() {
        if (state != LOADING || result == null || value < 1) return;
        if (!result) { reset(); return; }
        state = DONE;
        performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        play(1400, new LinearInterpolator(), this::reset);
    }

    private void reset() {
        state = IDLE;
        setEnabled(true);
        invalidate();
        if (end != null) end.run();
    }

    private void play(long ms, TimeInterpolator curve, Runnable after) {
        value = 0;
        anim = ValueAnimator.ofFloat(0, 1);
        anim.setDuration(ms);
        anim.setInterpolator(curve);
        anim.addUpdateListener(a -> { value = (float) a.getAnimatedValue(); invalidate(); });
        anim.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) { value = 1; post(after); }
        });
        anim.start();
    }

    @Override protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f, r = getWidth() * 0.34f, u = getWidth() / 100f;
        float t = (float) clock.getAnimatedValue();
        float breath = (float) Math.sin(t * Math.PI * 2);
        p.setStyle(Paint.Style.FILL);
        for (int i = 3; i >= 1; i--) {
            p.setColor(MINT); p.setAlpha(18);
            c.drawCircle(cx, cy, r + u * (i * 3.2f + breath * i * 0.8f), p);
        }
        p.setColor(state == LOADING ? PANEL : MINT);
        c.drawCircle(cx, cy, r, p);

        oval.set(cx - r - u * 5, cy - r - u * 5, cx + r + u * 5, cy + r + u * 5);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(u * 3.5f);
        if (state == IDLE) {
            // Dos arcos que giran alrededor del botón
            p.setColor(MINT);
            c.drawArc(oval, t * 360, 70, false, p);
            p.setColor(GOLD);
            c.drawArc(oval, t * 360 + 180, 35, false, p);
        } else if (state == LOADING) {
            p.setColor(PANEL);
            c.drawArc(oval, 0, 360, false, p);
            SweepGradient g = new SweepGradient(cx, cy, new int[]{MINT, GOLD, MINT}, null);
            p.setShader(g);
            c.save();
            c.rotate(-90, cx, cy);
            c.drawArc(oval, 0, value * 360, false, p);
            c.restore();
            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
            double a = Math.toRadians(value * 360 - 90);
            p.setColor(Color.WHITE);
            c.drawCircle(cx + (float) Math.cos(a) * (r + u * 5), cy + (float) Math.sin(a) * (r + u * 5), u * 2.6f, p);
            for (int i = 0; i < 3; i++) {
                double o = t * Math.PI * 6 + i * Math.PI * 2 / 3;
                p.setColor(MINT); p.setAlpha(150);
                c.drawCircle(cx + (float) Math.cos(o) * r * 0.78f, cy + (float) Math.sin(o) * r * 0.78f, u * 1.3f, p);
            }
        } else {
            // Onda y chispas al completar
            float out = 1 - (1 - value) * (1 - value);
            p.setColor(MINT); p.setAlpha((int) (255 * (1 - value)));
            c.drawCircle(cx, cy, r + u * 16 * out, p);
            p.setStyle(Paint.Style.FILL);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                p.setColor(i % 2 == 0 ? GOLD : Color.WHITE); p.setAlpha((int) (255 * (1 - value)));
                float d = r + u * 15 * out;
                c.drawCircle(cx + (float) Math.cos(a) * d, cy + (float) Math.sin(a) * d, u * 1.6f * (1 - value), p);
            }
        }

        p.setStyle(Paint.Style.FILL);
        if (state == LOADING) {
            p.setColor(Color.WHITE);
            p.setTextSize(u * 17);
            c.drawText(Math.round(value * 100) + "%", cx, cy + u * 6, p);
        } else if (state == IDLE) {
            p.setColor(DARK);
            p.setTextSize(u * 11);
            String[] lines = getContext().getString(R.string.fix_button).split("\n");
            for (int i = 0; i < lines.length; i++)
                c.drawText(lines[i], cx, cy + u * (i * 13 - (lines.length - 1) * 6.5f + 4), p);
        } else {
            Path check = new Path();
            check.moveTo(cx - u * 14, cy);
            check.lineTo(cx - u * 4, cy + u * 10);
            check.lineTo(cx + u * 15, cy - u * 10);
            PathMeasure pm = new PathMeasure(check, false);
            Path part = new Path();
            pm.getSegment(0, pm.getLength() * Math.min(1, value * 2.5f), part, true);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(u * 6);
            p.setColor(DARK);
            c.drawPath(part, p);
        }
    }
}

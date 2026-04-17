package com.example.txdxsecurewifi.onboarding.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.txdxsecurewifi.R;

import java.util.Random;

public class SignalFlowView extends View {

    private static final int STEP_COUNT = 4;
    private static final int PARTICLE_COUNT = 38;
    private static final float PARTICLE_LINK_DISTANCE = 94f;

    private final Paint hexPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint networkLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baseLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activeLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint doneLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path hexPath = new Path();
    private final PointF center = new PointF();
    private final PointF[] nodes = new PointF[STEP_COUNT];
    private final Particle[] particles = new Particle[PARTICLE_COUNT];
    private final boolean[] completed = new boolean[STEP_COUNT];

    private final Random random = new Random();

    private ValueAnimator flowAnimator;
    private float activeProgress = 0f;
    private float dashPhase = 0f;
    private float centerGlowRadius = 0f;
    private int activeStep = 0;

    public SignalFlowView(Context context) {
        this(context, null);
    }

    public SignalFlowView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SignalFlowView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaints(context);
        for (int i = 0; i < STEP_COUNT; i++) {
            nodes[i] = new PointF();
        }
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            particles[i] = new Particle();
        }
    }

    public void setSignalState(int activeStep, boolean[] completedStates) {
        this.activeStep = Math.max(0, Math.min(activeStep, STEP_COUNT - 1));
        for (int i = 0; i < STEP_COUNT; i++) {
            completed[i] = completedStates != null && i < completedStates.length && completedStates[i];
        }
        invalidate();
    }

    public void setCompletedState() {
        for (int i = 0; i < STEP_COUNT; i++) {
            completed[i] = true;
        }
        activeStep = STEP_COUNT - 1;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimator();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimator();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        center.set(w / 2f, h * 0.47f);
        nodes[0].set(w / 2f, h * 0.12f);
        nodes[1].set(w * 0.84f, h * 0.47f);
        nodes[2].set(w / 2f, h * 0.84f);
        nodes[3].set(w * 0.16f, h * 0.47f);
        centerGlowRadius = Math.min(w, h) * 0.34f;
        initializeParticles(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawHexGrid(canvas);
        drawCenterGlow(canvas);
        drawParticleNetwork(canvas);
        drawSignalPaths(canvas);
    }

    private void drawHexGrid(Canvas canvas) {
        float side = 20f;
        float hexHeight = (float) (Math.sqrt(3f) * side);
        float verticalStep = hexHeight * 0.75f;
        float horizontalStep = side * 3f;

        for (float y = -hexHeight; y < getHeight() + hexHeight; y += verticalStep) {
            boolean shifted = ((int) (y / verticalStep)) % 2 != 0;
            float startX = shifted ? side * 1.5f : 0f;

            for (float x = -horizontalStep; x < getWidth() + horizontalStep; x += horizontalStep) {
                drawHexagon(canvas, x + startX, y, side);
            }
        }
    }

    private void drawHexagon(Canvas canvas, float startX, float startY, float side) {
        float half = side / 2f;
        float shortY = (float) (Math.sqrt(3f) * half);

        hexPath.reset();
        hexPath.moveTo(startX + half, startY);
        hexPath.lineTo(startX + half + side, startY);
        hexPath.lineTo(startX + half + side + half, startY + shortY);
        hexPath.lineTo(startX + half + side, startY + (shortY * 2f));
        hexPath.lineTo(startX + half, startY + (shortY * 2f));
        hexPath.lineTo(startX, startY + shortY);
        hexPath.close();
        canvas.drawPath(hexPath, hexPaint);
    }

    private void drawCenterGlow(Canvas canvas) {
        centerGlowPaint.setShader(new RadialGradient(
                center.x,
                center.y,
                centerGlowRadius,
                new int[]{
                        Color.argb(24, 13, 119, 166),
                        Color.argb(10, 11, 79, 112),
                        Color.TRANSPARENT
                },
                new float[]{0f, 0.38f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(center.x, center.y, centerGlowRadius, centerGlowPaint);
    }

    private void drawParticleNetwork(Canvas canvas) {
        for (int i = 0; i < particles.length; i++) {
            Particle first = particles[i];
            for (int j = i + 1; j < particles.length; j++) {
                Particle second = particles[j];
                float dx = first.x - second.x;
                float dy = first.y - second.y;
                float distance = (float) Math.hypot(dx, dy);
                if (distance < PARTICLE_LINK_DISTANCE) {
                    float ratio = 1f - (distance / PARTICLE_LINK_DISTANCE);
                    networkLinePaint.setAlpha((int) (ratio * 34f));
                    canvas.drawLine(first.x, first.y, second.x, second.y, networkLinePaint);
                }
            }
        }

        for (Particle particle : particles) {
            particlePaint.setAlpha(120);
            canvas.drawCircle(particle.x, particle.y, particle.radius, particlePaint);
        }
    }

    private void drawSignalPaths(Canvas canvas) {
        activeLinePaint.setPathEffect(new DashPathEffect(new float[]{16f, 18f}, dashPhase));

        for (int i = 0; i < STEP_COUNT; i++) {
            PointF node = nodes[i];
            canvas.drawLine(center.x, center.y, node.x, node.y, baseLinePaint);

            if (completed[i]) {
                canvas.drawLine(center.x, center.y, node.x, node.y, doneLinePaint);
                continue;
            }

            if (i == activeStep) {
                canvas.drawLine(center.x, center.y, node.x, node.y, activeLinePaint);
                drawPacket(canvas, node, activeProgress, 16f, 6f);
                drawPacket(canvas, node, (activeProgress + 0.36f) % 1f, 12f, 5f);
            }
        }
    }

    private void drawPacket(Canvas canvas, PointF node, float progress, float glowRadius, float dotRadius) {
        float dotX = center.x + ((node.x - center.x) * progress);
        float dotY = center.y + ((node.y - center.y) * progress);
        canvas.drawCircle(dotX, dotY, glowRadius, glowPaint);
        canvas.drawCircle(dotX, dotY, dotRadius, dotPaint);
    }

    private void initPaints(Context context) {
        hexPaint.setStyle(Paint.Style.STROKE);
        hexPaint.setStrokeWidth(1f);
        hexPaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_grid));
        hexPaint.setAlpha(88);

        networkLinePaint.setStyle(Paint.Style.STROKE);
        networkLinePaint.setStrokeWidth(0.8f);
        networkLinePaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_cyan));

        particlePaint.setStyle(Paint.Style.FILL);
        particlePaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_cyan));

        baseLinePaint.setStyle(Paint.Style.STROKE);
        baseLinePaint.setStrokeWidth(2.6f);
        baseLinePaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_border));
        baseLinePaint.setPathEffect(new DashPathEffect(new float[]{4f, 8f}, 0f));

        activeLinePaint.setStyle(Paint.Style.STROKE);
        activeLinePaint.setStrokeWidth(3.4f);
        activeLinePaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_cyan));
        activeLinePaint.setAlpha(210);

        doneLinePaint.setStyle(Paint.Style.STROKE);
        doneLinePaint.setStrokeWidth(2.8f);
        doneLinePaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_success));
        doneLinePaint.setAlpha(190);

        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setColor(ContextCompat.getColor(context, R.color.home_cyber_cyan));
        glowPaint.setAlpha(80);

        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(Color.WHITE);
    }

    private void initializeParticles(int width, int height) {
        for (Particle particle : particles) {
            particle.x = random.nextFloat() * width;
            particle.y = random.nextFloat() * height;
            particle.vx = (random.nextFloat() - 0.5f) * 0.5f;
            particle.vy = (random.nextFloat() - 0.5f) * 0.5f;
            particle.radius = 0.6f + (random.nextFloat() * 1.2f);
        }
    }

    private void advanceParticles() {
        for (Particle particle : particles) {
            particle.x += particle.vx;
            particle.y += particle.vy;

            if (particle.x <= 0f || particle.x >= getWidth()) {
                particle.vx *= -1f;
            }
            if (particle.y <= 0f || particle.y >= getHeight()) {
                particle.vy *= -1f;
            }
        }
    }

    private void startAnimator() {
        if (flowAnimator != null) {
            return;
        }

        flowAnimator = ValueAnimator.ofFloat(0f, 1f);
        flowAnimator.setDuration(1400L);
        flowAnimator.setRepeatCount(ValueAnimator.INFINITE);
        flowAnimator.setInterpolator(new LinearInterpolator());
        flowAnimator.addUpdateListener(animation -> {
            activeProgress = (float) animation.getAnimatedValue();
            dashPhase -= 1.8f;
            advanceParticles();
            invalidate();
        });
        flowAnimator.start();
    }

    private void stopAnimator() {
        if (flowAnimator == null) {
            return;
        }
        flowAnimator.cancel();
        flowAnimator = null;
    }

    private static final class Particle {
        float x;
        float y;
        float vx;
        float vy;
        float radius;
    }
}

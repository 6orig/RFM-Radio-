package com.vlad805.fmradio.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.BlurMaskFilter;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.google.android.material.color.MaterialColors;
import com.vlad805.fmradio.R;

/** Responsive Material-coloured introduction; decorative icons are always drawn sharp. */
public final class WelcomeView extends View {
    public static final long DURATION_MS = 2600;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int background, primary, onPrimary, primaryContainer, secondaryContainer, onSurface, onSurfaceVariant;
    private final Drawable[] icons = new Drawable[3];
    private final ValueAnimator animator;
    private float progress;

    public WelcomeView(Context context) {
        super(context);
        background = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurface);
        primary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary);
        onPrimary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary);
        primaryContainer = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimaryContainer);
        secondaryContainer = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSecondaryContainer);
        onSurface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        onSurfaceVariant = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);
        int[] resources = {R.drawable.ic_tuner, R.drawable.ic_headphones, R.drawable.ic_file_music};
        for (int i = 0; i < icons.length; i++) {
            Drawable source = ContextCompat.getDrawable(context, resources[i]);
            if (source != null) icons[i] = DrawableCompat.wrap(source.mutate());
        }
        setContentDescription(context.getString(R.string.welcome_ahmed));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        // Software shadows provide the same soft-to-sharp entrance on older Android versions.
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(DURATION_MS);
        animator.setInterpolator(new android.view.animation.LinearInterpolator());
        animator.addUpdateListener(a -> { progress = (float) a.getAnimatedValue(); invalidate(); });
        animator.start();
    }

    public void stopAnimation() { animator.cancel(); }

    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
    private static float clamp(float value) { return Math.max(0f, Math.min(1f, value)); }
    private static float ease(float value) { float t = clamp(value); return 1f - (1f-t)*(1f-t)*(1f-t); }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(background);
        float cx = getWidth() / 2f;
        float scale = Math.min(1f, Math.min(getWidth() / dp(380), getHeight() / dp(600)));
        float unit = dp(1) * scale;
        float cy = getHeight() / 2f;

        // The large soft halo settles before the crisp icons emerge.
        paint.setColor(primaryContainer);
        paint.setAlpha(150);
        canvas.drawCircle(cx, cy - 96 * unit, 112 * unit, paint);
        paint.setAlpha(255);
        float badge = ease(progress / .20f);
        canvas.save();
        canvas.scale(.75f + .25f * badge, .75f + .25f * badge, cx, cy - 96 * unit);
        paint.setColor(primary);
        rect.set(cx - 44*unit, cy - 140*unit, cx + 44*unit, cy - 52*unit);
        canvas.drawRoundRect(rect, 30*unit, 30*unit, paint);
        drawIcon(canvas, icons[0], cx, cy - 96*unit, 39*unit, onPrimary, badge);
        canvas.restore();

        String title = getContext().getString(R.string.welcome_ahmed);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        paint.setTextSize(36 * unit);
        float available = getWidth() - 32 * unit;
        float measured = paint.measureText(title);
        if (measured > available) paint.setTextSize(paint.getTextSize() * available / measured);
        // The fixed English greeting lets each character pop independently.
        float width = paint.measureText(title);
        float x = cx - width / 2f;
        float baseline = cy + 58 * unit;
        paint.setColor(onSurface);
        for (int i = 0; i < title.length(); i++) {
            String letter = title.substring(i, i + 1);
            float letterWidth = paint.measureText(letter);
            float amount = ease((progress - .10f - i * .022f) / .21f);
            if (amount > 0f) {
                canvas.save();
                canvas.scale(.75f + .25f * amount, .75f + .25f * amount,
                        x + letterWidth / 2f, baseline);
                paint.setAlpha((int)(255 * amount));
                float blur = (1f - amount) * 8 * unit;
                if (blur > .1f) paint.setMaskFilter(new BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL));
                canvas.drawText(letter, x, baseline + (1f - amount) * 10 * unit, paint);
                paint.setMaskFilter(null);
                canvas.restore();
            }
            x += letterWidth;
        }
        paint.setAlpha(255);

        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(14 * unit);
        paint.setColor(onSurfaceVariant);
        paint.setAlpha((int)(255 * ease((progress - .40f) / .18f)));
        String subtitle = getContext().getString(R.string.welcome_subtitle);
        canvas.drawText(subtitle, cx - paint.measureText(subtitle)/2, cy + 89*unit, paint);
        paint.setAlpha(255);

        // Separate sharp icon layer: it only enters once the text has resolved.
        for (int i = 0; i < icons.length; i++) {
            float amount = ease((progress - .58f - i*.055f) / .16f);
            float ix = cx + (i - 1) * 66 * unit;
            float iy = cy + 154 * unit;
            canvas.save();
            canvas.scale(.65f + .35f*amount, .65f + .35f*amount, ix, iy);
            paint.setColor(i == 1 ? primaryContainer : secondaryContainer);
            paint.setAlpha((int)(255*amount));
            rect.set(ix-25*unit, iy-25*unit, ix+25*unit, iy+25*unit);
            canvas.drawRoundRect(rect, 18*unit, 18*unit, paint);
            paint.setAlpha(255);
            drawIcon(canvas, icons[i], ix, iy, 24*unit, onSurface, amount);
            canvas.restore();
        }
    }

    private void drawIcon(Canvas canvas, Drawable icon, float x, float y, float size, int color, float alpha) {
        if (icon == null) return;
        DrawableCompat.setTint(icon, color);
        icon.setAlpha((int)(255 * clamp(alpha)));
        icon.setBounds((int)(x-size/2), (int)(y-size/2), (int)(x+size/2), (int)(y+size/2));
        icon.draw(canvas);
    }
}

package com.example.decomanager;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.example.decomanager.models.Ornament;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Stack;

public class DesignCanvasView extends View {
    public enum FrameStyle { BLACK_IRON, STAINLESS_STEEL, RUSTIC_GOLD, MODERN_WHITE, CUSTOM_COLOR }

    private Paint framePaint, detailPaint, textPaint, measurePaint, tickPaint, gridPaint;
    private FrameStyle currentStyle = FrameStyle.BLACK_IRON;
    private int customColor = Color.BLACK;
    private String structureType = "Reja";
    private List<Ornament> ornaments = new ArrayList<>();
    private float designWidth = 2.0f, designHeight = 1.0f, arcHeight = 0f;
    private boolean is3DMode = false, showGrid = false;

    private Stack<List<Ornament>> undoStack = new Stack<>();
    private Stack<List<Ornament>> redoStack = new Stack<>();

    private Drawable scrollDrawable, spearDrawable, flowerDrawable, leafDrawable, 
                     circleDrawable, bushingDrawable, basketDrawable;

    private float lastLeft, lastTop, lastScale;
    private Ornament selectedOrnament = null;

    public DesignCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        framePaint = new Paint();
        framePaint.setStyle(Paint.Style.STROKE);
        framePaint.setStrokeWidth(6f);
        framePaint.setColor(Color.BLACK);
        framePaint.setAntiAlias(true);

        detailPaint = new Paint();
        detailPaint.setStyle(Paint.Style.STROKE);
        detailPaint.setStrokeWidth(3f);
        detailPaint.setColor(Color.BLACK); // Negro intenso para visibilidad
        detailPaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(Color.BLACK); // Negro intenso
        textPaint.setTextSize(36f);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);

        measurePaint = new Paint();
        measurePaint.setColor(Color.BLACK); // Negro intenso
        measurePaint.setStrokeWidth(2.5f);
        measurePaint.setAntiAlias(true);

        tickPaint = new Paint();
        tickPaint.setColor(Color.BLACK);
        tickPaint.setStrokeWidth(4.5f);

        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#DDDDDD"));
        gridPaint.setStrokeWidth(1.5f);

        loadDrawables();
    }

    private void loadDrawables() {
        scrollDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_scroll);
        spearDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_spear);
        flowerDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_flower);
        leafDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_leaf);
        circleDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_circle);
        bushingDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_bushing);
        basketDrawable = ContextCompat.getDrawable(getContext(), R.drawable.ic_ornament_basket);
    }

    public void toggle3D() { this.is3DMode = !is3DMode; invalidate(); }
    public void toggleGrid() { this.showGrid = !showGrid; invalidate(); }
    public void setCustomColor(int color) { this.customColor = color; this.currentStyle = FrameStyle.CUSTOM_COLOR; invalidate(); }

    private void saveState() {
        List<Ornament> state = new ArrayList<>();
        for (Ornament o : ornaments) {
            Ornament copy = new Ornament(o.getType(), o.getX(), o.getY());
            copy.setRotation(o.getRotation());
            state.add(copy);
        }
        undoStack.push(state);
        redoStack.clear();
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            List<Ornament> currentState = new ArrayList<>();
            for (Ornament o : ornaments) {
                Ornament copy = new Ornament(o.getType(), o.getX(), o.getY());
                copy.setRotation(o.getRotation());
                currentState.add(copy);
            }
            redoStack.push(currentState);
            ornaments = undoStack.pop();
            invalidate();
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            saveState();
            ornaments = redoStack.pop();
            invalidate();
        }
    }

    public void setFrameStyle(FrameStyle style) { this.currentStyle = style; invalidate(); }
    public void setDimensions(float width, float height, float arc) { 
        this.designWidth = width; this.designHeight = height; this.arcHeight = arc; invalidate(); 
    }
    public void setStructureType(String type) { this.structureType = type; invalidate(); }
    public void setOrnaments(List<Ornament> ornaments) { this.ornaments = (ornaments != null) ? ornaments : new ArrayList<>(); invalidate(); }
    public List<Ornament> getOrnaments() { return ornaments; }

    public void addOrnament(Ornament.Type type) { saveState(); ornaments.add(new Ornament(type, 0.5f, 0.5f)); invalidate(); }

    public void distributeBars(float spacingMeters) {
        saveState();
        Iterator<Ornament> it = ornaments.iterator();
        while (it.hasNext()) { if (it.next().getType() == Ornament.Type.BAR) it.remove(); }
        int numBars = (int) (designWidth / spacingMeters);
        if (numBars > 1) {
            float step = 1.0f / numBars;
            for (int i = 1; i < numBars; i++) ornaments.add(new Ornament(Ornament.Type.BAR, step * i, 0.5f));
        }
        invalidate();
    }

    public void mirrorSelected() {
        if (selectedOrnament != null) {
            saveState();
            Ornament m = new Ornament(selectedOrnament.getType(), 1.0f - selectedOrnament.getX(), selectedOrnament.getY());
            m.setRotation(-selectedOrnament.getRotation());
            ornaments.add(m); selectedOrnament = m; invalidate();
        }
    }

    public void rotateSelected() { if (selectedOrnament != null) { saveState(); selectedOrnament.setRotation(selectedOrnament.getRotation() + 45f); invalidate(); } }
    public void duplicateSelected() { if (selectedOrnament != null) { saveState(); Ornament d = new Ornament(selectedOrnament.getType(), selectedOrnament.getX() + 0.05f, selectedOrnament.getY() + 0.05f); d.setRotation(selectedOrnament.getRotation()); ornaments.add(d); selectedOrnament = d; invalidate(); } }
    public void deleteSelected() { if (selectedOrnament != null) { saveState(); ornaments.remove(selectedOrnament); selectedOrnament = null; invalidate(); } }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getBackground() == null) canvas.drawColor(Color.WHITE);

        float margin = 180f;
        float totalH = designHeight + arcHeight;
        lastScale = Math.min((getWidth() - margin * 2) / designWidth, (getHeight() - margin * 2) / totalH);
        float dW = designWidth * lastScale, dH = designHeight * lastScale, aH = arcHeight * lastScale;
        lastLeft = (getWidth() - dW) / 2; lastTop = (getHeight() - (dH + aH)) / 2;

        if (showGrid) {
            float step = 0.10f * lastScale;
            for (float x = lastLeft; x <= lastLeft + dW; x += step) canvas.drawLine(x, lastTop, x, lastTop + dH + aH, gridPaint);
            for (float y = lastTop; y <= lastTop + dH + aH; y += step) canvas.drawLine(lastLeft, y, lastLeft + dW, y, gridPaint);
        }

        if (is3DMode) {
            canvas.save();
            canvas.skew(-0.1f, 0);
            canvas.translate(30, 0);
        }

        drawBlueprintStructure(canvas, lastLeft, lastTop, dW, dH, aH);

        for (Ornament o : ornaments) {
            float ox = lastLeft + (o.getX() * dW);
            float oy = lastTop + aH + (o.getY() * dH);
            drawOrnamentTechnical(canvas, o, ox, oy, lastScale);
        }

        if (is3DMode) canvas.restore();
        drawTechnicalDimensions(canvas, lastLeft, lastTop, dW, dH, aH);
    }

    private void drawBlueprintStructure(Canvas canvas, float l, float t, float w, float h, float ah) {
        float p = 15f; 
        canvas.drawRect(l, t + ah, l + w, t + ah + h, framePaint);
        canvas.drawRect(l + p, t + ah + p, l + w - p, t + ah + h - p, detailPaint);

        if (ah > 0) {
            RectF arcRect = new RectF(l, t, l + w, t + ah * 2);
            canvas.drawArc(arcRect, 180, 180, false, framePaint);
            canvas.drawArc(new RectF(l + p, t + p, l + w - p, t + (ah * 2) - p), 180, 180, false, detailPaint);
        }

        if (structureType.toLowerCase().contains("puerta") || structureType.toLowerCase().contains("abatible")) {
            float mid = t + ah + h/2;
            canvas.drawRect(l + p + 15, t + ah + p + 15, l + w - p - 15, mid - 10, detailPaint);
            canvas.drawRect(l + p + 15, mid + 10, l + w - p - 15, t + ah + h - p - 15, detailPaint);
            canvas.drawRect(l + w - p - 30, mid - 40, l + w - p - 10, mid + 40, framePaint);
        } else if (structureType.toLowerCase().contains("ventana")) {
            canvas.drawLine(l + w/2, t + ah + p, l + w/2, t + ah + h - p, detailPaint);
            canvas.drawLine(l + p, t + ah + h/2, l + w - p, t + ah + h/2, detailPaint);
        }
    }

    private void drawTechnicalDimensions(Canvas canvas, float l, float t, float w, float h, float ah) {
        float offset = 120f;
        float cY = t - offset;
        canvas.drawLine(l, cY, l + w, cY, measurePaint);
        canvas.drawLine(l - 12, cY + 12, l + 12, cY - 12, tickPaint);
        canvas.drawLine(l + w - 12, cY + 12, l + w + 12, cY - 12, tickPaint);
        canvas.drawLine(l, t + ah - 20, l, cY - 20, measurePaint);
        canvas.drawLine(l + w, t + ah - 20, l + w, cY - 20, measurePaint);
        canvas.drawText(String.format(Locale.getDefault(), "W=%.2fm", designWidth), l + w/2, cY - 15, textPaint);

        float cX = l - offset;
        canvas.drawLine(cX, t + ah, cX, t + ah + h, measurePaint);
        canvas.drawLine(cX - 12, t + ah + 12, cX + 12, t + ah - 12, tickPaint);
        canvas.drawLine(cX - 12, t + ah + h + 12, cX + 12, t + ah + h - 12, tickPaint);
        canvas.drawLine(l - 20, t + ah, cX - 20, t + ah, measurePaint);
        canvas.drawLine(l - 20, t + ah + h, cX - 20, t + ah + h, measurePaint);

        canvas.save();
        canvas.rotate(-90, cX - 15, t + ah + h/2);
        canvas.drawText(String.format(Locale.getDefault(), "H=%.2fm", designHeight + arcHeight), cX - 15, t + ah + h/2, textPaint);
        canvas.restore();
    }

    private void drawOrnamentTechnical(Canvas canvas, Ornament o, float cx, float cy, float scale) {
        float size = 0.22f * scale; 
        int color = (o == selectedOrnament) ? Color.RED : Color.BLACK;
        canvas.save();
        canvas.rotate(o.getRotation(), cx, cy);
        if (o.getType() == Ornament.Type.BAR) {
            canvas.drawLine(cx - 3, lastTop + arcHeight * lastScale, cx - 3, lastTop + (designHeight + arcHeight) * lastScale, detailPaint);
            canvas.drawLine(cx + 3, lastTop + arcHeight * lastScale, cx + 3, lastTop + (designHeight + arcHeight) * lastScale, detailPaint);
        } else {
            Drawable d = getDrawableForType(o.getType());
            if (d != null) {
                d.setTint(color);
                float hR = (o.getType() == Ornament.Type.SPEAR) ? 1.4f : 1f;
                int hW = (int)(size / 2), hH = (int)(size * hR / 2);
                d.setBounds((int)cx - hW, (int)cy - hH, (int)cx + hW, (int)cy + hH);
                d.draw(canvas);
            }
        }
        canvas.restore();
    }

    private Drawable getDrawableForType(Ornament.Type t) {
        switch (t) {
            case SCROLL: return scrollDrawable; case SPEAR: return spearDrawable; case FLOWER: return flowerDrawable;
            case LEAF: return leafDrawable; case CIRCLE: return circleDrawable; case BUSHING: return bushingDrawable;
            case BASKET: return basketDrawable; default: return null;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            selectedOrnament = findOrnamentAt(event.getX(), event.getY());
            if (selectedOrnament != null) saveState();
            invalidate();
            return true;
        } else if (event.getAction() == MotionEvent.ACTION_MOVE && selectedOrnament != null) {
            float rX = (event.getX() - lastLeft) / (designWidth * lastScale);
            float rY = (event.getY() - (lastTop + arcHeight * lastScale)) / (designHeight * lastScale);
            selectedOrnament.setPosition(Math.max(0, Math.min(1, rX)), Math.max(0, Math.min(1, rY)));
            invalidate();
            return true;
        }
        return true;
    }

    private Ornament findOrnamentAt(float x, float y) {
        float dW = designWidth * lastScale, dH = designHeight * lastScale, aH = arcHeight * lastScale;
        for (Ornament o : ornaments) {
            float ox = lastLeft + (o.getX() * dW), oy = lastTop + aH + (o.getY() * dH);
            if (Math.abs(x - ox) < 80f && Math.abs(y - oy) < 80f) return o;
        }
        return null;
    }
}
package ro.ase.semdam.grafic;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class BarChartView extends View {

    private Map<String, Integer> date = new LinkedHashMap<>();
    private final Paint paintBara = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintText = new Paint(Paint.ANTI_ALIAS_FLAG);

    private boolean cuPrag = false;
    private int prag;
    private int culoarePestePrag;
    private int culoareRestul;

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paintBara.setColor(Color.rgb(0, 0, 255));
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(36f);
    }

    public void setDate(Map<String, Integer> date) {
        if(date!=null) {
            this.date = new LinkedHashMap<>(date);
        }
        else {
            this.date = new LinkedHashMap<>();
        }
        invalidate();
    }

    public void setPrag(int prag, int culoarePestePrag, int culoareRestul) {
        this.cuPrag = true;
        this.prag = prag;
        this.culoarePestePrag = culoarePestePrag;
        this.culoareRestul = culoareRestul;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        if(date.isEmpty()) {
            String mesaj = "Nu exista date";
            float x = getWidth() / 2f - paintText.measureText(mesaj) / 2f;
            Paint.FontMetrics fm = paintText.getFontMetrics();
            float y = getHeight() / 2f - (fm.ascent + fm.descent) / 2f;
            canvas.drawText(mesaj, x, y, paintText);
            return;
        }

        int max = 1;
        for(int v : date.values()) {
            max = Math.max(max, v);
        }

        float leftPad = getPaddingLeft();
        float topPad = getPaddingTop();
        float latimeUtila = getWidth() - leftPad - getPaddingRight();
        float inaltimeUtila = getHeight() - topPad - getPaddingBottom() - 80f;

        int n = date.size();
        float latimeBara = latimeUtila / (n * 2f);
        float x = leftPad + latimeBara / 2f;

        for(Map.Entry<String, Integer> e: date.entrySet()) {
            float inaltimeBara = (e.getValue() / (float) max) * (inaltimeUtila * 0.85f);
            float bottom = topPad + inaltimeUtila;
            float top = bottom - inaltimeBara;
            float left = x;
            float right = x + latimeBara;

            if(cuPrag) {
                paintBara.setColor(e.getValue() > prag ? culoarePestePrag : culoareRestul);
            }
            canvas.drawRect(left, top, right, bottom, paintBara);
            canvas.drawText(e.getKey(), left, bottom + 48f, paintText);

            if(cuPrag) {
                String valoare = String.valueOf(e.getValue());
                float xValoare = left + latimeBara / 2f - paintText.measureText(valoare) / 2f;
                canvas.drawText(valoare, xValoare, top - 12f, paintText);
            }

            x += latimeBara * 2f;
        }
    }
}

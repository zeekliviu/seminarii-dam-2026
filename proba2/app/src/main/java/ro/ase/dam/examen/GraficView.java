package ro.ase.dam.examen;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class GraficView extends View {
    private Map<String, Integer> date = new LinkedHashMap<>();
    private final Paint bara = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GraficView(Context context, AttributeSet attrs) {
        super(context, attrs);
        text.setColor(Color.rgb(25, 45, 65));
        text.setTextSize(14f * getResources().getDisplayMetrics().density);
    }

    public void setDate(Map<String, Integer> date) {
        this.date = new LinkedHashMap<>(date);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (date.isEmpty()) {
            String mesaj = "Nu există date";
            canvas.drawText(mesaj, (getWidth() - text.measureText(mesaj)) / 2f, getHeight() / 2f, text);
            return;
        }

        int maxim = Collections.max(date.values());
        float stanga = getWidth() * 0.32f;
        float latimeUtila = getWidth() * 0.52f;
        float pas = getHeight() / (float) date.size();
        int i = 0;
        for (Map.Entry<String, Integer> intrare : date.entrySet()) {
            int valoare = intrare.getValue();
            float sus = pas * (i + 0.2f);
            float jos = pas * (i + 0.8f);
            float yText = (sus + jos - text.ascent() - text.descent()) / 2f;
            canvas.drawText(intrare.getKey(), 0, yText, text);
            // R8
            float dreapta = stanga + latimeUtila * valoare / maxim;
            bara.setColor(valoare == maxim ? Color.GREEN : Color.MAGENTA);
            canvas.drawRect(stanga, sus, dreapta, jos, bara);
            canvas.drawText(String.valueOf(valoare), dreapta + 8f, yText, text);
            i++;
        }
    }
}

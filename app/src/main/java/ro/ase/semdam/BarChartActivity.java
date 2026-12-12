package ro.ase.semdam;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ro.ase.semdam.databinding.ActivityBarChartBinding;
import ro.ase.semdam.domeniu.Anunt;
import ro.ase.semdam.domeniu.Categorie;

public class BarChartActivity extends AppCompatActivity {

    private ActivityBarChartBinding binding;
    public static List<Anunt> sursa = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());

        binding = ActivityBarChartBinding.inflate(getLayoutInflater());
        setContentView(binding.main);

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if(getIntent().getBooleanExtra("histograma", false)) {
            Map<String, Integer> peStare = new LinkedHashMap<>();
            if(!sursa.isEmpty()) {
                peStare.put("Nou", 0);
                peStare.put("Second-hand", 0);
            }
            for(Anunt a : sursa) {
                peStare.merge(a.isNou() ? "Nou" : "Second-hand", 1, Integer::sum);
            }
            binding.barChart.setPrag(6, Color.RED, Color.GREEN);
            binding.barChart.setDate(peStare);
            return;
        }

        Map<String, Integer> peCategorie = new HashMap<>();
        for(Anunt a : sursa) {
            String eticheta = Categorie.etichetaDin(a.getCategorie());
            peCategorie.merge(eticheta, 1, Integer::sum);
        }
        binding.barChart.setDate(peCategorie);
    }
}
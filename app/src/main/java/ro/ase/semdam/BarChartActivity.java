package ro.ase.semdam;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ro.ase.semdam.databinding.ActivityBarChartBinding;
import ro.ase.semdam.domeniu.Abonament;
import ro.ase.semdam.domeniu.Frecventa;

public class BarChartActivity extends AppCompatActivity {

    private ActivityBarChartBinding binding;
    public static List<Abonament> sursa = new ArrayList<>();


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

        Map<String, Integer> peFrecventa = new LinkedHashMap<>();
        for(Abonament a : sursa) {
            String eticheta = Frecventa.etichetaDin(a.getFrecventa());
            peFrecventa.merge(eticheta, 1, Integer::sum);
        }
        binding.barChart.setDate(peFrecventa);
    }
}
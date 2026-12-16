package ro.ase.dam.examen;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ro.ase.dam.examen.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private final List<Imprumut> lista = new ArrayList<>();
    private ArrayAdapter<Imprumut> adapter;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    final ExecutorService executor = Executors.newSingleThreadExecutor();
    ImprumutDao dao;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bare = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bare.left, bare.top, bare.right, bare.bottom);
            return insets;
        });

        adapter = new ArrayAdapter<>(this, R.layout.rand, lista);
        binding.lvDate.setAdapter(adapter);
        dao = AppDatabase.getInstance(this).imprumutDao();
        executor.execute(() -> dao.adaugaExemple(Exemple.initiale()));
        reincarca();
        afiseazaSelectia();

        binding.lvDate.setOnItemClickListener((v, rand, pozitie, id) ->
                salveazaSelectia(lista.get(pozitie)));
        binding.lvDate.setOnItemLongClickListener((v, rand, pozitie, id) -> {
            marcheaza(lista.get(pozitie));
            return true;
        });
        binding.btnSalveaza.setOnClickListener(v -> {
            salveaza(Exemple.lot());
            reincarca();
        });
        binding.btnGrafic.setOnClickListener(v -> binding.grafic.setDate(Statistici.totaluri(lista)));
    }

    private void reincarca() {
        executor.execute(() -> {
            List<Imprumut> citite = dao.toate();
            mainHandler.post(() -> {
                lista.clear();
                lista.addAll(citite);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private void salveazaSelectia(Imprumut element) {
        // R3a
        SharedPreferences prefs = getSharedPreferences("preferinte", MODE_PRIVATE);
        prefs.edit().putString("ultimul_titlu", element.getTitluCarte()).apply();
    }

    private void afiseazaSelectia() {
        // R3b
        SharedPreferences prefs = getSharedPreferences("preferinte", MODE_PRIVATE);
        binding.tvUltima.setText(prefs.getString("ultimul_titlu", "Nicio selecție"));
    }

    void salveaza(List<Imprumut> lot) {
        // R5
        executor.execute(() -> {
            for (Imprumut element : lot) {
                dao.insert(element);
            }
            mainHandler.post(() -> Toast.makeText(this, "Salvate: " + lot.size(), Toast.LENGTH_SHORT).show());
        });
    }

    private void marcheaza(Imprumut element) {
        // R6
        element.setReturnat(true);
        executor.execute(() -> {
            dao.update(element);
            mainHandler.post(() -> adapter.notifyDataSetChanged());
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}

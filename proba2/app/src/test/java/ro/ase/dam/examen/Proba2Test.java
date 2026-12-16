package ro.ase.dam.examen;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.DataSetObserver;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Looper;
import android.widget.ListView;
import android.widget.TextView;
import androidx.room.Room;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.LooperMode;
import org.robolectric.annotation.SQLiteMode;
import org.robolectric.shadows.ShadowToast;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 37)
@LooperMode(LooperMode.Mode.PAUSED)
@SQLiteMode(SQLiteMode.Mode.NATIVE)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Proba2Test extends TestPunctat {
    private static Comanda exemplu(int id, TipPrintare categorie, int numar, double suma, boolean stare) {
        return new Comanda(id, "Persoana " + id, "Document " + id, numar, suma,
                categorie, stare, LocalDate.of(2026, 11, id % 27 + 1));
    }

    private static List<Comanda> exemple() {
        return Arrays.asList(
                exemplu(11, TipPrintare.ALB_NEGRU, 3, 20.25, false),
                exemplu(22, TipPrintare.AFIS, 2, 50, true),
                exemplu(33, TipPrintare.COLOR, 4, 75.75, false),
                exemplu(44, TipPrintare.FOTO, 9, 80, true));
    }

    @Test @Punctaj(0.5)
    public void r1a_dataInText() {
        assertEquals("2024-02-29", Converters.dinLocalDate(LocalDate.of(2024, 2, 29)));
        assertEquals("2026-12-03", Converters.dinLocalDate(LocalDate.of(2026, 12, 3)));
        assertNull(Converters.dinLocalDate(null));
    }

    @Test @Punctaj(0.5)
    public void r1b_textInData() {
        assertEquals(LocalDate.of(2023, 9, 5), Converters.inLocalDate("2023-09-05"));
        assertEquals(LocalDate.of(2024, 2, 29), Converters.inLocalDate("2024-02-29"));
        assertNull(Converters.inLocalDate(null));
    }

    @Test @Punctaj(0.5)
    public void r2a_campuriSimpleFaraId() {
        for (Comanda e : exemple()) {
            var m = e.pentruFirebase();
            assertNotNull(m);
            assertFalse(m.containsKey("id"));
            assertEquals(e.getNumeClient(), m.get("numeClient"));
            assertEquals(e.getDenumireDocument(), m.get("denumireDocument"));
            assertEquals(e.getNrPagini(), m.get("nrPagini"));
            assertEquals(e.getCost(), m.get("cost"));
            assertEquals(e.isFinalizata(), m.get("finalizata"));
        }
    }

    @Test @Punctaj(0.25)
    public void r2b_eticheta() {
        for (Comanda e : exemple()) {
            var m = e.pentruFirebase();
            assertNotNull(m);
            assertEquals(TipPrintare.etichetaDin(e.getTipPrintare()), m.get("tipPrintare"));
        }
    }

    @Test @Punctaj(0.25)
    public void r2c_dataISO() {
        for (Comanda e : exemple()) {
            var m = e.pentruFirebase();
            assertNotNull(m);
            assertEquals(e.getDataComanda().toString(), m.get("dataComanda"));
        }
    }

    private static SharedPreferences preferinte() {
        return RuntimeEnvironment.getApplication().getSharedPreferences("preferinte", Context.MODE_PRIVATE);
    }

    private static void asteapta(MainActivity a) throws Exception {
        a.executor.submit(() -> {}).get(15, TimeUnit.SECONDS);
        shadowOf(Looper.getMainLooper()).idle();
    }

    @Test @Punctaj(0.5)
    public void r3a_selectieSiRescriere() throws Exception {
        preferinte().edit().clear().commit();
        try (var c = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity a = c.get();
            asteapta(a);
            ListView lista = a.findViewById(R.id.lvDate);
            for (int i : new int[]{1, 0}) {
                Comanda e = (Comanda) lista.getItemAtPosition(i);
                lista.performItemClick(lista.getChildAt(i), i, lista.getItemIdAtPosition(i));
                asteapta(a);
                assertEquals(e.getDenumireDocument(), preferinte().getString("ultimul_document", null));
            }
        }
    }

    @Test @Punctaj(0.5)
    public void r3b_citireSiValoareImplicita() throws Exception {
        for (String valoare : new String[]{"Selecția 42", null}) {
            preferinte().edit().putString("ultimul_document", valoare).commit();
            try (var c = Robolectric.buildActivity(MainActivity.class).setup()) {
                asteapta(c.get());
                TextView tv = c.get().findViewById(R.id.tvUltima);
                assertEquals(valoare == null ? "Nicio selecție" : valoare, tv.getText().toString());
            }
        }
    }

    private static void cuRoom(Consumer<ComandaDao> verificare) {
        AppDatabase db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), AppDatabase.class)
                .allowMainThreadQueries().build();
        try {
            verificare.accept(db.comandaDao());
        } finally {
            db.close();
        }
    }

    private static List<Long> iduri(List<Comanda> lista) {
        assertNotNull(lista);
        List<Long> rezultat = new ArrayList<>();
        for (Comanda e : lista) rezultat.add(e.getId());
        Collections.sort(rezultat);
        return rezultat;
    }

    @Test @Punctaj(0.5)
    public void r4a_inserareSiInlocuire() {
        cuRoom(dao -> {
            Comanda e = exemple().get(0);
            dao.insert(e);
            assertEquals(Collections.singletonList(11L), iduri(dao.toate()));
            e.setNrPagini(27);
            try {
                dao.insert(e);
            } catch (android.database.sqlite.SQLiteConstraintException ex) {
                fail("Înlocuiți înregistrarea cu același id.");
            }
            assertEquals(1, dao.toate().size());
            assertEquals(27, dao.toate().get(0).getNrPagini());
        });
    }

    @Test @Punctaj(0.5)
    public void r4b_filtruStare() {
        cuRoom(dao -> {
            dao.adaugaExemple(exemple());
            assertEquals(Arrays.asList(22L, 44L), iduri(dao.finalizate()));
        });
    }

    @Test @Punctaj(0.5)
    public void r4c_pragStrictParametrizat() {
        cuRoom(dao -> {
            dao.adaugaExemple(exemple());
            assertEquals(Arrays.asList(11L, 22L), iduri(dao.dupaCost(75.75)));
            assertEquals(Collections.singletonList(11L), iduri(dao.dupaCost(50)));
            assertEquals(Collections.emptyList(), iduri(dao.dupaCost(20.25)));
        });
    }

    private static class DaoTest implements ComandaDao {
        final List<Comanda> inserate = new ArrayList<>();
        final List<Long> actualizate = new ArrayList<>();
        boolean scrierePeUI;
        boolean stareLaActualizare;
        boolean toastPrematur;

        @Override public void insert(Comanda e) {
            scrierePeUI |= Looper.myLooper() == Looper.getMainLooper();
            toastPrematur |= ShadowToast.getLatestToast() != null;
            inserate.add(e);
        }

        @Override public void update(Comanda e) {
            scrierePeUI |= Looper.myLooper() == Looper.getMainLooper();
            stareLaActualizare = e.isFinalizata();
            actualizate.add(e.getId());
        }

        @Override public void adaugaExemple(List<Comanda> lista) {}
        @Override public List<Comanda> toate() { return Exemple.initiale(); }
        @Override public List<Comanda> finalizate() { return Collections.emptyList(); }
        @Override public List<Comanda> dupaCost(double prag) { return Collections.emptyList(); }
    }

    private void verificaSalvarea(int parte) throws Exception {
        try (var c = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity a = c.get();
            asteapta(a);
            DaoTest dao = new DaoTest();
            a.dao = dao;
            List<Comanda> lot = new ArrayList<>(exemple().subList(0, 3));
            ShadowToast.reset();
            a.salveaza(lot);
            a.executor.submit(() -> {}).get(15, TimeUnit.SECONDS);
            boolean toastInainteDeUI = ShadowToast.getLatestToast() != null;
            shadowOf(Looper.getMainLooper()).idle();
            if (parte == 1) {
                assertFalse("Nu s-a apelat insert", dao.inserate.isEmpty());
                assertFalse("Scriere pe firul principal", dao.scrierePeUI);
            } else if (parte == 2) {
                assertEquals(Arrays.asList(11L, 22L, 33L), iduri(dao.inserate));
                dao.inserate.clear();
                a.findViewById(R.id.btnSalveaza).performClick();
                asteapta(a);
                assertEquals(iduri(Exemple.lot()), iduri(dao.inserate));
            } else {
                assertFalse(dao.toastPrematur || toastInainteDeUI);
                assertEquals("Salvate: 3", ShadowToast.getTextOfLatestToast());
                a.salveaza(Collections.emptyList());
                asteapta(a);
                assertEquals("Salvate: 0", ShadowToast.getTextOfLatestToast());
            }
        }
    }

    @Test @Punctaj(0.5)
    public void r5a_scriereInFundal() throws Exception { verificaSalvarea(1); }

    @Test @Punctaj(0.5)
    public void r5b_totLotul() throws Exception { verificaSalvarea(2); }

    @Test @Punctaj(0.5)
    public void r5c_confirmarePeUI() throws Exception { verificaSalvarea(3); }

    private static class Observator extends DataSetObserver {
        boolean notificat;
        boolean inAfaraUI;
        @Override public void onChanged() {
            notificat = true;
            inAfaraUI |= Looper.myLooper() != Looper.getMainLooper();
        }
    }

    private void verificaActualizarea(int parte) throws Exception {
        try (var c = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity a = c.get();
            asteapta(a);
            DaoTest dao = new DaoTest();
            a.dao = dao;
            ListView lista = a.findViewById(R.id.lvDate);
            Observator observator = new Observator();
            lista.getAdapter().registerDataSetObserver(observator);
            int pozitie = 1;
            Comanda selectat = (Comanda) lista.getItemAtPosition(pozitie);
            boolean[] inainte = new boolean[lista.getCount()];
            for (int i = 0; i < lista.getCount(); i++) {
                inainte[i] = ((Comanda) lista.getItemAtPosition(i)).isFinalizata();
            }
            var listener = lista.getOnItemLongClickListener();
            listener.onItemLongClick(lista, lista.getChildAt(pozitie), pozitie, lista.getItemIdAtPosition(pozitie));
            boolean imediat = observator.notificat;
            asteapta(a);
            if (parte == 1) {
                assertTrue(selectat.isFinalizata());
                listener.onItemLongClick(lista, lista.getChildAt(pozitie), pozitie, lista.getItemIdAtPosition(pozitie));
                asteapta(a);
                assertEquals(inainte.length, lista.getCount());
                for (int i = 0; i < inainte.length; i++) {
                    assertEquals(i == pozitie || inainte[i], ((Comanda) lista.getItemAtPosition(i)).isFinalizata());
                }
            } else if (parte == 2) {
                assertEquals(Collections.singletonList(selectat.getId()), dao.actualizate);
                assertTrue(dao.stareLaActualizare);
                assertFalse(dao.scrierePeUI);
            } else {
                assertFalse("Notificare înaintea revenirii pe firul principal", imediat);
                assertTrue("Adaptorul nu a fost notificat", observator.notificat);
                assertFalse(observator.inAfaraUI);
            }
        }
    }

    @Test @Punctaj(0.5)
    public void r6a_elementSelectat() throws Exception { verificaActualizarea(1); }

    @Test @Punctaj(0.5)
    public void r6b_actualizareInFundal() throws Exception { verificaActualizarea(2); }

    @Test @Punctaj(0.5)
    public void r6c_notificarePeUI() throws Exception { verificaActualizarea(3); }

    @Test @Punctaj(0.5)
    public void r7a_filtrare() {
        var date = Statistici.totaluri(exemple());
        assertNotNull(date);
        assertEquals(new java.util.HashSet<>(Arrays.asList("Afiș", "Foto")), date.keySet());
        assertEquals(Collections.emptyMap(), Statistici.totaluri(Collections.emptyList()));
    }

    @Test @Punctaj(0.5)
    public void r7b_insumare() {
        boolean eligibil = true;
        var lista = Arrays.asList(
                exemplu(5, TipPrintare.FOTO, 3, 17, eligibil),
                exemplu(6, TipPrintare.AFIS, 7, 42, eligibil),
                exemplu(7, TipPrintare.FOTO, 9, 63, eligibil));
        Map<String, Integer> asteptat = new LinkedHashMap<>();
        asteptat.put("Foto", 12);
        asteptat.put("Afiș", 7);
        assertEquals(asteptat, Statistici.totaluri(lista));
    }

    private static class Panza extends Canvas {
        final Bitmap imagine;
        final Map<String, List<android.graphics.PointF>> texte = new LinkedHashMap<>();

        Panza(Bitmap imagine) {
            super(imagine);
            this.imagine = imagine;
        }

        @Override public void drawText(String s, float x, float y, Paint p) {
            texte.computeIfAbsent(s, k -> new ArrayList<>()).add(new android.graphics.PointF(x, y));
            super.drawText(s, x, y, p);
        }
    }

    private Panza desen(int w, int h, int... valori) {
        var grafic = new GraficView(RuntimeEnvironment.getApplication(), null);
        grafic.layout(0, 0, w, h);
        Map<String, Integer> date = new LinkedHashMap<>();
        for (int i = 0; i < valori.length; i++) date.put("R" + i, valori[i]);
        grafic.setDate(date);
        Panza panza = new Panza(Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888));
        grafic.draw(panza);
        return panza;
    }

    @Test @Punctaj(0.5)
    public void r8a_lungimiProportionale() {
        for (int w : new int[]{500, 800}) {
            int[] valori = {2, 8, 5};
            Bitmap b = desen(w, 300, valori).imagine;
            for (int i = 0; i < valori.length; i++) {
                int y = 100 * i + 32;
                int stanga = Math.round(0.32f * w);
                int capat = stanga + Math.round(0.52f * w * valori[i] / 8);
                assertEquals(0, Color.alpha(b.getPixel(stanga - 4, y)));
                assertTrue(Color.alpha(b.getPixel(stanga + 4, y)) > 0);
                assertTrue(Color.alpha(b.getPixel(capat - 3, y)) > 0);
                assertEquals(0, Color.alpha(b.getPixel(capat + 3, y)));
                assertEquals(0, Color.alpha(b.getPixel(stanga + 4, y - 25)));
            }
        }
    }

    @Test @Punctaj(0.5)
    public void r8b_culoriSiMaximeEgale() {
        Bitmap b = desen(600, 320, 12, 7, 12, 4).imagine;
        assertEquals(Color.GREEN, b.getPixel(200, 40));
        assertEquals(Color.MAGENTA, b.getPixel(200, 120));
        assertEquals(Color.GREEN, b.getPixel(200, 200));
        assertEquals(Color.MAGENTA, b.getPixel(200, 280));
    }

    @Test @Punctaj(0.5)
    public void r8c_valoriLaDreapta() {
        int[] valori = {5, 20, 10};
        Panza panza = desen(600, 300, valori);
        for (int i = 0; i < valori.length; i++) {
            var pozitii = panza.texte.get(String.valueOf(valori[i]));
            assertNotNull("Lipsește valoarea " + valori[i], pozitii);
            float capat = 192 + 312f * valori[i] / 20;
            float sus = i * 100 + 20;
            assertTrue(pozitii.stream().anyMatch(p -> p.x > capat && p.x < 600 && p.y > sus && p.y <= sus + 60));
        }
    }
}

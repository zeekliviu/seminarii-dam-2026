package ro.ase.dam.examen;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public abstract class TestPunctat {
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Punctaj {
        double value();
    }

    private static double obtinut, posibil;
    private static final List<String> nereusite = new ArrayList<>();

    @BeforeClass
    public static void inceput() {
        obtinut = posibil = 0;
        nereusite.clear();
    }

    @Rule
    public final TestWatcher barem = new TestWatcher() {
        @Override protected void starting(Description d) {
            posibil += d.getAnnotation(Punctaj.class).value();
        }

        @Override protected void succeeded(Description d) {
            obtinut += d.getAnnotation(Punctaj.class).value();
        }

        @Override protected void failed(Throwable t, Description d) {
            nereusite.add(d.getMethodName() + " (" + d.getAnnotation(Punctaj.class).value() + "p)");
        }
    };

    @AfterClass
    public static void sumar() {
        System.out.printf(Locale.ROOT, "%nPUNCTAJ ESTIMAT: %.2f / %.2f%n", obtinut, posibil);
        if (posibil != 10) {
            System.out.println("Pentru punctajul total, rulați întreaga clasă Proba2Test.");
        }
        for (String test : nereusite) System.out.println("  - " + test);
        System.out.println("Punctaj orientativ.");
    }
}

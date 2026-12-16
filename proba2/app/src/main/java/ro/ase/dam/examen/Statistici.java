package ro.ase.dam.examen;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Statistici {
    private Statistici() {}

    public static Map<String, Integer> totaluri(List<Imprumut> lista) {
        Map<String, Integer> rezultat = new LinkedHashMap<>();
        // R7
        for (Imprumut element : lista) {
            if (!element.isReturnat()) {
                String eticheta = Sectiune.etichetaDin(element.getSectiune());
                rezultat.merge(eticheta, element.getNrExemplare(), Integer::sum);
            }
        }
        return rezultat;
    }
}

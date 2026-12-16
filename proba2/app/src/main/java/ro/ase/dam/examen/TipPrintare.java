package ro.ase.dam.examen;

public enum TipPrintare {
    ALB_NEGRU("Alb-negru"),
    COLOR("Color"),
    FOTO("Foto"),
    AFIS("Afiș");

    private final String eticheta;

    TipPrintare(String eticheta) {
        this.eticheta = eticheta;
    }

    public static String etichetaDin(TipPrintare valoare) {
        return valoare.eticheta;
    }
}

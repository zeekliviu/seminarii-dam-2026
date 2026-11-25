package ro.ase.semdam.domeniu;

import androidx.room.TypeConverter;

public enum Frecventa {
    LUNAR, ANUAL, SAPTAMANAL;

    @TypeConverter
    public static Frecventa dinEticheta(String eticheta) {
        return switch (eticheta) {
            case "Lunar" -> LUNAR;
            case "Anual" -> ANUAL;
            default -> SAPTAMANAL;
        };
    }

    @TypeConverter
    public static String etichetaDin(Frecventa frecventa) {
        return switch (frecventa) {
            case LUNAR -> "Lunar";
            case ANUAL -> "Anual";
            default -> "Saptamanal";
        };
    }
}

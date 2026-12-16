package ro.ase.dam.examen;

import androidx.room.TypeConverter;
import java.time.LocalDate;

public class Converters {
    @TypeConverter
    public static String dinLocalDate(LocalDate data) {
        // R1a
        return data == null ? null : data.toString();
    }

    @TypeConverter
    public static LocalDate inLocalDate(String text) {
        // R1b
        return text == null ? null : LocalDate.parse(text);
    }
}

package ro.ase.semdam.date;

import androidx.room.TypeConverter;

import java.time.LocalDate;

public class Converters {
    @TypeConverter
    public static String dinLocalDate(LocalDate date) {
        if(date == null)
            return null;
        else return date.toString();
    }

    @TypeConverter
    public static LocalDate inLocalDate(String valoare) {
        if(valoare == null)
            return null;
        else return LocalDate.parse(valoare);
    }
}

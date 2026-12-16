package ro.ase.dam.examen;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {Imprumut.class}, version = 1, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instanta;

    public abstract ImprumutDao imprumutDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instanta == null) {
            instanta = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "imprumuturi.db").build();
        }
        return instanta;
    }
}

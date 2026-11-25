package ro.ase.semdam.date;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import ro.ase.semdam.domeniu.Abonament;
import ro.ase.semdam.domeniu.Frecventa;

@Database(entities = {Abonament.class}, version = 1, exportSchema = false)
@TypeConverters({Frecventa.class, Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instanta;
    public abstract AbonamentDao abonamentDao();

    public static AppDatabase getInstance(Context context) {
        if(instanta == null) {
            synchronized (AppDatabase.class) {
                if(instanta == null) {
                    instanta = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "sem_dam.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instanta;
    }
}

package ro.ase.semdam.date;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import ro.ase.semdam.domeniu.Abonament;

@Dao
public interface AbonamentDao {
    @Query("select * from abonamente")
    List<Abonament> getAll();

    @Insert
    long insert(Abonament abonament);

    @Update
    void update(Abonament abonament);

    @Delete
    void delete(Abonament abonament);
}

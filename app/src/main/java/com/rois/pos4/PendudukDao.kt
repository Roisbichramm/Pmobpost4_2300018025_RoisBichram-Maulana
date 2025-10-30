package com.rois.pos4

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PendudukDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(penduduk: Penduduk)

    @Update
    fun update(penduduk: Penduduk)

    @Delete
    fun delete(penduduk: Penduduk)

    @Query("SELECT * from penduduk ORDER BY id ASC")
    fun getAllBarang(): LiveData<List<Penduduk>>

    @Query("SELECT * FROM penduduk WHERE id = :pendudukId")
    fun getBarangById(pendudukId: Int): Penduduk
}
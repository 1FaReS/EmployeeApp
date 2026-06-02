package com.company.directory.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.company.directory.data.local.EmployeeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {

    @Query("SELECT * FROM employees ORDER BY full_name ASC")
    fun getAllEmployees(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees WHERE id = :id")
    fun getEmployeeById(id: String): Flow<EmployeeEntity?>

    @Query("SELECT * FROM employees WHERE full_name LIKE '%' || :query || '%' OR department LIKE '%' || :query || '%' OR job_title LIKE '%' || :query || '%' ORDER BY full_name ASC")
    fun searchEmployees(query: String): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees WHERE is_favorite = 1 ORDER BY full_name ASC")
    fun getFavoriteEmployees(): Flow<List<EmployeeEntity>>

    @Query("UPDATE employees SET is_favorite = NOT is_favorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(employees: List<EmployeeEntity>)

    @Query("DELETE FROM employees WHERE id NOT IN (:ids)")
    suspend fun deleteMissing(ids: List<String>)

    @Query("SELECT COUNT(*) FROM employees")
    suspend fun count(): Int

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getEmployeeByIdSync(id: String): EmployeeEntity?

    @Query("SELECT id FROM employees WHERE is_favorite = 1")
    suspend fun getFavoriteIds(): List<String>
}

package com.company.directory.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.company.directory.data.local.dao.EmployeeDao

@Database(entities = [EmployeeEntity::class], version = 1, exportSchema = false)
abstract class EmployeeDatabase : RoomDatabase() {
    abstract fun employeeDao(): EmployeeDao
}

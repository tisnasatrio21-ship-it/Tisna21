package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun getAllProjects(): Flow<List<Project>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project)

    @Update
    suspend fun updateProject(project: Project)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: Int)
}

@Dao
interface FleetDao {
    @Query("SELECT * FROM fleet_units ORDER BY unitNumber ASC")
    fun getAllFleetUnits(): Flow<List<FleetUnit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFleetUnit(unit: FleetUnit)

    @Update
    suspend fun updateFleetUnit(unit: FleetUnit)

    @Query("DELETE FROM fleet_units WHERE id = :id")
    suspend fun deleteFleetUnitById(id: Int)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_logs ORDER BY timestamp DESC")
    fun getAllAttendanceLogs(): Flow<List<AttendanceLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceLog(log: AttendanceLog)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM daily_reports ORDER BY date DESC")
    fun getAllReports(): Flow<List<DailyReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: DailyReport)
}

@Database(
    entities = [Project::class, FleetUnit::class, AttendanceLog::class, DailyReport::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun fleetDao(): FleetDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun reportDao(): ReportDao
}

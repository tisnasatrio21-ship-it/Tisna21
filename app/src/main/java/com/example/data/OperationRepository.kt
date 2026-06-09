package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class OperationRepository(private val database: AppDatabase) {

    val allProjects: Flow<List<Project>> = database.projectDao().getAllProjects()
    val allFleetUnits: Flow<List<FleetUnit>> = database.fleetDao().getAllFleetUnits()
    val allAttendanceLogs: Flow<List<AttendanceLog>> = database.attendanceDao().getAllAttendanceLogs()
    val allReports: Flow<List<DailyReport>> = database.reportDao().getAllReports()

    suspend fun insertProject(project: Project) = database.projectDao().insertProject(project)
    suspend fun updateProject(project: Project) = database.projectDao().updateProject(project)
    suspend fun deleteProjectById(id: Int) = database.projectDao().deleteProjectById(id)

    suspend fun insertFleetUnit(unit: FleetUnit) = database.fleetDao().insertFleetUnit(unit)
    suspend fun updateFleetUnit(unit: FleetUnit) = database.fleetDao().updateFleetUnit(unit)
    suspend fun deleteFleetUnitById(id: Int) = database.fleetDao().deleteFleetUnitById(id)

    suspend fun insertAttendanceLog(log: AttendanceLog) = database.attendanceDao().insertAttendanceLog(log)
    suspend fun insertReport(report: DailyReport) = database.reportDao().insertReport(report)

    suspend fun preseedDatabaseIfEmpty() {
        val currentProjects = database.projectDao().getAllProjects().first()
        if (currentProjects.isEmpty()) {
            // Seed Projects
            database.projectDao().insertProject(
                Project(
                    name = "Tol Trans-Sumatra Seksi 3A",
                    location = "Palembang - Jambi",
                    areaSize = 124.5,
                    totalCutVolume = 450000.0,
                    totalFillVolume = 320000.0,
                    completedCutVolume = 288000.0,
                    completedFillVolume = 195000.0,
                    targetEndDate = "14 Okt 2026"
                )
            )
            database.projectDao().insertProject(
                Project(
                    name = "Kawasan Industri Nusantara Persada",
                    location = "Kutai Kartanegara, Kaltim",
                    areaSize = 250.0,
                    totalCutVolume = 850000.0,
                    totalFillVolume = 920000.0,
                    completedCutVolume = 410000.0,
                    completedFillVolume = 530000.0,
                    targetEndDate = "18 Des 2027"
                )
            )
            database.projectDao().insertProject(
                Project(
                    name = "Bendungan Multi-Fungsi Nusantara",
                    location = "Temanggung, Jawa Tengah",
                    areaSize = 85.2,
                    totalCutVolume = 620000.0,
                    totalFillVolume = 480000.0,
                    completedCutVolume = 310000.0,
                    completedFillVolume = 260000.0,
                    targetEndDate = "30 Jun 2026"
                )
            )

            // Seed Fleet Units
            database.fleetDao().insertFleetUnit(
                FleetUnit(
                    unitNumber = "HEX-01-CAT",
                    unitType = "Excavator",
                    assignedOperator = "Budi Hartono",
                    latitude = -6.2088,
                    longitude = 106.8456,
                    status = "Working",
                    initialHM = 1020.5,
                    currentHM = 1032.0,
                    fuelConsumed = 120.0,
                    fuelPrice = 14500.0
                )
            )
            database.fleetDao().insertFleetUnit(
                FleetUnit(
                    unitNumber = "HDO-03-KOM",
                    unitType = "Bulldozer",
                    assignedOperator = "Sandi Wijaya",
                    latitude = -6.2095,
                    longitude = 106.8471,
                    status = "Working",
                    initialHM = 845.2,
                    currentHM = 854.8,
                    fuelConsumed = 142.5,
                    fuelPrice = 14500.0
                )
            )
            database.fleetDao().insertFleetUnit(
                FleetUnit(
                    unitNumber = "HVI-02-BOM",
                    unitType = "Vibro Roller",
                    assignedOperator = "Wahid Hasyim",
                    latitude = -6.2105,
                    longitude = 106.8432,
                    status = "Standby",
                    initialHM = 512.4,
                    currentHM = 512.4,
                    fuelConsumed = 0.0,
                    fuelPrice = 14500.0
                )
            )
            database.fleetDao().insertFleetUnit(
                FleetUnit(
                    unitNumber = "HGR-04-CAT",
                    unitType = "Motor Grader",
                    assignedOperator = "Rudi Hermawan",
                    latitude = -6.2078,
                    longitude = 106.8449,
                    status = "Working",
                    initialHM = 1530.1,
                    currentHM = 1538.5,
                    fuelConsumed = 93.6,
                    fuelPrice = 14500.0
                )
            )
            database.fleetDao().insertFleetUnit(
                FleetUnit(
                    unitNumber = "HDT-11-DYN",
                    unitType = "Dump Truck",
                    assignedOperator = "Agus Prasetyo",
                    latitude = -6.2112,
                    longitude = 106.8488,
                    status = "Working",
                    initialHM = 2310.8,
                    currentHM = 2322.0,
                    fuelConsumed = 110.4,
                    fuelPrice = 14500.0
                )
            )

            // Seed Some Attendance Logs
            database.attendanceDao().insertAttendanceLog(
                AttendanceLog(
                    operatorName = "Budi Hartono",
                    timestamp = System.currentTimeMillis() - 4 * 3600 * 1000,
                    checkType = "CHECK_IN",
                    latitude = -6.20881,
                    longitude = 106.84562,
                    altitude = 42.5,
                    photoPath = null,
                    geofenceStatus = "inside_geofence"
                )
            )
        }
    }
}

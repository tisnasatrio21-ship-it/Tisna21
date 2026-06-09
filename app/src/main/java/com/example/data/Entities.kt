package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val location: String,
    val areaSize: Double, // in Hectares
    val totalCutVolume: Double, // in m³
    val totalFillVolume: Double, // in m³
    val completedCutVolume: Double,
    val completedFillVolume: Double,
    val targetEndDate: String
)

@Entity(tableName = "fleet_units")
data class FleetUnit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val unitNumber: String,
    val unitType: String, // Excavator, Bulldozer, Vibro Roller, Motor Grader, Dump Truck, Water Truck
    val assignedOperator: String,
    val latitude: Double,
    val longitude: Double,
    val status: String, // Working, Standby, Breakdown, Maintenance
    val initialHM: Double,
    val currentHM: Double,
    val fuelConsumed: Double, // in liters
    val fuelPrice: Double // IDR per liter
)

@Entity(tableName = "attendance_logs")
data class AttendanceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val operatorName: String,
    val timestamp: Long,
    val checkType: String, // CHECK_IN or CHECK_OUT
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val photoPath: String?,
    val geofenceStatus: String // inside_geofence or outside_geofence
)

@Entity(tableName = "daily_reports")
data class DailyReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val date: String,
    val weather: String,
    val notes: String,
    val dailyProductionCut: Double,
    val dailyProductionFill: Double,
    val obstacles: String,
    val aiRecommendation: String
)

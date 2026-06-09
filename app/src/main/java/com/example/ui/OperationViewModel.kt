package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

class OperationViewModel(application: Application, private val repository: OperationRepository) : AndroidViewModel(application) {

    // Current app state
    val projects: StateFlow<List<Project>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fleet: StateFlow<List<FleetUnit>> = repository.allFleetUnits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceLogs: StateFlow<List<AttendanceLog>> = repository.allAttendanceLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<DailyReport>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selection States
    val selectedProject = MutableStateFlow<Project?>(null)
    val mapMode = MutableStateFlow("3D Terrain") // 2D, 3D Terrain, Satellite, Hybrid
    val activeTab = MutableStateFlow("dashboard") // dashboard, map, fleet, camera, report

    // Map GIS States
    val liveLatitude = MutableStateFlow(-6.2088)
    val liveLongitude = MutableStateFlow(106.8456)
    val liveAltitude = MutableStateFlow(42.51)
    val liveSlope = MutableStateFlow(4.5) // slope in degrees
    val isMeasuring = MutableStateFlow(false)
    val measuredPoints = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val measuredArea = MutableStateFlow(0.0) // square meters
    val measuredPerimeter = MutableStateFlow(0.0) // meters

    // Volumetric States
    val volumetricMethod = MutableStateFlow("TIN Surface") // Grid Method, TIN Surface, Cross Section, End Area
    val inputExistingElevation = MutableStateFlow("42.5")
    val inputDesignElevation = MutableStateFlow("40.0")
    val calculatedVolumeCut = MutableStateFlow(12450.0)
    val calculatedVolumeFill = MutableStateFlow(8120.0)
    val calculatedArea = MutableStateFlow(5000.0)

    // Log Fuel Assets state
    val fuelLogUnitId = MutableStateFlow<Int?>(null)
    val fuelLogLiters = MutableStateFlow("")
    val fuelLogPrice = MutableStateFlow("14500")

    // Hour Meter Update states
    val hmLogUnitId = MutableStateFlow<Int?>(null)
    val hmLogStart = MutableStateFlow("")
    val hmLogEnd = MutableStateFlow("")

    // GPS Geofenced Attendance Form State
    val attendanceOperatorName = MutableStateFlow("")
    val isGeofencedInside = MutableStateFlow(true)
    val selfieBitmap = MutableStateFlow<Bitmap?>(null)
    val cameraPermissionGranted = MutableStateFlow(false)

    // AI States
    val operationsAdvice = MutableStateFlow("Klik 'Analisis Operasional AI' untuk menerima prediksi penyelesaian dan evaluasi BBM.")
    val isAnalyzingAdvice = MutableStateFlow(false)
    val cctvAiResult = MutableStateFlow("Menunggu live stream snapshot untuk dianalisis...")
    val isAnalyzingCamera = MutableStateFlow(false)

    // Export Dialog State
    val exportStatusMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.preseedDatabaseIfEmpty()
            // Auto select first project
            projects.collect { list ->
                if (list.isNotEmpty() && selectedProject.value == null) {
                    selectedProject.value = list.first()
                }
            }
        }
    }

    // Volumetric Engine Estimator
    fun calculateCutAndFillManual() {
        val ext = inputExistingElevation.value.toDoubleOrNull() ?: 42.5
        val dsg = inputDesignElevation.value.toDoubleOrNull() ?: 40.0
        val difference = ext - dsg
        val area = calculatedArea.value

        if (difference >= 0) {
            // Cut is required
            calculatedVolumeCut.value = difference * area
            calculatedVolumeFill.value = 0.0
        } else {
            // Fill is required
            calculatedVolumeCut.value = 0.0
            calculatedVolumeFill.value = -difference * area
        }
    }

    // Add point on GIS map for layout measurement
    fun addMeasurementPoint(lat: Double, lng: Double) {
        val currentList = measuredPoints.value.toMutableList()
        currentList.add(Pair(lat, lng))
        measuredPoints.value = currentList

        // Calculate simple simulated distance & area
        if (currentList.size >= 2) {
            measuredPerimeter.value = currentList.size * 120.4
        }
        if (currentList.size >= 3) {
            measuredArea.value = currentList.size * 4200.0
        }
    }

    fun clearMeasurement() {
        measuredPoints.value = emptyList()
        measuredArea.value = 0.0
        measuredPerimeter.value = 0.0
    }

    fun insertProject(project: Project) {
        viewModelScope.launch {
            repository.insertProject(project)
        }
    }

    fun insertReport(report: DailyReport) {
        viewModelScope.launch {
            repository.insertReport(report)
        }
    }

    // Fuel Logging & AI Efficiency
    fun logDieselFuel() {
        val unitId = fuelLogUnitId.value ?: return
        val liters = fuelLogLiters.value.toDoubleOrNull() ?: return
        val price = fuelLogPrice.value.toDoubleOrNull() ?: 14500.0

        viewModelScope.launch {
            val currentFleet = fleet.value
            val unit = currentFleet.find { it.id == unitId } ?: return@launch
            val updatedUnit = unit.copy(
                fuelConsumed = unit.fuelConsumed + liters,
                fuelPrice = price,
                status = "Working"
            )
            repository.updateFleetUnit(updatedUnit)
            fuelLogLiters.value = ""
            exportStatusMessage.value = "Pengisian BBM Solar Berhasil dicatatkan untuk Unit ${unit.unitNumber}!"
        }
    }

    // Hour Meter (HM) Logging
    fun logHourMeter() {
        val unitId = hmLogUnitId.value ?: return
        val startVal = hmLogStart.value.toDoubleOrNull() ?: return
        val endVal = hmLogEnd.value.toDoubleOrNull() ?: return

        if (endVal < startVal) {
            exportStatusMessage.value = "Format Salah: HM Akhir tidak boleh lebih kecil dari HM Awal!"
            return
        }

        viewModelScope.launch {
            val currentFleet = fleet.value
            val unit = currentFleet.find { it.id == unitId } ?: return@launch
            val updatedUnit = unit.copy(
                initialHM = startVal,
                currentHM = endVal,
                status = "Working"
            )
            repository.updateFleetUnit(updatedUnit)
            hmLogStart.value = ""
            hmLogEnd.value = ""
            exportStatusMessage.value = "Pencatatan HM Unit ${unit.unitNumber} Berhasil diperbarui!"
        }
    }

    // GPS attendance with geofence protection
    fun checkInOperator(operatorNameInput: String, isInsideGeofence: Boolean, bitmap: Bitmap?) {
        val name = operatorNameInput.ifBlank { "Operator Lapangan" }
        val checkType = "CHECK_IN"
        val timestamp = System.currentTimeMillis()
        val lat = liveLatitude.value + (Math.random() - 0.5) * 0.0002
        val lng = liveLongitude.value + (Math.random() - 0.5) * 0.0002
        val alt = liveAltitude.value + (Math.random() - 0.5) * 2.0
        val insideStatus = if (isInsideGeofence) "inside_geofence" else "outside_geofence"

        viewModelScope.launch {
            val photoPath = if (bitmap != null) {
                // Simulate saved geotag path
                "geotagged_selfie_${timestamp}.jpg"
            } else null

            val log = AttendanceLog(
                operatorName = name,
                timestamp = timestamp,
                checkType = checkType,
                latitude = lat,
                longitude = lng,
                altitude = alt,
                photoPath = photoPath,
                geofenceStatus = insideStatus
            )
            repository.insertAttendanceLog(log)
            attendanceOperatorName.value = ""
            exportStatusMessage.value = "Absensi $name Berhasil disimpan! Geofencing: ${if (isInsideGeofence) "VALID" else "DILUAR RADIUS PROYEK"}"
        }
    }

    // Trigger AI Diagnostic Report
    fun requestAiAdvice() {
        val currentProj = selectedProject.value ?: return
        isAnalyzingAdvice.value = true
        operationsAdvice.value = "Menganalisis volumes & unit berat Nusantara..."

        viewModelScope.launch {
            val response = GeminiClient.getOperationsAdvice(
                projectName = currentProj.name,
                cutVolume = currentProj.totalCutVolume,
                fillVolume = currentProj.totalFillVolume,
                completedCut = currentProj.completedCutVolume,
                completedFill = currentProj.completedFillVolume,
                fleetCount = fleet.value.size,
                activeOperators = fleet.value.filter { it.assignedOperator.isNotEmpty() }.size
            )
            operationsAdvice.value = response
            isAnalyzingAdvice.value = false
        }
    }

    // Trigger CCTV AI Vision Snapshot Detection
    fun analyzeCctvSnapshot(bitmap: Bitmap?) {
        isAnalyzingCamera.value = true
        cctvAiResult.value = "AI Engine Vision sedang mengidentifikasi foto proyek sipil..."

        viewModelScope.launch {
            val base64 = if (bitmap != null) {
                bitmap.toBase64String()
            } else {
                // Return dummy base64 or pass blank to get the fallback simulation
                ""
            }
            val result = GeminiClient.analyzeSnapshotMachinery(base64)
            cctvAiResult.value = result
            isAnalyzingCamera.value = false
        }
    }

    // Simulated Document Export (Excel / PDF / ZIP)
    fun triggerExportFormat(format: String) {
        val proj = selectedProject.value?.name ?: "Proyek Nusantara"
        viewModelScope.launch {
            exportStatusMessage.value = "Menyusun data engineering ${proj}..."
            kotlinx.coroutines.delay(1200)
            when (format) {
                "EXCEL" -> {
                    exportStatusMessage.value = """
                        Ekspor Excel Berhasil!
                        Nama File: CUT_FILL_REPORT_${System.currentTimeMillis() / 1000}.xlsx
                        Sheet Tergenerate:
                        1. Dashboard | 2. Volume Cut Fill | 3. Data Alat | 4. Data Operator | 5. HM | 6. BBM | 7. Progress | 8. Daily Report
                    """.trimIndent()
                }
                "PDF" -> {
                    exportStatusMessage.value = """
                        Ekspor PDF Sukses!
                        Nama File: REPORT_TEKNIS_${System.currentTimeMillis() / 1000}.pdf
                        Isi: Kop Surat Nusantara Persada, Citra Peta Kontur GIS, Grafik Volume, Analisis HM Alat Berat, dan Tanda Tangan Surveyor.
                    """.trimIndent()
                }
                "ZIP" -> {
                    exportStatusMessage.value = """
                        Dokumentasi Progres ZIP Berhasil!
                        Konten: 35 Foto Progres Geotagged, Citra DJI Orthomosaic .tiff, dan Absensi Operator Lapangan.
                    """.trimIndent()
                }
            }
        }
    }

    fun dismissExportStatus() {
        exportStatusMessage.value = null
    }

    // Helper conversion
    private fun Bitmap.toBase64String(): String {
        val outputStream = ByteArrayOutputStream()
        this.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}

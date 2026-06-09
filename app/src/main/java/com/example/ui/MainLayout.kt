package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainLayout(
    viewModel: OperationViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val exportStatusMessage by viewModel.exportStatusMessage.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            BottomNavigationBar(
                activeTab = activeTab,
                onTabSelected = { viewModel.activeTab.value = it }
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "dashboard" -> DashboardScreen(viewModel)
                "map" -> GisMapScreen(viewModel)
                "fleet" -> FleetScreen(viewModel)
                "camera" -> CameraScreen(viewModel)
                "report" -> ReportScreen(viewModel)
            }

            // Global Notification Alert
            exportStatusMessage?.let { msg ->
                AlertDialog(
                    onDismissRequest = { viewModel.dismissExportStatus() },
                    confirmButton = {
                        TextButton(onClick = { viewModel.dismissExportStatus() }) {
                            Text("OK", color = IndigoPrimary, fontWeight = FontWeight.Bold)
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⚙️ Notifikasi Sistem", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    },
                    text = {
                        Text(
                            text = msg,
                            fontSize = 13.sp,
                            color = TextDark,
                            lineHeight = 18.sp
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Color.White
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = "📊",
                label = "Dashboard",
                active = activeTab == "dashboard",
                onClick = { onTabSelected("dashboard") },
                tag = "nav_dashboard"
            )
            BottomNavItem(
                icon = "🗺️",
                label = "GIS Map",
                active = activeTab == "map",
                onClick = { onTabSelected("map") },
                tag = "nav_map"
            )
            BottomNavItem(
                icon = "🚛",
                label = "Fleet",
                active = activeTab == "fleet",
                onClick = { onTabSelected("fleet") },
                tag = "nav_fleet"
            )
            BottomNavItem(
                icon = "🧠",
                label = "AI Vision",
                active = activeTab == "camera",
                onClick = { onTabSelected("camera") },
                tag = "nav_camera"
            )
            BottomNavItem(
                icon = "📄",
                label = "Laporan",
                active = activeTab == "report",
                onClick = { onTabSelected("report") },
                tag = "nav_report"
            )
        }
    }
}

@Composable
fun BottomNavItem(
    icon: String,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val color = if (active) IndigoPrimary else TextMuted
    val fontWeight = if (active) FontWeight.Bold else FontWeight.Medium

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 10.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 10.sp, color = color, fontWeight = fontWeight)
    }
}

// ----------------------------------------------------
// SCREEN 1: DASHBOARD
// ----------------------------------------------------
@Composable
fun DashboardScreen(viewModel: OperationViewModel) {
    val projects by viewModel.projects.collectAsState()
    val selectedProj by viewModel.selectedProject.collectAsState()
    val fleetUnits by viewModel.fleet.collectAsState()

    var showAddProjectDialog by remember { mutableStateOf(false) }

    var newProjName by remember { mutableStateOf("") }
    var newProjLoc by remember { mutableStateOf("") }
    var newProjArea by remember { mutableStateOf("") }
    var newProjCut by remember { mutableStateOf("") }
    var newProjFill by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CUT & FILL INFRA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoPrimary,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Nusantara Persada",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = TextDark
                )
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(AccentEmerald, CircleShape)
                    )
                    Text("ONLINE GEOFENCE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentEmerald)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Project selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "SINKRONISASI AREA PROYEK SIPIL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1.2f)) {
                        var expanded by remember { mutableStateOf(false) }
                        Text(
                            text = selectedProj?.name ?: "Pilih Proyek...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .clickable { expanded = true }
                                .padding(12.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            projects.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.name, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                                    onClick = {
                                        viewModel.selectedProject.value = p
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { showAddProjectDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("+ Create", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        selectedProj?.let { p ->
            val df = DecimalFormat("#,###")
            val percentageCut = if (p.totalCutVolume > 0) (p.completedCutVolume / p.totalCutVolume) * 100 else 0.0
            val percentageFill = if (p.totalFillVolume > 0) (p.completedFillVolume / p.totalFillVolume) * 100 else 0.0
            val avgProgress = (percentageCut + percentageFill) / 2

            // Cumulative Progress
            Text(
                text = "AKUMULATIF PROGRESS SURVEY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Volume Tergali / Terimbun", fontSize = 10.sp, color = TextMuted)
                        Text(
                            text = "${"%.1f".format(avgProgress)}%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = IndigoPrimary
                        )
                        LinearProgressIndicator(
                            progress = { (avgProgress / 100f).toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(6.dp)
                                .clip(CircleShape),
                            color = IndigoPrimary,
                            trackColor = Color(0xFFE2E8F0)
                        )
                        Text(
                            "Target Selesai: ${p.targetEndDate}",
                            fontSize = 9.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(0.9f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Luas Plot Survey", fontSize = 10.sp, color = TextMuted)
                        Text(
                            text = "${p.areaSize} Ha",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Peta: Turf.js & PostGIS", fontSize = 9.sp, color = TextMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Split Volumes
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).background(AccentOrange, CircleShape))
                            Text("Total Cut (Galian)", fontSize = 10.sp, color = Color(0xFF7C2D12), fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${df.format(p.totalCutVolume)} m³",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF431407)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Done: ${df.format(p.completedCutVolume)} m³",
                            fontSize = 10.sp,
                            color = Color(0xFF9A3412)
                        )
                        Text(
                            "Sisa: ${df.format(p.totalCutVolume - p.completedCutVolume)} m³",
                            fontSize = 9.sp,
                            color = TextMuted
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFDBEAFE))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).background(AccentBlue, CircleShape))
                            Text("Total Fill (Timbunan)", fontSize = 10.sp, color = Color(0xFF1E3A8A), fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "${df.format(p.totalFillVolume)} m³",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF172554)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Done: ${df.format(p.completedFillVolume)} m³",
                            fontSize = 10.sp,
                            color = Color(0xFF1E40AF)
                        )
                        Text(
                            "Sisa: ${df.format(p.totalFillVolume - p.completedFillVolume)} m³",
                            fontSize = 9.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Resource allocated
            Text(
                text = "ALOKASI LAPANGAN AKTIF",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚜 Heavy Equipment", fontSize = 9.sp, color = TextMuted)
                        Text("${fleetUnits.size} Unit", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👷 Ops Logged", fontSize = 9.sp, color = TextMuted)
                        Text("${fleetUnits.filter { it.assignedOperator.isNotEmpty() }.size} Pax", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📍 Geofence Hub", fontSize = 9.sp, color = TextMuted)
                        Text("INP-Radius", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentEmerald)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color Coded Layout
            Text(
                text = "STATUS KERJA PETA TANAH (COLOR-CODED CLUSTER)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Visual Sektor Berbasis Warna (ArcGIS Overlay):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SectorColorIndicator(Color(0xFFEF4444), "Belum Mulai", "Zona Barat (S-1)")
                        SectorColorIndicator(Color(0xFFEAB308), "Sedang Gali", "Zona Tengah (S-2)")
                        SectorColorIndicator(Color(0xFF22C55E), "Selesai Rencana", "Zona Timur (S-3)")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showAddProjectDialog) {
        AlertDialog(
            onDismissRequest = { showAddProjectDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val area = newProjArea.toDoubleOrNull() ?: 50.0
                        val cut = newProjCut.toDoubleOrNull() ?: 100000.0
                        val fill = newProjFill.toDoubleOrNull() ?: 80000.0
                        if (newProjName.isNotBlank()) {
                            viewModel.insertProject(
                                Project(
                                    name = newProjName,
                                    location = newProjLoc.ifBlank { "Nusantara" },
                                    areaSize = area,
                                    totalCutVolume = cut,
                                    totalFillVolume = fill,
                                    completedCutVolume = 0.0,
                                    completedFillVolume = 0.0,
                                    targetEndDate = "30 Nop 2026"
                                )
                            )
                            showAddProjectDialog = false
                            newProjName = ""
                            newProjLoc = ""
                            newProjArea = ""
                            newProjCut = ""
                            newProjFill = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProjectDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            },
            title = { Text("Tambah Proyek Baru", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newProjName,
                        onValueChange = { newProjName = it },
                        label = { Text("Nama Proyek / Seksi") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newProjLoc,
                        onValueChange = { newProjLoc = it },
                        label = { Text("Lokasi Geografis") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newProjArea,
                        onValueChange = { newProjArea = it },
                        label = { Text("Luas Area (Hektar)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newProjCut,
                        onValueChange = { newProjCut = it },
                        label = { Text("Target Volume Cut (m³)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newProjFill,
                        onValueChange = { newProjFill = it },
                        label = { Text("Target Volume Fill (m³)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ----------------------------------------------------
// SCREEN 2: GIS MAP 3D
// ----------------------------------------------------
@Composable
fun GisMapScreen(viewModel: OperationViewModel) {
    val mapMode by viewModel.mapMode.collectAsState()
    val lat by viewModel.liveLatitude.collectAsState()
    val lng by viewModel.liveLongitude.collectAsState()
    val alt by viewModel.liveAltitude.collectAsState()
    val slope by viewModel.liveSlope.collectAsState()

    val isMeasuring by viewModel.isMeasuring.collectAsState()
    val measuredPoints by viewModel.measuredPoints.collectAsState()
    val measuredArea by viewModel.measuredArea.collectAsState()
    val measuredPerimeter by viewModel.measuredPerimeter.collectAsState()

    val volumetricMethod by viewModel.volumetricMethod.collectAsState()
    val inputExistingElevation by viewModel.inputExistingElevation.collectAsState()
    val inputDesignElevation by viewModel.inputDesignElevation.collectAsState()
    val calculatedVolumeCut by viewModel.calculatedVolumeCut.collectAsState()
    val calculatedVolumeFill by viewModel.calculatedVolumeFill.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
                .background(MapSlate)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            viewModel.addMeasurementPoint(
                                lat = lat + (offset.y - 400) * 0.00002,
                                lng = lng + (offset.x - 300) * 0.00002
                            )
                            viewModel.liveLatitude.value = lat + (offset.y - 400) * 0.000001
                            viewModel.liveLongitude.value = lng + (offset.x - 300) * 0.000001
                            viewModel.liveAltitude.value = alt + (offset.y % 10) * 0.1
                            viewModel.liveSlope.value = (offset.x % 15).toDouble()
                        }
                    }
            ) {
                drawContoursAndOverlays(
                    mapMode = mapMode,
                    measuredPoints = measuredPoints,
                    isMeasuring = isMeasuring
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(Color(0xE6050B14), RoundedCornerShape(10.dp))
                    .border(BorderStroke(1.dp, Color(0x33FFFFFF)), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Text("LIVE GEODESIC HUD (INP)", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    HudRow("LATITUDE", "%.6f° S".format(lat), MapContour)
                    HudRow("LONGITUDE", "%.6f° E".format(lng), MapContour)
                    HudRow("ELEVASI", "%.2fm".format(alt), MapContour)
                    HudRow("KEMIRINGAN SLOPE", "%.1f°".format(slope), Color.Yellow)
                    HudRow("ENGINE MODE", mapMode.uppercase(), IndigoSecondary)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapControlBtn("2D", active = mapMode == "2D") { viewModel.mapMode.value = "2D" }
                MapControlBtn("3D", active = mapMode == "3D Terrain") { viewModel.mapMode.value = "3D Terrain" }
                MapControlBtn("🛰️", active = mapMode == "Satellite") { viewModel.mapMode.value = "Satellite" }
                MapControlBtn("Hybrid", active = mapMode == "Hybrid") { viewModel.mapMode.value = "Hybrid" }

                Spacer(modifier = Modifier.height(10.dp))

                MapControlBtn("🎯", active = false) {
                    viewModel.liveLatitude.value = -6.2088
                    viewModel.liveLongitude.value = 106.8456
                    viewModel.liveAltitude.value = 42.51
                    viewModel.liveSlope.value = 4.5
                    viewModel.clearMeasurement()
                }
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xF21E293B)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🛰️", fontSize = 16.sp)
                    Column {
                        Text("CAD Ingestion: DWG, DXF, SHP, GeoJSON", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Terrain overlay active, Turf.js bounding sync.", fontSize = 8.sp, color = Color.LightGray)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            var currentSubTool by remember { mutableStateOf("volume") }

            Row(
                modifier = Modifier.fillMaxWidth().height(38.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubToolTabBtn("Volume Engine", active = currentSubTool == "volume", modifier = Modifier.weight(1f)) { currentSubTool = "volume" }
                SubToolTabBtn("Survey Line Tools", active = currentSubTool == "survey", modifier = Modifier.weight(1f)) { currentSubTool = "survey" }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (currentSubTool == "volume") {
                Text("MESIN HITUNG VOLUMETRIK TANAH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Text("Integrasi Formulasi AutoCAD Civil 3D", fontSize = 12.sp, color = TextDark)

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Metode Perhitungan:", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Box {
                        var menuExpanded by remember { mutableStateOf(false) }
                        Text(
                            text = "$volumetricMethod ▼",
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(6.dp))
                                .clickable { menuExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndigoPrimary
                        )
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            listOf("Grid Method", "TIN Surface", "Cross Section", "End Area").forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m, fontSize = 11.sp) },
                                    onClick = {
                                        viewModel.volumetricMethod.value = m
                                        menuExpanded = false
                                        viewModel.calculateCutAndFillManual()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputExistingElevation,
                        onValueChange = {
                            viewModel.inputExistingElevation.value = it
                            viewModel.calculateCutAndFillManual()
                        },
                        label = { Text("Existing Alt (m)", fontSize = 10.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = inputDesignElevation,
                        onValueChange = {
                            viewModel.inputDesignElevation.value = it
                            viewModel.calculateCutAndFillManual()
                        },
                        label = { Text("Design Target (m)", fontSize = 10.sp) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Volume Galian (Cut):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${DecimalFormat("#,###.##").format(calculatedVolumeCut)} m³", fontSize = 12.sp, color = AccentOrange, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Volume Timbunan (Fill):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${DecimalFormat("#,###.##").format(calculatedVolumeFill)} m³", fontSize = 12.sp, color = AccentBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Text("Point, Polyline & Polygon Tools", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Text("Simulasi AutoCAD dan Turf.js Area Meshing", fontSize = 12.sp, color = TextDark)

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { viewModel.isMeasuring.value = !isMeasuring },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMeasuring) AccentOrange else IndigoPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isMeasuring) "Selesai Plot" else "Ambil Point Peta",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { viewModel.clearMeasurement() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Hapus Point", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ketuk area peta satelit gelap di atas untuk merekam koordinat survey (GPS points).",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Survey Terhitung:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Jumlah Titik Pin: ${measuredPoints.size} Node", fontSize = 12.sp)
                        Text("Sekeliling Panjang (Perimeter): ${"%.1f".format(measuredPerimeter)} meter", fontSize = 12.sp)
                        Text("Luas Area Grid: ${"%.2f".format(measuredArea)} m² (${"%.4f".format(measuredArea / 10000.0)} Ha)", fontSize = 12.sp, color = IndigoPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 3: FLEET & FUEL
// ----------------------------------------------------
@Composable
fun FleetScreen(viewModel: OperationViewModel) {
    val fleetList by viewModel.fleet.collectAsState()
    val fuelUnitId by viewModel.fuelLogUnitId.collectAsState()
    val hmLit by viewModel.fuelLogLiters.collectAsState()
    val hmPrice by viewModel.fuelLogPrice.collectAsState()

    val hmUnitId by viewModel.hmLogUnitId.collectAsState()
    val hmStart by viewModel.hmLogStart.collectAsState()
    val hmEnd by viewModel.hmLogEnd.collectAsState()

    var showFuelDialog by remember { mutableStateOf(false) }
    var showHmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "FLEET & FUEL MANAGEMENT",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = IndigoPrimary,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Armada & Efisiensi BBM",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { showFuelDialog = true },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("⛽", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Log BBM Solar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Catat liter solar unit", fontSize = 9.sp, color = TextMuted)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { showHmDialog = true },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("⏱️", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Log Hour Meter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Jam awal & akhir HM", fontSize = 9.sp, color = TextMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "DAFTAR ARMADA ALAT BERAT AKTIF",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        fleetList.forEach { unit ->
            val hoursWorked = unit.currentHM - unit.initialHM
            val fuelRatio = if (hoursWorked > 0) unit.fuelConsumed / hoursWorked else 0.0

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (unit.unitType) {
                                    "Excavator" -> "🚜"
                                    "Bulldozer" -> "🚜"
                                    "Vibro Roller" -> "🌀"
                                    "Motor Grader" -> "📐"
                                    else -> "🚚"
                                },
                                fontSize = 20.sp
                            )
                            Column {
                                Text(unit.unitNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${unit.unitType} • Ops: ${unit.assignedOperator.ifBlank { "Unassigned" }}", fontSize = 10.sp, color = TextMuted)
                            }
                        }

                        val badgeCol = when (unit.status) {
                            "Working" -> AccentEmerald
                            "Standby" -> Color(0xFFEAB308)
                            "Breakdown" -> Color(0xFFEF4444)
                            else -> Color(0xFF64748B)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = badgeCol.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = unit.status.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = badgeCol,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Jam Kerja Netto", fontSize = 9.sp, color = TextMuted)
                            Text("${"%.1f".format(hoursWorked)} Jam (HM)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        }

                        Column {
                            Text("Konsumsi BBM Solar", fontSize = 9.sp, color = TextMuted)
                            Text("${unit.fuelConsumed} L", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        }

                        Column {
                            Text("Rasio BBM/HM", fontSize = 9.sp, color = TextMuted)
                            Text("${"%.1f".format(fuelRatio)} L/Jam", fontSize = 12.sp, fontWeight = FontWeight.Black, color = if (fuelRatio > 15) Color.Red else IndigoPrimary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showFuelDialog) {
        AlertDialog(
            onDismissRequest = { showFuelDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logDieselFuel()
                        showFuelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFuelDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            },
            title = { Text("Log BBM Solar", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pilih Unit Alat:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        var expandedUnit by remember { mutableStateOf(false) }
                        val currSel = fleetList.find { it.id == fuelUnitId }
                        Text(
                            text = currSel?.unitNumber ?: "Pilih Unit...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .clickable { expandedUnit = true }
                                .padding(12.dp),
                            fontSize = 13.sp,
                            color = TextDark
                        )
                        DropdownMenu(expanded = expandedUnit, onDismissRequest = { expandedUnit = false }) {
                            fleetList.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text("${u.unitNumber} (${u.unitType})", fontSize = 11.sp) },
                                    onClick = {
                                        viewModel.fuelLogUnitId.value = u.id
                                        expandedUnit = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = hmLit,
                        onValueChange = { viewModel.fuelLogLiters.value = it },
                        label = { Text("Solar (Liter)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hmPrice,
                        onValueChange = { viewModel.fuelLogPrice.value = it },
                        label = { Text("Harga / Liter (IDR)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showHmDialog) {
        AlertDialog(
            onDismissRequest = { showHmDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logHourMeter()
                        showHmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showHmDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            },
            title = { Text("Log Hour Meter", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pilih Unit Alat:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        var expandedUnit by remember { mutableStateOf(false) }
                        val currSel = fleetList.find { it.id == hmUnitId }
                        Text(
                            text = currSel?.unitNumber ?: "Pilih Unit...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .clickable { expandedUnit = true }
                                .padding(12.dp),
                            fontSize = 13.sp,
                            color = TextDark
                        )
                        DropdownMenu(expanded = expandedUnit, onDismissRequest = { expandedUnit = false }) {
                            fleetList.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text("${u.unitNumber} (${u.unitType})", fontSize = 11.sp) },
                                    onClick = {
                                        viewModel.hmLogUnitId.value = u.id
                                        expandedUnit = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = hmStart,
                        onValueChange = { viewModel.hmLogStart.value = it },
                        label = { Text("HM Awal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hmEnd,
                        onValueChange = { viewModel.hmLogEnd.value = it },
                        label = { Text("HM Akhir") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ----------------------------------------------------
// SCREEN 4: AI CAMERA
// ----------------------------------------------------
@Composable
fun CameraScreen(viewModel: OperationViewModel) {
    val selectedProj by viewModel.selectedProject.collectAsState()
    val attendanceLogs by viewModel.attendanceLogs.collectAsState()
    val cctvAiResult by viewModel.cctvAiResult.collectAsState()
    val isAnalyzingCamera by viewModel.isAnalyzingCamera.collectAsState()

    var showCheckInDialog by remember { mutableStateOf(false) }

    var opNameInput by remember { mutableStateOf("") }
    var insideGeofenceToggle by remember { mutableStateOf(true) }

    var comparisonSliderState by remember { mutableStateOf(0.5f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "SURVEY CAMERA & AI VISION HUB",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = IndigoPrimary,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Kamera Lapangan & CCTV AI",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "LIVE STREAM CCTV RUMAH MESIN & SITE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MapSlate)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFF0F172A))
                    drawLine(
                        color = Color.Red.copy(0.3f),
                        start = Offset(0f, size.height * comparisonSliderState),
                        end = Offset(size.width, size.height * comparisonSliderState),
                        strokeWidth = 2f
                    )

                    drawRect(
                        color = Color.Green.copy(0.6f),
                        topLeft = Offset(size.width * 0.2f, size.height * 0.25f),
                        size = androidx.compose.ui.geometry.Size(180f, 130f),
                        style = Stroke(width = 3f)
                    )

                    drawRect(
                        color = Color.Yellow.copy(0.6f),
                        topLeft = Offset(size.width * 0.65f, size.height * 0.4f),
                        size = androidx.compose.ui.geometry.Size(120f, 95f),
                        style = Stroke(width = 2f)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "LIVE CCTV #1",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Lokasi: ${selectedProj?.name ?: "Site Utama"}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text("[AI_DETECT]: Excavator_CAT (AKURASI 94%)", color = Color.Green, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text("[AI_DETECT]: DumpTruck_Dyna (AKURASI 81%)", color = Color.Yellow, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.analyzeCctvSnapshot(null) },
            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("trigger_vision_scan")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("🧠", fontSize = 16.sp)
                Text(
                    text = if (isAnalyzingCamera) "AI Vision Sedang Identifikasi..." else "Analisis Snapshot (AI Vision)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("LAPORAN DETEKSI AI COMPUTER VISION:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = cctvAiResult,
                    fontSize = 11.sp,
                    color = TextDark,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "SLIDER CHRONOLOGICAL PROGRESS (BEFORE & AFTER)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color.LightGray)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dividerX = size.width * comparisonSliderState
                        drawRect(
                            color = Color(0xFFA1A1AA),
                            topLeft = Offset.Zero,
                            size = androidx.compose.ui.geometry.Size(dividerX, size.height)
                        )
                        drawRect(
                            color = Color(0xFF34D399),
                            topLeft = Offset(dividerX, 0f),
                            size = androidx.compose.ui.geometry.Size(size.width - dividerX, size.height)
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(dividerX, 0f),
                            end = Offset(dividerX, size.height),
                            strokeWidth = 4f
                        )
                    }

                    Text(
                        "SEBELUM",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(8.dp)
                            .background(Color.Black.copy(0.4f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )

                    Text(
                        "SESUDAH",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(0.5f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Slider(
                    value = comparisonSliderState,
                    onValueChange = { comparisonSliderState = it },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = IndigoPrimary,
                        activeTrackColor = IndigoSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ABSENSI GEOFENCED OPERATOR",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Verifikasi anti-fake GPS dengan proteksi photopath.",
                    fontSize = 11.sp,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { showCheckInDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ambil Selfie & Check-In", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Log Absensi:", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                attendanceLogs.take(2).forEach { log ->
                    val sdf = SimpleDateFormat("HH:mm:ss dd-MMM", Locale.getDefault())
                    val logoGeofence = if (log.geofenceStatus == "inside_geofence") "VALID GEOFENCE" else "DI LUAR SITE"
                    val logoColor = if (log.geofenceStatus == "inside_geofence") AccentEmerald else Color.Red

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(log.operatorName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(logoGeofence, color = logoColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Jam: ${sdf.format(Date(log.timestamp))} | Lat: ${"%.4f".format(log.latitude)} Lng: ${"%.4f".format(log.longitude)}",
                                fontSize = 9.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showCheckInDialog) {
        AlertDialog(
            onDismissRequest = { showCheckInDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.checkInOperator(opNameInput, insideGeofenceToggle, null)
                        showCheckInDialog = false
                        opNameInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Presensi OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckInDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            },
            title = { Text("Operator Selfie Presence", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = opNameInput,
                        onValueChange = { opNameInput = it },
                        label = { Text("Nama Lengkap") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Verifikasi GPS:", fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = insideGeofenceToggle, onClick = { insideGeofenceToggle = true })
                            Text("Site", fontSize = 11.sp)
                            RadioButton(selected = !insideGeofenceToggle, onClick = { insideGeofenceToggle = false })
                            Text("Luar", fontSize = 11.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(Color.Gray, RoundedCornerShape(8.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(color = Color.DarkGray, center = Offset(size.width * 0.5f, size.height * 0.45f), radius = 30f)
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Color.Black.copy(0.6f))
                                .padding(6.dp)
                        ) {
                            Text("PROYEK: ${selectedProj?.name ?: "Nusantara"}", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text("GPS VERIFIED • WIB TIMESTAMPED", color = Color.Green, fontSize = 7.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ----------------------------------------------------
// SCREEN 5: REPORTS
// ----------------------------------------------------
@Composable
fun ReportScreen(viewModel: OperationViewModel) {
    val reportsList by viewModel.reports.collectAsState()
    val selectedProj by viewModel.selectedProject.collectAsState()

    val operationsAdvice by viewModel.operationsAdvice.collectAsState()
    val isAnalyzingAdvice by viewModel.isAnalyzingAdvice.collectAsState()

    var showAddReportDialog by remember { mutableStateOf(false) }

    var inputWeather by remember { mutableStateOf("Cerah") }
    var inputNotes by remember { mutableStateOf("") }
    var inputObstacles by remember { mutableStateOf("Tidak ada kendala, alat prima.") }
    var inputCutProd by remember { mutableStateOf("1200") }
    var inputFillProd by remember { mutableStateOf("950") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "REPORT AUTOMATION & EXPORTS ENGINE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = IndigoPrimary,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Laporan Harian & Ekspor Dokumen",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "EKSPOR LAPANGAN RESMI (STANDAR ADOC/ISO)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Konfigurasi format dokumen ekspor bersertifikat:",
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.triggerExportFormat("EXCEL") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("export_excel_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📊", fontSize = 16.sp)
                            Text("Excel Sheet", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Button(
                        onClick = { viewModel.triggerExportFormat("PDF") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("export_pdf_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📕", fontSize = 16.sp)
                            Text("PDF Law", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Button(
                        onClick = { viewModel.triggerExportFormat("ZIP") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4B5563)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("export_zip_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📁", fontSize = 16.sp)
                            Text("ZIP Photo", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "AI EXECUTIVE OPERATIONS OPTIMIZER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Menganalisa efisiensi armada BBM menggunakan model generatif Gemini.",
                    fontSize = 11.sp,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { viewModel.requestAiAdvice() },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ai_advice_trigger")
                ) {
                    Text(
                        text = if (isAnalyzingAdvice) "Memproses Data Operasional..." else "Analisis Operasional AI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = operationsAdvice,
                        fontSize = 11.sp,
                        color = TextDark,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LOG BUKU HARIAN TEKNIS (DAILY DR)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.sp
            )

            Button(
                onClick = { showAddReportDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("+ Laporan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (reportsList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "Belum ada Buku Laporan Harian. Klik + Laporan.",
                    fontSize = 11.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            reportsList.forEach { rep ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rep.date, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("☀️ Cuaca: ${rep.weather}", color = AccentEmerald, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Volume Produksi: Cut = ${rep.dailyProductionCut} m³, Fill = ${rep.dailyProductionFill} m³", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Kendala Lapangan: ${rep.obstacles}", fontSize = 11.sp, color = Color.Red)
                        Text("Catatan Lapangan: ${rep.notes}", fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))

                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2F6))) {
                            Text(
                                "Rekomendasi AI: ${rep.aiRecommendation}",
                                fontSize = 10.sp,
                                color = IndigoPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showAddReportDialog) {
        AlertDialog(
            onDismissRequest = { showAddReportDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val cut = inputCutProd.toDoubleOrNull() ?: 1200.0
                        val fill = inputFillProd.toDoubleOrNull() ?: 950.0
                        viewModel.insertReport(
                            DailyReport(
                                projectId = selectedProj?.id ?: 1,
                                date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                                weather = inputWeather,
                                notes = inputNotes.ifBlank { "Lembur sukses, perataan volume sipil." },
                                dailyProductionCut = cut,
                                dailyProductionFill = fill,
                                obstacles = inputObstacles,
                                aiRecommendation = "Atur shift operator ganda untuk mengejar target HM galian."
                            )
                        )
                        showAddReportDialog = false
                        inputNotes = ""
                        inputObstacles = "Tidak ada kendala, alat prima."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddReportDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            },
            title = { Text("Tulis Laporan Teknik Harian", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inputWeather,
                        onValueChange = { inputWeather = it },
                        label = { Text("Cuaca Lapangan") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputCutProd,
                            onValueChange = { inputCutProd = it },
                            label = { Text("Prod Cut (m³)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = inputFillProd,
                            onValueChange = { inputFillProd = it },
                            label = { Text("Prod Fill (m³)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = inputObstacles,
                        onValueChange = { inputObstacles = it },
                        label = { Text("Kendala Lapangan") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputNotes,
                        onValueChange = { inputNotes = it },
                        label = { Text("Rangkuman Kegiatan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ----------------------------------------------------
// CANVAS MAP HELPERS
// ----------------------------------------------------
private fun DrawScope.drawContoursAndOverlays(
    mapMode: String,
    measuredPoints: List<Pair<Double, Double>>,
    isMeasuring: Boolean
) {
    val step = 40f
    for (x in 0..size.width.toInt() step step.toInt()) {
        drawLine(
            color = Color(0x13FFFFFF),
            start = Offset(x.toFloat(), 0f),
            end = Offset(x.toFloat(), size.height),
            strokeWidth = 1f
        )
    }
    for (y in 0..size.height.toInt() step step.toInt()) {
        drawLine(
            color = Color(0x13FFFFFF),
            start = Offset(0f, y.toFloat()),
            end = Offset(size.width, y.toFloat()),
            strokeWidth = 1f
        )
    }

    val path = Path()
    val is3D = mapMode == "3D Terrain"

    if (is3D) {
        for (i in 1..5) {
            val offsetHeight = i * 45f
            path.reset()
            path.moveTo(0f, size.height * 0.82f - offsetHeight)
            path.cubicTo(
                size.width * 0.25f, size.height * 0.42f - offsetHeight,
                size.width * 0.75f, size.height * 0.62f - offsetHeight,
                size.width, size.height * 0.22f - offsetHeight
            )
            drawPath(
                path = path,
                color = MapContour.copy(alpha = 0.5f),
                style = Stroke(width = 1.5f)
            )
        }
    } else {
        for (i in 1..4) {
            val offsetHeight = i * 60f
            path.reset()
            path.moveTo(0f, 150f + offsetHeight)
            path.quadraticTo(size.width * 0.4f, 100f + offsetHeight, size.width, 180f + offsetHeight)
            drawPath(path = path, color = MapContour.copy(alpha = 0.7f), style = Stroke(width = 1.2f))
        }
    }

    drawCircle(
        color = MapCutOverlay,
        center = Offset(size.width * 0.3f, size.height * 0.4f),
        radius = 80f,
        style = Stroke(width = 4f)
    )
    drawCircle(
        color = MapCutOverlay.copy(alpha = 0.2f),
        center = Offset(size.width * 0.3f, size.height * 0.4f),
        radius = 80f
    )

    drawCircle(
        color = MapFillOverlay,
        center = Offset(size.width * 0.7f, size.height * 0.6f),
        radius = 110f,
        style = Stroke(width = 4f)
    )
    drawCircle(
        color = MapFillOverlay.copy(alpha = 0.2f),
        center = Offset(size.width * 0.7f, size.height * 0.6f),
        radius = 110f
    )

    drawCircle(
        color = Color.Red,
        center = Offset(size.width * 0.5f, size.height * 0.5f),
        radius = 8f
    )
    drawCircle(
        color = Color.White,
        center = Offset(size.width * 0.5f, size.height * 0.5f),
        radius = 12f,
        style = Stroke(width = 2f)
    )

    if (measuredPoints.isNotEmpty()) {
        val polyline = Path()
        measuredPoints.forEachIndexed { idx, pair ->
            val cx = size.width * 0.5f + (pair.second - 106.8456).toFloat() * 100000f
            val cy = size.height * 0.5f + (pair.first - -6.2088).toFloat() * 100000f

            if (idx == 0) polyline.moveTo(cx, cy) else polyline.lineTo(cx, cy)
            drawCircle(color = Color.Yellow, center = Offset(cx, cy), radius = 6f)
        }

        if (measuredPoints.size >= 3) {
            polyline.close()
            drawPath(path = polyline, color = Color(0x33FFFF00))
        }

        drawPath(path = polyline, color = Color.Yellow, style = Stroke(width = 3f))
    }
}

@Composable
fun SectorColorIndicator(color: Color, name: String, sector: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Text(sector, fontSize = 8.sp, color = TextMuted)
    }
}

@Composable
fun HudRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun MapControlBtn(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) IndigoPrimary else Color(0xCC0F172A))
            .border(BorderStroke(1.dp, Color(0x33FFFFFF)), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White)
    }
}

@Composable
fun SubToolTabBtn(text: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) Color(0xFFF1F5F9) else Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) IndigoPrimary else TextMuted
        )
    }
}


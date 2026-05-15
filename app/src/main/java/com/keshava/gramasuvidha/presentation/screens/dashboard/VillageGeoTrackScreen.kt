package com.keshava.gramasuvidha.presentation.screens.dashboard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.keshava.gramasuvidha.domain.model.Complaint
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.ProjectStatus
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory

@Composable
fun VillageGeoTrackScreen(
    onBackClick: () -> Unit,
    onProjectClick: (String) -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"

    val projectsState by viewModel.projects.collectAsState()
    val complaints by viewModel.complaints.collectAsState()

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val defaultPos = LatLng(12.5218, 76.8951) // Center of village area
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultPos, 13f)
    }

    var selectedType by remember { mutableStateOf("All") } // All, Projects, Complaints, Assets

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = hasLocationPermission,
                mapType = MapType.NORMAL
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = true
            )
        ) {
            // 1. Draw Projects
            if (projectsState is Resource.Success) {
                val projects = (projectsState as Resource.Success<List<Project>>).data ?: emptyList()
                projects.filter { selectedType == "All" || selectedType == "Projects" }.forEach { project ->
                    val color = when (project.status) {
                        ProjectStatus.COMPLETED -> BitmapDescriptorFactory.HUE_GREEN
                        ProjectStatus.ONGOING -> BitmapDescriptorFactory.HUE_YELLOW
                        else -> BitmapDescriptorFactory.HUE_AZURE
                    }
                    
                    Marker(
                        state = MarkerState(position = LatLng(project.latitude, project.longitude)),
                        title = if (isKn) project.nameKn else project.name,
                        snippet = if (isKn) "ಬಜೆಟ್: ${project.budget}" else "Budget: ${project.budget}",
                        icon = BitmapDescriptorFactory.defaultMarker(color),
                        onClick = {
                            onProjectClick(project.id)
                            true
                        }
                    )
                }
            }

            // 2. Draw Complaints
            complaints.filter { selectedType == "All" || selectedType == "Complaints" }.forEach { complaint ->
                Marker(
                    state = MarkerState(position = LatLng(complaint.latitude, complaint.longitude)),
                    title = complaint.title,
                    snippet = if (isKn) "ದೂರು ಐಡಿ: ${complaint.id}" else "Complaint ID: ${complaint.id}",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                )
            }
        }

        // Top UI: Search & Title
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter)
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F6B27))
                    }
                    Text(
                        text = if (isKn) "ಗ್ರಾಮ ಜಿಯೋ-ಟ್ರ್ಯಾಕ್" else "Village GeoTrack",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F6B27),
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedType == "All",
                    onClick = { selectedType = "All" },
                    label = { Text(if (isKn) "ಎಲ್ಲಾ" else "All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0F6B27),
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = selectedType == "Projects",
                    onClick = { selectedType = "Projects" },
                    label = { Text(if (isKn) "ಯೋಜನೆಗಳು" else "Projects") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0F6B27),
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = selectedType == "Complaints",
                    onClick = { selectedType = "Complaints" },
                    label = { Text(if (isKn) "ದೂರುಗಳು" else "Complaints") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0F6B27),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Bottom Legend Card
        Card(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (isKn) "ನಕ್ಷೆ ಸಂಕೇತಗಳು (Legend)" else "Map Legend",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem(Color.Red, if (isKn) "ದೂರುಗಳು" else "Complaints")
                    LegendItem(Color(0xFF4CAF50), if (isKn) "ಪೂರ್ಣಗೊಂಡಿದೆ" else "Completed")
                    LegendItem(Color(0xFFFFC107), if (isKn) "ಪ್ರಗತಿಯಲ್ಲಿದೆ" else "Ongoing")
                    LegendItem(Color(0xFF2196F3), if (isKn) "ಸಾರ್ವಜನಿಕ ಆಸ್ತಿ" else "Assets")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { /* Action based on role */ },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27))
                ) {
                    Text(if (isKn) "ಹೊಸದನ್ನು ಸೇರಿಸಿ +" else "Add New Tag +", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

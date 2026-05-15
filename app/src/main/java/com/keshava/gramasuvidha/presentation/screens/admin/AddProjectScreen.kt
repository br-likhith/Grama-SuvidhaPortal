package com.keshava.gramasuvidha.presentation.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.ProjectStatus
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel
import com.keshava.gramasuvidha.utils.FileHelper
import androidx.compose.ui.platform.LocalContext
import com.keshava.gramasuvidha.util.LocationHelper
import java.util.UUID
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import androidx.compose.ui.text.style.TextAlign
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.R
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProjectScreen(
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"

    var title by remember { mutableStateOf("") }
    var titleKn by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Roads") }
    var budget by remember { mutableStateOf("") }
    var spentBudget by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var expectedCompletion by remember { mutableStateOf("") }
    var contractor by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1541888081604-0329bfa50c82?auto=format&fit=crop&q=80&w=600") }
    var location by remember { mutableStateOf("") }
    var latitude by remember { mutableDoubleStateOf(0.0) }
    var longitude by remember { mutableDoubleStateOf(0.0) }
    var showMapPicker by remember { mutableStateOf(false) }

    val screenTitle = if (isKn) "ಹೊಸ ಯೋಜನೆ ಸೇರಿಸಿ" else "Add New Project"
    val titleLabel = if (isKn) "ಯೋಜನೆಯ ಶೀರ್ಷಿಕೆ (ಇಂಗ್ಲಿಷ್)" else "Project Title (English)"
    val titleKnLabel = if (isKn) "ಯೋಜನೆಯ ಶೀರ್ಷಿಕೆ (ಕನ್ನಡ)" else "Project Title (Kannada)"
    val categoryLabel = if (isKn) "ವರ್ಗ" else "Category"
    val budgetLabel = if (isKn) "ಒಟ್ಟು ಬಜೆಟ್ (ಉದಾ: ₹5,00,000)" else "Total Budget (e.g. ₹5,00,000)"
    val spentBudgetLabel = if (isKn) "ಖರ್ಚಾದ ಮೊತ್ತ (ಉದಾ: ₹2,00,000)" else "Cost Spent (e.g. ₹2,00,000)"
    val startDateLabel = if (isKn) "ಪ್ರಾರಂಭ ದಿನಾಂಕ (ಉದಾ: 2024-01-15)" else "Starting Date (e.g. 2024-01-15)"
    val expectedCompletionLabel = if (isKn) "ನಿರೀಕ್ಷಿತ ಪೂರ್ಣಗೊಳ್ಳುವ ದಿನಾಂಕ" else "Expected Completion Date"
    val contractorLabel = if (isKn) "ಗುತ್ತಿಗೆದಾರರ ಹೆಸರು" else "Contractor Name"
    val imageUrlLabel = if (isKn) "ಯೋಜನೆಯ ಥಂಬ್‌ನೇಲ್ ಚಿತ್ರದ ಲಿಂಕ್ (URL)" else "Project Thumbnail Image URL"
    val createProjectLabel = if (isKn) "ಯೋಜನೆ ರಚಿಸಿ" else "Create Project"

    val categories = listOf(
        "Roads" to "ರಸ್ತೆಗಳು",
        "Water" to "ನೀರು",
        "Schools" to "ಶಾಲೆಗಳು",
        "Buildings" to "ಕಟ್ಟಡಗಳು"
    )
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    val thumbnailLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val savedUri = FileHelper.saveImageToInternalStorage(context, uri)
            if (savedUri != null) {
                imageUrl = savedUri.toString()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val inputColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0F6B27),
            unfocusedBorderColor = Color(0xFFD0D0D0),
            focusedTextColor = Color(0xFF1B1B1B),
            unfocusedTextColor = Color(0xFF1B1B1B),
            focusedLabelColor = Color(0xFF0F6B27),
            unfocusedLabelColor = Color.Gray
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(titleLabel) },
                modifier = Modifier.fillMaxWidth(),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = titleKn,
                onValueChange = { titleKn = it },
                label = { Text(titleKnLabel) },
                modifier = Modifier.fillMaxWidth(),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                val displayedCategory = if (isKn) {
                    categories.find { it.first == category }?.second ?: category
                } else {
                    category
                }
                OutlinedTextField(
                    value = displayedCategory,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(categoryLabel) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    colors = inputColors
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { pair ->
                        val textOption = if (isKn) pair.second else pair.first
                        DropdownMenuItem(
                            text = { Text(textOption) },
                            onClick = {
                                category = pair.first
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = budget,
                onValueChange = { budget = it },
                label = { Text(budgetLabel) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = spentBudget,
                onValueChange = { spentBudget = it },
                label = { Text(spentBudgetLabel) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = startDate,
                onValueChange = { startDate = it },
                label = { Text(startDateLabel) },
                modifier = Modifier.fillMaxWidth(),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = expectedCompletion,
                onValueChange = { expectedCompletion = it },
                label = { Text(expectedCompletionLabel) },
                modifier = Modifier.fillMaxWidth(),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = contractor,
                onValueChange = { contractor = it },
                label = { Text(contractorLabel) },
                modifier = Modifier.fillMaxWidth(),
                colors = inputColors
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Styled Project Location & Google Maps Picker Button
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isKn) "ಯೋಜನೆಯ ಸ್ಥಳ" else "Project Location",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
                
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().clickable { showMapPicker = true },
                    enabled = false,
                    placeholder = { Text(if (isKn) "ಸ್ಥಳ ಆಯ್ಕೆ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ..." else "Tap to pick location...") },
                    trailingIcon = {
                        IconButton(onClick = { showMapPicker = true }) {
                            Icon(Icons.Default.Map, contentDescription = "Pick on Map", tint = Color(0xFF0F6B27))
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = Color(0xFFD0D0D0),
                        disabledTextColor = Color.Black
                    )
                )
                
                Button(
                    onClick = { showMapPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF0F6B27))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isKn) "ನಕ್ಷೆಯಲ್ಲಿ ನಿಖರವಾದ ಸ್ಥಳವನ್ನು ಗುರುತಿಸಿ" else "Pin Exact Location on Map",
                        color = Color(0xFF0F6B27),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(imageUrlLabel, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            if (imageUrl != "https://images.unsplash.com/photo-1541888081604-0329bfa50c82?auto=format&fit=crop&q=80&w=600") {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            OutlinedButton(
                onClick = { thumbnailLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isKn) "ಗ್ಯಾಲರಿಯಿಂದ ಥಂಬ್‌ನೇಲ್ ಆಯ್ಕೆಮಾಡಿ" else "Pick Thumbnail from Gallery")
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    val newProject = Project(
                        id = UUID.randomUUID().toString(),
                        name = title,
                        nameKn = if (titleKn.isEmpty()) title else titleKn,
                        category = category,
                        location = if (location.isEmpty()) "Grama Panchayat" else location,
                        budget = budget,
                        spentBudget = if (spentBudget.isEmpty()) "₹0" else spentBudget,
                        progressPercent = 0,
                        status = ProjectStatus.ONGOING,
                        startDate = if (startDate.isEmpty()) "Today" else startDate,
                        expectedCompletion = expectedCompletion,
                        description = "Newly added project",
                        contractorId = contractor,
                        imageUrl = if (imageUrl.isEmpty()) "https://images.unsplash.com/photo-1541888081604-0329bfa50c82?auto=format&fit=crop&q=80&w=600" else imageUrl,
                        beforeImages = emptyList(),
                        afterImages = emptyList(),
                        ratings = emptyList(),
                        latitude = latitude,
                        longitude = longitude
                    )
                    viewModel.addProject(newProject)
                    onSubmitSuccess()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && budget.isNotBlank()
            ) {
                Text(createProjectLabel)
            }
        }
    }

    // --- MAP PICKER BOTTOM SHEET ---
    if (showMapPicker) {
        ModalBottomSheet(
            onDismissRequest = { showMapPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = Color.White
        ) {
            val locationHelper = remember { LocationHelper(context) }
            var tempLat by remember { mutableDoubleStateOf(if (latitude != 0.0) latitude else 12.9716) }
            var tempLng by remember { mutableDoubleStateOf(if (longitude != 0.0) longitude else 77.5946) }
            var isDetectingLocation by remember { mutableStateOf(false) }

            LaunchedEffect(isDetectingLocation) {
                if (isDetectingLocation) {
                    val loc = locationHelper.getCurrentLocation()
                    if (loc != null) {
                        tempLat = loc.latitude
                        tempLng = loc.longitude
                    }
                    isDetectingLocation = false
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(if (isKn) "ಸ್ಥಳ ಆಯ್ಕೆಮಾಡಿ" else "Select Location", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(if (isKn) "ಮಾರ್ಕರ್ ಅನ್ನು ಸರಿಯಾದ ಸ್ಥಳಕ್ಕೆ ಎಳೆಯಿರಿ" else "Drag marker to the exact spot", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            latitude = tempLat
                            longitude = tempLng
                            location = locationHelper.getAddressFromLatLng(latitude, longitude)
                            showMapPicker = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isKn) "ದೃಢೀಕರಿಸಿ" else "Confirm")
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().height(400.dp)) {
                    val cameraPositionState = rememberCameraPositionState {
                        position = CameraPosition.fromLatLngZoom(LatLng(tempLat, tempLng), 15f)
                    }
                    val markerState = rememberMarkerState(position = LatLng(tempLat, tempLng))
                    
                    // Update camera when tempLat/tempLng changes (e.g. from GPS)
                    LaunchedEffect(tempLat, tempLng) {
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(tempLat, tempLng), 15f)
                        markerState.position = LatLng(tempLat, tempLng)
                    }

                    // Update temp coordinates whenever marker position changes
                    LaunchedEffect(markerState.position) {
                        tempLat = markerState.position.latitude
                        tempLng = markerState.position.longitude
                    }

                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        onMapClick = { point ->
                            tempLat = point.latitude
                            tempLng = point.longitude
                            markerState.position = point
                        },
                        uiSettings = MapUiSettings(zoomControlsEnabled = false, myLocationButtonEnabled = false)
                    ) {
                        Marker(
                            state = markerState,
                            title = if (isKn) "ಯೋಜನೆಯ ಸ್ಥಳ" else "Project Spot",
                            draggable = true
                        )
                    }
                    
                    SmallFloatingActionButton(
                        onClick = { isDetectingLocation = true },
                        modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                        containerColor = Color.White,
                        contentColor = Color(0xFF0F6B27)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "My Location")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF0F6B27))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isKn) "ಆಯ್ದ ಸ್ಥಾನ" else "Selected Location",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0F6B27)
                            )
                            var currentAddress by remember { mutableStateOf(if (isKn) "ಸ್ಥಳ ಗುರುತಿಸಲಾಗುತ್ತಿದೆ..." else "Fetching address...") }
                            
                            LaunchedEffect(tempLat, tempLng) {
                                currentAddress = locationHelper.getAddressFromLatLng(tempLat, tempLng)
                            }

                            Text(
                                text = currentAddress,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B1B1B)
                            )
                            Text(
                                text = "Lat: ${"%.4f".format(tempLat)}, Lon: ${"%.4f".format(tempLng)}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

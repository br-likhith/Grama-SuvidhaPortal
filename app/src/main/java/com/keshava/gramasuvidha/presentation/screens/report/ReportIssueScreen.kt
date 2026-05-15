package com.keshava.gramasuvidha.presentation.screens.report

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.keshava.gramasuvidha.R
import com.keshava.gramasuvidha.domain.model.Complaint
import com.keshava.gramasuvidha.domain.model.ComplaintSeverity
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel
import com.keshava.gramasuvidha.utils.GenAIHelper
import com.keshava.gramasuvidha.utils.FileHelper
import com.keshava.gramasuvidha.util.LocationHelper
import kotlinx.coroutines.launch
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportIssueScreen(
    projectId: String,
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf(ComplaintSeverity.HIGH) }
    var aiFormattedText by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var category by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var lat by remember { mutableDoubleStateOf(12.5218) }
    var lng by remember { mutableDoubleStateOf(76.8951) }
    var showMapPicker by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    val coroutineScope = rememberCoroutineScope()
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"

    LaunchedEffect(Unit) {
        val loc = locationHelper.getCurrentLocation()
        if (loc != null) {
            lat = loc.latitude
            lng = loc.longitude
            location = "Lat: ${"%.4f".format(lat)}, Lon: ${"%.4f".format(lng)}"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = FileHelper.saveImageToInternalStorage(context, uri)
            if (savedUri != null) {
                photoUri = savedUri
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Grama-Suvidha",
                        color = Color(0xFF0F6B27),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.DarkGray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.DarkGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text(if (isKn) "ಮುಖಪುಟ" else "Home") },
                    selected = false,
                    onClick = onBackClick,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Saved") },
                    label = { Text(if (isKn) "ಉಳಿಸಲಾಗಿದೆ" else "Saved") },
                    selected = false,
                    onClick = {},
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Report, contentDescription = "Reports") },
                    label = { Text(if (isKn) "ವರದಿಗಳು" else "Reports") },
                    selected = true,
                    onClick = {},
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text(if (isKn) "ಸೆಟ್ಟಿಂಗ್‌ಗಳು" else "Settings") },
                    selected = false,
                    onClick = {},
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFFAFAFA))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Header
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = if (isKn) "ಸಮಸ್ಯೆಯನ್ನು ವರದಿ ಮಾಡಿ" else "Report an Issue",
                    color = Color(0xFF0F6B27),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(135.dp)
                        .height(3.dp)
                        .background(Color(0xFF0F6B27), shape = RoundedCornerShape(1.5.dp))
                )
            }

            // Card 1: Grievance Details
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color(0xFF0F6B27),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isKn) "ದೂರು ವಿವರಗಳು" else "Grievance Details",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF1B1B1B)
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF0F0F0))
                    

                    // Issue Title
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isKn) "ಸಮಸ್ಯೆಯ ಶೀರ್ಷಿಕೆ" else "Issue Title",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    text = if (isKn) "ಉದಾಹರಣೆಗೆ, ಮುಖ್ಯ ರಸ್ತೆಯಲ್ಲಿ ಗುಂಡಿ" else "e.g., pothole in main road",
                                    color = Color.LightGray,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF0F6B27),
                                unfocusedBorderColor = Color(0xFFD0D0D0),
                                focusedTextColor = Color(0xFF1B1B1B),
                                unfocusedTextColor = Color(0xFF1B1B1B)
                            )
                        )
                    }

                    // Description with AI support
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isKn) "ವಿವರವಾದ ವಿವರಣೆ" else "Detailed Description",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                            
                            Surface(
                                onClick = {
                                    if (title.isNotBlank() && description.isNotBlank()) {
                                        isGenerating = true
                                        coroutineScope.launch {
                                            aiFormattedText = GenAIHelper.generateComplaintText(title, description, currentLanguage)
                                            isGenerating = false
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFE8F5E9),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Color(0xFF0F6B27))
                                    } else {
                                        Text(
                                            text = "✨ " + (if (isKn) "AI ಮೂಲಕ ಸುಧಾರಿಸಿ" else "Enhance with AI"),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F6B27)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = {
                                Text(
                                    text = if (isKn) "ಸಮಸ್ಯೆಯನ್ನು ವಿವರವಾಗಿ ವಿವರಿಸಿ..." else "Describe the problem in detail...",
                                    color = Color.LightGray,
                                    fontSize = 13.sp
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF0F6B27),
                                unfocusedBorderColor = Color(0xFFD0D0D0),
                                focusedTextColor = Color(0xFF1B1B1B),
                                unfocusedTextColor = Color(0xFF1B1B1B)
                            )
                        )

                        if (aiFormattedText.isNotBlank()) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(if (isKn) "AI ಸುಧಾರಿತ ವರದಿ:" else "AI Enhanced Report:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(aiFormattedText, fontSize = 12.sp)
                                    TextButton(onClick = { description = aiFormattedText; aiFormattedText = "" }, modifier = Modifier.align(Alignment.End)) {
                                        Text(if (isKn) "ಬಳಸಿ" else "Use this", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Location Selection UI
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isKn) "ಸ್ಥಳ ಆಯ್ಕೆಮಾಡಿ" else "Select Location",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                        
                        OutlinedTextField(
                            value = address.ifEmpty { location },
                            onValueChange = { address = it },
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth().clickable { showMapPicker = true },
                            enabled = false, // Use clickable instead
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
                        
                        // Map Preview Button
                        Button(
                            onClick = { showMapPicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF0F6B27))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isKn) "ನಕ್ಷೆಯಲ್ಲಿ ನಿಖರವಾದ ಸ್ಥಳವನ್ನು ಗುರುತಿಸಿ" else "Pin Exact Location on Map", color = Color(0xFF0F6B27), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Card 2: Severity Level
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (isKn) "ಗಂಭೀರತೆಯ ಮಟ್ಟ" else "Severity Level", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.DarkGray)
                    
                    val levels = listOf(
                        Pair(ComplaintSeverity.LOW, if (isKn) "ಕಡಿಮೆ" else "Low"),
                        Pair(ComplaintSeverity.MEDIUM, if (isKn) "ಮಧ್ಯಮ" else "Medium"),
                        Pair(ComplaintSeverity.HIGH, if (isKn) "ಹೆಚ್ಚು" else "High"),
                        Pair(ComplaintSeverity.CRITICAL, if (isKn) "ನಿರ್ಣಾಯಕ" else "Critical")
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        levels.forEach { (lvl, label) ->
                            val isSelected = severity == lvl
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF0F6B27) else Color(0xFFF5F5F5))
                                    .clickable { severity = lvl },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSelected) Color.White else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Card 3: Photo Upload
            Card(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().clickable { galleryLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(model = photoUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color(0xFF0F6B27), modifier = Modifier.size(32.dp))
                            Text(if (isKn) "ಫೋಟೋ ಸೇರಿಸಿ" else "Add Photo", color = Color(0xFF0F6B27), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Submit Button
            Button(
                onClick = {
                    val complaint = Complaint(
                        userId = "citizen_001",
                        projectId = projectId,
                        title = title,
                        category = "General",
                        description = description,
                        aiFormattedText = aiFormattedText.ifEmpty { description },
                        photoUri = photoUri?.toString() ?: "",
                        location = location,
                        address = address,
                        severity = severity,
                        latitude = lat,
                        longitude = lng
                    )
                    viewModel.submitComplaint(complaint)
                    onSubmitSuccess()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                shape = RoundedCornerShape(12.dp),
                enabled = title.isNotEmpty()
            ) {
                Text(if (isKn) "ದೂರು ಸಲ್ಲಿಸಿ ▻" else "Submit Complaint ▻", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
            
            Text(
                text = if (isKn) "ಸಲ್ಲಿಸುವ ಮೂಲಕ, ನೀವು ಸಾರ್ವಜನಿಕ ಸೇವಾ ನಿಯಮಗಳಿಗೆ ಒಪ್ಪುತ್ತೀರಿ." else "By submitting, you agree to public service terms.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 10.sp,
                color = Color.Gray
            )
        }

        // --- MAP PICKER BOTTOM SHEET ---
        if (showMapPicker) {
            ModalBottomSheet(
                onDismissRequest = { showMapPicker = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                dragHandle = { BottomSheetDefaults.DragHandle() },
                containerColor = Color.White
            ) {
                var tempLat by remember { mutableDoubleStateOf(lat) }
                var tempLng by remember { mutableDoubleStateOf(lng) }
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
                                lat = tempLat
                                lng = tempLng
                                location = "Lat: ${"%.4f".format(lat)}, Lon: ${"%.4f".format(lng)}"
                                lat = tempLat
                                lng = tempLng
                                location = "Lat: ${"%.4f".format(lat)}, Lon: ${"%.4f".format(lng)}"
                                // Use real Geocoder for exact location name
                                address = locationHelper.getAddressFromLatLng(lat, lng)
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
                                title = if (isKn) "ಸಮಸ್ಯೆಯ ಸ್ಥಳ" else "Issue Spot",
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
}

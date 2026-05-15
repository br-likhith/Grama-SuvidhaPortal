package com.keshava.gramasuvidha.presentation.screens.admin

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.keshava.gramasuvidha.R
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.presentation.screens.dashboard.StatusBadge
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel
import com.keshava.gramasuvidha.utils.FileHelper
import com.keshava.gramasuvidha.util.LocationHelper
import kotlinx.coroutines.flow.StateFlow
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProjectDetailScreen(
    projectId: String,
    onBackClick: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val projectState by (viewModel.selectedProject as StateFlow<Resource<Project>>).collectAsState()
    
    LaunchedEffect(projectId) {
        viewModel.getProjectById(projectId)
    }
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"
    val context = LocalContext.current
    var isEditing by remember(projectId) { mutableStateOf(false) }
    
    // Hoisted State for Map Picking & Editing
    var editLocation by remember(projectId) { mutableStateOf("") }
    var editLatitude by remember(projectId) { mutableDoubleStateOf(0.0) }
    var editLongitude by remember(projectId) { mutableDoubleStateOf(0.0) }
    var showMapPicker by remember { mutableStateOf(false) }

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
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.DarkGray
                        )
                    }
                },
                actions = {
                    if (projectState is Resource.Success<*>) {
                        IconButton(onClick = { isEditing = !isEditing }) {
                            Icon(
                                imageVector = if (isEditing) Icons.Default.Close else Icons.Default.Edit,
                                contentDescription = "Edit Project",
                                tint = Color.DarkGray
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        when (val result = projectState) {
            is Resource.Loading<*> -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF0F6B27))
                }
            }
            is Resource.Success<*> -> {
                val project = result.data as? Project
                if (project != null) {
                    val beforeGalleryLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.GetContent()
                    ) { uri ->
                        if (uri != null) {
                            val savedUri = FileHelper.saveImageToInternalStorage(context, uri)
                            if (savedUri != null) {
                                val currentBefore = project.beforeImages.toMutableList()
                                currentBefore.add(savedUri.toString())
                                viewModel.addProject(project.copy(beforeImages = currentBefore))
                                Toast.makeText(context, "Before photo uploaded successfully!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    val galleryLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.GetContent()
                    ) { uri ->
                        if (uri != null) {
                            val savedUri = FileHelper.saveImageToInternalStorage(context, uri)
                            if (savedUri != null) {
                                val currentAfter = project.afterImages.toMutableList()
                                currentAfter.add(savedUri.toString())
                                viewModel.addProject(project.copy(afterImages = currentAfter))
                                Toast.makeText(context, "Progress photo uploaded successfully!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    LaunchedEffect(project.id) {
                        editLocation = project.location
                        editLatitude = project.latitude
                        editLongitude = project.longitude
                    }

                    if (isEditing) {
                        var editName by remember(project) { mutableStateOf(project.name) }
                        var editNameKn by remember(project) { mutableStateOf(project.nameKn) }
                        var editCategory by remember(project) { mutableStateOf(project.category) }
                        var editBudget by remember(project) { mutableStateOf(project.budget) }
                        var editSpentBudget by remember(project) { mutableStateOf(project.spentBudget) }
                        var editStartDate by remember(project) { mutableStateOf(project.startDate) }
                        var editExpectedCompletion by remember(project) { mutableStateOf(project.expectedCompletion) }
                        var editContractor by remember(project) { mutableStateOf(project.contractorId) }
                        var editImageUrl by remember(project) { mutableStateOf(project.imageUrl) }
                        
                        val thumbnailLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.GetContent()
                        ) { uri ->
                            if (uri != null) {
                                val savedUri = FileHelper.saveImageToInternalStorage(context, uri)
                                if (savedUri != null) {
                                    editImageUrl = savedUri.toString()
                                }
                            }
                        }
                        
                        var categoryExpanded by remember { mutableStateOf(false) }
                        val categories = listOf(
                            "Roads" to "ರಸ್ತೆಗಳು",
                            "Water" to "ನೀರು",
                            "Schools" to "ಶಾಲೆಗಳು",
                            "Buildings" to "ಕಟ್ಟಡಗಳು"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFAFAFA), Color(0xFFF2F6F3))
                                    )
                                )
                                .padding(padding)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column {
                                Text(
                                    text = if (isKn) "ಯೋಜನೆಯ ವಿವರಗಳನ್ನು ತಿದ್ದಿ" else "Edit Project Details",
                                    color = Color(0xFF0F6B27),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(3.dp)
                                        .background(Color(0xFF0F6B27), shape = RoundedCornerShape(1.5.dp))
                                )
                            }
                            
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                val inputColors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF0F6B27),
                                    unfocusedBorderColor = Color(0xFFD0D0D0),
                                    focusedTextColor = Color(0xFF1B1B1B),
                                    unfocusedTextColor = Color(0xFF1B1B1B),
                                    focusedLabelColor = Color(0xFF0F6B27),
                                    unfocusedLabelColor = Color.Gray
                                )
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedTextField(
                                        value = editName,
                                        onValueChange = { editName = it },
                                        label = { Text(if (isKn) "ಯೋಜನೆಯ ಶೀರ್ಷಿಕೆ (ಇಂಗ್ಲಿಷ್)" else "Project Title (English)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    OutlinedTextField(
                                        value = editNameKn,
                                        onValueChange = { editNameKn = it },
                                        label = { Text(if (isKn) "ಯೋಜನೆಯ ಶೀರ್ಷಿಕೆ (ಕನ್ನಡ)" else "Project Title (Kannada)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    
                                    ExposedDropdownMenuBox(
                                        expanded = categoryExpanded,
                                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                                    ) {
                                        val displayedCategory = if (isKn) {
                                            categories.find { it.first == editCategory }?.second ?: editCategory
                                        } else {
                                            editCategory
                                        }
                                        OutlinedTextField(
                                            value = displayedCategory,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(if (isKn) "ವರ್ಗ" else "Category") },
                                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                                            colors = inputColors
                                        )
                                        ExposedDropdownMenu(
                                            expanded = categoryExpanded,
                                            onDismissRequest = { categoryExpanded = false }
                                        ) {
                                            categories.forEach { pair ->
                                                val textOption = if (isKn) pair.second else pair.first
                                                DropdownMenuItem(
                                                    text = { Text(textOption) },
                                                    onClick = {
                                                        editCategory = pair.first
                                                        categoryExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    
                                    OutlinedTextField(
                                        value = editBudget,
                                        onValueChange = { editBudget = it },
                                        label = { Text(if (isKn) "ಒಟ್ಟು ಬಜೆಟ್" else "Total Budget") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    OutlinedTextField(
                                        value = editSpentBudget,
                                        onValueChange = { editSpentBudget = it },
                                        label = { Text(if (isKn) "ಖರ್ಚಾದ ಮೊತ್ತ" else "Cost Spent") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    OutlinedTextField(
                                        value = editStartDate,
                                        onValueChange = { editStartDate = it },
                                        label = { Text(if (isKn) "ಪ್ರಾರಂಭ ದಿನಾಂಕ" else "Starting Date") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    OutlinedTextField(
                                        value = editExpectedCompletion,
                                        onValueChange = { editExpectedCompletion = it },
                                        label = { Text(if (isKn) "ನಿರೀಕ್ಷಿತ ಪೂರ್ಣಗೊಳ್ಳುವ ದಿನಾಂಕ" else "Expected Completion Date") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    OutlinedTextField(
                                        value = editContractor,
                                        onValueChange = { editContractor = it },
                                        label = { Text(if (isKn) "ಗುತ್ತಿಗೆದಾರರ ಹೆಸರು" else "Contractor Name") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = inputColors
                                    )
                                    
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (isKn) "ಯೋಜನೆಯ ಸ್ಥಳ" else "Project Location",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.DarkGray
                                        )
                                        
                                        OutlinedTextField(
                                            value = editLocation,
                                            onValueChange = { editLocation = it },
                                            readOnly = true,
                                            modifier = Modifier.fillMaxWidth().clickable { showMapPicker = true },
                                            enabled = true,
                                            placeholder = { Text(if (isKn) "ಸ್ಥಳ ಆಯ್ಕೆ ಮಾಡಲು ಟ್ಯಾಪ್ ಮಾಡಿ..." else "Tap to pick location...") },
                                            trailingIcon = {
                                                IconButton(onClick = { showMapPicker = true }) {
                                                    Icon(Icons.Default.Map, contentDescription = "Pick on Map", tint = Color(0xFF0F6B27))
                                                }
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF0F6B27),
                                                unfocusedBorderColor = Color(0xFFD0D0D0),
                                                cursorColor = Color.Transparent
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
                                }
                            }
                            
                            Card(
                                modifier = Modifier.fillMaxWidth().shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = if (isKn) "ಯೋಜನೆಯ ಥಂಬ್‌ನೇಲ್ ಚಿತ್ರ" else "Project Thumbnail Image", 
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.DarkGray
                                    )
                                    
                                    AsyncImage(
                                        model = editImageUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(width = 1.dp, color = Color(0xFFE0E0E0), shape = RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    
                                    OutlinedButton(
                                        onClick = { thumbnailLauncher.launch("image/*") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(if (isKn) "ಗ್ಯಾಲರಿಯಿಂದ ಥಂಬ್‌ನೇಲ್ ಆಯ್ಕೆಮಾಡಿ" else "Pick Thumbnail from Gallery")
                                    }
                                }
                            }
                            
                            Button(
                                onClick = {
                                    val updatedProject = project.copy(
                                        name = editName,
                                        nameKn = editNameKn,
                                        category = editCategory,
                                        budget = editBudget,
                                        spentBudget = editSpentBudget,
                                        startDate = editStartDate,
                                        expectedCompletion = editExpectedCompletion,
                                        contractorId = editContractor,
                                        imageUrl = editImageUrl,
                                        location = editLocation,
                                        latitude = editLatitude,
                                        longitude = editLongitude
                                    )
                                    viewModel.addProject(updatedProject)
                                    Toast.makeText(context, if (isKn) "ಬದಲಾವಣೆಗಳನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಉಳಿಸಲಾಗಿದೆ!" else "Changes saved successfully!", Toast.LENGTH_SHORT).show()
                                    isEditing = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                enabled = editName.isNotBlank() && editBudget.isNotBlank()
                            ) {
                                Text(if (isKn) "ಬದಲಾವಣೆಗಳನ್ನು ಉಳಿಸಿ" else "Save Changes", fontWeight = FontWeight.Bold)
                            }
                            
                            OutlinedButton(
                                onClick = { isEditing = false },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (isKn) "ರದ್ದುಗೊಳಿಸಿ" else "Cancel")
                            }
                        }
                    } else {
                        var progress by remember { mutableStateOf(project.progressPercent.toFloat()) }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFAFAFA), Color(0xFFF2F6F3))
                                    )
                                )
                                .padding(padding)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                                    .shadow(elevation = 2.dp)
                            ) {
                                AsyncImage(
                                    model = project.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                            )
                                        )
                                )
                                
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(16.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF0F6B27).copy(alpha = 0.85f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = project.category,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isKn) project.nameKn else project.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1B1B1B),
                                            lineHeight = 28.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (isKn) "ಯೋಜನೆ ಐಡಿ: " else "Project ID: ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                            Text(
                                                text = project.id,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }
                                    Box(modifier = Modifier.padding(start = 8.dp)) {
                                        StatusBadge(status = project.status)
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = if (isKn) "ಯೋಜನೆಯ ಪ್ರಗತಿಯನ್ನು ನವೀಕರಿಸಿ" else "Update Project Progress", 
                                            fontWeight = FontWeight.ExtraBold, 
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F6B27)
                                        )
                                        Divider(color = Color(0xFFF5F5F5))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (isKn) "ಪ್ರಸ್ತುತ ಪ್ರಗತಿ" else "Current Progress",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color.Gray
                                            )
                                            Text(
                                                text = "${progress.toInt()}%",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp,
                                                color = Color(0xFF0F6B27)
                                            )
                                        }

                                        Slider(
                                            value = progress,
                                            onValueChange = { progress = it },
                                            valueRange = 0f..100f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color(0xFF0F6B27),
                                                activeTrackColor = Color(0xFF0F6B27),
                                                inactiveTrackColor = Color(0xFFE8F5E9)
                                            )
                                        )

                                        Button(
                                            onClick = { 
                                                viewModel.updateProjectProgress(project.id, progress.toInt())
                                                Toast.makeText(context, "Progress updated to ${progress.toInt()}% successfully!", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(if (isKn) "ಪ್ರಗತಿ ಉಳಿಸಿ" else "Save Progress", fontWeight = FontWeight.Bold)
                                        }
                                        
                                        if (progress >= 100f) {
                                            Button(
                                                onClick = {
                                                    viewModel.deleteProject(project.id)
                                                    Toast.makeText(context, "Project deleted successfully!", Toast.LENGTH_SHORT).show()
                                                    onBackClick()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(if (isKn) "ಯೋಜನೆಯನ್ನು ಅಳಿಸಿ" else "Delete Project", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            text = if (isKn) "ಹಣಕಾಸು ಮತ್ತು ಯೋಜನಾ ಮೆಟ್ರಿಕ್ಸ್" else "Financial & Timing Metrics",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF1B1B1B)
                                        )
                                        Divider(color = Color(0xFFF5F5F5))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("💰", fontSize = 14.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isKn) "ಒಟ್ಟು ಬಜೆಟ್" else "Total Budget",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Text(
                                                    text = project.budget,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.sp,
                                                    color = Color(0xFF0F6B27)
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("💸", fontSize = 14.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isKn) "ಖರ್ಚು ಮಾಡಿದ ಮೊತ್ತ" else "Spent Budget",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Text(
                                                    text = project.spentBudget,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 15.sp,
                                                    color = Color(0xFFC62828)
                                                )
                                            }
                                        }

                                        Divider(color = Color(0xFFF5F5F5))

                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("📅", fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isKn) "ಪ್ರಾರಂಭ ದಿನಾಂಕ" else "Start Date",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Text(
                                                    text = project.startDate,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = Color.DarkGray
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("⏳", fontSize = 13.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isKn) "ಅಂದಾಜು ಮುಕ್ತಾಯ" else "Expected End",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                                Text(
                                                    text = project.expectedCompletion,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp,
                                                    color = Color.DarkGray
                                                )
                                            }
                                        }

                                        Divider(color = Color(0xFFF5F5F5))

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("🏗️", fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isKn) "ಗುತ್ತಿಗೆದಾರರು" else "Contractor Assignment",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                            Text(
                                                text = project.contractorId,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = Color.DarkGray
                                            )
                                        }

                                        val avgRating = if (project.ratings.isNotEmpty()) project.ratings.average() else 0.0
                                        val totalRatings = project.ratings.size
                                        
                                        Divider(color = Color(0xFFF5F5F5))

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (isKn) "ನಾಗರಿಕರ ರೇಟಿಂಗ್: " else "Citizen Star Rating: ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                            if (totalRatings > 0) {
                                                Text(
                                                    text = String.format("%.1f", avgRating),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFFFFC107),
                                                    fontSize = 14.sp
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFC107),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isKn) "($totalRatings ರೇಟಿಂಗ್‌ಗಳು)" else "($totalRatings ratings)",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray
                                                )
                                            } else {
                                                Text(
                                                    text = if (isKn) "ಇನ್ನೂ ರೇಟಿಂಗ್ ಇಲ್ಲ" else "No ratings submitted yet",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = if (isKn) "ಯೋಜನೆಯ ಸ್ಥಳ ಮತ್ತು ನಕ್ಷೆ" else "Location Radar & Map",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF1B1B1B)
                                        )

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("📍", fontSize = 18.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = project.location,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF374151)
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFE5F2E7))
                                        ) {
                                            Box(modifier = Modifier.fillMaxWidth().height(15.dp).align(Alignment.Center).background(Color.White))
                                            Box(modifier = Modifier.width(15.dp).fillMaxHeight().align(Alignment.Center).background(Color.White))
                                            Box(modifier = Modifier.fillMaxWidth().height(10.dp).align(Alignment.TopCenter).offset(y = 40.dp).background(Color(0xFFFFF9C4)))

                                            Box(
                                                modifier = Modifier
                                                    .size(60.dp)
                                                    .align(Alignment.TopStart)
                                                    .offset(x = 20.dp, y = 15.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFBBDEFB))
                                            )

                                            val infinitePulse = rememberInfiniteTransition(label = "pulse")
                                            val pulseScale by infinitePulse.animateFloat(
                                                initialValue = 0.5f,
                                                targetValue = 2.0f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(2000, easing = FastOutSlowInEasing),
                                                    repeatMode = RepeatMode.Restart
                                                ),
                                                label = "scale"
                                            )
                                            val pulseAlpha by infinitePulse.animateFloat(
                                                initialValue = 0.6f,
                                                targetValue = 0.0f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(2000, easing = FastOutSlowInEasing),
                                                    repeatMode = RepeatMode.Restart
                                                ),
                                                label = "alpha"
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .align(Alignment.Center)
                                                    .graphicsLayer(
                                                        scaleX = pulseScale,
                                                        scaleY = pulseScale,
                                                        alpha = pulseAlpha
                                                    )
                                                    .border(
                                                        width = 3.dp,
                                                        color = Color(0xFF0F6B27),
                                                        shape = androidx.compose.foundation.shape.CircleShape
                                                    )
                                            )

                                            Text(
                                                text = "📍",
                                                fontSize = 32.sp,
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .offset(y = (-8).dp)
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                val gmmIntentUri = android.net.Uri.parse("geo:0,0?q=" + android.net.Uri.encode(project.location))
                                                val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                                                mapIntent.setPackage("com.google.android.apps.maps")
                                                try {
                                                    context.startActivity(mapIntent)
                                                } catch (e: Exception) {
                                                    val webIntent = android.content.Intent(
                                                        android.content.Intent.ACTION_VIEW,
                                                        android.net.Uri.parse("https://www.google.com/maps/search/?api=1&query=" + android.net.Uri.encode(project.location))
                                                    )
                                                    context.startActivity(webIntent)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("🗺️", fontSize = 16.sp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isKn) "ಗೂಗಲ್ ಮ್ಯಾಪ್ಸ್‌ನಲ್ಲಿ ನೋಡಿ" else "Open in Google Maps",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.before_images),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color.DarkGray
                                        )

                                        if (project.beforeImages.isNotEmpty()) {
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                items(project.beforeImages) { img ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(110.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                    ) {
                                                        AsyncImage(
                                                            model = img,
                                                            contentDescription = null,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                        
                                                        Column(
                                                            modifier = Modifier
                                                                .align(Alignment.BottomStart)
                                                                .fillMaxWidth()
                                                                .background(Color.Black.copy(alpha = 0.6f))
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = "📍 ${"%.4f".format(project.latitude)}, ${"%.4f".format(project.longitude)}",
                                                                color = Color.White,
                                                                fontSize = 7.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1
                                                            )
                                                            Text(
                                                                text = java.text.SimpleDateFormat("dd/MM/yy HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                                                                color = Color.White.copy(alpha = 0.9f),
                                                                fontSize = 6.sp,
                                                                maxLines = 1
                                                            )
                                                        }

                                                        IconButton(
                                                            onClick = {
                                                                val currentImages = project.beforeImages.toMutableList()
                                                                currentImages.remove(img)
                                                                viewModel.addProject(project.copy(beforeImages = currentImages))
                                                                Toast.makeText(context, "Photo removed successfully", Toast.LENGTH_SHORT).show()
                                                            },
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(2.dp)
                                                                .size(20.dp)
                                                                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Close,
                                                                contentDescription = "Remove photo",
                                                                modifier = Modifier.size(12.dp),
                                                                tint = Color(0xFFC62828)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = if (isKn) "ಯಾವುದೇ ಚಿತ್ರಗಳಿಲ್ಲ." else "No before progress photos yet.",
                                                color = Color.LightGray,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        OutlinedButton(
                                            onClick = { beforeGalleryLauncher.launch("image/*") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0F6B27))
                                        ) {
                                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isKn) "ಪ್ರಗತಿ ಪೂರ್ವ ಚಿತ್ರ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ" else "Upload 'Before' Photo",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isKn) "ಪ್ರಸ್ತುತ ಪ್ರಗತಿ ಚಿತ್ರಗಳು" else "Live Progress Photos",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color.DarkGray
                                        )

                                        if (project.afterImages.isNotEmpty()) {
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                items(project.afterImages) { img ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(110.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                    ) {
                                                        AsyncImage(
                                                            model = img,
                                                            contentDescription = null,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                        
                                                        Column(
                                                            modifier = Modifier
                                                                .align(Alignment.BottomStart)
                                                                .fillMaxWidth()
                                                                .background(Color.Black.copy(alpha = 0.6f))
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        ) {
                                                            Text(
                                                                text = "📍 ${"%.4f".format(project.latitude)}, ${"%.4f".format(project.longitude)}",
                                                                color = Color.White,
                                                                fontSize = 7.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1
                                                            )
                                                            Text(
                                                                text = java.text.SimpleDateFormat("dd/MM/yy HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                                                                color = Color.White.copy(alpha = 0.9f),
                                                                fontSize = 6.sp,
                                                                maxLines = 1
                                                            )
                                                        }

                                                        IconButton(
                                                            onClick = {
                                                                val currentImages = project.afterImages.toMutableList()
                                                                currentImages.remove(img)
                                                                viewModel.addProject(project.copy(afterImages = currentImages))
                                                                Toast.makeText(context, "Photo removed successfully", Toast.LENGTH_SHORT).show()
                                                            },
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(2.dp)
                                                                .size(20.dp)
                                                                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Close,
                                                                contentDescription = "Remove photo",
                                                                modifier = Modifier.size(12.dp),
                                                                tint = Color(0xFFC62828)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = if (isKn) "ಯಾವುದೇ ಚಿತ್ರಗಳಿಲ್ಲ." else "No live progress photos uploaded yet.",
                                                color = Color.LightGray,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        OutlinedButton(
                                            onClick = { galleryLauncher.launch("image/*") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0F6B27))
                                        ) {
                                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isKn) "ಪ್ರಸ್ತುತ ಚಿತ್ರ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ" else "Upload Progress Photo",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }
            is Resource.Error<*> -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.error_loading_project),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showMapPicker) {
            ModalBottomSheet(
                onDismissRequest = { showMapPicker = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                dragHandle = { BottomSheetDefaults.DragHandle() },
                containerColor = Color.White
            ) {
                val locationHelper = remember { LocationHelper(context) }
                var tempLat by remember { mutableDoubleStateOf(if (editLatitude != 0.0) editLatitude else 12.9716) }
                var tempLng by remember { mutableDoubleStateOf(if (editLongitude != 0.0) editLongitude else 77.5946) }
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
                                editLatitude = tempLat
                                editLongitude = tempLng
                                editLocation = locationHelper.getAddressFromLatLng(editLatitude, editLongitude)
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
                        
                        LaunchedEffect(tempLat, tempLng) {
                            cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(tempLat, tempLng), 15f)
                            markerState.position = LatLng(tempLat, tempLng)
                        }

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
}

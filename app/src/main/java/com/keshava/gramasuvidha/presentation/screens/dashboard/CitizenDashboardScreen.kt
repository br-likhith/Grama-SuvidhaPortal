package com.keshava.gramasuvidha.presentation.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import com.keshava.gramasuvidha.R
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.ProjectStatus
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.presentation.theme.StatusGreen
import com.keshava.gramasuvidha.presentation.theme.StatusRed
import com.keshava.gramasuvidha.presentation.theme.StatusYellow
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenDashboardScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToReportIssue: () -> Unit,
    onNavigateToSaved: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToGeoTrack: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val projectsState by viewModel.projects.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val currentLanguage = LocalConfiguration.current.locales[0].language

    val categories = listOf(
        stringResource(id = R.string.all),
        stringResource(id = R.string.roads),
        stringResource(id = R.string.water),
        stringResource(id = R.string.schools),
        stringResource(id = R.string.buildings)
    )

    var showInteractiveProjectsMap by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val isKn = LocalConfiguration.current.locales[0].language == "kn"
                    Text(
                        text = if (isKn) "ಗ್ರಾಮ-ಸುವಿಧಾ" else "Grama-Suvidha",
                        color = Color(0xFF0F6B27),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* Open drawer */ }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color(0xFF0F6B27)
                        )
                    }
                },
                actions = {
                    val unreadCount by viewModel.unreadNotificationsCount.collectAsState()
                    
                    IconButton(onClick = onNavigateToNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = Color(0xFF0F6B27)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF0F6B27)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToReportIssue,
                containerColor = Color(0xFF0F6B27),
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("+", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text(if (currentLanguage == "kn") "ಮುಖಪುಟ" else "Home") },
                    selected = true,
                    onClick = {
                        viewModel.setCategory("All")
                        viewModel.searchProjects("")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Saved") },
                    label = { Text(if (currentLanguage == "kn") "ಉಳಿಸಲಾಗಿದೆ" else "Saved") },
                    selected = false,
                    onClick = onNavigateToSaved
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Report, contentDescription = "Reports") },
                    label = { Text(if (currentLanguage == "kn") "ವರದಿಗಳು" else "Reports") },
                    selected = false,
                    onClick = onNavigateToReportIssue
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text(if (currentLanguage == "kn") "ಸೆಟ್ಟಿಂಗ್‌ಗಳು" else "Settings") },
                    selected = false,
                    onClick = onNavigateToSettings
                )
            }
        }
    ) { padding ->
        val isKn = currentLanguage == "kn"
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val warningPulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "warningPulseAlpha"
        )

        val allString = stringResource(id = R.string.all)
        val roadsString = stringResource(id = R.string.roads)
        val waterString = stringResource(id = R.string.water)
        val schoolsString = stringResource(id = R.string.schools)
        val buildingsString = stringResource(id = R.string.buildings)

        val englishCategory = when (selectedCategory) {
            allString, "All" -> "All"
            roadsString -> "Roads"
            waterString -> "Water"
            schoolsString -> "Schools"
            buildingsString -> "Buildings"
            else -> selectedCategory
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFAFAFA), Color(0xFFF2F6F3))
                    )
                )
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Premium Warning Banner Item
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE3D3)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFD32F2F).copy(alpha = 0.15f * warningPulseAlpha)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("❌", fontSize = 12.sp, modifier = Modifier.scale(warningPulseAlpha))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isKn) {
                                "ನೀವು ಆಫ್ ಲೈನ್ ಮೋಡ್ ವೀಕ್ಷಿಸುತ್ತಿದ್ದೀರಿ. ಕೆಲವು ಯೋಜನೆ ನವೀಕರಣಗಳು ವಿಳಂಬವಾಗಬಹುದು."
                            } else {
                                "You are viewing in offline mode. Some project updates may be delayed."
                            },
                            color = Color(0xFF8A331A),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // 2. High Fidelity Search Field Item with Premium Shadow
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchProjects(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .shadow(elevation = 1.dp, shape = RoundedCornerShape(24.dp)),
                    placeholder = { 
                        Text(
                            text = if (isKn) "ಯೋಜನೆಗಳು ಅಥವಾ ಯೋಜನೆಗಳನ್ನು ಹುಡುಕಿ" else "Search projects or plans",
                            color = Color.Gray,
                            fontSize = 14.sp
                        ) 
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF0F6B27)) },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0F6B27),
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = Color(0xFF1B1B1B),
                        unfocusedTextColor = Color(0xFF1B1B1B)
                    )
                )
            }

            // 3. Dynamic Scrolling Row with Custom Animated Pill-Shape Chips Item
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(categories) { category ->
                        val isSelected = category == selectedCategory || (selectedCategory == "All" && category == allString)
                        
                        val chipBgColor by animateColorAsState(
                            targetValue = if (isSelected) Color(0xFF0F6B27) else Color.White,
                            animationSpec = tween(durationMillis = 250)
                        )
                        val chipTextColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else Color(0xFF555555),
                            animationSpec = tween(durationMillis = 250)
                        )
                        val chipScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 1.0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                        )

                        Box(
                            modifier = Modifier
                                .scale(chipScale)
                                .clip(RoundedCornerShape(20.dp))
                                .background(chipBgColor)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.Transparent else Color(0xFFE0E0E0),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { viewModel.setCategory(category) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = category,
                                color = chipTextColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // 4. Dashboard Header Row matching image Item
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKn) "ಗ್ರಾಮ ಯೋಜನೆಗಳು" else "Village Projects",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Row(
                        modifier = Modifier.clickable { onNavigateToGeoTrack() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🗺️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isKn) "ನಕ್ಷೆ ನೋಡಿ" else "View Map",
                            color = Color(0xFF0F6B27),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // 5. Project cards lists
            when (val result = projectsState) {
                is Resource.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF0F6B27))
                        }
                    }
                }
                is Resource.Success -> {
                    val filteredProjects = result.data?.filter { 
                        val matchesCategory = (englishCategory == "All" || it.category.equals(englishCategory, ignoreCase = true))
                        val matchesSearch = (it.name.contains(searchQuery, ignoreCase = true) || it.nameKn.contains(searchQuery, ignoreCase = true))
                        matchesCategory && matchesSearch
                    } ?: emptyList()

                    if (filteredProjects.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isKn) "ಯಾವುದೇ ಯೋಜನೆಗಳು ಕಂಡುಬಂದಿಲ್ಲ" else "No projects found",
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        items(filteredProjects) { project ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                                ProjectCard(
                                    project = project, 
                                    isKn = isKn,
                                    onClick = { onNavigateToDetail(project.id) },
                                    onBookmarkClick = { isSaved ->
                                        viewModel.toggleBookmark(project.id, isSaved)
                                    }
                                )
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Error: ${result.message}", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (showInteractiveProjectsMap) {
            AlertDialog(
                onDismissRequest = { showInteractiveProjectsMap = false },
                confirmButton = {
                    Button(
                        onClick = { showInteractiveProjectsMap = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27))
                    ) {
                        Text(if (isKn) "ಮುಚ್ಚು" else "Close")
                    }
                },
                title = {
                    Text(
                        text = if (isKn) "ಗ್ರಾಮ ಯೋಜನೆಗಳು ನಕ್ಷೆ" else "Village Projects Map",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                text = {
                    var hoveredProjectName by remember { mutableStateOf("") }
                    var hoveredProjectId by remember { mutableStateOf("") }
                    
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isKn) "ನಿಮ್ಮ ಹತ್ತಿರದ ಗ್ರಾಮಗಳ ಸಕ್ರಿಯ ಯೋಜನೆಗಳ ಸ್ಥಳಗಳು:" else "Active village project locations near you:",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE8F5E9))
                        ) {
                            // Draw stylized rural map background with light lines representing fields/canals
                            Box(modifier = Modifier.fillMaxWidth().height(12.dp).align(Alignment.Center).background(Color.White.copy(alpha = 0.5f)))
                            Box(modifier = Modifier.width(12.dp).fillMaxHeight().align(Alignment.Center).background(Color.White.copy(alpha = 0.5f)))
                            
                            // Beautiful circular scanning animation base
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .align(Alignment.Center)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color(0xFF0F6B27).copy(alpha = 0.1f))
                            )
                            
                            // Display interactive pins representing active projects
                            val projectPins = listOf(
                                Triple("1", "ಮುಖ್ಯ ರಸ್ತೆ ದುರಸ್ತಿ", Alignment.TopStart),
                                Triple("2", "ಹೊಸ ಕುಡಿಯುವ ನೀರಿನ ಟ್ಯಾಂಕ್", Alignment.Center),
                                Triple("3", "ಪ್ರಾಥಮಿಕ ಶಾಲೆ ನವೀಕರಣ", Alignment.BottomEnd),
                                Triple("4", "ಗ್ರಾಮ ಸಮುದಾಯ ಭವನ", Alignment.BottomStart)
                            )
                            
                            projectPins.forEachIndexed { idx, trip ->
                                val offsetMod = when (idx) {
                                    0 -> Modifier.offset(x = 24.dp, y = 30.dp)
                                    1 -> Modifier.offset(x = (-10).dp, y = (-20).dp)
                                    2 -> Modifier.offset(x = (-30).dp, y = (-40).dp)
                                    else -> Modifier.offset(x = 40.dp, y = (-20).dp)
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .align(trip.third)
                                        .then(offsetMod)
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (hoveredProjectId == trip.first) Color(0xFF0F6B27) else Color.White)
                                        .border(width = 1.dp, color = Color.Gray, shape = RoundedCornerShape(18.dp))
                                        .clickable {
                                            hoveredProjectId = trip.first
                                            hoveredProjectName = trip.second
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("📍", fontSize = 16.sp)
                                }
                            }
                            
                            // Core satellite center marker
                            Text(
                                text = "⭐",
                                fontSize = 18.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        if (hoveredProjectName.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5E1A5))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = hoveredProjectName,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF2E7D32)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            showInteractiveProjectsMap = false
                                            onNavigateToDetail(hoveredProjectId)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isKn) "ಯೋಜನೆ ವಿವರಗಳು" else "Go to Project Details",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (isKn) "ಯೋಜನೆಯ ಮಾಹಿತಿಯನ್ನು ನೋಡಲು ನಕ್ಷೆಯಲ್ಲಿರುವ ಪಿನ್ ಗುರುತನ್ನು ಕ್ಲಿಕ್ ಮಾಡಿ." else "Click on any active pin on the map to inspect project details.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun StatusBadge(status: ProjectStatus) {
    val (color, textResId) = when (status) {
        ProjectStatus.COMPLETED -> StatusGreen to R.string.completed
        ProjectStatus.ONGOING -> StatusYellow to R.string.ongoing
        ProjectStatus.DELAYED -> StatusRed to R.string.delayed
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(id = textResId),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

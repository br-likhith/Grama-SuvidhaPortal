package com.keshava.gramasuvidha.presentation.screens.admin

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.keshava.gramasuvidha.R
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.presentation.screens.dashboard.ProjectCard
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToComplaints: () -> Unit,
    onNavigateToAddProject: () -> Unit,
    onNavigateToGeoTrack: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val projectsState by viewModel.projects.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"

    val categories = listOf(
        stringResource(id = R.string.all),
        stringResource(id = R.string.roads),
        stringResource(id = R.string.water),
        stringResource(id = R.string.schools),
        stringResource(id = R.string.buildings)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isKn) "ಅಡ್ಮಿನ್ ಪೋರ್ಟಲ್" else "Admin Portal",
                        color = Color(0xFF0F6B27),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFF0F6B27)
                        )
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
                onClick = onNavigateToAddProject,
                containerColor = Color(0xFF0F6B27),
                contentColor = Color.White,
                shape = RoundedCornerShape(28.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Project", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        },
        bottomBar = {
            NavigationBar {
                val homeLabel = if (isKn) "ಮುಖಪುಟ" else "Home"
                val complaintsLabel = if (isKn) "ದೂರುಗಳು" else "Complaints"
                val settingsLabel = if (isKn) "ಸೆಟ್ಟಿಂಗ್‌ಗಳು" else "Settings"

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text(homeLabel) },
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
                    icon = { Icon(Icons.Default.List, contentDescription = "Complaints") },
                    label = { Text(complaintsLabel) },
                    selected = false,
                    onClick = onNavigateToComplaints,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text(settingsLabel) },
                    selected = false,
                    onClick = onNavigateToSettings,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF0F6B27),
                        selectedTextColor = Color(0xFF0F6B27),
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
            }
        }
    ) { padding ->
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

        // Unified Scroll Container so EVERYTHING scrolls together smoothly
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
            // 1. Premium assigned projects info card header
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isKn) "ನನ್ನ ನಿಯೋಜಿತ ಯೋಜನೆಗಳು" else "My Assigned Projects",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F6B27)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isKn) "ಸಕ್ರಿಯ ಗುತ್ತಿಗೆಗಳ ಪ್ರಗತಿಯನ್ನು ನಿರ್ವಹಿಸಿ ಮತ್ತು ನವೀಕರಿಸಿ." else "Manage and update progress for active contracts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F6B27))
                                .clickable { onNavigateToGeoTrack() }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.List, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isKn) "ಗ್ರಾಮ ಜಿಯೋ-ಟ್ರ್ಯಾಕ್ ನಕ್ಷೆ" else "Village GeoTrack Map",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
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

            // 4. Dynamic Projects list integration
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
                                    onClick = { onNavigateToDetail(project.id) }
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
    }
}

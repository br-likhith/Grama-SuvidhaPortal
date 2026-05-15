package com.keshava.gramasuvidha.presentation.screens.details

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import com.keshava.gramasuvidha.presentation.screens.dashboard.StatusBadge
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel
import com.keshava.gramasuvidha.util.LocationHelper
import android.location.Location as AndroidLocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    projectId: String,
    onBackClick: () -> Unit,
    onReportIssueClick: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val projectState by viewModel.selectedProject.collectAsState()
    
    LaunchedEffect(projectId) {
        viewModel.getProjectById(projectId)
    }
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    var userLocation by remember { mutableStateOf<AndroidLocation?>(null) }
    var distanceText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        userLocation = locationHelper.getCurrentLocation()
    }

    val project = (projectState as? Resource.Success)?.data
    
    LaunchedEffect(userLocation, project) {
        if (userLocation != null && project != null && project.latitude != 0.0) {
            val results = FloatArray(1)
            AndroidLocation.distanceBetween(
                userLocation!!.latitude, userLocation!!.longitude,
                project.latitude, project.longitude,
                results
            )
            val distanceInKm = results[0] / 1000
            distanceText = if (distanceInKm < 1) {
                if (isKn) "${results[0].toInt()} ಮೀಟರ್ ದೂರ" else "${results[0].toInt()}m away"
            } else {
                if (isKn) "%.1f ಕಿ.ಮೀ ದೂರ".format(distanceInKm) else "%.1f km away".format(distanceInKm)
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
                    val topProject = (projectState as? Resource.Success)?.data
                    if (topProject != null) {
                        IconButton(onClick = { viewModel.toggleBookmark(topProject.id, !topProject.isSaved) }) {
                            Icon(
                                imageVector = if (topProject.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (topProject.isSaved) Color(0xFF0F6B27) else Color.DarkGray
                            )
                        }
                    }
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
            is Resource.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF0F6B27))
                }
            }
            is Resource.Success -> {
                val activeProject = result.data
                if (activeProject != null) {
                    // Glide load animation state for linear progress bar
                    var progressAnimationTarget by remember { mutableStateOf(0f) }
                    LaunchedEffect(activeProject.progressPercent) {
                        progressAnimationTarget = activeProject.progressPercent / 100f
                    }
                    val animatedProgress by animateFloatAsState(
                        targetValue = progressAnimationTarget,
                        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                        label = "progress"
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
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Hero Image Banner with Rounded Bottom Edges
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                                .shadow(elevation = 2.dp)
                        ) {
                            AsyncImage(
                                model = activeProject.imageUrl,
                                contentDescription = "Project Cover Image",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Elegant Dark Vignette Overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                        )
                                    )
                            )
                            
                            // Category Tag inside Hero
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F6B27).copy(alpha = 0.85f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = activeProject.category,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Content Padding Container
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // 2. Title and Status Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isKn) activeProject.nameKn else activeProject.name,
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
                                            text = activeProject.id,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                                Box(modifier = Modifier.padding(start = 8.dp)) {
                                    StatusBadge(status = activeProject.status)
                                }
                            }

                            // 3. Premium Glide Loading Progress Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(14.dp)),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isKn) "ಯೋಜನೆಯ ಪ್ರಗತಿ" else "Project Progress",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F6B27)
                                        )
                                        Text(
                                            text = "${activeProject.progressPercent}%",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF0F6B27)
                                        )
                                    }

                                    // Custom Linear Progress bar with horizontal gradient
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color(0xFFE8F5E9))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fraction = animatedProgress)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(Color(0xFF4CAF50), Color(0xFF0F6B27))
                                                    )
                                                )
                                        )
                                    }
                                }
                            }

                            // 4. Premium Project Metrics Details Card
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
                                        text = if (isKn) "ಯೋಜನೆಯ ವಿವರಗಳು" else "Financial & Contractor Metrics",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1B1B1B)
                                    )
                                    HorizontalDivider(color = Color(0xFFF5F5F5))

                                    // Row 1: Budget details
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
                                                text = activeProject.budget,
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
                                                text = activeProject.spentBudget,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                color = Color(0xFFC62828)
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = Color(0xFFF5F5F5))

                                    // Row 2: Timing details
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
                                                text = activeProject.startDate,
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
                                                text = activeProject.expectedCompletion,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = Color(0xFFF5F5F5))

                                    // Contractor Info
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
                                            text = activeProject.contractorId,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }

                            // 5. Beautiful Project Location & Pulsing Radar Map Card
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

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("📍", fontSize = 18.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = activeProject.location,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF374151)
                                            )
                                        }
                                        
                                        if (distanceText.isNotEmpty()) {
                                            Surface(
                                                color = Color(0xFFE8F5E9),
                                                shape = RoundedCornerShape(16.dp)
                                            ) {
                                                Text(
                                                    text = distanceText,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F6B27)
                                                )
                                            }
                                        }
                                    }

                                    // Interactive Pulsing Map Frame
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFFE5F2E7))
                                    ) {
                                        // Coordinate lines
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

                                        // Pulse Ring Animation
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

                                        // Main GPS radar pin marker
                                        Text(
                                            text = "📍",
                                            fontSize = 32.sp,
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .offset(y = (-8).dp)
                                        )
                                    }

                                    // Button to Open Native Maps
                                    val localContext = LocalContext.current
                                    Button(
                                        onClick = {
                                            val locationQuery = if (activeProject.latitude != 0.0) {
                                                "${activeProject.latitude},${activeProject.longitude}(${activeProject.name})"
                                            } else {
                                                activeProject.location
                                            }
                                            val gmmIntentUri = android.net.Uri.parse("geo:0,0?q=" + android.net.Uri.encode(locationQuery))
                                            val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                                            mapIntent.setPackage("com.google.android.apps.maps")
                                            try {
                                                localContext.startActivity(mapIntent)
                                            } catch (e: Exception) {
                                                val webIntent = android.content.Intent(
                                                    android.content.Intent.ACTION_VIEW,
                                                    android.net.Uri.parse("https://www.google.com/maps/search/?api=1&query=" + android.net.Uri.encode(locationQuery))
                                                )
                                                localContext.startActivity(webIntent)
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

                            // 6. Before Images Photo Gallery Roll
                            if (activeProject.beforeImages.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = stringResource(id = R.string.before_images),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF1B1B1B)
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(activeProject.beforeImages) { img ->
                                            AsyncImage(
                                                model = img,
                                                contentDescription = "Project Progress Photo",
                                                modifier = Modifier
                                                    .size(110.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(width = 1.dp, color = Color(0xFFE0E0E0), shape = RoundedCornerShape(12.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }
                            }

                            // 7. Premium Citizen Star Feedback / Rating Selector
                            val feedbackContext = LocalContext.current
                            var rating by remember { mutableStateOf(0) }
                            var isSubmitted by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.citizen_feedback),
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF1B1B1B)
                                    )
                                    
                                    Text(
                                        text = if (isSubmitted) {
                                            if (isKn) "ನಿಮ್ಮ ರೇಟಿಂಗ್‌ಗೆ ಧನ್ಯವಾದಗಳು!" else "Thank you for your rating!"
                                        } else {
                                            stringResource(id = R.string.rate_this_project)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.DarkGray
                                    )

                                    // Rating Stars row
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        for (i in 1..5) {
                                            val isFilled = i <= rating
                                            val starScale by animateFloatAsState(
                                                targetValue = if (isFilled) 1.15f else 1.0f,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                                label = "star_scale"
                                            )

                                            IconButton(
                                                onClick = { if (!isSubmitted) rating = i },
                                                enabled = !isSubmitted,
                                                modifier = Modifier.scale(starScale)
                                            ) {
                                                Icon(
                                                    imageVector = if (isFilled) Icons.Filled.Star else Icons.Filled.StarBorder,
                                                    contentDescription = "Star $i",
                                                    tint = if (isFilled) Color(0xFFFFC107) else Color.LightGray,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (rating > 0 && !isSubmitted) {
                                        Button(
                                            onClick = {
                                                val currentRatings = activeProject.ratings.toMutableList()
                                                currentRatings.add(rating)
                                                viewModel.addProject(activeProject.copy(ratings = currentRatings))
                                                isSubmitted = true
                                                Toast.makeText(
                                                    feedbackContext,
                                                    if (isKn) "ರೇಟಿಂಗ್ ಯಶಸ್ವಿಯಾಗಿ ಸಲ್ಲಿಕೆಯಾಗಿದೆ!" else "Rating submitted successfully!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F6B27)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (isKn) "ರೇಟಿಂಗ್ ಸಲ್ಲಿಸಿ" else "Submit Rating",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    } else if (isSubmitted) {
                                        Text(
                                            text = if (isKn) "ನೀವು ಸಲ್ಲಿಸಿದ ರೇಟಿಂಗ್: $rating ಸ್ಟಾರ್ಸ್" else "You submitted: $rating Stars",
                                            color = Color(0xFF0F6B27),
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }

                            // 8. Bottom Primary Action: ⚠️ Report Issue Action Button
                            Button(
                                onClick = onReportIssueClick,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text("⚠️", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isKn) "ಸಮಸ್ಯೆಯನ್ನು ವರದಿ ಮಾಡಿ" else "Report an Issue / Complaint",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
            is Resource.Error -> {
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
    }
}

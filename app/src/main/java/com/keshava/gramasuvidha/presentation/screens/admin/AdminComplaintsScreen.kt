package com.keshava.gramasuvidha.presentation.screens.admin

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.keshava.gramasuvidha.domain.model.Complaint
import com.keshava.gramasuvidha.domain.model.ComplaintSeverity
import com.keshava.gramasuvidha.presentation.viewmodel.ProjectViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminComplaintsScreen(
    onBackClick: () -> Unit,
    viewModel: ProjectViewModel = hiltViewModel()
) {
    val complaints by viewModel.complaints.collectAsState()
    var zoomedImageUri by remember { mutableStateOf<String?>(null) }
    
    val currentLanguage = LocalConfiguration.current.locales[0].language
    val isKn = currentLanguage == "kn"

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
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFAFAFA), Color(0xFFF2F6F3))
                    )
                )
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Header: Bold Localized Title with Green Underline matching Complaint screen
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = if (isKn) "ಸಾರ್ವಜನಿಕ ದೂರುಗಳು" else "Citizen Complaints",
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
            }

            if (complaints.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isKn) "ಯಾವುದೇ ದೂರುಗಳು ಸಲ್ಲಿಕೆಯಾಗಿಲ್ಲ." else "No complaints submitted yet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                items(complaints) { complaint ->
                    ComplaintCard(
                        complaint = complaint,
                        isKn = isKn,
                        onDeleteClick = { viewModel.deleteComplaint(complaint.id) },
                        onImageClick = { zoomedImageUri = it }
                    )
                }
            }
        }
    }

    zoomedImageUri?.let { uri ->
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
        Dialog(
            onDismissRequest = { zoomedImageUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Full Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .align(Alignment.TopEnd),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { zoomedImageUri = null },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                        
                        IconButton(
                            onClick = { saveImageToGallery(context, uri, coroutineScope) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Save Image",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComplaintCard(
    complaint: Complaint, 
    isKn: Boolean,
    onDeleteClick: () -> Unit,
    onImageClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header Row: Title and Severity Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = Color(0xFF0F6B27),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = complaint.title,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1B1B1B)
                    )
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFD32F2F)
                    )
                }
            }

            Divider(color = Color(0xFFF5F5F5))

            // Project ID & Location row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isKn) "ಯೋಜನೆ ಐಡಿ: " else "Project ID: ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = complaint.projectId,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }

                if (complaint.location.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📍", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = complaint.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF555555)
                        )
                    }
                }
            }

            // Severity badge
            val (badgeBg, badgeText, localizedSev) = when (complaint.severity) {
                ComplaintSeverity.LOW -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), if (isKn) "ಕಡಿಮೆ" else "Low")
                ComplaintSeverity.MEDIUM -> Triple(Color(0xFFFFF9C4), Color(0xFFFBC02D), if (isKn) "ಮಧ್ಯಮ" else "Medium")
                ComplaintSeverity.HIGH -> Triple(Color(0xFFFFECE2), Color(0xFFC84B02), if (isKn) "ಹೆಚ್ಚು" else "High")
                ComplaintSeverity.CRITICAL -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), if (isKn) "ನಿರ್ಣಾಯಕ" else "Critical")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isKn) "ಗಂಭೀರತೆ: " else "Severity: ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = localizedSev,
                        color = badgeText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Description block
            Text(
                text = complaint.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF333333),
                lineHeight = 20.sp
            )

            // Complaint photo
            if (complaint.photoUri.isNotEmpty()) {
                AsyncImage(
                    model = complaint.photoUri,
                    contentDescription = "Complaint Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(width = 1.dp, color = Color(0xFFE0E0E0), shape = RoundedCornerShape(12.dp))
                        .clickable { onImageClick(complaint.photoUri) },
                    contentScale = ContentScale.Crop
                )
            }


        }
    }
}

fun saveImageToGallery(context: Context, imageUri: String, coroutineScope: CoroutineScope) {
    coroutineScope.launch {
        try {
            val bitmap = withContext(Dispatchers.IO) {
                val loader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(imageUri)
                    .allowHardware(false)
                    .build()
                val result = loader.execute(request)
                if (result is SuccessResult) {
                    (result.drawable as? BitmapDrawable)?.bitmap
                } else {
                    null
                }
            }

            if (bitmap != null) {
                val success = withContext(Dispatchers.IO) {
                    val filename = "GramaSuvidha_${System.currentTimeMillis()}.jpg"
                    var outputStream: OutputStream? = null
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val contentValues = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/GramaSuvidha")
                        }
                        val imageUriLocal = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                        if (imageUriLocal != null) {
                            outputStream = context.contentResolver.openOutputStream(imageUriLocal)
                        }
                    } else {
                        val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                        val image = File(imagesDir, filename)
                        outputStream = FileOutputStream(image)
                    }

                    outputStream?.use {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
                        true
                    } ?: false
                }

                if (success) {
                    Toast.makeText(context, "Image saved to Pictures/GramaSuvidha successfully!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Failed to save image.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Could not load image for saving.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}

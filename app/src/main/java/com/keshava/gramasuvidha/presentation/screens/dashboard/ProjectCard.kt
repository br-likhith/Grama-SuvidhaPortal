package com.keshava.gramasuvidha.presentation.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.ProjectStatus

@Composable
fun ProjectCard(
    project: Project, 
    isKn: Boolean,
    onClick: () -> Unit,
    onBookmarkClick: ((Boolean) -> Unit)? = null
) {
    // Press scale interaction source
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "scale"
    )

    // Glowing status pulsing dot
    val infiniteTransition = rememberInfiniteTransition(label = "badge_pulse")
    val statusPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "statusPulseAlpha"
    )

    // Animated progress bar fill
    val animatedProgressPercent by animateFloatAsState(
        targetValue = project.progressPercent / 100f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "progress"
    )

    // Bookmark icon scale animation
    val bookmarkIconScale by animateFloatAsState(
        targetValue = if (project.isSaved) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow),
        label = "bookmark_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(animatedScale)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Elegant Thumbnail image with gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                AsyncImage(
                    model = project.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )
                // Linear dark gradient at the bottom of the image for contrast
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)),
                                startY = 100f
                            )
                        )
                )
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                // Category badge & Status Badge Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge on the left
                    val (catBg, catText, catLabelKn, catLabelEn) = when (project.category.lowercase()) {
                        "roads" -> Quad(Color(0xFFFFECE2), Color(0xFFC84B02), "ರಸ್ತೆಗಳು", "Roads")
                        "water" -> Quad(Color(0xFFE1F5FE), Color(0xFF0288D1), "ನೀರು", "Water")
                        "schools" -> Quad(Color(0xFFE8F5E9), Color(0xFF2E7D32), "ಶಾಲೆಗಳು", "Schools")
                        else -> Quad(Color(0xFFF3E5F5), Color(0xFF7B1FA2), "ಇತರ", "Other")
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(catBg)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isKn) catLabelKn else catLabelEn,
                            color = catText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    // Status Badge on the right with a Pulsing Core Dot Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF5F5F5))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        val statusColor = when (project.status) {
                            ProjectStatus.COMPLETED -> Color(0xFF0F6B27)
                            ProjectStatus.ONGOING -> Color(0xFFFBC02D)
                            ProjectStatus.DELAYED -> Color(0xFFD32F2F)
                        }
                        
                        // Pulse glow ring
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(statusColor.copy(alpha = 0.35f * statusPulseAlpha))
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(statusColor)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(6.dp))
                        
                        Text(
                            text = if (project.status == ProjectStatus.COMPLETED) {
                                if (isKn) "ಪೂರ್ಣಗೊಂಡಿದೆ" else "Completed"
                            } else if (project.status == ProjectStatus.ONGOING) {
                                if (isKn) "ನಡೆಯುತ್ತಿದೆ" else "Ongoing"
                            } else {
                                if (isKn) "ವಿಳಂಬವಾಗಿದೆ" else "Delayed"
                            },
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Bold localized Title
                Text(
                    text = if (isKn) project.nameKn else project.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B1B1B)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Location row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📍", fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = project.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF757575),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                // Progress labels row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKn) "ಯೋಜನೆ ಪ್ರಗತಿ" else "Project Progress",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                    Text(
                        text = "${project.progressPercent}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F6B27)
                    )
                }
                
                Spacer(modifier = Modifier.height(6.dp))
                
                // Custom gradient-colored progress indicator with a premium, sleek track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFEFEFEF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgressPercent)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4CAF50), Color(0xFF0F6B27))
                                )
                            )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Dynamic Premium Action Button and Toggle Bookmark Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0F6B27),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .shadow(elevation = 1.dp, shape = RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = if (isKn) "ವಿವರಗಳನ್ನು ನೋಡಿ" else "View Details",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                    
                    if (onBookmarkClick != null) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (project.isSaved) Color(0xFFE8F5E9) else Color.White)
                                .border(
                                    width = 1.dp, 
                                    color = if (project.isSaved) Color(0xFF0F6B27) else Color(0xFFE0E0E0), 
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onBookmarkClick(!project.isSaved) }
                                .scale(bookmarkIconScale),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (project.isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (project.isSaved) Color(0xFF0F6B27) else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

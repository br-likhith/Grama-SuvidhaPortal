package com.keshava.gramasuvidha.presentation.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keshava.gramasuvidha.R
import com.keshava.gramasuvidha.utils.LanguageManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSelectionScreen(onRoleSelected: (String) -> Unit) {
    val context = LocalContext.current
    val languageManager = remember { LanguageManager(context) }
    val currentLanguage by languageManager.languageFlow.collectAsState(initial = "kn")
    val isKn = currentLanguage == "kn"
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFCFA)) // Premium soft off-white background matching screenshot
            .padding(16.dp)
    ) {
        // 1. Top Bar / Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccountBalance,
                contentDescription = "Panchayat Logo",
                tint = Color(0xFF0F6B27),
                modifier = Modifier.size(38.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Grama-Suvidha",
                    color = Color(0xFF0F6B27),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
                Text(
                    text = "Portal",
                    color = Color(0xFF0F6B27),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            
            // EN/KN Language Toggle Button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFFCCCCCC), RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .clickable {
                        scope.launch {
                            languageManager.setLanguage(if (currentLanguage == "en") "kn" else "en")
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "EN/KN",
                    color = Color(0xFF0F6B27),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Scrollable Area for Content and Cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // 2. Empowering Rural Governance Pill Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF98EE99).copy(alpha = 0.9f))
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Empowering Rural Governance",
                    color = Color(0xFF0F6B27),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Welcome to your Village Portal Header (English)
            Text(
                text = "Welcome to your\nVillage Portal",
                color = Color(0xFF1F2937),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Kannada Welcome Header
            Text(
                text = "ನಿಮ್ಮ ಗ್ರಾಮದ ಪೋರ್ಟಲ್‌ಗೆ\nಸುಸ್ವಾಗತ",
                color = Color(0xFF1E5E2F),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Short Description Paragraph
            Text(
                text = if (isKn) {
                    "ಮುಂದುವರೆಯಲು ದಯವಿಟ್ಟು ನಿಮ್ಮ ಪಾತ್ರವನ್ನು ಆಯ್ಕೆಮಾಡಿ. ಗ್ರಾಮ ಸೇವೆಗಳನ್ನು ಪ್ರವೇಶಿಸಿ, ಅಭಿವೃದ್ಧಿ ಯೋಜನೆಗಳನ್ನು ಮೇಲ್ವಿಚಾರಣೆ ಮಾಡಿ ಮತ್ತು ಪ್ರಗತಿಗೆ ಕೊಡುಗೆ ನೀಡಿ."
                } else {
                    "Please select your role to continue. Access village services, monitor development projects, and contribute to progress."
                },
                color = Color(0xFF6B7280),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Role Selection Cards Section
            
            // --- CITIZEN CARD ---
            Card(
                onClick = { onRoleSelected("CITIZEN") },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Right-side Watermark Icon (faint home)
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = Color(0xFFE5E7EB).copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-10).dp)
                    )

                    // Card Content
                    Column {
                        // Green Gradient Left Icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF81C784), Color(0xFF388E3C))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Citizen",
                            color = Color(0xFF0F6B27),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ನಾಗರಿಕ",
                            color = Color(0xFF4B5563),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Check project progress, report issues, and view village transparency reports.",
                            color = Color(0xFF4B5563),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ಯೋಜನೆಯ ಪ್ರಗತಿಯನ್ನು ಪರಿಶೀಲಿಸಿ ಮತ್ತು ವರದಿ ಮಾಡಿ",
                            color = Color(0xFF6B7280),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Get Started",
                                color = Color(0xFF0F6B27),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF0F6B27),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // --- ADMIN CARD ---
            Card(
                onClick = { onRoleSelected("VENDOR") },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Right-side Watermark Icon (faint building/apartment)
                    Icon(
                        imageVector = Icons.Default.Apartment,
                        contentDescription = null,
                        tint = Color(0xFFE5E7EB).copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-10).dp)
                    )

                    // Card Content
                    Column {
                        // Blue Gradient Left Icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF64B5F6), Color(0xFF1976D2))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Admin",
                            color = Color(0xFF0A51A1),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ನಿರ್ವಾಹಕರು",
                            color = Color(0xFF4B5563),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Manage projects, verify fund disbursements, and coordinate with contractors.",
                            color = Color(0xFF4B5563),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ಯೋಜನೆಗಳನ್ನು ನಿರ್ವಹಿಸಿ ಮತ್ತು ನಿಧಿ ಬಿಡುಗಡೆಯನ್ನು ಪರಿಶೀಲಿಸಿ",
                            color = Color(0xFF6B7280),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Admin Login",
                                color = Color(0xFF0A51A1),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF0A51A1),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

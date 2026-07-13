package com.example

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.NoxService
import com.example.settings.SettingsRepository
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settingsRepo = SettingsRepository(this)
        
        setContent {
            MyApplicationTheme {
                var selectedTabIndex by remember { mutableIntStateOf(0) }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = CyberBackground,
                    bottomBar = {
                        BottomNavBar(selectedTabIndex) { selectedTabIndex = it }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Header()
                        
                        when (selectedTabIndex) {
                            0 -> StartMenu(modifier = Modifier.weight(1f), settingsRepo = settingsRepo)
                            1 -> SettingsMenu(modifier = Modifier.weight(1f), settingsRepo = settingsRepo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                "Cyber System".uppercase(),
                color = NeonCyan.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            Row {
                Text("NOX ", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                Text("INFO", color = NeonCyan, fontSize = 32.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun BottomNavBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(CyberSurface)
            .border(BorderStroke(1.dp, Color(0xFF1E293B)))
            .padding(bottom = 16.dp), // Account for system nav bar
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(
            icon = Icons.Default.PlayArrow,
            label = "MULAI",
            isSelected = selectedIndex == 0,
            onClick = { onSelect(0) }
        )
        NavItem(
            icon = Icons.Default.Settings,
            label = "PENGATURAN",
            isSelected = selectedIndex == 1,
            onClick = { onSelect(1) }
        )
    }
}

@Composable
fun NavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val color = if (isSelected) NeonCyan else Color(0xFF64748B)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp, color = color)
    }
}

@Composable
fun StartMenu(modifier: Modifier = Modifier, settingsRepo: SettingsRepository) {
    val context = LocalContext.current
    var isServiceRunning by remember { mutableStateOf(isServiceRunning(context, NoxService::class.java)) }
    var hasOverlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    LaunchedEffect(Unit) {
        while(true) {
            isServiceRunning = isServiceRunning(context, NoxService::class.java)
            hasOverlay = Settings.canDrawOverlays(context)
            kotlinx.coroutines.delay(1000)
        }
    }

    val batThresh by settingsRepo.batteryThresholdFlow.collectAsState(initial = 15)
    val cpuThresh by settingsRepo.cpuThresholdFlow.collectAsState(initial = 45)
    val storageThresh by settingsRepo.storageThresholdFlow.collectAsState(initial = 90)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // STATUS CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.size(12.dp), contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.size(12.dp).background(if (isServiceRunning) NeonCyan else Color.Red, RoundedCornerShape(6.dp)))
                        }
                        Text(if (isServiceRunning) "SYSTEM ACTIVE" else "SYSTEM INACTIVE", fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Color.White)
                    }
                    Text(
                        if (hasOverlay) "OVERLAY ON" else "OVERLAY OFF",
                        fontSize = 10.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.background(Color(0xFF1E293B), RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 4.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = {
                            if (hasOverlay) {
                                val intent = Intent(context, NoxService::class.java)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    context.startForegroundService(intent)
                                } else {
                                    context.startService(intent)
                                }
                                isServiceRunning = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBackground),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Text("MULAI", fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.sp)
                    }
                    
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(context, NoxService::class.java)
                            context.stopService(intent)
                            isServiceRunning = false
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFCBD5E1)),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Text("BERHENTI", fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp)
                    }
                }
            }
        }

        // MONITORING OVERVIEW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OverviewItem(modifier = Modifier.weight(1f), title = "Battery", value = "$batThresh%", color = NeonCyan, progress = batThresh / 100f)
            OverviewItem(modifier = Modifier.weight(1f), title = "CPU Temp", value = "$cpuThresh°C", color = Color(0xFF34D399), progress = cpuThresh / 100f)
            OverviewItem(modifier = Modifier.weight(1f), title = "Storage", value = "$storageThresh%", color = Color(0xFFFBBF24), progress = storageThresh / 100f)
        }

        // QUICK SETTINGS REMINDER
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("THRESHOLD SETTINGS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 2.sp)
            QuickSettingItem(title = "Low Battery Alert", subtitle = "Trigger Nox Panel at percentage", value = "$batThresh%")
            QuickSettingItem(title = "CPU Critical Heat", subtitle = "Maximum thermal threshold", value = "$cpuThresh°C")
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun OverviewItem(modifier: Modifier = Modifier, title: String, value: String, color: Color, progress: Float) {
    Column(
        modifier = modifier
            .background(CyberSurface.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = color)
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF1E293B), RoundedCornerShape(2.dp))) {
            Box(modifier = Modifier.fillMaxWidth(progress).height(4.dp).background(color, RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
fun QuickSettingItem(title: String, subtitle: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CyberSurface.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF1E293B).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, fontSize = 11.sp, color = Color(0xFF64748B))
        }
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = NeonCyan)
    }
}

@Composable
fun SettingsMenu(modifier: Modifier = Modifier, settingsRepo: SettingsRepository) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val batThresh by settingsRepo.batteryThresholdFlow.collectAsState(initial = 15)
    val cpuThresh by settingsRepo.cpuThresholdFlow.collectAsState(initial = 45)
    val storageThresh by settingsRepo.storageThresholdFlow.collectAsState(initial = 90)
    val panelDuration by settingsRepo.panelDurationFlow.collectAsState(initial = 5)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("IZIN AKSES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 2.sp)
                
                Button(onClick = {
                    if (!Settings.canDrawOverlays(context)) {
                        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        context.startActivity(intent)
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))) { Text("Overlay Permission", color = Color.White) }
                
                Button(onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))) { Text("Notification Permission", color = Color.White) }
                
                Button(onClick = {
                    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !pm.isIgnoringBatteryOptimizations(context.packageName)) {
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))
                        context.startActivity(intent)
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))) { Text("Battery Optimization Ignore", color = Color.White) }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("BATAS PERINGATAN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 2.sp)
                
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Battery", color = Color.White)
                        Text("$batThresh%", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = batThresh.toFloat(),
                        onValueChange = { coroutineScope.launch { settingsRepo.updateBatteryThreshold(it.toInt()) } },
                        valueRange = 5f..50f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )
                }
                
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("CPU Temp", color = Color.White)
                        Text("$cpuThresh°C", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = cpuThresh.toFloat(),
                        onValueChange = { coroutineScope.launch { settingsRepo.updateCpuThreshold(it.toInt()) } },
                        valueRange = 35f..65f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )
                }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Storage", color = Color.White)
                        Text("$storageThresh%", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = storageThresh.toFloat(),
                        onValueChange = { coroutineScope.launch { settingsRepo.updateStorageThreshold(it.toInt()) } },
                        valueRange = 50f..99f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("DURASI PANEL (DETIK)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 2.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf(3, 5, 8, 10).forEach { dur ->
                        FilterChip(
                            selected = panelDuration == dur,
                            onClick = { coroutineScope.launch { settingsRepo.updatePanelDuration(dur) } },
                            label = { Text("$dur s") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = Color(0xFF1E293B),
                                labelColor = Color.White
                            )
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Suppress("DEPRECATION")
fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    for (service in manager.getRunningServices(Int.MAX_VALUE)) {
        if (serviceClass.name == service.service.className) {
            return true
        }
    }
    return false
}


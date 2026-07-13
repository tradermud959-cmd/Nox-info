package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.os.StatFs
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.overlay.MyLifecycleOwner
import com.example.overlay.NoxOverlayUI
import com.example.overlay.OverlayState
import com.example.overlay.PanelData
import com.example.settings.SettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.io.File
import kotlin.math.roundToInt

class NoxService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var composeView: ComposeView
    private lateinit var layoutParams: WindowManager.LayoutParams
    private lateinit var lifecycleOwner: MyLifecycleOwner

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var settings: SettingsRepository

    private var overlayState = mutableStateOf(OverlayState.NORMAL)
    private var panelData = mutableStateOf(PanelData())
    
    private var isPanelActive = false

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        
        createNotificationChannel()
        startForeground(1, NotificationCompat.Builder(this, "nox_channel")
            .setContentTitle("Nox Info Active")
            .setContentText("Monitoring system health")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build())

        setupOverlay()
        startMonitoring()
    }

    private fun setupOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        
        val windowParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 300
        }
        layoutParams = windowParams

        lifecycleOwner = MyLifecycleOwner()
        lifecycleOwner.performRestore(null)
        lifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                val currentState by overlayState
                val currentData by panelData
                NoxOverlayUI(
                    overlayState = currentState,
                    panelData = currentData,
                    onDrag = { dx, dy ->
                        windowParams.x += dx.toInt()
                        windowParams.y += dy.toInt()
                        windowManager.updateViewLayout(this@apply, windowParams)
                    }
                )
            }
        }

        windowManager.addView(composeView, windowParams)
    }

    private fun startMonitoring() {
        serviceScope.launch {
            while (isActive) {
                if (!isPanelActive) {
                    checkThresholds()
                }
                delay(5000)
            }
        }
    }

    private suspend fun checkThresholds() {
        val batThresh = settings.batteryThresholdFlow.first()
        val cpuThresh = settings.cpuThresholdFlow.first()
        val storageThresh = settings.storageThresholdFlow.first()
        val duration = settings.panelDurationFlow.first()

        // 1. Check Battery
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
            registerReceiver(null, ifilter)
        }
        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level != -1 && scale != -1) (level * 100 / scale.toFloat()).toInt() else -1

        if (batteryPct != -1 && batteryPct <= batThresh) {
            triggerPanel(
                OverlayState.BATTERY,
                PanelData("BATTERY", "Battery :\n$batteryPct%", "Segera isi daya perangkat.", duration)
            )
            return // Skip others until this is done
        }

        // 2. Check CPU Temp (or fallback to battery temp)
        var cpuTemp = readCpuTemperature()
        if (cpuTemp <= 0) {
            val batTemp = batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            cpuTemp = batTemp / 10f
        }
        
        if (cpuTemp >= cpuThresh) {
            triggerPanel(
                OverlayState.CPU,
                PanelData("CPU TEMPERATURE", "${cpuTemp.roundToInt()}°C", "Perangkat mulai panas.", duration)
            )
            return
        }

        // 3. Check Storage
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong
        val totalSpace = (totalBlocks * blockSize) / (1024 * 1024 * 1024) // GB
        val freeSpace = (availableBlocks * blockSize) / (1024 * 1024 * 1024)
        val usedSpace = totalSpace - freeSpace
        val usedPct = if (totalSpace > 0) ((usedSpace.toFloat() / totalSpace) * 100).toInt() else 0

        if (usedPct >= storageThresh) {
            triggerPanel(
                OverlayState.STORAGE,
                PanelData("STORAGE", "Terpakai :\n$usedSpace GB / $totalSpace GB", "Sisa :\n$freeSpace GB", duration)
            )
            return
        }
    }

    private suspend fun triggerPanel(state: OverlayState, data: PanelData) {
        isPanelActive = true
        var currentData = data
        
        withContext(Dispatchers.Main) {
            overlayState.value = state
            panelData.value = currentData
        }

        // Countdown loop
        for (i in data.countdown downTo 1) {
            withContext(Dispatchers.Main) {
                panelData.value = currentData.copy(countdown = i)
            }
            delay(1000)
        }

        withContext(Dispatchers.Main) {
            overlayState.value = OverlayState.NORMAL
        }
        
        // Cooldown to avoid instant re-trigger
        delay(60000) 
        isPanelActive = false
    }

    private fun readCpuTemperature(): Float {
        return try {
            val file = File("/sys/class/thermal/thermal_zone0/temp")
            if (file.exists()) {
                val tempStr = file.readText().trim()
                val temp = tempStr.toFloatOrNull() ?: 0f
                if (temp > 1000) temp / 1000f else temp // Sometimes it's in millidegrees
            } else {
                0f
            }
        } catch (e: Exception) {
            0f
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                "nox_channel",
                "Nox Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        lifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        if (::windowManager.isInitialized && ::composeView.isInitialized) {
            windowManager.removeView(composeView)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

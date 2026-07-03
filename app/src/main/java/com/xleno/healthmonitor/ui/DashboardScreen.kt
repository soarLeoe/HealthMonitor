package com.xleno.healthmonitor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xleno.healthmonitor.BuildConfig
import com.xleno.healthmonitor.data.HealthSnapshot
import com.xleno.healthmonitor.ui.theme.BgCard
import com.xleno.healthmonitor.ui.theme.BgPrimary
import com.xleno.healthmonitor.ui.theme.HrColor
import com.xleno.healthmonitor.ui.theme.HrText
import com.xleno.healthmonitor.ui.theme.NoiseColor
import com.xleno.healthmonitor.ui.theme.NoiseText
import com.xleno.healthmonitor.ui.theme.OfflineRed
import com.xleno.healthmonitor.ui.theme.OnlineGreen
import com.xleno.healthmonitor.ui.theme.Spo2Color
import com.xleno.healthmonitor.ui.theme.Spo2Text
import com.xleno.healthmonitor.ui.theme.TextMuted
import com.xleno.healthmonitor.ui.theme.TextPrimary
import com.xleno.healthmonitor.ui.theme.WarnBg

@Composable
fun DashboardScreen(
    viewModel: HealthViewModel = viewModel(),
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val history by viewModel.history.collectAsState()

    DashboardContent(
        snapshot = snapshot,
        history = history,
        deviceName = BuildConfig.ONENET_DEVICE_NAME,
    )
}

@Composable
private fun DashboardContent(
    snapshot: HealthSnapshot,
    history: List<HealthSnapshot>,
    deviceName: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        /* --- Top bar --- */
        TopBar(online = snapshot.online, deviceName = deviceName)

        /* --- HR card --- */
        MetricCard(
            label = "HEART RATE",
            value = snapshot.heartRate?.toString(),
            unit = "BPM",
            bgColor = HrColor,
            labelColor = HrText,
            status = hrStatus(snapshot.heartRate),
            modifier = Modifier.padding(top = 12.dp),
        )

        /* --- SpO2 card --- */
        MetricCard(
            label = "SPO2",
            value = snapshot.spo2?.toString(),
            unit = "%",
            bgColor = Spo2Color,
            labelColor = Spo2Text,
            status = spo2Status(snapshot.spo2),
            modifier = Modifier.padding(top = 8.dp),
        )

        /* --- Noise card --- */
        MetricCard(
            label = "NOISE LEVEL",
            value = snapshot.noiseLevel?.let { "%.1f".format(it) },
            unit = "dB",
            bgColor = NoiseColor,
            labelColor = NoiseText,
            status = noiseStatus(snapshot.noiseLevel),
            modifier = Modifier.padding(top = 8.dp),
        )

        /* --- Realtime chart --- */
        RealtimeChart(
            history = history,
            modifier = Modifier
                .padding(top = 8.dp)
                .weight(1f),
        )

        /* --- Offline warning --- */
        if (!snapshot.online) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarnBg)
                    .padding(12.dp),
            ) {
                Text(
                    text = "设备未连接，请检查 ESP32 电源和网络",
                    color = OfflineRed,
                    fontSize = 12.sp,
                )
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TopBar(online: Boolean, deviceName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "健康监测",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = deviceName,
                color = TextMuted,
                fontSize = 11.sp,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (online) Color(0xFFE1F5EE) else WarnBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = if (online) "● 在线" else "● 离线",
                color = if (online) OnlineGreen else OfflineRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/* --- Status text helpers --- */

private fun hrStatus(hr: Int?): String? = when {
    hr == null -> "等待数据..."
    hr < 50 -> "偏低"
    hr in 50..100 -> "正常范围"
    hr in 101..140 -> "偏高"
    else -> "请休息"
}

private fun spo2Status(s: Int?): String? = when {
    s == null -> "等待数据..."
    s >= 95 -> "血氧充足"
    s in 90..94 -> "略低"
    else -> "过低，请就医"
}

private fun noiseStatus(n: Float?): String? = when {
    n == null -> "等待数据..."
    n >= -30f -> "噪音过大"
    n >= -50f -> "较吵"
    n >= -70f -> "正常"
    else -> "环境安静"
}

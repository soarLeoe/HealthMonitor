package com.xleno.healthmonitor.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xleno.healthmonitor.data.HealthSnapshot
import com.xleno.healthmonitor.ui.theme.BorderLine
import com.xleno.healthmonitor.ui.theme.HrColor
import com.xleno.healthmonitor.ui.theme.NoiseColor
import com.xleno.healthmonitor.ui.theme.Spo2Color
import com.xleno.healthmonitor.ui.theme.TextMuted
import androidx.compose.ui.unit.Dp

/**
 * 实时三曲线趋势图 — Canvas 自绘。
 *
 * 三条曲线共享同一 X 轴（采样点序号），但 Y 轴各自归一化到自己的范围：
 *   HR:    40–180 BPM
 *   SpO2:  85–100 %
 *   Noise: -90–0 dBFS
 *
 * 数值越界会被 clamp 到范围边缘。采样点少于 2 个时不绘制曲线。
 */
@Composable
fun RealtimeChart(
    history: List<HealthSnapshot>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0F1320))
            .padding(16.dp),
    ) {
        Text(
            text = "实时趋势",
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .padding(top = 8.dp),
        ) {
            if (history.size < 2) {
                // 数据不足时的占位
                Text(
                    text = "等待数据...",
                    color = Color(0xFF5F5E5A),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 40.dp),
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val n = history.size

                    // 横向网格线 (3 条)
                    val gridColor = Color(0xFF1A2030)
                    for (i in 0..3) {
                        val y = h * i / 3f
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 0.5f,
                        )
                    }

                    val drawSeries = { values: List<Float?>, color: Color, strokeWidth: Float ->
                        val path = Path()
                        var started = false
                        for (i in 0 until n) {
                            val v = values[i] ?: continue
                            val x = w * i / (n - 1).coerceAtLeast(1)
                            val y = h * (1f - v)
                            if (!started) {
                                path.moveTo(x, y)
                                started = true
                            } else {
                                path.lineTo(x, y)
                            }
                        }
                        if (started) {
                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(
                                    width = strokeWidth,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                ),
                            )
                        }
                    }

                    // 归一化各系列到自己范围
                    val hr = history.map { it.heartRate?.let { v -> ((v - 40f) / 140f).coerceIn(0f, 1f) } }
                    val sp = history.map { it.spo2?.let { v -> ((v - 85f) / 15f).coerceIn(0f, 1f) } }
                    val nz = history.map { it.noiseLevel?.let { v -> ((v + 90f) / 90f).coerceIn(0f, 1f) } }

                    drawSeries(nz, NoiseColor, 1.5f)
                    drawSeries(sp, Spo2Color, 1.5f)
                    drawSeries(hr, HrColor, 2f)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            LegendDot(HrColor, "HR")
            LegendDot(Spo2Color, "SpO2", startPadding = 12.dp)
            LegendDot(NoiseColor, "dB", startPadding = 12.dp)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String, startPadding: Dp = 0.dp) {
    Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        modifier = Modifier.padding(start = startPadding),
    ) {
        Canvas(
            modifier = Modifier
                .padding(end = 4.dp)
                .size(8.dp),
        ) {
            drawCircle(color = color, radius = size.minDimension / 2f)
        }
        Text(text = label, color = TextMuted, fontSize = 10.sp)
    }
}

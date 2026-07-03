package com.xleno.healthmonitor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 单个指标大数字卡片。
 *
 * @param label   顶部小标签 (如 "HEART RATE")
 * @param value   主数值 (如 "75"); null 时显示 "--"
 * @param unit    单位 (如 "BPM")
 * @param bgColor 卡片背景色
 * @param labelColor 标签文字色
 * @param status  底部状态描述 (如 "正常范围"); null 则不显示
 */
@Composable
fun MetricCard(
    label: String,
    value: String?,
    unit: String,
    bgColor: Color,
    labelColor: Color,
    status: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Column {
            Text(
                text = label,
                color = labelColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.padding(top = 2.dp),
            ) {
                Text(
                    text = value ?: "--",
                    color = if (value != null) Color(0xFFF1EFE8) else Color(0xFF5F5E5A),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 48.sp,
                )
                Text(
                    text = " $unit",
                    color = labelColor,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            if (status != null) {
                Text(
                    text = status,
                    color = labelColor,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

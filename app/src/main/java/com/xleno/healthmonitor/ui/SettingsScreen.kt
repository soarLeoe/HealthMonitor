package com.xleno.healthmonitor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xleno.healthmonitor.BuildConfig
import com.xleno.healthmonitor.ui.theme.BgCard
import com.xleno.healthmonitor.ui.theme.BgPrimary
import com.xleno.healthmonitor.ui.theme.BorderLine
import com.xleno.healthmonitor.ui.theme.TextMuted
import com.xleno.healthmonitor.ui.theme.TextPrimary

@Composable
fun SettingsScreen() {
    var productId by remember { mutableStateOf(BuildConfig.ONENET_PRODUCT_ID) }
    var deviceName by remember { mutableStateOf(BuildConfig.ONENET_DEVICE_NAME) }
    var token by remember { mutableStateOf(BuildConfig.ONENET_TOKEN) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPrimary)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = "设置",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "OneNET 平台连接参数",
            color = TextMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )

        SettingField(
            label = "产品 ID",
            value = productId,
            onChange = { productId = it },
        )
        Spacer(Modifier.height(12.dp))
        SettingField(
            label = "设备名称",
            value = deviceName,
            onChange = { deviceName = it },
        )
        Spacer(Modifier.height(12.dp))
        SettingField(
            label = "Token (authorization)",
            value = token,
            onChange = { token = it },
            singleLine = false,
            minLines = 3,
        )

        Spacer(Modifier.height(20.dp))
        Text(
            text = "说明: 当前版本参数来自 BuildConfig，修改后需重启 App 生效。" +
                   "Token 生成方法见 CW_project/tools/onenet_token_gen.py",
            color = TextMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun SettingField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BgCard),
        colors = TextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = TextMuted,
            unfocusedLabelColor = TextMuted,
            focusedContainerColor = BgCard,
            unfocusedContainerColor = BgCard,
            focusedIndicatorColor = BorderLine,
            unfocusedIndicatorColor = BorderLine,
            cursorColor = TextPrimary,
        ),
    )
}

package com.xleno.healthmonitor.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/**
 * OneNET Studio HTTP API — 查询设备最新属性值
 *
 * 接口: GET https://iot-api.heclouds.com/thingmodel/query-device-property
 * 鉴权: Header "authorization: {token}"
 */
interface OneNetApi {

    @GET("thingmodel/query-device-property")
    suspend fun queryDeviceProperty(
        @Header("authorization") token: String,
        @Query("product_id") productId: String,
        @Query("device_name") deviceName: String,
    ): OneNetResponse
}

/* ------------------------------------------------------------------ */
/*  Response models                                                    */
/* ------------------------------------------------------------------ */

data class OneNetResponse(
    val code: Int,
    val msg: String,
    val data: List<PropertyValue>? = null,
)

data class PropertyValue(
    val identifier: String,
    val value: String,
    val time: String,
)

/* ------------------------------------------------------------------ */
/*  App-side domain model                                              */
/* ------------------------------------------------------------------ */

/**
 * 解析后的设备数据快照。
 * 任意字段为 null 表示该属性本次查询未返回或解析失败。
 *
 * noise_level 为 dBFS 浮点值（物模型 float, -90..0, 步长 0.1, 单位 dB）。
 */
data class HealthSnapshot(
    val heartRate: Int? = null,
    val spo2: Int? = null,
    val noiseLevel: Float? = null,
    val timestampMs: Long = System.currentTimeMillis(),
    val online: Boolean = false,
)

/**
 * 把 OneNET 响应解析为 HealthSnapshot。
 * 容错: value 不是合法数字时该字段返回 null。
 */
fun OneNetResponse.toSnapshot(): HealthSnapshot {
    if (code != 0 || data == null) return HealthSnapshot(online = false)

    var hr: Int? = null
    var spo2: Int? = null
    var noise: Float? = null
    var ts = System.currentTimeMillis()

    data.forEach { pv ->
        when (pv.identifier) {
            "heart_rate"  -> hr = pv.value.toIntOrNull()
            "spo2"        -> spo2 = pv.value.toIntOrNull()
            "noise_level" -> noise = pv.value.toFloatOrNull()
        }
        // OneNET time 是毫秒时间戳字符串
        pv.time.toLongOrNull()?.let { ts = it }
    }

    return HealthSnapshot(
        heartRate = hr,
        spo2 = spo2,
        noiseLevel = noise,
        timestampMs = ts,
        online = hr != null || spo2 != null || noise != null,
    )
}

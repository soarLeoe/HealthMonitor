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
 *
 * ⚠️ 关键: online 判定基于「数据新鲜度」而非 API 是否成功返回。
 * OneNET 的 query-device-property 返回的是设备最后一次上报的缓存值，
 * 设备断电后 API 仍会返回历史数据（code=0 + 完整 value），因此不能
 * 仅凭"有数据返回"就认为设备在线。这里取所有属性里最新的 time 字段，
 * 若距当前时间超过 staleThresholdMs，则判定为离线。
 *
 * ESP32 上报节奏: mic 1s/次, HR ~5s/次，故 15s 阈值能可靠区分在线/离线。
 */
fun OneNetResponse.toSnapshot(staleThresholdMs: Long = 15_000L): HealthSnapshot {
    if (code != 0 || data == null) return HealthSnapshot(online = false)

    var hr: Int? = null
    var spo2: Int? = null
    var noise: Float? = null
    var maxTs = 0L

    data.forEach { pv ->
        when (pv.identifier) {
            "heart_rate"  -> hr = pv.value.toIntOrNull()
            "spo2"        -> spo2 = pv.value.toIntOrNull()
            "noise_level" -> noise = pv.value.toFloatOrNull()
        }
        // OneNET time 是毫秒时间戳字符串；取最大的作为数据最新时间
        pv.time.toLongOrNull()?.let { if (it > maxTs) maxTs = it }
    }

    val now = System.currentTimeMillis()
    val fresh = maxTs > 0 && (now - maxTs) <= staleThresholdMs
    val ts = if (maxTs > 0) maxTs else now

    return HealthSnapshot(
        heartRate = hr,
        spo2 = spo2,
        noiseLevel = noise,
        timestampMs = ts,
        online = fresh && (hr != null || spo2 != null || noise != null),
    )
}

package com.xleno.healthmonitor.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 健康数据仓库 — 周期性轮询 OneNET API。
 *
 * 用法:
 *   val repo = HealthRepository(scope, productId, deviceName, token)
 *   repo.startPolling()           // 开始 1s 轮询
 *   repo.snapshot.collect { … }   // 观察最新数据
 *   repo.stopPolling()            // 停止
 */
class HealthRepository(
    private val scope: CoroutineScope,
    private val productId: String,
    private val deviceName: String,
    private val token: String,
) {
    companion object {
        private const val TAG = "HealthRepo"
        private const val POLL_INTERVAL_MS = 1000L
        private const val MAX_CONSECUTIVE_FAIL = 3
        private const val RETRY_DELAY_MS = 5000L
        private const val HISTORY_LIMIT = 60   // 趋势图保留 60 个采样点
    }

    private val api: OneNetApi by lazy {
        val logging = HttpLoggingInterceptor { msg -> Log.d("OneNetHTTP", msg) }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl("https://iot-api.heclouds.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OneNetApi::class.java)
    }

    /* --- State exposed to UI --- */

    private val _snapshot = MutableStateFlow(HealthSnapshot())
    val snapshot: StateFlow<HealthSnapshot> = _snapshot.asStateFlow()

    /** 历史采样点，用于趋势图。最旧在 index 0，最新在末尾。 */
    private val _history = MutableStateFlow<List<HealthSnapshot>>(emptyList())
    val history: StateFlow<List<HealthSnapshot>> = _history.asStateFlow()

    private var pollJob: Job? = null

    /* ------------------------------------------------------------------ */
    /*  Polling                                                            */
    /* ------------------------------------------------------------------ */

    fun startPolling() {
        if (pollJob?.isActive == true) return
        pollJob = scope.launch { pollLoop() }
    }

    fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
    }

    private suspend fun pollLoop() {
        var failCount = 0

        while (scope.isActive) {
            try {
                Log.d(TAG, "Polling: pid=$productId dev=$deviceName")
                val resp = api.queryDeviceProperty(token, productId, deviceName)
                Log.d(TAG, "Response: code=${resp.code} msg=${resp.msg} dataSize=${resp.data?.size}")

                val snap = resp.toSnapshot()
                val ageMs = System.currentTimeMillis() - snap.timestampMs
                Log.d(TAG, "Snapshot: online=${snap.online} hr=${snap.heartRate} spo2=${snap.spo2} noise=${snap.noiseLevel} dataAge=${ageMs}ms")

                if (snap.online) {
                    _snapshot.value = snap
                    appendHistory(snap)
                    failCount = 0
                } else {
                    // 数据过期（设备断电）或解析为空：累计失败，3 次后标记离线
                    failCount++
                    Log.w(TAG, "Stale/empty data, failCount=$failCount (dataAge=${System.currentTimeMillis() - snap.timestampMs}ms)")
                    if (failCount >= MAX_CONSECUTIVE_FAIL) {
                        _snapshot.value = HealthSnapshot(online = false)
                    }
                }
            } catch (e: Exception) {
                failCount++
                Log.e(TAG, "Poll error (fail $failCount): ${e.javaClass.simpleName}: ${e.message}", e)
                if (failCount >= MAX_CONSECUTIVE_FAIL) {
                    _snapshot.value = HealthSnapshot(online = false)
                }
            }

            // 失败次数过多时拉长间隔，避免刷屏
            val delayMs = if (failCount >= MAX_CONSECUTIVE_FAIL) RETRY_DELAY_MS
                          else POLL_INTERVAL_MS
            delay(delayMs)
        }
    }

    private fun appendHistory(snap: HealthSnapshot) {
        val cur = _history.value.toMutableList()
        cur.add(snap)
        while (cur.size > HISTORY_LIMIT) cur.removeAt(0)
        _history.value = cur
    }

    /** 清空历史趋势数据（设备重新连接时调用）。 */
    fun clearHistory() {
        _history.value = emptyList()
    }
}

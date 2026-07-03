package com.xleno.healthmonitor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xleno.healthmonitor.BuildConfig
import com.xleno.healthmonitor.data.HealthRepository
import com.xleno.healthmonitor.data.HealthSnapshot
import kotlinx.coroutines.flow.StateFlow

class HealthViewModel : ViewModel() {

    private val repo = HealthRepository(
        scope = viewModelScope,
        productId = BuildConfig.ONENET_PRODUCT_ID,
        deviceName = BuildConfig.ONENET_DEVICE_NAME,
        token = BuildConfig.ONENET_TOKEN,
    )

    val snapshot: StateFlow<HealthSnapshot> = repo.snapshot
    val history: StateFlow<List<HealthSnapshot>> = repo.history

    init {
        repo.startPolling()
    }

    override fun onCleared() {
        repo.stopPolling()
        super.onCleared()
    }
}

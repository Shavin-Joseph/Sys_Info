package com.kwas.sysinfo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kwas.sysinfo.data.SystemInfoProvider
import com.kwas.sysinfo.model.InfoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

sealed class UpdateState {
    object Idle : UpdateState()
    object Checking : UpdateState()
    data class Available(val version: String, val url: String) : UpdateState()
    object Latest : UpdateState()
    data class Error(val message: String) : UpdateState()
}

class SysInfoViewModel(application: Application) : AndroidViewModel(application) {
    private val provider = SystemInfoProvider(application)

    private val _generalInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val generalInfo: StateFlow<List<InfoItem>> = _generalInfo.asStateFlow()

    private val _batteryInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val batteryInfo: StateFlow<List<InfoItem>> = _batteryInfo.asStateFlow()

    private val _cpuInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val cpuInfo: StateFlow<List<InfoItem>> = _cpuInfo.asStateFlow()

    private val _memoryInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val memoryInfo: StateFlow<List<InfoItem>> = _memoryInfo.asStateFlow()

    private val _storageInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val storageInfo: StateFlow<List<InfoItem>> = _storageInfo.asStateFlow()

    private val _partitionInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val partitionInfo: StateFlow<List<InfoItem>> = _partitionInfo.asStateFlow()

    private val _networkInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val networkInfo: StateFlow<List<InfoItem>> = _networkInfo.asStateFlow()

    private val _expertInfo = MutableStateFlow<List<InfoItem>>(emptyList())
    val expertInfo: StateFlow<List<InfoItem>> = _expertInfo.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _generalInfo.value = provider.getGeneralInfo()
            _batteryInfo.value = provider.getBatteryInfo()
            _cpuInfo.value = provider.getCpuInfo()
            _memoryInfo.value = provider.getMemoryInfo()
            _storageInfo.value = provider.getStorageInfo()
            _partitionInfo.value = provider.getPartitionInfo()
            _networkInfo.value = provider.getNetworkInfo()
            _expertInfo.value = provider.getExpertInfo()
        }
    }

    fun getExpertTips(category: String) = provider.getExpertTips(category)

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateState.value = UpdateState.Checking
            try {
                val latest = withContext(Dispatchers.IO) {
                    val url = URL("https://api.github.com/repos/Shavin-Joseph/Sys_Info/releases/latest")
                    val conn = url.openConnection() as HttpURLConnection
                    conn.requestMethod = "GET"
                    conn.connect()
                    val text = conn.inputStream.bufferedReader().readText()
                    // Extremely primitive JSON parsing for the tag_name
                    val tagMatch = "\"tag_name\":\"(.*?)\"".toRegex().find(text)
                    val browserUrlMatch = "\"browser_download_url\":\"(.*?)\"".toRegex().find(text)
                    Pair(tagMatch?.groupValues?.get(1), browserUrlMatch?.groupValues?.get(1))
                }

                val currentVersion = "v1.0.0"
                if (latest.first != null && latest.first != currentVersion) {
                    _updateState.value = UpdateState.Available(latest.first!!, latest.second ?: "https://github.com/Shavin-Joseph/Sys_Info/releases")
                } else {
                    _updateState.value = UpdateState.Latest
                }
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error("Could not connect to GitHub.")
            }
        }
    }
}

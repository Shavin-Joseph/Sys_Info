package com.kwas.sysinfo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kwas.sysinfo.data.SystemInfoProvider
import com.kwas.sysinfo.model.InfoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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
        }
    }
}

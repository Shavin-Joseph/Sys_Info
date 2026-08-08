package com.kwas.sysinfo.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.*
import android.telephony.TelephonyManager
import com.kwas.sysinfo.model.InfoItem
import java.io.File
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.*

class SystemInfoProvider(private val context: Context) {

    fun getGeneralInfo(): List<InfoItem> = listOf(
        InfoItem("Model", Build.MODEL),
        InfoItem("Manufacturer", Build.MANUFACTURER),
        InfoItem("Board", Build.BOARD),
        InfoItem("Hardware", Build.HARDWARE),
        InfoItem("Android Version", Build.VERSION.RELEASE),
        InfoItem("SDK Level", Build.VERSION.SDK_INT.toString()),
        InfoItem("Security Patch", Build.VERSION.SECURITY_PATCH),
        InfoItem("Build Fingerprint", Build.FINGERPRINT),
        InfoItem("Kernel Version", getKernelVersion()),
        InfoItem("Kernel Host", Build.HOST),
        InfoItem("Kernel User", Build.USER),
        InfoItem("Uptime", getUptime()),
        InfoItem("First API Level", getSystemProperty("ro.product.first_api_level")),
        InfoItem("Treble Support", getSystemProperty("ro.treble.enabled")),
        InfoItem("VNDK Version", getSystemProperty("ro.vndk.version")),
        InfoItem("Boot Reason", getSystemProperty("ro.boot.bootreason")),
        InfoItem("Hardware Serial", getSystemProperty("ro.serialno"))
    )

    fun getBatteryInfo(): List<InfoItem> {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val currentNow = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val chargeCounter = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        
        return listOf(
            InfoItem("Level", "$level%"),
            InfoItem("Current Now", "${currentNow / 1000} mA"),
            InfoItem("Charge Counter", "${chargeCounter / 1000} mAh"),
            InfoItem("Technology", "Li-ion"),
            InfoItem("Capacity", "${getBatteryCapacity()} mAh"),
            InfoItem("Status", getBatteryStatus())
        )
    }

    private fun getBatteryStatus(): String {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS)) {
                BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
                BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
                BatteryManager.BATTERY_STATUS_FULL -> "Full"
                BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
                else -> "Unknown"
            }
        } else "N/A"
    }

    fun getCpuInfo(): List<InfoItem> {
        val cpuStats = parseProcStat()
        val loadAvg = getLoadAvg()
        val cpuInfo = mutableListOf(
            InfoItem("Processor", Build.HARDWARE),
            InfoItem("Cores", Runtime.getRuntime().availableProcessors().toString()),
            InfoItem("Architecture", System.getProperty("os.arch") ?: "Unknown"),
            InfoItem("Load Avg (1/5/15)", loadAvg),
            InfoItem("Context Switches", cpuStats["ctxt"] ?: "N/A"),
            InfoItem("Processes Created", cpuStats["processes"] ?: "N/A"),
            InfoItem("Interrupts (Total)", cpuStats["intr"] ?: "N/A"),
            InfoItem("BogoMIPS", getBogoMips())
        )

        val flags = getCpuFlags()
        if (flags.isNotEmpty()) {
            cpuInfo.add(InfoItem("Features", flags.take(256) + (if (flags.length > 256) "..." else "")))
        }

        return cpuInfo
    }

    fun getMemoryInfo(): List<InfoItem> {
        val memInfo = parseProcFile("/proc/meminfo")
        val vmStats = parseProcFile("/proc/vmstat")
        return listOf(
            InfoItem("Total RAM", memInfo["MemTotal"] ?: "N/A"),
            InfoItem("Available", memInfo["MemAvailable"] ?: "N/A"),
            InfoItem("Cached", memInfo["Cached"] ?: "N/A"),
            InfoItem("Active", memInfo["Active"] ?: "N/A"),
            InfoItem("Inactive", memInfo["Inactive"] ?: "N/A"),
            InfoItem("Swap Total", memInfo["SwapTotal"] ?: "N/A"),
            InfoItem("Swap Free", memInfo["SwapFree"] ?: "N/A"),
            InfoItem("Dirty", memInfo["Dirty"] ?: "N/A"),
            InfoItem("Writeback", memInfo["Writeback"] ?: "N/A"),
            InfoItem("Commit Limit", memInfo["CommitLimit"] ?: "N/A"),
            InfoItem("Page Faults", vmStats["pgfault"] ?: "N/A"),
            InfoItem("Major Faults", vmStats["pgmajfault"] ?: "N/A")
        )
    }

    fun getNetworkInfo(): List<InfoItem> {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        
        val activeNetwork = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
        val linkProps = connectivityManager.getLinkProperties(activeNetwork)
        
        val items = mutableListOf<InfoItem>()
        
        // Connectivity
        items.add(InfoItem("Network State", if (caps != null) "Connected" else "Disconnected"))
        if (caps != null) {
            val type = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                else -> "Other"
            }
            items.add(InfoItem("Active Transport", type))
            items.add(InfoItem("Link Speed (Down)", "${caps.linkDownstreamBandwidthKbps / 1000} Mbps"))
            items.add(InfoItem("Link Speed (Up)", "${caps.linkUpstreamBandwidthKbps / 1000} Mbps"))
        }
        
        // Wi-Fi Details
        val wifiInfo = wifiManager.connectionInfo
        if (wifiInfo != null && wifiInfo.networkId != -1) {
            items.add(InfoItem("Wi-Fi SSID", wifiInfo.ssid ?: "Hidden"))
            items.add(InfoItem("Wi-Fi BSSID", wifiInfo.bssid ?: "N/A"))
            items.add(InfoItem("Wi-Fi Frequency", "${wifiInfo.frequency} MHz"))
            items.add(InfoItem("Wi-Fi Signal (RSSI)", "${wifiInfo.rssi} dBm"))
        }
        
        // Mobile Details
        items.add(InfoItem("Operator", telephonyManager.networkOperatorName ?: "N/A"))
        items.add(InfoItem("MCC/MNC", telephonyManager.networkOperator ?: "N/A"))
        items.add(InfoItem("Roaming", if (telephonyManager.isNetworkRoaming) "Yes" else "No"))
        
        // IP & Interfaces
        if (linkProps != null) {
            items.add(InfoItem("Interface", linkProps.interfaceName ?: "N/A"))
            val ipv4 = linkProps.linkAddresses.find { it.address is java.net.Inet4Address }
            items.add(InfoItem("IPv4 Address", ipv4?.address?.hostAddress ?: "N/A"))
            val dns = linkProps.dnsServers.joinToString(", ") { it.hostAddress ?: "" }
            items.add(InfoItem("DNS Servers", dns.take(40) + (if (dns.length > 40) "..." else "")))
        }

        return items
    }

    fun getStorageInfo(): List<InfoItem> {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val total = formatSize(stat.blockCountLong * blockSize)
        val available = formatSize(stat.availableBlocksLong * blockSize)
        
        return listOf(
            InfoItem("Internal Total", total),
            InfoItem("Internal Free", available),
            InfoItem("Filesystem", getFilesystemType("/data")),
            InfoItem("External State", Environment.getExternalStorageState())
        )
    }

    fun getPartitionInfo(): List<InfoItem> {
        val mounts = parseProcMounts()
        return mounts.take(25).map { mount ->
            InfoItem(mount.first, mount.second)
        }
    }

    fun getExpertInfo(): List<InfoItem> {
        return listOf(
            InfoItem("Root Access", if (isRooted()) "YES (Detected)" else "No"),
            InfoItem("Build Tags", Build.TAGS),
            InfoItem("Bootloader Status", getBootloaderStatus()),
            InfoItem("SELinux Status", getSystemProperty("ro.build.selinux")),
            InfoItem("Developer Options", if (isDevOptionsEnabled()) "Enabled" else "Disabled"),
            InfoItem("OEM Unlock", getSystemProperty("ro.oem_unlock_supported"))
        )
    }

    private fun isRooted(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su",
            "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su",
            "/system/bin/failsafe/su", "/data/local/su", "/su/bin/su"
        )
        for (path in paths) {
            if (File(path).exists()) return true
        }
        return Build.TAGS?.contains("test-keys") == true
    }

    private fun getBootloaderStatus(): String {
        val locked = getSystemProperty("ro.boot.flash.locked")
        return when (locked) {
            "1" -> "Locked"
            "0" -> "Unlocked"
            else -> "Unknown ($locked)"
        }
    }

    private fun isDevOptionsEnabled(): Boolean {
        return android.provider.Settings.Global.getInt(
            context.contentResolver,
            android.provider.Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
        ) != 0
    }

    fun getExpertTips(category: String): List<String> {
        return when (category) {
            "cpu" -> listOf(
                "Load Average: Shows the average number of processes waiting for CPU time. High values indicate multitasking stress.",
                "Context Switches: How often the kernel swaps tasks. Extremely high values may indicate app 'thrashing'."
            )
            "memory" -> listOf(
                "Dirty Memory: RAM that has been modified but not yet written to disk. High values usually mean heavy active processing.",
                "Page Faults: Occurs when data is moved between RAM and storage (Swap). Frequent major faults can slow down the device."
            )
            "network" -> listOf(
                "RSSI: Signal strength in dBm. Values closer to 0 (e.g., -50) are stronger. Below -90 is poor.",
                "Frequency: 5GHz Wi-Fi is faster but has less range than 2.4GHz."
            )
            "expert" -> listOf(
                "Bootloader: Unlocking allow custom ROMs but often voids warranty and disables security features like Knox or Play Integrity.",
                "Rooting: Provides full control over the OS but makes the device vulnerable to advanced malware."
            )
            else -> listOf("This section provides low-level transparency into the hardware-software bridge of your Android system.")
        }
    }

    private fun getKernelVersion(): String {
        return try {
            val scanner = Scanner(File("/proc/version")).useDelimiter("\\A")
            if (scanner.hasNext()) scanner.next().split(" ")[2] else "Unknown"
        } catch (e: Exception) { "Unknown" }
    }

    private fun getUptime(): String {
        val uptimeMillis = SystemClock.elapsedRealtime()
        val h = (uptimeMillis / (1000 * 60 * 60))
        val m = (uptimeMillis / (1000 * 60)) % 60
        val s = (uptimeMillis / 1000) % 60
        return String.format(Locale.US, "%dh %dm %ds", h, m, s)
    }

    private fun getLoadAvg(): String {
        return try {
            val scanner = Scanner(File("/proc/loadavg"))
            if (scanner.hasNextLine()) {
                val parts = scanner.nextLine().split(" ")
                "${parts[0]} / ${parts[1]} / ${parts[2]}"
            } else "N/A"
        } catch (e: Exception) { "N/A" }
    }

    private fun getBogoMips(): String {
        return try {
            val scanner = Scanner(File("/proc/cpuinfo"))
            var bogo = "N/A"
            while (scanner.hasNextLine()) {
                val line = scanner.nextLine()
                if (line.contains("bogomips", true)) {
                    bogo = line.split(":")[1].trim()
                    break
                }
            }
            bogo
        } catch (e: Exception) { "N/A" }
    }

    private fun parseProcStat(): Map<String, String> {
        val result = mutableMapOf<String, String>()
        try {
            val scanner = Scanner(File("/proc/stat"))
            while (scanner.hasNextLine()) {
                val line = scanner.nextLine()
                val parts = line.split("\\s+".toRegex())
                if (parts.size >= 2) {
                    result[parts[0]] = parts[1]
                }
            }
        } catch (e: Exception) {}
        return result
    }

    private fun getCpuFlags(): String {
        return try {
            val scanner = Scanner(File("/proc/cpuinfo"))
            var flags = ""
            while (scanner.hasNextLine()) {
                val line = scanner.nextLine()
                if (line.startsWith("features", true) || line.startsWith("Flags", true)) {
                    flags = line.split(":")[1].trim()
                    break
                }
            }
            flags
        } catch (e: Exception) { "" }
    }

    private fun parseProcFile(path: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        try {
            val scanner = Scanner(File(path))
            while (scanner.hasNextLine()) {
                val line = scanner.nextLine()
                val parts = line.split(":")
                if (parts.size >= 2) {
                    result[parts[0].trim()] = parts[1].trim()
                } else {
                    val spaceParts = line.split("\\s+".toRegex())
                    if (spaceParts.size >= 2) {
                        result[spaceParts[0].trim()] = spaceParts[1].trim()
                    }
                }
            }
        } catch (e: Exception) {}
        return result
    }

    private fun parseProcMounts(): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        try {
            val scanner = Scanner(File("/proc/mounts"))
            while (scanner.hasNextLine()) {
                val line = scanner.nextLine()
                val parts = line.split("\\s+".toRegex())
                if (parts.size >= 3) {
                    result.add(parts[1] to parts[2])
                }
            }
        } catch (e: Exception) {}
        return result
    }

    private fun getFilesystemType(path: String): String {
        return try {
            val scanner = Scanner(File("/proc/mounts"))
            var type = "Unknown"
            while (scanner.hasNextLine()) {
                val line = scanner.nextLine()
                if (line.contains(path)) {
                    val parts = line.split("\\s+".toRegex())
                    if (parts.size >= 3) {
                        type = parts[2]
                        break
                    }
                }
            }
            type
        } catch (e: Exception) { "Unknown" }
    }

    private fun getSystemProperty(key: String): String {
        return try {
            val process = Runtime.getRuntime().exec("getprop $key")
            val scanner = Scanner(process.inputStream).useDelimiter("\\A")
            if (scanner.hasNext()) scanner.next().trim() else "N/A"
        } catch (e: Exception) { "N/A" }
    }

    private fun getBatteryCapacity(): String {
        val powerProfileClass = "com.android.internal.os.PowerProfile"
        return try {
            val mPowerProfile = Class.forName(powerProfileClass)
                .getConstructor(Context::class.java)
                .newInstance(context)
            val batteryCapacity = Class.forName(powerProfileClass)
                .getMethod("getBatteryCapacity")
                .invoke(mPowerProfile) as Double
            batteryCapacity.toInt().toString()
        } catch (e: Exception) { "N/A" }
    }

    private fun formatSize(size: Long): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format(Locale.US, "%.2f %s", size / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }
}

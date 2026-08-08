package com.kwas.sysinfo.data

import android.content.Context
import android.os.Build
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import com.kwas.sysinfo.model.InfoItem
import java.io.File
import java.util.Scanner
import java.util.Locale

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
        InfoItem("VNDK Version", getSystemProperty("ro.vndk.version"))
    )

    fun getBatteryInfo(): List<InfoItem> {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val currentNow = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        
        return listOf(
            InfoItem("Level", "$level%"),
            InfoItem("Current Now", "${currentNow / 1000} mA"),
            InfoItem("Technology", "Li-ion"),
            InfoItem("Capacity", "${getBatteryCapacity()} mAh")
        )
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
            InfoItem("Interrupts (Total)", cpuStats["intr"] ?: "N/A")
        )

        val flags = getCpuFlags()
        if (flags.isNotEmpty()) {
            cpuInfo.add(InfoItem("Features", flags.take(128) + (if (flags.length > 128) "..." else "")))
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
            InfoItem("Page Faults", vmStats["pgfault"] ?: "N/A"),
            InfoItem("Major Faults", vmStats["pgmajfault"] ?: "N/A"),
            InfoItem("Direct Reclaims", vmStats["pgdirectreclaim"] ?: "N/A")
        )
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
            InfoItem("Filesystem", getFilesystemType("/data"))
        )
    }

    fun getPartitionInfo(): List<InfoItem> {
        val mounts = parseProcMounts()
        return mounts.take(20).map { mount ->
            InfoItem(mount.first, mount.second)
        }
    }

    private fun getKernelVersion(): String {
        return try {
            val scanner = Scanner(File("/proc/version")).useDelimiter("\\A")
            if (scanner.hasNext()) scanner.next().split(" ")[2] else "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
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
        } catch (e: Exception) {
            ""
        }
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
                    result.add(parts[1] to parts[2]) // mount point to fs type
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

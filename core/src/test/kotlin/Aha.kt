import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicLong

// 目标目录
val downloadDir = File("C:\\ProgramData\\GameMakerStudio2-LTS\\Cache\\runtimes\\runtime-2022.0.3.99\\download")
val lockFile = File("C:\\ProgramData\\GameMakerStudio2-LTS\\runtime_downloading.lock")

// 所有模块下载链接 (2022.0.3.99)
val modules = mapOf(
    "android" to "8b1e62ec-7330-4ed7-8056-f758a12bf3b1.zip",
    "html5" to "76e5071b-407a-4590-bb8d-f1fc1e7a8694.zip",
    "ios" to "823e855e-3a08-4a44-805d-cc89596aa206.zip",
    "linux" to "d15d2f36-d75c-48d8-9d66-8da3aa694ee5.zip",
    "linuxYYC" to "7ad00b8a-d47a-4433-98d5-ae91a0f09fd5.zip",
    "mac" to "e1622340-3dee-4506-8b2e-7f26e75b05bc.zip",
    "macYYC" to "13db2cab-9209-4c6e-8766-3578109ae6c7.zip",
    "operagx" to "b8dc2b1c-f708-43ee-9c2c-e03526ab5437.zip",
    "operagxYYC" to "112b0e49-3955-4159-8a51-dd2f03f70827.zip",
    "ps4" to "4cd12db1-3982-4931-8f36-8ffc7d5ac467.zip",
    "ps5" to "516a5cfc-5914-4be0-b7bd-37e97fa6af49.zip",
    "switch" to "52bc3eb8-42bd-4977-8dbb-e1554733a679.zip",
    "tvos" to "68a5e388-6291-4f49-bd10-351e8aa4e03b.zip",
    "windows" to "a24caa18-ada0-4c04-92a4-05e72eca9162.zip",
    "windowsYYC" to "6f9bdafb-8c05-431c-a103-efdd995482a5.zip",
    "xboxseriesxs" to "aa9b2fe8-2111-4383-bd49-3202ad2a1106.zip"
)

// 主包（如果还没下载）
val mainPackage = "98e56d3f-c65d-458e-8c50-9da86ece24e7.zip"

fun main() {
    // 确保目录存在
    downloadDir.mkdirs()

    // 删除锁文件
    lockFile.delete()

    println("开始批量下载到: ${downloadDir.absolutePath}")
    println("共 ${modules.size + 1} 个文件\n")

    // 下载主包
    downloadFile(mainPackage, "主包 (726MB)")

    // 并行下载所有模块
    modules.values.map { uuid ->
        Thread {
            downloadFile(uuid, modules.entries.find { it.value == uuid }?.key ?: uuid)
        }.apply { start() }
    }.forEach { it.join() }

    println("\n✅ 所有文件下载完成！")
    println("请重启 GameMaker LTS")
}

fun downloadFile(fileName: String, displayName: String) {
    val url = "http://gms.yoyogames.com/$fileName"
    val outputFile = File(downloadDir, fileName)

    // 如果文件已存在且大小匹配，跳过
    if (outputFile.exists() && outputFile.length() > 0) {
        println("⏭️ 跳过已存在: $displayName (${formatSize(outputFile.length())})")
        return
    }

    println("⬇️ 开始下载: $displayName")
    val startTime = System.currentTimeMillis()

    try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 30000

        val contentLength = connection.contentLength
        val inputStream = connection.inputStream
        val outputStream = FileOutputStream(outputFile)

        val buffer = ByteArray(8192)
        var bytesRead: Int
        var totalBytesRead = 0L
        val lastLogTime = AtomicLong(startTime)

        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            outputStream.write(buffer, 0, bytesRead)
            totalBytesRead += bytesRead

            // 每 2 秒打印一次进度
            val now = System.currentTimeMillis()
            if (now - lastLogTime.get() > 2000) {
                lastLogTime.set(now)
                val progress = if (contentLength > 0) {
                    (totalBytesRead * 100 / contentLength).toInt()
                } else -1
                val speed = totalBytesRead * 1000.0 / (now - startTime)
                printProgress(displayName, progress, totalBytesRead, speed)
            }
        }

        inputStream.close()
        outputStream.close()
        connection.disconnect()

        val elapsed = System.currentTimeMillis() - startTime
        println("\n✅ 完成: $displayName (${formatSize(totalBytesRead)}) - ${elapsed / 1000}s")

    } catch (e: Exception) {
        println("\n❌ 失败: $displayName - ${e.message}")
        outputFile.delete() // 删除不完整的文件
    }
}

fun printProgress(name: String, progress: Int, downloaded: Long, speed: Double) {
    val percent = if (progress > 0) "$progress%" else "???"
    val speedStr = when {
        speed > 1024 * 1024 -> String.format("%.2f MB/s", speed / 1024 / 1024)
        speed > 1024 -> String.format("%.2f KB/s", speed / 1024)
        else -> String.format("%.0f B/s", speed)
    }
    print("\r⬇️ $name: $percent (${formatSize(downloaded)}) @ $speedStr")
}

fun formatSize(bytes: Long): String = when {
    bytes > 1024 * 1024 * 1024 -> String.format("%.2f GB", bytes / 1024.0 / 1024 / 1024)
    bytes > 1024 * 1024 -> String.format("%.2f MB", bytes / 1024.0 / 1024)
    bytes > 1024 -> String.format("%.2f KB", bytes / 1024.0)
    else -> "$bytes B"
}

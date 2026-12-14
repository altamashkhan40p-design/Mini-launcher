package com.example.minilauncher

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object Downloader {

    /**
     * Downloads [dl] to [dest], reporting progress in 0f..1f, and verifies the SHA-1.
     * Skips the download if a file with the right hash already exists.
     */
    fun download(dl: ClientDownload, dest: File, onProgress: (Float) -> Unit) {
        if (dest.exists() && sha1(dest) == dl.sha1) {
            onProgress(1f)
            return
        }
        dest.parentFile?.mkdirs()
        val tmp = File(dest.parentFile, dest.name + ".part")

        val conn = URL(dl.url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        try {
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
            val total = if (dl.size > 0) dl.size else conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                tmp.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
        } finally {
            conn.disconnect()
        }

        check(sha1(tmp) == dl.sha1) { "Checksum mismatch, download corrupted" }
        if (dest.exists()) dest.delete()
        check(tmp.renameTo(dest)) { "Could not move file into place" }
        onProgress(1f)
    }

    fun sha1(file: File): String {
        val md = MessageDigest.getInstance("SHA-1")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}

package com.example.minilauncher

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class McVersion(
    val id: String,
    val type: String, // "release", "snapshot", "old_beta", "old_alpha"
    val metaUrl: String,
    val releaseTime: String,
)

data class ClientDownload(
    val url: String,
    val sha1: String,
    val size: Long,
)

/** Talks to Mojang's public, official version metadata endpoints. */
object MojangApi {
    private const val MANIFEST_URL =
        "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"

    private fun getText(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        try {
            check(conn.responseCode == 200) { "HTTP ${conn.responseCode} for $url" }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    fun fetchVersions(): List<McVersion> {
        val root = JSONObject(getText(MANIFEST_URL))
        val arr = root.getJSONArray("versions")
        return (0 until arr.length()).map { i ->
            val v = arr.getJSONObject(i)
            McVersion(
                id = v.getString("id"),
                type = v.getString("type"),
                metaUrl = v.getString("url"),
                releaseTime = v.getString("releaseTime"),
            )
        }
    }

    fun fetchClientDownload(version: McVersion): ClientDownload {
        val client = JSONObject(getText(version.metaUrl))
            .getJSONObject("downloads")
            .getJSONObject("client")
        return ClientDownload(
            url = client.getString("url"),
            sha1 = client.getString("sha1"),
            size = client.getLong("size"),
        )
    }
}

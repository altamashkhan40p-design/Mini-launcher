package com.example.minilauncher

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class VersionFilter(val label: String, val type: String) {
    RELEASE("Releases", "release"),
    SNAPSHOT("Snapshots", "snapshot"),
    OLD("Old", "old_beta"),
}

class LauncherViewModel(app: Application) : AndroidViewModel(app) {

    private val runtime: GameRuntime = StubRuntime
    private val gameDir = File(app.getExternalFilesDir(null), "minecraft")

    var versions by mutableStateOf<List<McVersion>>(emptyList()); private set
    var filter by mutableStateOf(VersionFilter.RELEASE); private set
    var selected by mutableStateOf<McVersion?>(null); private set
    var installedIds by mutableStateOf<Set<String>>(emptySet()); private set
    var progress by mutableStateOf<Float?>(null); private set
    var status by mutableStateOf("Loading versions…"); private set

    val visibleVersions: List<McVersion>
        get() = versions.filter {
            if (filter == VersionFilter.OLD) it.type.startsWith("old_") else it.type == filter.type
        }

    init {
        refreshInstalled()
        viewModelScope.launch {
            runCatching { withContext(Dispatchers.IO) { MojangApi.fetchVersions() } }
                .onSuccess {
                    versions = it
                    selected = it.firstOrNull { v -> v.type == "release" }
                    status = "Pick a version and tap Install."
                }
                .onFailure { status = "Could not load versions: ${it.message}" }
        }
    }

    fun setVersionFilter(f: VersionFilter) { filter = f }
    fun select(v: McVersion) { selected = v }

    private fun jarFor(v: McVersion) = File(gameDir, "versions/${v.id}/${v.id}.jar")

    private fun refreshInstalled() {
        val dir = File(gameDir, "versions")
        installedIds = dir.listFiles()
            ?.filter { File(it, "${it.name}.jar").exists() }
            ?.map { it.name }
            ?.toSet()
            ?: emptySet()
    }

    fun install() {
        val v = selected ?: return
        if (progress != null) return
        progress = 0f
        status = "Downloading ${v.id}…"
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val dl = MojangApi.fetchClientDownload(v)
                    Downloader.download(dl, jarFor(v)) { p -> progress = p }
                }
            }.onSuccess {
                status = "Installed ${v.id}."
            }.onFailure {
                status = "Install failed: ${it.message}"
            }
            progress = null
            refreshInstalled()
        }
    }

    fun play() {
        val v = selected ?: return
        runCatching { runtime.launch(v, jarFor(v), gameDir) }
            .onFailure { status = it.message ?: "Launch failed" }
    }
}

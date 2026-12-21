package com.rustyfiles

import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rustyfiles.core.RustyCore
import org.json.JSONArray

data class FileRow(val name: String, val isDir: Boolean, val size: Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rootPath = Environment.getExternalStorageDirectory().absolutePath

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                RustyFilesScreen(startPath = rootPath)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RustyFilesScreen(startPath: String) {
    var currentPath by remember { mutableStateOf(startPath) }
    var search by remember { mutableStateOf("") }

    val entries = remember(currentPath) {
        parseEntries(RustyCore.listDir(currentPath))
    }
    val filtered = entries.filter {
        it.name.contains(search, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RustyFiles") },
                actions = {
                    if (currentPath != startPath) {
                        TextButton(onClick = {
                            currentPath = currentPath.substringBeforeLast('/', startPath)
                                .ifEmpty { startPath }
                        }) {
                            Text("Up")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = currentPath,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Instant search...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(filtered) { row ->
                    ListItem(
                        headlineContent = {
                            Text(
                                text = row.name,
                                fontWeight = if (row.isDir) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        supportingContent = {
                            Text(if (row.isDir) "Folder" else "${row.size} bytes")
                        },
                        modifier = Modifier.clickable {
                            if (row.isDir) {
                                currentPath = "$currentPath/${row.name}"
                                search = ""
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

private fun parseEntries(json: String): List<FileRow> {
    return try {
        val arr = JSONArray(json)
        List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            FileRow(
                name = obj.optString("name"),
                isDir = obj.optBoolean("is_dir"),
                size = obj.optLong("size", 0L)
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

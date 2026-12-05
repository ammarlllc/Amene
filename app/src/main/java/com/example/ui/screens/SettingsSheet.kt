package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CompilerProvider
import com.example.model.CompilerSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: CompilerSettings,
    onDismiss: () -> Unit,
    onSelectProvider: (CompilerProvider) -> Unit,
    onSaveJudge0Config: (url: String, key: String) -> Unit,
    onSavePistonUrl: (url: String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onTogglePdfNightMode: (Boolean) -> Unit
) {
    var judge0Url by remember(settings.judge0BaseUrl) { mutableStateOf(settings.judge0BaseUrl) }
    var judge0Key by remember(settings.judge0ApiKey) { mutableStateOf(settings.judge0ApiKey) }
    var pistonUrl by remember(settings.pistonBaseUrl) { mutableStateOf(settings.pistonBaseUrl) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "IDE & Compiler Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Appearance Toggles
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Developer Dark Theme", style = MaterialTheme.typography.titleSmall)
                            Text("Obsidian midnight palette across IDE & reader", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = settings.darkThemeEnabled, onCheckedChange = onToggleDarkTheme)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PDF Night Reading Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Invert bright PDF pages by default", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = settings.pdfNightModeDefault, onCheckedChange = onTogglePdfNightMode)
                    }
                }
            }

            // Online Compiler Engine Selector
            Text(
                text = "Online Code Execution Engine",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "HTML/CSS/JS always executes 100% offline in the built-in WebView. Compiled and scripted languages use your selected engine:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CompilerProvider.entries.forEach { provider ->
                Surface(
                    color = if (settings.provider == provider) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectProvider(provider) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = settings.provider == provider,
                            onClick = { onSelectProvider(provider) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(provider.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(provider.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (settings.provider == CompilerProvider.JUDGE0) {
                OutlinedTextField(
                    value = judge0Url,
                    onValueChange = { judge0Url = it },
                    label = { Text("Judge0 Base URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = judge0Key,
                    onValueChange = { judge0Key = it },
                    label = { Text("RapidAPI / Auth Key (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSaveJudge0Config(judge0Url, judge0Key) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Judge0 Configuration")
                }
            }

            if (settings.provider == CompilerProvider.PISTON) {
                OutlinedTextField(
                    value = pistonUrl,
                    onValueChange = { pistonUrl = it },
                    label = { Text("Piston v2 Base URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSavePistonUrl(pistonUrl) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Piston URL")
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

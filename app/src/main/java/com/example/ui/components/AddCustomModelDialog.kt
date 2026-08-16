package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun AddCustomModelDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, provider: String, endpointUrl: String, statusUrl: String?, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("") }
    var endpointUrl by remember { mutableStateOf("https://") }
    var statusUrl by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableLongStateOf(0xFFA855F7) }
    var nameError by remember { mutableStateOf(false) }
    var endpointError by remember { mutableStateOf(false) }

    val colorOptions = listOf(
        Pair(0xFFA855F7, "Purple"),
        Pair(0xFF38BDF8, "Sky Blue"),
        Pair(0xFF10B981, "Emerald"),
        Pair(0xFFF59E0B, "Amber"),
        Pair(0xFFFF7000, "Orange"),
        Pair(0xFF22B8CF, "Cyan"),
        Pair(0xFFEC4899, "Pink"),
        Pair(0xFFE2E8F0, "Slate")
    )

    val quickPresets = listOf(
        Triple("DeepSeek API", "DeepSeek", "https://api.deepseek.com"),
        Triple("xAI Grok", "xAI", "https://api.x.ai"),
        Triple("Mistral AI", "Mistral", "https://api.mistral.ai"),
        Triple("Perplexity AI", "Perplexity", "https://api.perplexity.ai"),
        Triple("Together AI Llama", "Together AI", "https://api.together.xyz"),
        Triple("Local Ollama", "Localhost", "http://localhost:11434")
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("add_custom_model_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(selectedColorHex).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = "Add Model",
                                tint = Color(selectedColorHex),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Add AI Model / Server",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Monitor custom endpoints in widget & app",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Preset Fill Chips
                Text(
                    text = "ONE-TAP PRESET FILL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        fontSize = 10.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.take(3).forEach { (pName, pProv, pEndp) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.dp, Color(0xFF334155)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    name = pName
                                    provider = pProv
                                    endpointUrl = pEndp
                                    if (pName.contains("DeepSeek")) selectedColorHex = 0xFF0284C7
                                    if (pName.contains("Grok")) selectedColorHex = 0xFFE2E8F0
                                    if (pName.contains("Mistral")) selectedColorHex = 0xFFFF7000
                                }
                        ) {
                            Text(
                                text = pName,
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Model / Service Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Model / App Name *", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("e.g. DeepSeek-V3, Ollama Local, Grok 2", color = Color(0xFF475569)) },
                    isError = nameError,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_model_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Provider Name Field
                OutlinedTextField(
                    value = provider,
                    onValueChange = { provider = it },
                    label = { Text("Provider / Infrastructure", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("e.g. DeepSeek AI, Localhost, Together AI", color = Color(0xFF475569)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_model_provider")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Endpoint URL Field (Live Probe)
                OutlinedTextField(
                    value = endpointUrl,
                    onValueChange = {
                        endpointUrl = it
                        endpointError = false
                    },
                    label = { Text("Live HTTP / API Endpoint *", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("https://api.deepseek.com or http://localhost:11434", color = Color(0xFF475569)) },
                    isError = endpointError,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_model_endpoint")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Status Page URL (Optional)
                OutlinedTextField(
                    value = statusUrl,
                    onValueChange = { statusUrl = it },
                    label = { Text("Official Status Page URL (Optional)", color = Color(0xFF94A3B8)) },
                    placeholder = { Text("https://status.deepseek.com", color = Color(0xFF475569)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF38BDF8),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_model_status_url")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Accent Color Selector
                Text(
                    text = "THEME ACCENT COLOR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        fontSize = 10.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    colorOptions.forEach { (colorLong, label) ->
                        val isSelected = selectedColorHex == colorLong
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(colorLong))
                                .clickable { selectedColorHex = colorLong }
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }

                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                nameError = true
                                return@Button
                            }
                            if (endpointUrl.isBlank() || !endpointUrl.startsWith("http")) {
                                endpointError = true
                                return@Button
                            }
                            onConfirm(
                                name.trim(),
                                provider.ifBlank { "Custom Server" }.trim(),
                                endpointUrl.trim(),
                                statusUrl.ifBlank { null }?.trim(),
                                selectedColorHex
                            )
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("btn_save_custom_model"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Monitor", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AiServiceInfo
import com.example.data.model.ServerStatus
import com.example.data.model.ServiceCapacityReport
import com.example.data.model.WidgetConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WidgetPinningSection(
    services: List<AiServiceInfo>,
    reports: Map<String, ServiceCapacityReport>,
    widgetConfig: WidgetConfig,
    onToggleService: (String) -> Unit,
    onSetSelection: (List<String>) -> Unit,
    onUpdateToggles: (showLat: Boolean, showStat: Boolean, showCap: Boolean, showBan: Boolean) -> Unit,
    onAddMultiWidget: () -> Unit,
    onAddSingleWidget: (String) -> Unit,
    onOpenAddModelDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPreviewTab by remember { mutableIntStateOf(0) } // 0 = Multi-Service Widget, 1 = Single Focus Widget
    var selectedSingleServiceId by remember { mutableStateOf("gemini") }

    val activeSelectedIds = widgetConfig.selectedServiceIds
    val activeServices = activeSelectedIds.mapNotNull { id ->
        services.firstOrNull { it.id == id }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A)
        ),
        border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_studio_section")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0369A1).copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Widgets",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Home Screen Widget Studio",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Choose 1, 2, 3 or 4 AI models to monitor live",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Monitored Count Badge
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color(0xFF0284C7).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${activeSelectedIds.size} Monitored",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. QUICK PRESET COMBINATIONS
            Text(
                text = "QUICK SELECTION PRESETS",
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Preset 1: Triple Default (Gemini + Claude + ChatGPT)
                PresetButton(
                    label = "Triple (All 3)",
                    isSelected = activeSelectedIds.toSet() == setOf("gemini", "claude", "chatgpt"),
                    onClick = { onSetSelection(listOf("gemini", "claude", "chatgpt")) },
                    modifier = Modifier.weight(1f)
                )

                // Preset 2: Duo (Gemini + Claude)
                PresetButton(
                    label = "Duo (Gem + Claude)",
                    isSelected = activeSelectedIds.toSet() == setOf("gemini", "claude"),
                    onClick = { onSetSelection(listOf("gemini", "claude")) },
                    modifier = Modifier.weight(1f)
                )

                // Preset 3: Single (ChatGPT Only)
                PresetButton(
                    label = "Single (ChatGPT)",
                    isSelected = activeSelectedIds.size == 1 && activeSelectedIds.first() == "chatgpt",
                    onClick = { onSetSelection(listOf("chatgpt")) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. MODEL SELECTION CHIPS (Check/Uncheck to monitor 1, 2, 3 or 4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT MODELS FOR WIDGET (TAP TO TOGGLE)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        fontSize = 10.sp
                    )
                )

                Text(
                    text = "${activeSelectedIds.size}/4 Active",
                    color = if (activeSelectedIds.size >= 4) Color(0xFFF59E0B) else Color(0xFF38BDF8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Grid / Flow of Service Selection Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                services.chunked(2).forEach { rowServices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowServices.forEach { service ->
                            val isSelected = activeSelectedIds.contains(service.id)
                            val serviceColor = Color(service.colorHex)
                            val iconRes = getIconForServiceInfo(service)

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) serviceColor.copy(alpha = 0.18f) else Color(0xFF1E293B),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) serviceColor.copy(alpha = 0.6f) else Color(0xFF334155)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onToggleService(service.id) }
                                    .testTag("toggle_service_${service.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(id = iconRes),
                                            contentDescription = service.displayName,
                                            tint = if (isSelected) serviceColor else Color(0xFF94A3B8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = service.displayName,
                                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = service.provider,
                                                color = Color(0xFF64748B),
                                                fontSize = 10.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) serviceColor else Color(0xFF334155)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color.Black,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (rowServices.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Add More Models Button
            OutlinedButton(
                onClick = onOpenAddModelDialog,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_add_custom_model_trigger"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFC084FC)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add custom model",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add More AI Models / Custom Endpoints",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. WIDGET PREVIEW TABS (Multi-Service vs Single Focus)
            TabRow(
                selectedTabIndex = selectedPreviewTab,
                containerColor = Color(0xFF1E293B),
                contentColor = Color(0xFF38BDF8),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedPreviewTab]),
                        color = Color(0xFF38BDF8)
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedPreviewTab == 0,
                    onClick = { selectedPreviewTab = 0 },
                    text = {
                        Text(
                            text = "Multi-Service Widget (${activeSelectedIds.size} Active)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selectedPreviewTab == 0) Color(0xFF38BDF8) else Color(0xFF94A3B8)
                        )
                    }
                )
                Tab(
                    selected = selectedPreviewTab == 1,
                    onClick = { selectedPreviewTab = 1 },
                    text = {
                        Text(
                            text = "Single Focus Widget",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selectedPreviewTab == 1) Color(0xFF38BDF8) else Color(0xFF94A3B8)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. LIVE INTERACTIVE WIDGET PREVIEWS
            if (selectedPreviewTab == 0) {
                // Multi-Service Live Preview
                MultiServiceWidgetLivePreview(
                    activeServices = activeServices,
                    reports = reports,
                    widgetConfig = widgetConfig
                )
            } else {
                // Single-Service Live Preview
                Column {
                    // Quick selector of which single service
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        services.take(4).forEach { s ->
                            PresetButton(
                                label = s.displayName.split(" ").last(),
                                isSelected = selectedSingleServiceId == s.id,
                                onClick = { selectedSingleServiceId = s.id },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    val singleService = services.firstOrNull { it.id == selectedSingleServiceId }
                        ?: services.firstOrNull()
                    val singleReport = singleService?.let { reports[it.id] }

                    if (singleService != null) {
                        SingleServiceWidgetLivePreview(
                            service = singleService,
                            report = singleReport
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. WIDGET METRICS TOGGLE CONTROLS
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(1.dp, Color(0xFF334155)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "WIDGET DISPLAY METRICS",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetricToggleChip(
                            label = "Capacity %",
                            isChecked = widgetConfig.showCapacityGauge,
                            onToggle = {
                                onUpdateToggles(!widgetConfig.showCapacityGauge, widgetConfig.showStatusLabel, widgetConfig.showLatency, widgetConfig.showIncidentBanner)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MetricToggleChip(
                            label = "Latency ms",
                            isChecked = widgetConfig.showLatency,
                            onToggle = {
                                onUpdateToggles(widgetConfig.showCapacityGauge, widgetConfig.showStatusLabel, !widgetConfig.showLatency, widgetConfig.showIncidentBanner)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MetricToggleChip(
                            label = "Status Pill",
                            isChecked = widgetConfig.showStatusLabel,
                            onToggle = {
                                onUpdateToggles(widgetConfig.showCapacityGauge, !widgetConfig.showStatusLabel, widgetConfig.showLatency, widgetConfig.showIncidentBanner)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. ACTION BUTTON: Pin Multi Widget / Single Widget
            if (selectedPreviewTab == 0) {
                Button(
                    onClick = onAddMultiWidget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_pin_multi_widget"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0284C7)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = "Add Widget",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add Multi-Model Widget to Home Screen",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else {
                Button(
                    onClick = { onAddSingleWidget(selectedSingleServiceId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_pin_single_widget_custom"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0284C7)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = "Add Widget",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add Single Focus Widget to Home Screen",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) Color(0xFF0284C7) else Color(0xFF1E293B),
        border = BorderStroke(
            1.dp,
            if (isSelected) Color(0xFF38BDF8) else Color(0xFF334155)
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MetricToggleChip(
    label: String,
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isChecked) Color(0xFF0369A1).copy(alpha = 0.3f) else Color(0xFF0F172A),
        border = BorderStroke(
            1.dp,
            if (isChecked) Color(0xFF38BDF8).copy(alpha = 0.5f) else Color(0xFF334155)
        ),
        modifier = modifier.clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isChecked) Color(0xFF38BDF8) else Color(0xFF64748B))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isChecked) Color.White else Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun MultiServiceWidgetLivePreview(
    activeServices: List<AiServiceInfo>,
    reports: Map<String, ServiceCapacityReport>,
    widgetConfig: WidgetConfig
) {
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeStr = "• " + timeFormat.format(Date())

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF020617),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Widget Header Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_gemini),
                        contentDescription = "Icon",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI SERVER CAPACITY",
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$timeStr (Live)",
                        color = Color(0xFF38BDF8),
                        fontSize = 10.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh_white),
                        contentDescription = "Refresh",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dynamic Columns (1, 2, 3, or 4 columns)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeServices.forEach { service ->
                    val report = reports[service.id]
                    val cap = report?.capacityPercentage ?: 40
                    val lat = report?.latencyMs ?: 150L
                    val status = report?.status ?: ServerStatus.OPERATIONAL
                    val serviceColor = Color(service.colorHex)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F172A),
                        border = BorderStroke(1.dp, Color(0xFF1E293B)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = getIconForServiceInfo(service)),
                                    contentDescription = service.displayName,
                                    tint = serviceColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(status.levelColor))
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = service.displayName.split(" ").last(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )

                            if (widgetConfig.showCapacityGauge) {
                                Text(
                                    text = "$cap%",
                                    color = if (cap >= 75) Color(0xFFEF4444) else serviceColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }

                            if (widgetConfig.showStatusLabel) {
                                Text(
                                    text = if (status == ServerStatus.OPERATIONAL) "Optimal" else "Degraded",
                                    color = Color(status.levelColor),
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }

                            if (widgetConfig.showLatency) {
                                Text(
                                    text = "${lat}ms",
                                    color = Color(0xFF64748B),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            if (widgetConfig.showIncidentBanner) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F172A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⚡ ${activeServices.size} AI systems monitored • Capacity live",
                        color = Color(0xFF94A3B8),
                        fontSize = 9.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleServiceWidgetLivePreview(
    service: AiServiceInfo,
    report: ServiceCapacityReport?
) {
    val cap = report?.capacityPercentage ?: 38
    val lat = report?.latencyMs ?: 140L
    val status = report?.status ?: ServerStatus.OPERATIONAL
    val serviceColor = Color(service.colorHex)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF020617),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = getIconForServiceInfo(service)),
                        contentDescription = service.displayName,
                        tint = serviceColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = service.displayName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh_white),
                        contentDescription = "Refresh",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SERVER LOAD",
                    color = Color(0xFF64748B),
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "$cap%",
                    color = if (cap >= 75) Color(0xFFEF4444) else serviceColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(status.levelColor))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${status.label} • ${lat}ms",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ServerStatus
import com.example.ui.DashboardUiState
import com.example.ui.components.AddCustomModelDialog
import com.example.ui.components.AiRootCauseBottomSheet
import com.example.ui.components.ModelsAndSourcesSection
import com.example.ui.components.ServiceOverviewCard
import com.example.ui.components.SimulationBar
import com.example.ui.components.WidgetPinningSection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCapacityScreen(
    uiState: DashboardUiState,
    onSelectTab: (Int) -> Unit,
    onRefresh: () -> Unit,
    onDiagnose: (String) -> Unit,
    onDismissDiagnostic: () -> Unit,
    onSelectScenario: (String?) -> Unit,
    onToggleWidgetService: (String) -> Unit,
    onSetWidgetSelection: (List<String>) -> Unit,
    onUpdateWidgetToggles: (showLat: Boolean, showStat: Boolean, showCap: Boolean, showBan: Boolean) -> Unit,
    onAddCustomModel: (name: String, provider: String, endpointUrl: String, statusUrl: String?, colorHex: Long) -> Unit,
    onDeleteCustomModel: (String) -> Unit,
    onPinMultiWidget: () -> Unit,
    onPinSingleWidget: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "spin_refresh")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val lastRefreshedStr = timeFormat.format(Date(uiState.lastRefreshedAt))

    // Calculate ecosystem overall status
    val anyOutage = uiState.reports.values.any { it.status == ServerStatus.OUTAGE }
    val anyHighLoad = uiState.reports.values.any { it.status == ServerStatus.HIGH_LOAD }
    val avgLatency = if (uiState.reports.isNotEmpty()) {
        uiState.reports.values.map { it.latencyMs }.average().toLong()
    } else 165L

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF38BDF8), Color(0xFF818CF8))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_gemini),
                                contentDescription = "Logo",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AI Server Capacity",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Live Telemetry • $lastRefreshedStr",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !uiState.isRefreshing,
                        modifier = Modifier.testTag("btn_top_refresh")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Telemetry",
                            tint = Color(0xFF38BDF8),
                            modifier = if (uiState.isRefreshing) Modifier.rotate(rotation) else Modifier
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0F172A),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = uiState.selectedTab == 0,
                    onClick = { onSelectTab(0) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Live Capacity"
                        )
                    },
                    label = { Text("Live Capacity", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF38BDF8),
                        selectedTextColor = Color(0xFF38BDF8),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0xFF0284C7).copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.testTag("tab_live_capacity")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 1,
                    onClick = { onSelectTab(1) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Widget Studio"
                        )
                    },
                    label = { Text("Widget Studio", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF38BDF8),
                        selectedTextColor = Color(0xFF38BDF8),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0xFF0284C7).copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.testTag("tab_widget_studio")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 2,
                    onClick = { onSelectTab(2) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Models & Sources"
                        )
                    },
                    label = { Text("Models & Sources", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF38BDF8),
                        selectedTextColor = Color(0xFF38BDF8),
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0xFF0284C7).copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.testTag("tab_models_sources")
                )
            }
        },
        containerColor = Color(0xFF0B132B)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
            }

            when (uiState.selectedTab) {
                0 -> {
                    // TAB 1: LIVE CAPACITY DASHBOARD
                    item {
                        EcosystemStatusCard(
                            anyOutage = anyOutage,
                            anyHighLoad = anyHighLoad,
                            avgLatency = avgLatency
                        )
                    }

                    // Simulation Sandbox for Testing Outages & High Capacity
                    item {
                        SimulationBar(
                            currentScenario = uiState.simulationScenario,
                            onScenarioSelected = onSelectScenario
                        )
                    }

                    // Section Header: Live Service Telemetry
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MONITORED AI CAPACITY & METRICS (${uiState.services.size})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = "Live Verified Probes",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF38BDF8),
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    // Service Cards for all registered services (Gemini, Claude, ChatGPT, Custom)
                    items(uiState.services.size) { index ->
                        val service = uiState.services[index]
                        val report = uiState.reports[service.id]
                        if (report != null) {
                            ServiceOverviewCard(
                                report = report,
                                onDiagnoseClicked = { sId -> onDiagnose(sId) },
                                onPinWidgetClicked = { sId -> onPinSingleWidget(sId) }
                            )
                        }
                    }
                }

                1 -> {
                    // TAB 2: WIDGET STUDIO & MODEL SELECTOR (User Primary Goal)
                    item {
                        WidgetPinningSection(
                            services = uiState.services,
                            reports = uiState.reports,
                            widgetConfig = uiState.widgetConfig,
                            onToggleService = onToggleWidgetService,
                            onSetSelection = onSetWidgetSelection,
                            onUpdateToggles = onUpdateWidgetToggles,
                            onAddMultiWidget = onPinMultiWidget,
                            onAddSingleWidget = onPinSingleWidget,
                            onOpenAddModelDialog = { showAddDialog = true }
                        )
                    }

                    // Quick Simulation Bar on Widget Studio too so user can test how widgets react to outages!
                    item {
                        SimulationBar(
                            currentScenario = uiState.simulationScenario,
                            onScenarioSelected = onSelectScenario
                        )
                    }
                }

                2 -> {
                    // TAB 3: MODELS & VERIFIED SOURCES TRANSPARENCY
                    item {
                        ModelsAndSourcesSection(
                            services = uiState.services,
                            reports = uiState.reports,
                            onOpenAddDialog = { showAddDialog = true },
                            onDeleteCustomModel = onDeleteCustomModel
                        )
                    }
                }
            }

            // Bottom Spacing
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Add Custom Model Dialog
    if (showAddDialog) {
        AddCustomModelDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, provider, endpointUrl, statusUrl, colorHex ->
                onAddCustomModel(name, provider, endpointUrl, statusUrl, colorHex)
                showAddDialog = false
            }
        )
    }

    // AI Root Cause Diagnostic Modal Sheet
    if (uiState.selectedServiceId != null && (uiState.isDiagnosing || uiState.activeDiagnostic != null)) {
        val selectedService = uiState.services.firstOrNull { it.id == uiState.selectedServiceId }
        val selectedReport = uiState.reports[uiState.selectedServiceId]

        AiRootCauseBottomSheet(
            service = selectedService,
            report = selectedReport,
            diagnostic = uiState.activeDiagnostic?.second,
            isLoading = uiState.isDiagnosing,
            onDismiss = onDismissDiagnostic,
            onReDiagnose = {
                uiState.selectedServiceId?.let { onDiagnose(it) }
            }
        )
    }
}

@Composable
private fun EcosystemStatusCard(
    anyOutage: Boolean,
    anyHighLoad: Boolean,
    avgLatency: Long
) {
    val (statusText, subText, badgeColor, icon) = when {
        anyOutage -> Quad(
            "Service Outage Detected",
            "Elevated error rates detected on AI gateway endpoints",
            Color(0xFFEF4444),
            Icons.Default.Warning
        )
        anyHighLoad -> Quad(
            "Elevated Server Load",
            "High concurrency causing response latency throttling",
            Color(0xFFF97316),
            Icons.Default.Warning
        )
        else -> Quad(
            "All Monitored AI Systems Nominal",
            "Real-time latency within optimal parameters",
            Color(0xFF10B981),
            Icons.Default.ElectricBolt
        )
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E293B).copy(alpha = 0.7f)
        ),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Status",
                    tint = badgeColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = subText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color(0xFF0F172A),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Text(
                    text = "~${avgLatency}ms",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

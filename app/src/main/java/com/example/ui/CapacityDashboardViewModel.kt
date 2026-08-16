package com.example.ui

import android.app.Application
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MainActivity
import com.example.data.model.AiDiagnosticSummary
import com.example.data.model.AiServiceInfo
import com.example.data.model.AiServiceType
import com.example.data.model.ServiceCapacityReport
import com.example.data.model.WidgetConfig
import com.example.data.repository.AiCapacityRepository
import com.example.widget.MultiServiceWidgetProvider
import com.example.widget.SingleServiceWidgetProvider
import com.example.widget.WidgetUpdateHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val services: List<AiServiceInfo> = emptyList(),
    val reports: Map<String, ServiceCapacityReport> = emptyMap(),
    val widgetConfig: WidgetConfig = WidgetConfig(),
    val isRefreshing: Boolean = false,
    val selectedServiceId: String? = null,
    val isDiagnosing: Boolean = false,
    val activeDiagnostic: Pair<AiServiceInfo, AiDiagnosticSummary>? = null,
    val diagnosticError: String? = null,
    val simulationScenario: String? = "NONE",
    val pinWidgetSupported: Boolean = true,
    val lastRefreshedAt: Long = System.currentTimeMillis(),
    val selectedTab: Int = 0 // 0 = Live Capacity, 1 = Widget Studio, 2 = Models & Sources
)

class CapacityDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AiCapacityRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        DashboardUiState(
            pinWidgetSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    AppWidgetManager.getInstance(application.applicationContext)?.isRequestPinAppWidgetSupported == true
        )
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.services.collect { servicesList ->
                _uiState.update { it.copy(services = servicesList) }
            }
        }
        viewModelScope.launch {
            repository.reports.collect { map ->
                _uiState.update { it.copy(reports = map) }
                WidgetUpdateHelper.updateAllWidgets(getApplication())
            }
        }
        viewModelScope.launch {
            repository.widgetConfig.collect { config ->
                _uiState.update { it.copy(widgetConfig = config) }
                WidgetUpdateHelper.updateAllWidgets(getApplication())
            }
        }
        viewModelScope.launch {
            repository.isRefreshing.collect { refreshing ->
                _uiState.update { it.copy(isRefreshing = refreshing) }
            }
        }
        refresh()
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshAll()
            _uiState.update { it.copy(lastRefreshedAt = System.currentTimeMillis()) }
            WidgetUpdateHelper.updateAllWidgets(getApplication())
        }
    }

    fun setSimulation(scenario: String?) {
        repository.setSimulationScenario(scenario)
        _uiState.update { it.copy(simulationScenario = scenario) }
        refresh()
    }

    fun toggleWidgetService(serviceId: String) {
        val current = _uiState.value.widgetConfig.selectedServiceIds.toMutableList()
        if (current.contains(serviceId)) {
            if (current.size > 1) {
                current.remove(serviceId)
            } else {
                Toast.makeText(getApplication(), "Widget must monitor at least 1 service", Toast.LENGTH_SHORT).show()
                return
            }
        } else {
            if (current.size < 4) {
                current.add(serviceId)
            } else {
                Toast.makeText(getApplication(), "Widget can display up to 4 services simultaneously", Toast.LENGTH_SHORT).show()
                return
            }
        }
        val newConfig = _uiState.value.widgetConfig.copy(selectedServiceIds = current)
        repository.updateWidgetConfig(newConfig)
        WidgetUpdateHelper.updateAllWidgets(getApplication())
    }

    fun setWidgetSelection(serviceIds: List<String>) {
        if (serviceIds.isEmpty()) return
        val limited = serviceIds.take(4)
        val newConfig = _uiState.value.widgetConfig.copy(selectedServiceIds = limited)
        repository.updateWidgetConfig(newConfig)
        WidgetUpdateHelper.updateAllWidgets(getApplication())
        Toast.makeText(getApplication(), "Widget updated to monitor ${limited.size} service(s)", Toast.LENGTH_SHORT).show()
    }

    fun updateWidgetToggles(
        showLatency: Boolean = _uiState.value.widgetConfig.showLatency,
        showStatus: Boolean = _uiState.value.widgetConfig.showStatusLabel,
        showCapacity: Boolean = _uiState.value.widgetConfig.showCapacityGauge,
        showBanner: Boolean = _uiState.value.widgetConfig.showIncidentBanner
    ) {
        val newConfig = _uiState.value.widgetConfig.copy(
            showLatency = showLatency,
            showStatusLabel = showStatus,
            showCapacityGauge = showCapacity,
            showIncidentBanner = showBanner
        )
        repository.updateWidgetConfig(newConfig)
        WidgetUpdateHelper.updateAllWidgets(getApplication())
    }

    fun addCustomModel(
        name: String,
        provider: String,
        endpointUrl: String,
        statusPageUrl: String?,
        colorHex: Long
    ) {
        val added = repository.addCustomService(name, provider, endpointUrl, statusPageUrl, colorHex)
        Toast.makeText(getApplication(), "Added ${added.displayName} to monitoring", Toast.LENGTH_SHORT).show()
        refresh()
    }

    fun deleteCustomModel(serviceId: String) {
        repository.deleteCustomService(serviceId)
        Toast.makeText(getApplication(), "Removed custom service", Toast.LENGTH_SHORT).show()
        WidgetUpdateHelper.updateAllWidgets(getApplication())
    }

    fun diagnoseRootCause(serviceId: String) {
        val service = _uiState.value.services.firstOrNull { it.id == serviceId }
            ?: AiServiceType.fromId(serviceId)?.toServiceInfo()
            ?: return

        val report = _uiState.value.reports[serviceId] ?: return
        _uiState.update {
            it.copy(
                isDiagnosing = true,
                selectedServiceId = serviceId,
                diagnosticError = null
            )
        }

        viewModelScope.launch {
            val result = repository.diagnoseRootCauseWithAi(service, report)
            result.onSuccess { summary ->
                _uiState.update {
                    it.copy(
                        isDiagnosing = false,
                        activeDiagnostic = Pair(service, summary)
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isDiagnosing = false,
                        diagnosticError = error.message ?: "Failed to generate AI diagnostic"
                    )
                }
            }
        }
    }

    fun dismissDiagnostic() {
        _uiState.update { it.copy(activeDiagnostic = null, diagnosticError = null) }
    }

    fun requestPinMultiWidget() {
        val context = getApplication<Application>().applicationContext
        try {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appWidgetManager.isRequestPinAppWidgetSupported) {
                val provider = ComponentName(context, MultiServiceWidgetProvider::class.java)
                val successCallback = PendingIntent.getActivity(
                    context,
                    3001,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val pinned = appWidgetManager.requestPinAppWidget(provider, null, successCallback)
                if (pinned) {
                    Toast.makeText(context, "AI Capacity Widget requested for Home Screen", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Long-press your Home Screen to place the widget manually", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(context, "Long-press your Home Screen to place the widget manually", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Long-press your Home Screen to place the widget manually", Toast.LENGTH_LONG).show()
        }
    }

    fun requestPinSingleWidget(serviceId: String) {
        val context = getApplication<Application>().applicationContext
        try {
            val appWidgetManager = AppWidgetManager.getInstance(context) ?: return

            val service = _uiState.value.services.firstOrNull { it.id == serviceId }
                ?: AiServiceType.fromId(serviceId)?.toServiceInfo()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appWidgetManager.isRequestPinAppWidgetSupported) {
                val provider = ComponentName(context, SingleServiceWidgetProvider::class.java)
                val prefs = context.getSharedPreferences("ai_capacity_cache", Context.MODE_PRIVATE)
                prefs.edit().putString("widget_single_service_default", serviceId).apply()

                val successCallback = PendingIntent.getActivity(
                    context,
                    3002,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val pinned = appWidgetManager.requestPinAppWidget(provider, null, successCallback)
                if (pinned) {
                    Toast.makeText(context, "${service?.displayName ?: "Service"} Widget requested for Home Screen", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Long-press your Home Screen to place the widget manually", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(context, "Long-press your Home Screen to place the widget manually", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Long-press your Home Screen to place the widget manually", Toast.LENGTH_LONG).show()
        }
    }
}

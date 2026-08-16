package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.CapacityDashboardViewModel
import com.example.ui.screens.MainCapacityScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.widget.WidgetUpdateHelper

class MainActivity : ComponentActivity() {

    private val viewModel: CapacityDashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val deepLinkServiceId = intent?.getStringExtra(WidgetUpdateHelper.EXTRA_SERVICE_ID)

        setContent {
            MyApplicationTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(deepLinkServiceId) {
                    if (deepLinkServiceId != null) {
                        viewModel.diagnoseRootCause(deepLinkServiceId)
                    }
                }

                MainCapacityScreen(
                    uiState = uiState,
                    onSelectTab = { tab -> viewModel.selectTab(tab) },
                    onRefresh = { viewModel.refresh() },
                    onDiagnose = { serviceId -> viewModel.diagnoseRootCause(serviceId) },
                    onDismissDiagnostic = { viewModel.dismissDiagnostic() },
                    onSelectScenario = { scenario -> viewModel.setSimulation(scenario) },
                    onToggleWidgetService = { serviceId -> viewModel.toggleWidgetService(serviceId) },
                    onSetWidgetSelection = { ids -> viewModel.setWidgetSelection(ids) },
                    onUpdateWidgetToggles = { lat, stat, cap, ban -> viewModel.updateWidgetToggles(lat, stat, cap, ban) },
                    onAddCustomModel = { name, prov, endp, stat, col -> viewModel.addCustomModel(name, prov, endp, stat, col) },
                    onDeleteCustomModel = { id -> viewModel.deleteCustomModel(id) },
                    onPinMultiWidget = { viewModel.requestPinMultiWidget() },
                    onPinSingleWidget = { serviceId -> viewModel.requestPinSingleWidget(serviceId) }
                )
            }
        }
    }
}

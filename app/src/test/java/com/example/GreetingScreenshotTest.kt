package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.AiServiceType
import com.example.data.model.ServerStatus
import com.example.data.model.ServiceCapacityReport
import com.example.data.model.SubServiceMetric
import com.example.ui.DashboardUiState
import com.example.ui.screens.MainCapacityScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun dashboard_screenshot() {
    val defaultServices = listOf(
        AiServiceType.GEMINI.toServiceInfo(),
        AiServiceType.CLAUDE.toServiceInfo(),
        AiServiceType.CHATGPT.toServiceInfo()
    )

    val mockReports = mapOf(
        "gemini" to ServiceCapacityReport(
            serviceInfo = AiServiceType.GEMINI.toServiceInfo(),
            capacityPercentage = 34,
            status = ServerStatus.OPERATIONAL,
            latencyMs = 145,
            uptimePercent = 99.9,
            lastUpdated = System.currentTimeMillis(),
            subServices = listOf(
                SubServiceMetric("Gemini 3.5 Flash API", ServerStatus.OPERATIONAL, 140, 0.0)
            )
        ),
        "claude" to ServiceCapacityReport(
            serviceInfo = AiServiceType.CLAUDE.toServiceInfo(),
            capacityPercentage = 48,
            status = ServerStatus.OPERATIONAL,
            latencyMs = 210,
            uptimePercent = 99.8,
            subServices = emptyList(),
            lastUpdated = System.currentTimeMillis()
        ),
        "chatgpt" to ServiceCapacityReport(
            serviceInfo = AiServiceType.CHATGPT.toServiceInfo(),
            capacityPercentage = 62,
            status = ServerStatus.OPERATIONAL,
            latencyMs = 280,
            uptimePercent = 99.7,
            subServices = emptyList(),
            lastUpdated = System.currentTimeMillis()
        )
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        MainCapacityScreen(
            uiState = DashboardUiState(
                services = defaultServices,
                reports = mockReports
            ),
            onSelectTab = {},
            onRefresh = {},
            onDiagnose = {},
            onDismissDiagnostic = {},
            onSelectScenario = {},
            onToggleWidgetService = {},
            onSetWidgetSelection = {},
            onUpdateWidgetToggles = { _, _, _, _ -> },
            onAddCustomModel = { _, _, _, _, _ -> },
            onDeleteCustomModel = {},
            onPinMultiWidget = {},
            onPinSingleWidget = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

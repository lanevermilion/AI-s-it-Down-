package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.AiServiceType
import com.example.data.model.ServerStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WidgetUpdateHelper {

    const val ACTION_REFRESH_MULTI = "com.example.ACTION_REFRESH_WIDGET"
    const val ACTION_REFRESH_SINGLE = "com.example.ACTION_REFRESH_WIDGET_SINGLE"
    const val EXTRA_SERVICE_ID = "extra_service_id"

    fun updateAllWidgets(context: Context) {
        updateAllMultiWidgets(context)
        updateAllSingleWidgets(context)
    }

    fun updateAllMultiWidgets(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, MultiServiceWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        val views = buildMultiServiceRemoteViews(context)
        for (widgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    fun updateAllSingleWidgets(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context) ?: return
        val componentName = ComponentName(context, SingleServiceWidgetProvider::class.java)
        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (appWidgetIds.isEmpty()) return

        for (widgetId in appWidgetIds) {
            val views = buildSingleServiceRemoteViews(context, widgetId)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    fun buildMultiServiceRemoteViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_multi_service_layout)
        val prefs = context.getSharedPreferences("ai_capacity_cache", Context.MODE_PRIVATE)

        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeStr = "• " + timeFormat.format(Date())
        views.setTextViewText(R.id.widget_updated_time, timeStr)

        // Refresh Button Intent
        val refreshIntent = Intent(context, MultiServiceWidgetProvider::class.java).apply {
            action = ACTION_REFRESH_MULTI
        }
        val refreshPendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPendingIntent)

        // General Root Click Intent (Opens App)
        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val appPendingIntent = PendingIntent.getActivity(
            context,
            1002,
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, appPendingIntent)

        // Load configured services for widget (e.g. 1, 2, 3, or 4 services)
        val savedIdsStr = prefs.getString("widget_selected_service_ids", "gemini,claude,chatgpt") ?: "gemini,claude,chatgpt"
        val selectedIds = savedIdsStr.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(4)

        val activeIds = if (selectedIds.isEmpty()) listOf("gemini", "claude", "chatgpt") else selectedIds

        val showLat = prefs.getBoolean("widget_show_latency", true)
        val showStatus = prefs.getBoolean("widget_show_status", true)
        val showCap = prefs.getBoolean("widget_show_capacity", true)
        val showBanner = prefs.getBoolean("widget_show_banner", true)

        var hasHighStrain = false
        var highestStrainSummary = ""

        val slotViews = listOf(
            SlotIds(R.id.widget_slot_1, R.id.widget_icon_1, R.id.widget_dot_1, R.id.widget_title_1, R.id.widget_cap_1, R.id.widget_status_1, R.id.widget_latency_1),
            SlotIds(R.id.widget_slot_2, R.id.widget_icon_2, R.id.widget_dot_2, R.id.widget_title_2, R.id.widget_cap_2, R.id.widget_status_2, R.id.widget_latency_2),
            SlotIds(R.id.widget_slot_3, R.id.widget_icon_3, R.id.widget_dot_3, R.id.widget_title_3, R.id.widget_cap_3, R.id.widget_status_3, R.id.widget_latency_3),
            SlotIds(R.id.widget_slot_4, R.id.widget_icon_4, R.id.widget_dot_4, R.id.widget_title_4, R.id.widget_cap_4, R.id.widget_status_4, R.id.widget_latency_4)
        )

        for (i in 0 until 4) {
            val slot = slotViews[i]
            if (i < activeIds.size) {
                val serviceId = activeIds[i]
                views.setViewVisibility(slot.slotContainer, View.VISIBLE)

                val defaultCap = when (serviceId) {
                    "gemini" -> 32
                    "claude" -> 45
                    "chatgpt" -> 58
                    "deepseek" -> 64
                    "grok" -> 42
                    "mistral" -> 36
                    "perplexity" -> 38
                    else -> 40
                }
                val cap = prefs.getInt("${serviceId}_capacity", defaultCap)
                val lat = prefs.getLong("${serviceId}_latency", 140L)
                val status = prefs.getString("${serviceId}_status", "OPERATIONAL") ?: "OPERATIONAL"
                val name = prefs.getString("${serviceId}_name", formatDefaultName(serviceId)) ?: formatDefaultName(serviceId)

                views.setTextViewText(slot.title, name)
                views.setTextViewText(slot.cap, if (showCap) "$cap%" else "")
                views.setViewVisibility(slot.cap, if (showCap) View.VISIBLE else View.GONE)

                views.setTextViewText(slot.latency, if (showLat) "${lat}ms" else "")
                views.setViewVisibility(slot.latency, if (showLat) View.VISIBLE else View.GONE)

                views.setTextViewText(slot.status, if (showStatus) formatStatusLabel(status) else "")
                views.setViewVisibility(slot.status, if (showStatus) View.VISIBLE else View.GONE)

                views.setImageViewResource(slot.icon, getIconDrawableForService(serviceId))
                views.setImageViewResource(slot.dot, getStatusDotRes(status))
                views.setTextColor(slot.cap, getCapacityColor(cap))

                // Click on specific card opens deep link to that service
                val cardIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_SERVICE_ID, serviceId)
                }
                val cardPendingIntent = PendingIntent.getActivity(
                    context,
                    2000 + i,
                    cardIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(slot.slotContainer, cardPendingIntent)

                if (cap >= 75) {
                    hasHighStrain = true
                    highestStrainSummary = "$name ($cap%)"
                }
            } else {
                views.setViewVisibility(slot.slotContainer, View.GONE)
            }
        }

        // Incident Banner Visibility & Text
        if (showBanner) {
            views.setViewVisibility(R.id.widget_incident_banner, View.VISIBLE)
            if (hasHighStrain) {
                views.setTextViewText(R.id.widget_incident_banner, "⚠️ $highestStrainSummary elevated load • Tap for AI diagnosis")
                views.setTextColor(R.id.widget_incident_banner, 0xFFFBBF24.toInt())
            } else {
                val monitoredCount = activeIds.size
                views.setTextViewText(R.id.widget_incident_banner, "⚡ $monitoredCount AI systems monitored • Capacity optimal")
                views.setTextColor(R.id.widget_incident_banner, 0xFF94A3B8.toInt())
            }
        } else {
            views.setViewVisibility(R.id.widget_incident_banner, View.GONE)
        }

        return views
    }

    fun buildSingleServiceRemoteViews(context: Context, widgetId: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_single_service_layout)
        val prefs = context.getSharedPreferences("ai_capacity_cache", Context.MODE_PRIVATE)

        val serviceId = prefs.getString("widget_single_service_$widgetId", "gemini") ?: "gemini"
        val displayName = prefs.getString("${serviceId}_name", formatDefaultName(serviceId)) ?: formatDefaultName(serviceId)

        val cap = prefs.getInt("${serviceId}_capacity", 38)
        val lat = prefs.getLong("${serviceId}_latency", 140L)
        val status = prefs.getString("${serviceId}_status", "OPERATIONAL") ?: "OPERATIONAL"

        views.setTextViewText(R.id.widget_single_name, displayName)
        views.setTextViewText(R.id.widget_single_cap, "$cap%")
        views.setTextColor(R.id.widget_single_cap, getCapacityColor(cap))
        views.setTextViewText(R.id.widget_single_status, "${formatStatusLabel(status)} • ${lat}ms")
        views.setImageViewResource(R.id.widget_single_dot, getStatusDotRes(status))
        views.setImageViewResource(R.id.widget_single_icon, getIconDrawableForService(serviceId))

        // Refresh Button
        val refreshIntent = Intent(context, SingleServiceWidgetProvider::class.java).apply {
            action = ACTION_REFRESH_SINGLE
        }
        val refreshPendingIntent = PendingIntent.getBroadcast(
            context,
            2001,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_single_btn_refresh, refreshPendingIntent)

        // Card Click opens app to this service
        val appIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_SERVICE_ID, serviceId)
        }
        val appPendingIntent = PendingIntent.getActivity(
            context,
            2002 + widgetId,
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_single_root, appPendingIntent)

        return views
    }

    private fun getIconDrawableForService(serviceId: String): Int = when (serviceId.lowercase()) {
        "gemini" -> R.drawable.ic_gemini
        "claude" -> R.drawable.ic_claude
        "chatgpt" -> R.drawable.ic_chatgpt
        "deepseek" -> R.drawable.ic_deepseek
        "grok" -> R.drawable.ic_grok
        "mistral" -> R.drawable.ic_mistral
        "perplexity" -> R.drawable.ic_perplexity
        else -> R.drawable.ic_custom_ai
    }

    private fun formatDefaultName(serviceId: String): String = when (serviceId.lowercase()) {
        "gemini" -> "Gemini"
        "claude" -> "Claude"
        "chatgpt" -> "ChatGPT"
        "deepseek" -> "DeepSeek"
        "grok" -> "Grok"
        "mistral" -> "Mistral"
        "perplexity" -> "Perplexity"
        else -> serviceId.replaceFirstChar { it.uppercase() }
    }

    private fun getStatusDotRes(statusStr: String): Int = when (statusStr) {
        ServerStatus.OPERATIONAL.name -> R.drawable.widget_status_dot_green
        ServerStatus.DEGRADED.name, ServerStatus.HIGH_LOAD.name -> R.drawable.widget_status_dot_yellow
        ServerStatus.OUTAGE.name -> R.drawable.widget_status_dot_red
        else -> R.drawable.widget_status_dot_green
    }

    private fun getCapacityColor(cap: Int): Int = when {
        cap >= 90 -> 0xFFEF4444.toInt() // Red Outage
        cap >= 72 -> 0xFFF97316.toInt() // Orange High Load
        cap >= 50 -> 0xFFFBBF24.toInt() // Amber Degraded
        else -> 0xFF38BDF8.toInt()       // Sky Blue Normal
    }

    private fun formatStatusLabel(statusStr: String): String = when (statusStr) {
        ServerStatus.OPERATIONAL.name -> "Optimal"
        ServerStatus.DEGRADED.name -> "Degraded"
        ServerStatus.HIGH_LOAD.name -> "High Load"
        ServerStatus.OUTAGE.name -> "Outage"
        ServerStatus.MAINTENANCE.name -> "Maint."
        else -> "Online"
    }

    private data class SlotIds(
        val slotContainer: Int,
        val icon: Int,
        val dot: Int,
        val title: Int,
        val cap: Int,
        val status: Int,
        val latency: Int
    )
}

/*
 * Vortex Music — Vortex Core Corporate News Notification Worker (v1.8.0)
 * Fetches editable remote JSON (vortex-news.json) with offline/fallback test announcement
 * and posts branded Vortex Music notifications.
 */

package com.maxrave.simpmusic.service.vortexnews

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.maxrave.common.SELECTED_LANGUAGE
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.ktorext.getEngine
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.service.test.notification.NotificationHandler
import com.maxrave.simpmusic.ui.screen.onboarding.VORTEX_NEWS_NOTIFICATIONS_ENABLED_KEY
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.Locale

data class VortexNewsPayload(
    val id: String,
    val active: Boolean,
    val intervalHours: Long,
    val titleEs: String,
    val bodyEs: String,
    val titleEn: String,
    val bodyEn: String,
    val url: String,
)

class VortexNewsNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params),
    KoinComponent {
    private val dataStoreManager: DataStoreManager by inject()

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            try {
                val pref = dataStoreManager.getString(VORTEX_NEWS_NOTIFICATIONS_ENABLED_KEY).first()
                if (pref == "false") {
                    Logger.d(TAG, "Vortex Core news notifications disabled by user preference")
                    return@withContext Result.success()
                }
                if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
                    Logger.w(TAG, "System notifications are disabled, skipping Vortex Core news")
                    return@withContext Result.success()
                }

                val payload = fetchRemoteNewsOrFallback()
                if (!payload.active) {
                    Logger.d(TAG, "Remote Vortex Core news payload is inactive (id=${payload.id})")
                    return@withContext Result.success()
                }

                val selectedLanguage =
                    dataStoreManager.getString(SELECTED_LANGUAGE).first()
                        ?: Locale.getDefault().toLanguageTag()
                val isSpanish = selectedLanguage.startsWith("es", ignoreCase = true)

                val title = (if (isSpanish) payload.titleEs else payload.titleEn).ifBlank {
                    if (isSpanish) FALLBACK_NEWS.titleEs else FALLBACK_NEWS.titleEn
                }
                val body = (if (isSpanish) payload.bodyEs else payload.bodyEn).ifBlank {
                    if (isSpanish) FALLBACK_NEWS.bodyEs else FALLBACK_NEWS.bodyEn
                }

                NotificationHandler.createVortexNewsNotificationChannel(applicationContext)
                NotificationHandler.createVortexNewsNotification(
                    context = applicationContext,
                    id = payload.id,
                    title = title,
                    body = body,
                    url = payload.url,
                )
                Logger.d(TAG, "Displayed Vortex Core news notification: ${payload.id}")
                Result.success()
            } catch (e: Exception) {
                Logger.e(TAG, "VortexNewsNotificationWorker error: ${e.message}")
                Result.success()
            }
        }

    private suspend fun fetchRemoteNewsOrFallback(): VortexNewsPayload =
        try {
            val jsonText =
                HttpClient(getEngine()) {
                    expectSuccess = true
                    install(HttpTimeout) {
                        requestTimeoutMillis = 6_000
                        connectTimeoutMillis = 5_000
                        socketTimeoutMillis = 5_000
                    }
                }.use { client ->
                    client.get(REMOTE_NEWS_URL) {
                        header(HttpHeaders.UserAgent, "VortexMusic/1.8.0")
                        header(HttpHeaders.CacheControl, "no-cache")
                    }.bodyAsText()
                }
            parsePayload(jsonText) ?: FALLBACK_NEWS
        } catch (e: Exception) {
            Logger.w(TAG, "Remote vortex-news.json unavailable (${e.message}), using embedded fallback")
            FALLBACK_NEWS
        }

    private fun parsePayload(rawJson: String): VortexNewsPayload? =
        try {
            val obj = JSONObject(rawJson)
            VortexNewsPayload(
                id = obj.optString("id", FALLBACK_NEWS.id).ifBlank { FALLBACK_NEWS.id },
                active = obj.optBoolean("active", true),
                intervalHours = obj.optLong("intervalHours", DEFAULT_INTERVAL_HOURS).coerceAtLeast(1L),
                titleEs = obj.optString("title_es", FALLBACK_NEWS.titleEs),
                bodyEs = obj.optString("body_es", FALLBACK_NEWS.bodyEs),
                titleEn = obj.optString("title_en", FALLBACK_NEWS.titleEn),
                bodyEn = obj.optString("body_en", FALLBACK_NEWS.bodyEn),
                url = obj.optString("url", "").trim(),
            )
        } catch (e: Exception) {
            Logger.w(TAG, "Invalid vortex-news.json payload: ${e.message}")
            null
        }

    companion object {
        private const val TAG = "VortexNewsWorker"
        const val REMOTE_NEWS_URL =
            "https://raw.githubusercontent.com/yurgenmasso/vortex-music/main/vortex-news.json"
        const val DEFAULT_INTERVAL_HOURS = 8L
        const val UNIQUE_INITIAL_WORK_NAME = "VortexCoreNewsInitial"
        const val UNIQUE_PERIODIC_WORK_NAME = "VortexCoreNewsPeriodic"

        val FALLBACK_NEWS =
            VortexNewsPayload(
                id = "vortex-core-mandai-crew-2026-01-15",
                active = true,
                intervalHours = DEFAULT_INTERVAL_HOURS,
                titleEs = "Vortex Core · Lanzamiento 15 de enero",
                bodyEs =
                    "El próximo 15 de enero llega el lanzamiento oficial de MandAI Crew.\n" +
                        "Conoce las novedades, herramientas y avances de este estreno en el blog de noticias de Vortex Core.\n" +
                        "Muy pronto disponible para toda nuestra comunidad.\n" +
                        "Mantente atento en Vortex Music para no perderte el anuncio.",
                titleEn = "Vortex Core · January 15 Launch",
                bodyEn =
                    "MandAI Crew officially launches this coming January 15.\n" +
                        "Follow every update and highlight in the Vortex Core news blog.\n" +
                        "Coming very soon for our entire community.\n" +
                        "Stay tuned on Vortex Music so you don't miss the announcement.",
                url = "",
            )
    }
}

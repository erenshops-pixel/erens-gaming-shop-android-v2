
package com.erenshop.gaming

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val COOKIE_PREF = "eren_secure_session"

object ApiClient {

    private const val BASE_URL = "https://eren-shop.cc.cd"

    private lateinit var appContext: Context

    private val cookieJar: PersistentCookieJar by lazy {
        PersistentCookieJar(appContext)
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(false)
            .build()
    }

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    private fun ensureInitialized() {
        check(::appContext.isInitialized) {
            "ApiClient.initialize(context) must be called first."
        }
    }

    private suspend fun execute(
        request: Request
    ): JSONObject = withContext(Dispatchers.IO) {

        ensureInitialized()

        client.newCall(request).execute().use { response ->

            val body = response.body?.string().orEmpty()

            val json = try {
                JSONObject(body)
            } catch (_: Exception) {
                JSONObject()
                    .put("success", false)
                    .put(
                        "message",
                        if (body.isBlank()) {
                            "Empty server response."
                        } else {
                            "Invalid server response."
                        }
                    )
            }

            if (!response.isSuccessful) {
                json.put("http_code", response.code)

                if (!json.has("message")) {
                    json.put(
                        "message",
                        "Request failed (${response.code})."
                    )
                }
            }

            json
        }
    }

    suspend fun get(path: String): JSONObject {
        ensureInitialized()

        val request = Request.Builder()
            .url(BASE_URL + path)
            .get()
            .build()

        return execute(request)
    }

    suspend fun post(
        path: String,
        data: JSONObject = JSONObject()
    ): JSONObject {
        ensureInitialized()

        val body = data.toString()
            .toRequestBody(
                "application/json; charset=utf-8".toMediaType()
            )

        val request = Request.Builder()
            .url(BASE_URL + path)
            .post(body)
            .header("Accept", "application/json")
            .build()

        return execute(request)
    }

    suspend fun deleteAccount(
        password: String,
        confirmation: String
    ): JSONObject {
        return post(
            "/api/account/delete",
            JSONObject()
                .put("password", password)
                .put("confirm", confirmation)
        )
    }

    suspend fun login(
        identity: String,
        password: String
    ): JSONObject {
        return post(
            "/auth/login",
            JSONObject()
                .put("identity", identity)
                .put("password", password)
        )
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        referralCode: String = "",
        promoCode: String = ""
    ): JSONObject {
        return post(
            "/auth/register",
            JSONObject()
                .put("username", username)
                .put("email", email)
                .put("password", password)
                .put("referral_code", referralCode)
                .put("promo_code", promoCode)
        )
    }

    suspend fun authStatus(): JSONObject {
        return get("/auth-status")
    }

    suspend fun profile(): JSONObject {
        return get("/api/me")
    }

    suspend fun logout(): JSONObject {
        return post("/logout")
    }

    suspend fun uploadProfilePhoto(
        file: File
    ): JSONObject = withContext(Dispatchers.IO) {

        ensureInitialized()

        if (!file.exists()) {
            throw IOException("Profile photo file not found.")
        }

        if (file.length() > 5L * 1024L * 1024L) {
            throw IOException(
                "Profile photo must be 5 MB or smaller."
            )
        }

        val mediaType = when (file.extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> throw IOException(
                "Only JPG, PNG and WEBP images are supported."
            )
        }

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "photo",
                file.name,
                file.asRequestBody(mediaType.toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("$BASE_URL/api/profile/photo")
            .post(requestBody)
            .header("Accept", "application/json")
            .build()

        execute(request)
    }

    suspend fun getFaq(): JSONObject {
        return get("/api/support/faq")
    }

    suspend fun sendSupportMessage(
        message: String,
        history: org.json.JSONArray = org.json.JSONArray()
    ): JSONObject {
        return post(
            "/api/support/chat",
            JSONObject()
                .put("message", message)
                .put("history", history)
        )
    }

    fun clearSession() {
        ensureInitialized()
        cookieJar.clear()
    }
}

private class PersistentCookieJar(
    context: Context
) : CookieJar {

    private val prefs = try {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "eren_cookie_storage",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        throw IllegalStateException(
            "Secure session storage could not be initialized.",
            e
        )
    }

    private val lock = Any()

    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        synchronized(lock) {
            val now = System.currentTimeMillis()

            val stored = prefs.getStringSet(
                COOKIE_PREF,
                emptySet()
            )?.toMutableSet() ?: mutableSetOf()

            val existingCookies = stored.mapNotNull {
                Cookie.parse(url, it)
            }

            val updatedCookies = existingCookies.filter { oldCookie ->
                oldCookie.expiresAt > now &&
                    cookies.none { newCookie ->
                        oldCookie.name == newCookie.name &&
                            oldCookie.domain == newCookie.domain &&
                            oldCookie.path == newCookie.path
                    }
            }.toMutableList()

            updatedCookies.addAll(
                cookies.filter { it.expiresAt > now }
            )

            prefs.edit()
                .putStringSet(
                    COOKIE_PREF,
                    updatedCookies.map { it.toString() }.toSet()
                )
                .apply()
        }
    }

    override fun loadForRequest(
        url: HttpUrl
    ): List<Cookie> {
        synchronized(lock) {
            val now = System.currentTimeMillis()

            val stored = prefs.getStringSet(
                COOKIE_PREF,
                emptySet()
            ) ?: emptySet()

            val validCookies = stored.mapNotNull { raw ->
                Cookie.parse(url, raw)
            }.filter { cookie ->
                cookie.expiresAt > now
            }

            val validStored = validCookies
                .map { it.toString() }
                .toSet()

            if (validStored != stored) {
                prefs.edit()
                    .putStringSet(COOKIE_PREF, validStored)
                    .apply()
            }

            return validCookies.filter { cookie ->
                cookie.matches(url)
            }
        }
    }

    fun clear() {
        synchronized(lock) {
            prefs.edit()
                .remove(COOKIE_PREF)
                .apply()
        }
    }
}

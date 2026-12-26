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
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val COOKIE_PREF = "eren_secure_session"
private const val BASE_URL = "https://eren-shop.cc.cd"

object ApiClient {
    private lateinit var appContext: Context
    private val cookieJar: PersistentCookieJar by lazy { PersistentCookieJar(appContext) }
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .followRedirects(false)
            .build()
    }

    fun initialize(context: Context) { appContext = context.applicationContext }

    private fun ensureInitialized() {
        check(::appContext.isInitialized) { "ApiClient.initialize(context) must be called first." }
    }

    private suspend fun execute(request: Request): JSONObject = withContext(Dispatchers.IO) {
        ensureInitialized()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) {
                JSONObject().put("success", false).put(
                    "message",
                    if (raw.isBlank()) "Empty server response." else "Invalid server response."
                )
            }
            if (!response.isSuccessful) {
                json.put("http_code", response.code)
                if (!json.has("message")) json.put("message", "Request failed (${response.code}).")
            }
            json
        }
    }

    suspend fun get(path: String): JSONObject {
        val request = Request.Builder()
            .url(BASE_URL + path)
            .header("Accept", "application/json")
            .get().build()
        return execute(request)
    }

    suspend fun post(path: String, data: JSONObject = JSONObject()): JSONObject {
        val body = data.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(BASE_URL + path)
            .header("Accept", "application/json")
            .post(body).build()
        return execute(request)
    }

    suspend fun deleteAccount(password: String, confirmation: String): JSONObject =
        post("/api/account/delete", JSONObject().put("password", password).put("confirm", confirmation))

    suspend fun login(identity: String, password: String): JSONObject =
        post("/auth/login", JSONObject().put("identity", identity).put("password", password))

    suspend fun register(
        username: String,
        email: String,
        password: String,
        referralCode: String = "",
        promoCode: String = ""
    ): JSONObject = post("/auth/register", JSONObject()
        .put("username", username)
        .put("email", email)
        .put("password", password)
        .put("referral_code", referralCode)
        .put("promo_code", promoCode))

    suspend fun authStatus(): JSONObject = get("/auth-status")
    suspend fun profile(): JSONObject = get("/api/me")
    suspend fun logout(): JSONObject = post("/logout")

    // Live Arcadezy-backed catalog. The backend remains the source of truth for regions, prices and stock.
    suspend fun catalogGames(): JSONObject = get("/api/catalog/games")

    suspend fun catalogProducts(gameKey: String): JSONObject =
        get("/api/catalog/products?game=${urlEncode(gameKey)}&_ts=${System.currentTimeMillis()}")

    suspend fun catalogQuote(
        gameKey: String,
        productCode: String,
        quantity: Int? = null,
        amountUsd: String? = null
    ): JSONObject {
        val body = JSONObject()
            .put("game_key", gameKey)
            .put("product_code", productCode)
        if (quantity != null) body.put("quantity", quantity)
        if (!amountUsd.isNullOrBlank()) body.put("amount_usd", amountUsd)
        return post("/api/catalog/quote", body)
    }

    // Check ID is a provider validation, not a local numeric-format-only check.
    // status=unsupported is deliberately kept separate from invalid.
    suspend fun checkPlayerId(
        gameName: String,
        gameKey: String,
        playerId: String,
        serverId: String = ""
    ): JSONObject = post("/api/check-id", JSONObject()
        .put("game", gameName)
        .put("game_key", gameKey)
        .put("player_id", playerId)
        .put("server_id", serverId))

    suspend fun checkTelegramUsername(username: String, gameKey: String): JSONObject =
        post("/api/check-telegram-username", JSONObject()
            .put("username", username)
            .put("game_key", gameKey))

    // The server recalculates the quote, validates the SKU/fields, debits the selected wallet,
    // creates the order and submits it to Arcadezy with its own idempotency/reconciliation logic.
    suspend fun placeOrder(order: JSONObject): JSONObject = post("/api/order", order)

    suspend fun orderTracking(publicOrderId: String): JSONObject =
        get("/api/order/${urlEncodePath(publicOrderId)}/tracking")

    suspend fun uploadProfilePhoto(file: File): JSONObject = withContext(Dispatchers.IO) {
        ensureInitialized()
        if (!file.exists() || !file.isFile) throw IOException("Selected image is unavailable.")
        if (file.length() > 5L * 1024L * 1024L) throw IOException("Image size must not exceed 5 MB.")
        val mime = when (file.extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> throw IOException("Use a JPG, PNG or WEBP image.")
        }
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("photo", file.name, file.asRequestBody(mime.toMediaType()))
            .build()
        val request = Request.Builder().url("$BASE_URL/api/profile/photo")
            .header("Accept", "application/json").post(body).build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val json = try { JSONObject(raw) } catch (_: Exception) {
                JSONObject().put("success", false).put("message", "Invalid server response.")
            }
            if (!response.isSuccessful) {
                json.put("http_code", response.code)
                if (!json.has("message")) json.put("message", "Photo upload failed (${response.code}).")
            }
            json
        }
    }

    suspend fun getFaq(): JSONObject = get("/api/support/faq")

    suspend fun sendSupportMessage(message: String, history: JSONArray = JSONArray()): JSONObject =
        post("/api/support/chat", JSONObject().put("message", message).put("history", history))

    fun clearSession() {
        ensureInitialized()
        cookieJar.clear()
    }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")

    private fun urlEncodePath(value: String): String = urlEncode(value).replace("%2F", "%252F")
}

private class PersistentCookieJar(context: Context) : CookieJar {
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "eren_cookie_storage",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val now = System.currentTimeMillis()
        val stored = preferences.getString(COOKIE_PREF, null)
        val all = mutableListOf<Cookie>()
        if (!stored.isNullOrBlank()) {
            try {
                val array = JSONArray(stored)
                for (i in 0 until array.length()) {
                    val cookie = Cookie.parse(url, array.getString(i))
                    if (cookie != null && cookie.expiresAt > now) all.add(cookie)
                }
            } catch (_: Exception) { }
        }
        cookies.filter { it.expiresAt > now }.forEach { fresh ->
            all.removeAll { it.name == fresh.name && it.domain == fresh.domain && it.path == fresh.path }
            all.add(fresh)
        }
        val encoded = JSONArray()
        all.filter { it.expiresAt > now }.forEach { encoded.put(it.toString()) }
        preferences.edit().putString(COOKIE_PREF, encoded.toString()).apply()
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val stored = preferences.getString(COOKIE_PREF, null) ?: return emptyList()
        val now = System.currentTimeMillis()
        val valid = mutableListOf<Cookie>()
        try {
            val array = JSONArray(stored)
            for (i in 0 until array.length()) {
                val cookie = Cookie.parse(url, array.getString(i)) ?: continue
                if (cookie.expiresAt > now && cookie.matches(url)) valid.add(cookie)
            }
        } catch (_: Exception) { }
        val keep = JSONArray()
        try {
            val array = JSONArray(stored)
            for (i in 0 until array.length()) {
                val cookie = Cookie.parse(url, array.getString(i))
                if (cookie != null && cookie.expiresAt > now) keep.put(cookie.toString())
            }
        } catch (_: Exception) { }
        preferences.edit().putString(COOKIE_PREF, keep.toString()).apply()
        return valid
    }

    @Synchronized
    fun clear() { preferences.edit().remove(COOKIE_PREF).apply() }
}

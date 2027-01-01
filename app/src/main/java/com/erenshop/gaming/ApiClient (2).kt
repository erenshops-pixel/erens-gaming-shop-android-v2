package com.erenshop.gaming

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import java.security.MessageDigest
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

    // The Flask AI route may wait up to 55 seconds for its model provider.
    // Keep the longer timeout isolated to Support Chat only.
    private val supportClient: OkHttpClient by lazy {
        client.newBuilder()
            .readTimeout(70, TimeUnit.SECONDS)
            .callTimeout(75, TimeUnit.SECONDS)
            .build()
    }

    // Keep the initial session check bounded so a slow server cannot leave
    // the app on its startup screen for the full general API timeout.
    private val sessionClient: OkHttpClient by lazy {
        client.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .callTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    // Longer deadline for profile-photo uploads on slower mobile networks.
    // The normal cookie jar is shared to preserve the signed-in session.
    private val photoUploadClient: OkHttpClient by lazy {
        client.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(90, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)
            .build()
    }

    fun initialize(context: Context) { appContext = context.applicationContext }

    private fun ensureInitialized() {
        check(::appContext.isInitialized) { "ApiClient.initialize(context) must be called first." }
    }

    private fun parseResponse(
        response: okhttp3.Response,
        raw: String,
        fallbackMessage: String
    ): JSONObject {
        val contentType = response.header("Content-Type").orEmpty()
        val json = try {
            JSONObject(raw)
        } catch (_: Exception) {
            val location = response.header("Location").orEmpty()
            val cleanBody = raw.replace(Regex("\\s+"), " ").trim().take(180)
            val message = when {
                response.code == 405 ->
                    "The website server rejected this request method (HTTP 405): ${response.request.method} ${response.request.url.encodedPath}. Please contact Admin if the problem continues."
                response.code in 300..399 ->
                    "Server redirected the API request (HTTP ${response.code})" +
                        if (location.isNotBlank()) " to $location." else "."
                raw.isBlank() ->
                    "Empty server response (HTTP ${response.code}, ${contentType.ifBlank { "unknown content type" }})."
                else ->
                    "Non-JSON server response (HTTP ${response.code}, ${contentType.ifBlank { "unknown content type" }}): $cleanBody"
            }
            JSONObject().put("success", false).put("message", message)
        }

        if (!response.isSuccessful) {
            json.put("http_code", response.code)
            if (!json.has("message")) {
                json.put("message", "$fallbackMessage (${response.code}).")
            }
        }
        return json
    }

    private fun cachePreferences() = EncryptedSharedPreferences.create(
        appContext,
        "eren_offline_cache_v1",
        MasterKey.Builder(appContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private fun cacheKey(url: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray())
        return "get_" + digest.joinToString("") { "%02x".format(it) }
    }

    private fun readCachedGet(url: String): JSONObject? {
        val raw = cachePreferences().getString(cacheKey(url), null) ?: return null
        return try {
            val wrapper = JSONObject(raw)
            val value = JSONObject(wrapper.optString("body", "{}"))
            value.put("offline_cached", true)
            value.put("cache_timestamp", wrapper.optLong("saved_at", 0L))
            value
        } catch (_: Exception) { null }
    }

    private fun saveCachedGet(url: String, raw: String) {
        // Only successful JSON GET responses are cached. Mutations are never cached or replayed.
        try {
            JSONObject(raw)
            cachePreferences().edit().putString(cacheKey(url), JSONObject()
                .put("body", raw)
                .put("saved_at", System.currentTimeMillis()).toString()).apply()
        } catch (_: Exception) { }
    }

    private fun offlineFailure(): JSONObject = JSONObject()
        .put("success", false)
        .put("offline", true)
        .put("message", "You're Offline. Connect to the internet and try again.")

    private suspend fun execute(request: Request): JSONObject = withContext(Dispatchers.IO) {
        ensureInitialized()
        val isRead = request.method.equals("GET", ignoreCase = true)
        if (!isRead && !hasValidatedInternet()) return@withContext offlineFailure()
        try {
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (isRead && response.isSuccessful) saveCachedGet(request.url.toString(), raw)
                val parsed = parseResponse(response, raw, "Request failed")
                if (!isRead && response.isSuccessful) cachePreferences().edit().clear().apply()
                parsed
            }
        } catch (e: Exception) {
            if (isRead) readCachedGet(request.url.toString()) ?: throw e else throw e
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
            .header("Origin", BASE_URL)
            .header("Referer", "$BASE_URL/")
            .post(body).build()
        return execute(request)
    }

    suspend fun delete(path: String, data: JSONObject = JSONObject()): JSONObject {
        val body = data.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(BASE_URL + path)
            .header("Accept", "application/json")
            .delete(body).build()
        return execute(request)
    }

    suspend fun deleteAccount(password: String, confirmation: String): JSONObject =
        post("/api/account/delete", JSONObject().put("password", password).put("confirm", confirmation))

    suspend fun login(identity: String, password: String): JSONObject =
        post("/auth/login", JSONObject().put("identity", identity).put("password", password))

    suspend fun getPasskeys(): JSONObject = get("/api/passkeys")
    suspend fun passkeyRegistrationOptions(): JSONObject = post("/api/passkeys/register/options")
    suspend fun verifyPasskeyRegistration(payload: JSONObject): JSONObject = post("/api/passkeys/register/verify", payload)
    suspend fun passkeyAuthenticationOptions(): JSONObject = post("/auth/passkey/options")
    suspend fun verifyPasskeyAuthentication(payload: JSONObject): JSONObject = post("/auth/passkey/verify", payload)

    // Website backend sends the password-reset approval request to the account's linked Telegram.
    suspend fun forgotPassword(identity: String): JSONObject =
        post("/auth/forgot-password", JSONObject().put("identity", identity))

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

    suspend fun authStatus(): JSONObject = withContext(Dispatchers.IO) {
        ensureInitialized()
        val url = "$BASE_URL/auth-status"
        if (!hasValidatedInternet()) return@withContext readCachedGet(url) ?: offlineFailure()
        val request = Request.Builder().url(url).header("Accept", "application/json").get().build()
        try {
            sessionClient.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (response.isSuccessful) saveCachedGet(url, raw)
                parseResponse(response, raw, "Session check failed")
            }
        } catch (e: Exception) {
            readCachedGet(url) ?: throw e
        }
    }
    suspend fun profile(): JSONObject = get("/api/me")
    suspend fun createTelegramLinkCode(): JSONObject = post("/api/telegram/link-code")
    suspend fun logout(): JSONObject = post("/logout")

    // Live Arcadezy-backed catalog. The backend remains the source of truth for regions, prices and stock.
    suspend fun catalogGames(): JSONObject = get("/api/catalog/games")

    suspend fun catalogProducts(gameKey: String): JSONObject =
        get("/api/catalog/products?game=${urlEncode(gameKey)}")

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

    private fun hasValidatedInternet(): Boolean {
        ensureInitialized()
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    // Never queue orders or submit using cached prices while offline. The backend remains
    // responsible for the authoritative quote, wallet debit, order creation and reconciliation.
    suspend fun placeOrder(order: JSONObject): JSONObject {
        if (!hasValidatedInternet()) {
            return JSONObject().put("success", false)
                .put("message", "You're Offline. Connect to the internet and retry your order.")
        }
        return post("/api/order", order)
    }

    suspend fun orderTracking(publicOrderId: String): JSONObject =
        get("/api/order/${urlEncodePath(publicOrderId)}/tracking")

    suspend fun uploadProfilePhoto(file: File): JSONObject = withContext(Dispatchers.IO) {
        ensureInitialized()
        if (!hasValidatedInternet()) return@withContext offlineFailure()
        if (!file.exists() || !file.isFile) throw IOException("Selected image is unavailable.")
        if (file.length() <= 0L) throw IOException("The selected image is empty. Please choose another photo.")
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
            .header("Accept", "application/json")
            .header("Origin", BASE_URL)
            .header("Referer", "$BASE_URL/")
            .post(body).build()
        photoUploadClient.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val parsed = parseResponse(response, raw, "Photo upload failed")
            if (response.isSuccessful && parsed.optBoolean("success")) {
                cachePreferences().edit().clear().apply()
            }
            parsed
        }
    }

    suspend fun getAppUpdate(currentVersionCode: Long): JSONObject =
        get("/api/app/update?current_version_code=$currentVersionCode")

    suspend fun getFaq(): JSONObject = get("/api/support/faq")

    suspend fun sendSupportMessage(message: String, history: JSONArray = JSONArray()): JSONObject {
        val body = JSONObject()
            .put("message", message)
            .put("history", history)
            .toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("$BASE_URL/api/support/chat")
            .header("Accept", "application/json")
            .header("Origin", BASE_URL)
            .header("Referer", "$BASE_URL/")
            .post(body)
            .build()
        return withContext(Dispatchers.IO) {
            ensureInitialized()
            if (!hasValidatedInternet()) return@withContext offlineFailure()
            supportClient.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                parseResponse(response, raw, "Support Chat request failed")
            }
        }
    }

    // Account preferences and in-app notifications are backed by the website API.
    suspend fun getPreferences(): JSONObject = get("/api/preferences")

    suspend fun savePreferences(
        language: String,
        theme: String,
        notifyOrders: Boolean,
        notifyDeposits: Boolean,
        notifyPromotions: Boolean
    ): JSONObject = post("/api/preferences", JSONObject()
        .put("language", language)
        .put("theme", theme)
        .put("notify_orders", notifyOrders)
        .put("notify_deposits", notifyDeposits)
        .put("notify_promotions", notifyPromotions))

    suspend fun getNotifications(): JSONObject = get("/api/notifications")

    suspend fun markNotificationRead(id: Int? = null): JSONObject = post(
        "/api/notifications/read",
        JSONObject().put("id", id ?: "all")
    )

    // Saved IDs and favorites are account records stored by the backend, not local mock data.
    suspend fun getSavedGameIds(gameKey: String = ""): JSONObject =
        get("/api/saved-ids" + if (gameKey.isBlank()) "" else "?game=${urlEncode(gameKey)}")

    suspend fun saveGameId(gameKey: String, label: String, values: JSONObject): JSONObject =
        post("/api/saved-ids", JSONObject()
            .put("game_key", gameKey)
            .put("label", label)
            .put("values", values))

    suspend fun deleteSavedGameId(id: Int): JSONObject =
        delete("/api/saved-ids", JSONObject().put("id", id))

    suspend fun getFavorites(codesOnly: Boolean = false): JSONObject =
        get("/api/favorites" + if (codesOnly) "?codes=1" else "")

    suspend fun addFavorite(gameKey: String, productCode: String, productName: String): JSONObject =
        post("/api/favorites", JSONObject()
            .put("game_key", gameKey)
            .put("product_code", productCode)
            .put("product_name", productName))

    suspend fun deleteFavorite(id: Int): JSONObject =
        delete("/api/favorites", JSONObject().put("id", id))

    suspend fun paymentInfo(): JSONObject = get("/api/payment-info")

    suspend fun createMmkDeposit(method: String, amount: String, screenshot: File): JSONObject =
        withContext(Dispatchers.IO) {
            ensureInitialized()
            if (!hasValidatedInternet()) return@withContext offlineFailure()
            if (!screenshot.exists() || !screenshot.isFile) throw IOException("Payment screenshot is unavailable.")
            if (screenshot.length() > 10L * 1024L * 1024L) throw IOException("Payment screenshot must not exceed 10 MB.")
            val mime = when (screenshot.extension.lowercase()) {
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> throw IOException("Use a JPG, PNG or WEBP screenshot.")
            }
            val body = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("method", method)
                .addFormDataPart("amount", amount)
                .addFormDataPart("screenshot", screenshot.name, screenshot.asRequestBody(mime.toMediaType()))
                .build()
            val request = Request.Builder().url("$BASE_URL/api/deposit")
                .header("Accept", "application/json").post(body).build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                val parsed = parseResponse(response, raw, "Deposit request failed")
                if (response.isSuccessful) cachePreferences().edit().clear().apply()
                parsed
            }
        }

    suspend fun createUsdtDeposit(amount: String): JSONObject =
        post("/api/usdt/request", JSONObject().put("amount", amount))

    suspend fun submitUsdtTxid(depositId: Int, txid: String): JSONObject =
        post("/api/usdt/txid", JSONObject().put("deposit_id", depositId).put("txid", txid))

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

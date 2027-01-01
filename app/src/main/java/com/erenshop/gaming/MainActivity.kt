
package com.erenshop.gaming

import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.ClipData
import android.widget.Toast
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

private var ShopTheme by mutableStateOf("eren")
private var ShopLanguage by mutableStateOf("en")
private var Background by mutableStateOf(Color(0xFF080D19))
private var Panel by mutableStateOf(Color(0xFF111B2D))
private var Cyan by mutableStateOf(Color(0xFF00E5FF))
private var Purple by mutableStateOf(Color(0xFF9B6DFF))
private var White by mutableStateOf(Color(0xFFEAF4FF))
private var Muted by mutableStateOf(Color(0xFF91A4BD))
private var Red by mutableStateOf(Color(0xFFFF5577))

private fun applyShopTheme(theme: String) {
    ShopTheme = when (theme.lowercase()) { "light" -> "light"; "dark" -> "dark"; else -> "eren" }
    if (ShopTheme == "light") {
        Background = Color(0xFFF0F4FA)
        Panel = Color(0xFFFFFFFF)
        Cyan = Color(0xFF007D9C)
        Purple = Color(0xFF7047B8)
        White = Color(0xFF17263B)
        Muted = Color(0xFF53657B)
        Red = Color(0xFFC6284D)
    } else {
        Background = Color(0xFF080D19)
        Panel = if (ShopTheme == "dark") Color(0xFF101722) else Color(0xFF111B2D)
        Cyan = Color(0xFF00E5FF)
        Purple = Color(0xFF9B6DFF)
        White = Color(0xFFEAF4FF)
        Muted = Color(0xFF91A4BD)
        Red = Color(0xFFFF5577)
    }
}

private val japaneseUi = mapOf(
    "Home" to "ホーム", "Catalog" to "カタログ", "History" to "履歴", "Wallet" to "ウォレット", "Profile" to "プロフィール",
    "SETTINGS" to "設定", "Settings" to "設定", "GAME CATALOG" to "ゲームカタログ", "GAME TOP-UP" to "ゲームチャージ",
    "DIGITAL" to "デジタル", "GIFT CARD" to "ギフトカード", "REVIEW & BUY" to "内容を確認して購入", "BUY NOW" to "今すぐ購入",
    "GET GIFT CARD" to "ギフトカードを購入", "Back" to "戻る", "Refresh" to "更新", "Favorite" to "お気に入り",
    "FAVORITES" to "お気に入り", "Saved IDs" to "保存済みID", "No favorites saved yet." to "お気に入りはまだありません。",
    "No notifications yet." to "通知はありません。", "LANGUAGE" to "言語", "APPEARANCE" to "外観",
    "IN-APP NOTIFICATIONS" to "アプリ内通知", "Order updates" to "注文の更新", "Deposit updates" to "入金の更新",
    "Promotions" to "プロモーション", "English" to "英語", "日本語 (Japanese)" to "日本語",
    "Dark Neon Cyan / Purple" to "ダークネオン シアン / パープル", "Light" to "ライト", "Dark" to "ダーク", "Eren Neon" to "Eren ネオン",
    "Please Register or Log in First." to "先に登録またはログインしてください。", "No products available for this game." to "このゲームの商品はありません。",
    "No backend catalog items in this category." to "このカテゴリーの商品はありません。", "PAY WITH" to "支払い方法",
    "PLACE ORDER" to "注文する", "CANCEL" to "キャンセル", "Submitting..." to "送信中...", "Out of Stock" to "在庫切れ",
    "PROFILE" to "プロフィール", "LOG OUT" to "ログアウト", "DELETE ACCOUNT" to "アカウント削除", "OPEN WEBSITE" to "ウェブサイトを開く",
    "CLOSE" to "閉じる", "OK" to "OK", "Cancel" to "キャンセル", "Delete Permanently" to "完全に削除",
    "Notifications" to "通知", "MARK ALL READ" to "すべて既読にする", "ORDER HISTORY" to "注文履歴",
    "Global" to "グローバル", "Singapore / Malaysia" to "シンガポール / マレーシア", "Russia" to "ロシア",
    "Brazil" to "ブラジル", "Exclusive" to "限定", "Indonesia" to "インドネシア", "Malaysia" to "マレーシア",
    "Singapore" to "シンガポール", "Turkey" to "トルコ", "United States" to "アメリカ", "Philippines" to "フィリピン",
    "DEPOSIT HISTORY" to "入金履歴", "Balance Transfer" to "残高振替", "Deposit" to "入金", "No wallet records yet." to "ウォレット履歴はありません。",
    "AI Support Assistant" to "AIサポートアシスタント", "AI is replying..." to "AIが返信しています...", "Account Name" to "アカウント名",
    "Account Password" to "アカウントのパスワード", "Amount (USD)" to "金額 (USD)", "BALANCE TRANSFERS" to "残高振替",
    "BNB Chain TxID" to "BNBチェーン TxID", "Backend Game Key" to "バックエンドゲームキー",
    "CHECK GAME ID" to "ゲームIDを確認", "Change Profile Photo" to "プロフィール写真を変更", "Confirm" to "確認",
    "Confirmation Required" to "確認が必要です", "Contact Admin" to "管理者に連絡", "DELETE" to "削除",
    "DEPOSIT" to "入金", "Delete Account" to "アカウントを削除", "Deposit updates" to "入金の更新",
    "EREN'S GAMING SHOP" to "EREN'S GAMING SHOP", "Enter your password" to "パスワードを入力してください", "Eren's App Support" to "Eren アプリサポート",
    "Frequently Asked Questions" to "よくある質問", "GAME TOP-UP • DIGITAL SERVICES" to "ゲームチャージ • デジタルサービス",
    "Game Top-up & Digital Services" to "ゲームチャージとデジタルサービス", "I agree to the Privacy Policy" to "プライバシーポリシーに同意します",
    "I agree to the Terms & Conditions" to "利用規約に同意します", "LATER" to "後で", "MARK READ" to "既読にする",
    "MY FAVORITES" to "お気に入り", "MY PROFILE" to "マイプロフィール", "Merchant & API Services" to "マーチャント・APIサービス",
    "No FAQ information available." to "FAQ情報はありません。", "NOTIFICATIONS" to "通知", "Payment details for this method are currently unavailable." to "この支払い方法の詳細は現在利用できません。",
    "Player / User ID" to "プレイヤー / ユーザーID", "Player ID / User ID" to "プレイヤーID / ユーザーID", "POPULAR GAMES" to "人気ゲーム",
    "Quantity" to "数量", "SAVE" to "保存", "SAVE GAME ID" to "ゲームIDを保存", "SAVED GAME IDs" to "保存済みゲームID",
    "SELECT PAYMENT METHOD" to "支払い方法を選択", "Saved ID Name" to "保存ID名", "Server / Zone ID" to "サーバー / ゾーンID",
    "Server / Zone ID (if required)" to "サーバー / ゾーンID (必要な場合)", "Type your message..." to "メッセージを入力...",
    "UPDATE NOW" to "今すぐ更新", "USDT WALLET ADDRESS" to "USDTウォレットアドレス", "Uploading..." to "アップロード中...",
    "VIEW ALL" to "すべて表示", "WALLET DEPOSIT" to "ウォレット入金", "What's New" to "更新内容",
    "This section is being prepared." to "このセクションは準備中です。", "This action is permanent. Your account will be deleted." to "この操作は取り消せません。アカウントが削除されます。",
    "Type DELETE to confirm" to "確認するには DELETE と入力してください", "Public ID: \$publicId" to "公開ID: \$publicId",
    "Your gaming top-up destination." to "チャージ先のゲームアカウントです。", "OR CONTINUE WITH" to "または次の方法で続行", "Continue with Google" to "Googleで続行", "TEMPORARY UNAVAILABLE" to "一時的に利用できません", "Continue with Passkey" to "パスキーで続行", "COMING SOON" to "近日公開", "Power By 熱•| єяєη ιѕη'т 4υ" to "Power By 熱•| єяєη ιѕη'т 4υ"
)

@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val displayText = if (ShopLanguage == "ja") japaneseUi[text] ?: text else text
    MaterialText(text = displayText, modifier = modifier, color = color, fontSize = fontSize,
        fontWeight = fontWeight, textAlign = textAlign, lineHeight = lineHeight,
        maxLines = maxLines, overflow = overflow)
}

private fun hasInternetConnection(context: Context): Boolean {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

private fun resolveBackendUrl(path: String): String = when {
    path.isBlank() || path == "null" -> ""
    path.startsWith("https://") || path.startsWith("http://") -> path
    else -> "https://eren-shop.cc.cd" + if (path.startsWith("/")) path else "/$path"
}

private fun copyShopValue(context: Context, label: String, value: String) {
    if (value.isBlank()) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
}

private fun downloadAndInstallApk(context: Context, rawUrl: String, onStatus: (String) -> Unit) {
    val url = resolveBackendUrl(rawUrl)
    if (!url.startsWith("https://")) {
        onStatus("The update download link is invalid.")
        return
    }
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            onStatus("Allow Eren's Gaming Shop to install unknown apps, then tap Update Now again.")
            val settingsIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return
        }
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle("Eren's Gaming Shop Update")
            .setDescription("Downloading the latest app version")
            .setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "eren-shop-update.apk")
        val downloadId = manager.enqueue(request)
        onStatus("Downloading update…")
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) != downloadId) return
                runCatching { context.unregisterReceiver(this) }
                val query = DownloadManager.Query().setFilterById(downloadId)
                manager.query(query)?.use { cursor ->
                    if (!cursor.moveToFirst()) {
                        onStatus("Could not verify the downloaded update.")
                        return
                    }
                    val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    if (status != DownloadManager.STATUS_SUCCESSFUL) {
                        val reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
                        onStatus("Update download failed (code $reason). Please try again.")
                        return
                    }
                }
                val apkUri = manager.getUriForDownloadedFile(downloadId)
                if (apkUri == null) {
                    onStatus("The downloaded APK could not be opened.")
                    return
                }
                val installIntent = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(apkUri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.startActivity(installIntent)
                onStatus("Opening Android installer…")
            }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_NOT_EXPORTED)
    } catch (e: Exception) {
        onStatus(e.message ?: "Could not start the update download.")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.initialize(applicationContext)

        setContent {
            MaterialTheme(
                colorScheme = if (ShopTheme == "light") lightColorScheme(
                    background = Background, surface = Panel, primary = Cyan, secondary = Purple,
                    onBackground = White, onSurface = White
                ) else darkColorScheme(
                    background = Background, surface = Panel, primary = Cyan, secondary = Purple,
                    onBackground = White, onSurface = White
                )
            ) {
                ErenShopApp()
            }
        }
    }
}

@Composable
private fun ErenShopApp() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var isOnline by remember(context) { mutableStateOf(hasInternetConnection(context)) }

    DisposableEffect(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                isOnline = hasInternetConnection(context)
            }
            override fun onLost(network: android.net.Network) {
                isOnline = hasInternetConnection(context)
            }
            override fun onCapabilitiesChanged(network: android.net.Network, capabilities: NetworkCapabilities) {
                isOnline = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        try {
            manager?.registerNetworkCallback(NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(), callback)
        } catch (_: Exception) { }
        onDispose { try { manager?.unregisterNetworkCallback(callback) } catch (_: Exception) { } }
    }

    var loading by remember { mutableStateOf(true) }
    var loggedIn by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Home") }
    var requestedGameKey by remember { mutableStateOf<String?>(null) }
    var updateMetadata by remember { mutableStateOf<JSONObject?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf("") }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var publicId by remember { mutableStateOf("") }
    var unreadCount by remember { mutableStateOf(0) }
    var showNotifications by remember { mutableStateOf(false) }
    var showMerchantNotice by remember { mutableStateOf(false) }
    var photoUrl by remember { mutableStateOf<String?>(null) }
    var balanceMmk by remember { mutableStateOf(0.0) }
    var balanceUsdt by remember { mutableStateOf(0.0) }
    var message by remember { mutableStateOf("") }

    var showFaq by remember { mutableStateOf(false) }
    var showChat by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    fun refreshSession() {
        scope.launch {
            loading = true
            try {
                // Resolve the session first so optional API calls cannot hold
                // the whole application behind the startup spinner.
                val result = withTimeout(12_000) { ApiClient.authStatus() }
                loggedIn = result.optBoolean("logged_in", false)
                email = result.optString("email", "")
                publicId = result.optString("public_id", "")
                username = result.optString("account_name", "")
                    .ifBlank { result.optString("username", "") }
                balanceMmk = result.optDouble("wallet_balance", 0.0)
                balanceUsdt = result.optDouble("usdt_wallet_balance", 0.0)

                if (!loggedIn) {
                    selectedTab = "Home"
                    username = ""
                    email = ""
                    publicId = ""
                    unreadCount = 0
                    photoUrl = null
                    balanceMmk = 0.0
                    balanceUsdt = 0.0
                } else {
                    photoUrl = null
                }
            } catch (e: Exception) {
                message = if (e is kotlinx.coroutines.TimeoutCancellationException) {
                    "Server is taking too long to respond. Please check your connection and retry."
                } else {
                    e.message ?: "Connection error."
                }
                loggedIn = false
            } finally {
                loading = false
            }

            // Refresh non-essential signed-in details after the main UI is visible.
            if (loggedIn) {
                scope.launch {
                    try {
                        coroutineScope {
                            val preferencesTask = async { ApiClient.getPreferences() }
                            val profileTask = async { ApiClient.profile() }
                            val notificationsTask = async { ApiClient.getNotifications() }

                            val preferencesResult = preferencesTask.await()
                            val savedPreferences = preferencesResult.optJSONObject("preferences")
                            if (preferencesResult.optBoolean("success") && savedPreferences != null) {
                                ShopLanguage = if (savedPreferences.optString("language") == "ja") "ja" else "en"
                                applyShopTheme(savedPreferences.optString("theme", "eren"))
                            }

                            val profileResult = profileTask.await()
                            if (profileResult.optBoolean("success")) {
                                val profile = profileResult.optJSONObject("profile")
                                photoUrl = resolveBackendUrl(profile?.optString("profile_photo_url").orEmpty())
                                    .takeIf { it.isNotBlank() }
                                balanceMmk = profile?.optDouble("wallet_balance", balanceMmk) ?: balanceMmk
                                balanceUsdt = profile?.optDouble("usdt_wallet_balance", balanceUsdt) ?: balanceUsdt
                            }

                            val notificationResult = notificationsTask.await()
                            unreadCount = notificationResult.optInt("unread_count", 0)
                        }
                    } catch (_: Exception) {
                        // Keep the app usable if optional profile data is unavailable.
                    }
                }
            }
        }
    }

    var wasOffline by remember { mutableStateOf(!isOnline) }
    LaunchedEffect(Unit) {
        refreshSession()
    }
    LaunchedEffect(isOnline) {
        if (!isOnline) {
            wasOffline = true
        } else if (wasOffline) {
            wasOffline = false
            refreshSession()
        }
    }

    @Suppress("DEPRECATION")
    fun checkForAppUpdate() {
        if (!isOnline) return
        scope.launch {
            try {
                val installedCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
                } else {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionCode.toLong()
                }
                val meta = withTimeout(12_000) { ApiClient.getAppUpdate(installedCode) }
                if (meta.optBoolean("success") && meta.optBoolean("update_available") &&
                    meta.optLong("version_code", 0L) > installedCode &&
                    meta.optString("apk_url").startsWith("https://")) {
                    updateMetadata = meta
                    showUpdateDialog = true
                    updateStatus = ""
                }
            } catch (_: Exception) {
                // Update checks are optional and must never block login or app startup.
            }
        }
    }

    // The update alert is checked only inside the Android app; no website banner is used.
    LaunchedEffect(isOnline) { if (isOnline) checkForAppUpdate() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (!isOnline) {
                Surface(color = Color(0xFF4A1723), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = Color(0xFFFF8A9D), modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Column(Modifier.weight(1f)) {
                            Text("You're Offline", color = Color(0xFFFFB6C2), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Showing saved information where available. Prices may be outdated; orders and payments are disabled.", color = Color(0xFFFFDCE2), fontSize = 9.sp)
                        }
                        TextButton(onClick = {
                            scope.launch {
                                // Check both Android's validated network state and the
                                // app backend, so Retry does not dismiss the banner on
                                // Wi-Fi/mobile data that still cannot reach the server.
                                delay(500)
                                if (!hasInternetConnection(context)) {
                                    isOnline = false
                                } else {
                                    try {
                                        val probe = withTimeout(10_000) { ApiClient.authStatus() }
                                        val backendReachable = !probe.optBoolean("offline_cached", false)
                                        isOnline = backendReachable
                                        if (backendReachable) refreshSession()
                                    } catch (_: Exception) {
                                        isOnline = false
                                    }
                                }
                            }
                        }) {
                            Text("RETRY", color = Color(0xFFFFB6C2), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.eren_shop_logo),
                    contentDescription = "Eren's Shop Logo",
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(9.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.width(10.dp))

                Column {
                    Text(
                        "EREN'S GAMING SHOP",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "GAME TOP-UP • DIGITAL SERVICES",
                        color = Muted,
                        fontSize = 9.sp
                    )
                }

                Spacer(Modifier.weight(1f))

                if (loggedIn) {
                    Box {
                        IconButton(onClick = { showNotifications = true }) {
                            Icon(Icons.Outlined.NotificationsNone, contentDescription = "Notifications", tint = Cyan)
                        }
                        if (unreadCount > 0) {
                            Box(
                                Modifier.align(Alignment.TopEnd).sizeIn(minWidth = 16.dp, minHeight = 16.dp)
                                    .background(Red, CircleShape).padding(horizontal = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (unreadCount > 9) "9+" else unreadCount.toString(), color = White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                    Surface(
                        onClick = { selectedTab = "Profile" },
                        shape = CircleShape,
                        color = Panel,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (!photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = "Open profile",
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Outlined.PersonOutline, contentDescription = "Open profile", tint = Cyan)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF25334A))

            if (loading) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Cyan)
                }
            } else if (!loggedIn) {
                AuthScreen(
                    onPasskeyLogin = {
                        scope.launch {
                            loading = true
                            refreshSession()
                        }
                    },
                    onLogin = { identity, password ->
                        scope.launch {
                            loading = true
                            try {
                                val result = ApiClient.login(
                                    identity,
                                    password
                                )

                                if (result.optBoolean("success")) {
                                    refreshSession()
                                } else {
                                    message = result.optString(
                                        "message",
                                        "Login failed."
                                    )
                                    loading = false
                                }
                            } catch (e: Exception) {
                                message = e.message ?: "Login failed."
                                loading = false
                            }
                        }
                    },
                    onContactUs = { showChat = true },
                    onRegister = { user, mail, password ->
                        scope.launch {
                            loading = true
                            try {
                                val result = ApiClient.register(
                                    user,
                                    mail,
                                    password
                                )

                                if (result.optBoolean("success")) {
                                    message = result.optString("message", "Registration successful. Please log in.")
                                    loading = false
                                } else {
                                    message = result.optString("message", "Registration failed.")
                                    loading = false
                                }
                            } catch (e: Exception) {
                                message = e.message ?: "Registration failed."
                                loading = false
                            }
                        }
                    }
                )
            } else {
                Box(Modifier.weight(1f)) {
                    when (selectedTab) {
                        "Home" -> HomeScreen(username, balanceMmk, balanceUsdt) { gameKey -> requestedGameKey = gameKey; selectedTab = "Catalog" }

                        "Catalog" -> CatalogScreen(
                            initialGameKey = requestedGameKey,
                            onInitialGameHandled = { requestedGameKey = null },
                            onOrderPlaced = { orderMessage -> message = orderMessage; refreshSession() }
                        )

                        "History" -> HistoryScreen()

                        "Wallet" -> WalletScreen()

                        "Settings" -> SettingsScreen(onBack = { selectedTab = "Profile" })

                        "Saved IDs" -> SavedIdsScreen(onBack = { selectedTab = "Profile" })

                        "Favorites" -> FavoritesScreen(onBack = { selectedTab = "Profile" })

                        "Profile" -> ProfileScreen(
                            username = username,
                            email = email,
                            publicId = publicId,
                            photoUrl = photoUrl,
                            onOpenSettings = { selectedTab = "Settings" },
                            onOpenSavedIds = { selectedTab = "Saved IDs" },
                            onOpenFavorites = { selectedTab = "Favorites" },
                            onMerchantInfo = { showMerchantNotice = true },
                            onPhotoUploaded = {
                                photoUrl = it
                            },
                            onLogout = {
                                scope.launch {
                                    try {
                                        val result = ApiClient.logout()

                                        if (result.optBoolean("success")) {
                                            ApiClient.clearSession()
                                            loggedIn = false
                                            selectedTab = "Home"
                                            photoUrl = null
                                            username = ""
                                            email = ""
                                            publicId = ""
                                            unreadCount = 0
                                        } else {
                                            message = result.optString(
                                                "message",
                                                "Logout failed."
                                            )
                                        }
                                    } catch (e: Exception) {
                                        message = e.message ?: "Logout failed."
                                    }
                                }
                            },
                            onDeleteClick = {
                                showDelete = true
                            }
                        )

                        else -> HomeScreen(username, balanceMmk, balanceUsdt) { gameKey -> requestedGameKey = gameKey; selectedTab = "Catalog" }
                    }
                }

                NavigationBar(
                    containerColor = Panel,
                    contentColor = Cyan
                ) {
                    listOf(
                        Triple(
                            "Home",
                            Icons.Outlined.Home,
                            "Home"
                        ),
                        Triple(
                            "Catalog",
                            Icons.Outlined.GridView,
                            "Catalog"
                        ),
                        Triple(
                            "History",
                            Icons.Outlined.History,
                            "History"
                        ),
                        Triple(
                            "Wallet",
                            Icons.Outlined.AccountBalanceWallet,
                            "Wallet"
                        ),
                        Triple(
                            "Profile",
                            Icons.Outlined.PersonOutline,
                            "Profile"
                        )
                    ).forEach { (label, icon, tab) ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = {
                                selectedTab = tab
                            },
                            icon = {
                                Icon(
                                    icon,
                                    contentDescription = label
                                )
                            },
                            label = {
                                Text(label, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Cyan,
                                selectedTextColor = Cyan,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted,
                                indicatorColor = Color(0xFF20344A)
                            )
                        )
                    }
                }
            }
        }

        if (loggedIn) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 16.dp,
                        bottom = 88.dp
                    ),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = { showFaq = true },
                    containerColor = Panel,
                    contentColor = Cyan
                ) {
                    Icon(
                        Icons.Outlined.HelpOutline,
                        contentDescription = "FAQ"
                    )
                }

                FloatingActionButton(
                    onClick = { showChat = true },
                    containerColor = Panel,
                    contentColor = Purple
                ) {
                    Icon(
                        Icons.Outlined.SmartToy,
                        contentDescription = "Support Chat AI"
                    )
                }
            }
        }

        if (message.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { message = "" },
                confirmButton = {
                    TextButton(onClick = { message = "" }) {
                        Text("OK", color = Cyan)
                    }
                },
                title = {
                    Text("Eren's Gaming Shop", color = White)
                },
                text = {
                    Text(message, color = Muted)
                },
                containerColor = Panel
            )
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            onClose = { showNotifications = false },
            onUnreadChanged = { unreadCount = it }
        )
    }

    if (showMerchantNotice) {
        AlertDialog(
            onDismissRequest = { showMerchantNotice = false },
            containerColor = Panel,
            title = { Text("Merchant & API Services", color = White) },
            text = { Text("Merchant and API services are available on the Eren's Shop website, not inside this app.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    showMerchantNotice = false
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://eren-shop.cc.cd"))) }
                }) { Text("OPEN WEBSITE", color = Cyan) }
            },
            dismissButton = { TextButton(onClick = { showMerchantNotice = false }) { Text("CLOSE", color = Muted) } }
        )
    }

    if (showFaq) {
        FaqDialog(onClose = { showFaq = false })
    }

    if (showChat) {
        SupportChatDialog(onClose = { showChat = false })
    }

    if (showDelete) {
        DeleteAccountDialog(
            onClose = { showDelete = false },
            onConfirm = { password ->
                scope.launch {
                    try {
                        val result = ApiClient.deleteAccount(
                            password,
                            "DELETE"
                        )

                        if (result.optBoolean("success")) {
                            ApiClient.clearSession()
                            loggedIn = false
                            selectedTab = "Home"
                            photoUrl = null
                            username = ""
                            email = ""
                            showDelete = false
                            message = result.optString(
                                "message",
                                "Account deleted."
                            )
                        } else {
                            message = result.optString(
                                "message",
                                "Account deletion failed."
                            )
                        }
                    } catch (e: Exception) {
                        message = e.message ?: "Delete failed."
                    }
                }
            }
        )
    }
    if (showUpdateDialog && updateMetadata != null) {
        val meta = updateMetadata!!
        val forced = meta.optBoolean("force_update", false)
        val changelogValue = meta.opt("changelog")
        val changelog = when (changelogValue) {
            is JSONArray -> (0 until changelogValue.length()).joinToString("\n") { "• ${changelogValue.optString(it)}" }
            else -> changelogValue?.toString().orEmpty()
        }
        AlertDialog(
            onDismissRequest = { if (!forced) showUpdateDialog = false },
            containerColor = Panel,
            title = {
                val updatePulse = rememberInfiniteTransition(label = "apk-update-alert")
                val updateDotAlpha by updatePulse.animateFloat(
                    initialValue = 0.25f, targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
                    label = "apk-update-dot"
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).background(Color(0xFF22C55E).copy(alpha = updateDotAlpha), CircleShape))
                    Spacer(Modifier.width(9.dp))
                    Text("Eren's Gaming Shop Update", color = Cyan, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text("Version ${meta.optString("version_name", meta.optString("version_code"))} is available.", color = White)
                    if (changelog.isNotBlank()) {
                        Spacer(Modifier.height(9.dp))
                        Text("What's New", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(changelog, color = Muted, fontSize = 11.sp)
                    }
                    if (updateStatus.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(updateStatus, color = if (updateStatus.startsWith("Update download failed") || updateStatus.startsWith("Could not")) Red else Muted, fontSize = 10.sp)
                    }
                    if (forced) {
                        Spacer(Modifier.height(8.dp))
                        Text("This update is required to continue using the app.", color = Red, fontSize = 10.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    downloadAndInstallApk(context, meta.optString("apk_url")) { updateStatus = it }
                }) { Text("UPDATE NOW", color = Cyan) }
            },
            dismissButton = {
                if (!forced) TextButton(onClick = { showUpdateDialog = false }) { Text("LATER", color = Muted) }
            }
        )
    }
}


@Composable
private fun GoogleOfficialMark(modifier: Modifier = Modifier) {
    // Official four-colour Google G mark, drawn from Google's standard 24dp vector paths.
    Canvas(modifier = modifier) {
        val scaleX = size.width / 24f
        val scaleY = size.height / 24f
        fun googlePath(data: String): androidx.compose.ui.graphics.Path {
            val path = androidx.compose.ui.graphics.vector.PathParser()
                .parsePathString(data).toPath()
            val matrix = androidx.compose.ui.graphics.Matrix().apply { scale(scaleX, scaleY) }
            path.transform(matrix)
            return path
        }
        drawPath(
            googlePath("M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.22 3.31v2.77h3.57c2.08-1.92 3.29-4.74 3.29-8.09z"),
            Color(0xFF4285F4)
        )
        drawPath(
            googlePath("M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"),
            Color(0xFF34A853)
        )
        drawPath(
            googlePath("M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22 0.81-.62z"),
            Color(0xFFFBBC05)
        )
        drawPath(
            googlePath("M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84C6.71 7.31 9.14 5.38 12 5.38z"),
            Color(0xFFEA4335)
        )
    }
}

@Composable
private fun AuthScreen(
    onPasskeyLogin: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onContactUs: () -> Unit
) {
    var isLogin by remember { mutableStateOf(true) }
    var identity by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var consentAccepted by remember { mutableStateOf(false) }
    var showConsentWarning by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var showForgotPassword by remember { mutableStateOf(false) }
    var forgotIdentity by remember { mutableStateOf("") }
    var forgotLoading by remember { mutableStateOf(false) }
    var forgotMessage by remember { mutableStateOf("") }
    val authScope = rememberCoroutineScope()
    val context = LocalContext.current
    val passkeyPrefs = remember(context) { context.getSharedPreferences("eren_passkey_state", Context.MODE_PRIVATE) }
    var passkeySet by remember { mutableStateOf(passkeyPrefs.getBoolean("passkey_set", false)) }
    var passkeyBusy by remember { mutableStateOf(false) }
    var passkeyMessage by remember { mutableStateOf("") }
    val passkeyPulse = rememberInfiniteTransition(label = "auth-passkey-status")
    val passkeyDotAlpha by passkeyPulse.animateFloat(initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "auth-passkey-dot")
    fun continueWithPasskey() {
        if (!isLogin) {
            passkeyMessage = "Switch to Login to continue with a passkey."
            return
        }
        if (passkeyBusy) return
        authScope.launch {
            passkeyBusy = true
            passkeyMessage = ""
            try {
                val optionsResponse = ApiClient.passkeyAuthenticationOptions()
                if (!optionsResponse.optBoolean("success", true)) throw Exception(optionsResponse.optString("message", "Could not prepare passkey login."))
                val options = optionsResponse.optJSONObject("publicKey") ?: optionsResponse.optJSONObject("options") ?: optionsResponse
                val credentialManager = CredentialManager.create(context)
                val credential = credentialManager.getCredential(context,
                    GetCredentialRequest(listOf(GetPublicKeyCredentialOption(options.toString())))).credential
                if (credential !is PublicKeyCredential) throw Exception("The selected credential is not a passkey.")
                val result = ApiClient.verifyPasskeyAuthentication(JSONObject().put("credential", JSONObject(credential.authenticationResponseJson)))
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Passkey login failed."))
                passkeySet = true
                passkeyPrefs.edit().putBoolean("passkey_set", true).apply()
                onPasskeyLogin()
            } catch (e: Exception) {
                passkeyMessage = e.message ?: "Passkey login failed."
            } finally { passkeyBusy = false }
        }
    }

    fun submitAuth() {
        error = ""
        if (isLogin) {
            if (identity.isBlank() || password.isBlank()) {
                error = "Please fill in all fields."
            } else {
                onLogin(identity.trim(), password)
            }
        } else {
            when {
                username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() ->
                    error = "Please fill in all fields."
                password != confirmPassword -> error = "Passwords do not match."
                password.length < 8 -> error = "Password must be at least 8 characters."
                else -> onRegister(username.trim(), email.trim(), password)
            }
        }
    }

    val floatTransition = rememberInfiniteTransition()
    val logoFloat by floatTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Keep the complete Login / Register form reachable when the global
            // offline banner reduces the available height on smaller screens.
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(4.dp))

        AsyncImage(
            model = R.drawable.eren_shop_logo,
            contentDescription = "Eren's Gaming Shop logo",
            modifier = Modifier.size(48.dp).offset(y = logoFloat.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(Modifier.height(5.dp))
        Text("EREN'S GAMING SHOP", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Game Top-up & Digital Services", color = Muted, fontSize = 11.sp)

        Spacer(Modifier.height(12.dp))

        if (isLogin) {
            AuthInput(
                value = identity,
                onValueChange = { identity = it },
                label = "Username or Email",
                icon = Icons.Outlined.PersonOutline
            )
        } else {
            AuthInput(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                icon = Icons.Outlined.PersonOutline
            )
            Spacer(Modifier.height(7.dp))
            AuthInput(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                icon = Icons.Outlined.Email
            )
        }

        Spacer(Modifier.height(7.dp))
        AuthInput(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = Icons.Outlined.Lock,
            password = true,
            visible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible }
        )

        if (!isLogin) {
            Spacer(Modifier.height(7.dp))
            AuthInput(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                icon = Icons.Outlined.Lock,
                password = true
            )
        }

        if (isLogin) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onContactUs, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, tint = Cyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Contact Us", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = {
                    forgotIdentity = identity.trim()
                    forgotMessage = ""
                    showForgotPassword = true
                }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) {
                    Text("Forgot Password?", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = consentAccepted,
                onCheckedChange = { consentAccepted = it },
                modifier = Modifier.size(34.dp),
                colors = CheckboxDefaults.colors(
                    checkedColor = Cyan,
                    uncheckedColor = Muted,
                    checkmarkColor = Background
                )
            )
            androidx.compose.foundation.text.ClickableText(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    append("I agree to the ")
                    pushStringAnnotation(tag = "privacy", annotation = "privacy")
                    withStyle(androidx.compose.ui.text.SpanStyle(color = Cyan, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)) { append("Privacy Policy") }
                    pop()
                    append(" & ")
                    pushStringAnnotation(tag = "terms", annotation = "terms")
                    withStyle(androidx.compose.ui.text.SpanStyle(color = Cyan, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)) { append("Terms") }
                    pop()
                },
                modifier = Modifier.weight(1f),
                style = androidx.compose.ui.text.TextStyle(color = Muted, fontSize = 11.sp),
                onClick = { offset ->
                    // The website currently exposes legal text in its own modal rather than standalone routes.
                    // Open the real website in the external browser; users can open the relevant legal item there.
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://eren-shop.cc.cd/"))
                    try { context.startActivity(intent) } catch (_: Exception) { }
                }
            )
        }

        if (error.isNotBlank()) {
            Text(error, color = Red, fontSize = 11.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(7.dp))
        Button(
            onClick = {
                error = ""
                if (!consentAccepted) {
                    showConsentWarning = true
                } else {
                    submitAuth()
                }
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cyan,
                contentColor = Background
            )
        ) {
            Text(if (isLogin) "LOGIN" else "CREATE ACCOUNT", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(4.dp))
        TextButton(
            onClick = {
                isLogin = !isLogin
                error = ""
                consentAccepted = false
                showConsentWarning = false
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                if (isLogin) "Don't have an account? Register" else "Already have an account? Login",
                color = Cyan,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(8.dp))
        Text("OR CONTINUE WITH", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))

        OutlinedButton(
            onClick = { /* Google sign-in remains unavailable until OAuth is configured. */ },
            enabled = false,
            modifier = Modifier.fillMaxWidth(0.78f).height(42.dp).align(Alignment.CenterHorizontally),
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, Muted.copy(alpha = 0.35f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = White, disabledContentColor = Muted),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    GoogleOfficialMark(Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Continue with Google", color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Box(Modifier.size(5.dp).background(Red.copy(alpha = passkeyDotAlpha), CircleShape))
                    Spacer(Modifier.width(5.dp))
                    Text("TEMPORARY UNAVAILABLE", color = Red, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier.fillMaxWidth(0.78f).align(Alignment.CenterHorizontally)
                .border(1.dp, Cyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .padding(horizontal = 7.dp, vertical = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedButton(
                onClick = { continueWithPasskey() },
                enabled = !passkeyBusy,
                modifier = Modifier.fillMaxWidth().height(29.dp),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(0.dp, Color.Transparent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Outlined.Fingerprint, contentDescription = "Fingerprint or Face ID", tint = Cyan, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (passkeyBusy) "Waiting for Passkey…" else "Continue with Passkey", color = White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusColor = if (passkeySet) Color(0xFF35E88B) else Red
                Box(Modifier.size(5.dp).background(statusColor.copy(alpha = passkeyDotAlpha), CircleShape))
                Spacer(Modifier.width(5.dp))
                Text(if (passkeySet) "Passkey Active" else "Passkey Not Set", color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (passkeyMessage.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                if (passkeyMessage.contains("https", ignoreCase = true) || passkeyMessage.contains("secure", ignoreCase = true))
                    "Passkey needs a verified HTTPS domain. Please contact support."
                else passkeyMessage,
                color = Red,
                fontSize = 9.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(12.dp))
        ShopFooter()
        Spacer(Modifier.height(5.dp))
    }

    if (showForgotPassword) {
        AlertDialog(
            onDismissRequest = { if (!forgotLoading) showForgotPassword = false },
            containerColor = Panel,
            title = { Text("Forgot Password", color = White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter your registered username or email. The password reset approval request will be sent to your linked Telegram account.", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = forgotIdentity,
                        onValueChange = { forgotIdentity = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Username or Email") },
                        enabled = !forgotLoading,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan, unfocusedBorderColor = Muted, cursorColor = Cyan)
                    )
                    if (forgotMessage.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(forgotMessage, color = if (forgotMessage.startsWith("Unable") || forgotMessage.startsWith("Enter")) Red else Cyan, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = !forgotLoading && forgotIdentity.isNotBlank(), onClick = {
                    authScope.launch {
                        forgotLoading = true
                        forgotMessage = ""
                        try {
                            val response = ApiClient.forgotPassword(forgotIdentity.trim())
                            forgotMessage = response.optString("message", if (response.optBoolean("success")) "Please check your linked Telegram account." else "Password reset request failed.")
                        } catch (e: Exception) {
                            forgotMessage = e.message ?: "Unable to send password reset request."
                        }
                        forgotLoading = false
                    }
                }) { Text(if (forgotLoading) "SENDING..." else "SEND RESET REQUEST", color = Cyan) }
            },
            dismissButton = { TextButton(enabled = !forgotLoading, onClick = { showForgotPassword = false }) { Text("CLOSE", color = Muted) } }
        )
    }

    if (showConsentWarning) {
        AlertDialog(
            onDismissRequest = { showConsentWarning = false },
            title = { Text("Confirmation Required", color = White) },
            text = {
                Text(
                    "Please accept the Privacy Policy & Terms before continuing.",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(onClick = { showConsentWarning = false }) {
                    Text("OK", color = Cyan)
                }
            },
            containerColor = Panel
        )
    }
}

@Composable
private fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    password: Boolean = false,
    visible: Boolean = false,
    onVisibilityChange: (() -> Unit)? = null
) {
    Column {
        Text(
            label,
            color = Muted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(7.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Panel,
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Cyan,
                modifier = Modifier.size(19.dp)
            )

            Spacer(Modifier.width(12.dp))

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                cursorBrush = SolidColor(Cyan),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = White,
                    fontSize = 14.sp
                ),
                visualTransformation = if (
                    password && !visible
                ) PasswordVisualTransformation()
                else VisualTransformation.None,
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                label,
                                color = Muted,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )

            if (password && onVisibilityChange != null) {
                IconButton(
                    onClick = onVisibilityChange,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        if (visible)
                            Icons.Outlined.VisibilityOff
                        else
                            Icons.Outlined.Visibility,
                        contentDescription = "Toggle password",
                        tint = Muted
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    username: String,
    balanceMmk: Double,
    balanceUsdt: Double,
    onOpenCatalog: (String) -> Unit
) {
    val shortcuts = listOf(
        Triple("Mobile Legends", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSw-cwvUjBxmrrGzIfxiNk-rQWB_1YLhMLs9SCsGwBXEw&s=10", "ml_global"),
        Triple("Magic Chess: Go Go", "https://gogogo.com/en-my/assets/images/games/1740389645_15ea692d7490ca264ca2.png", "mcgg_global"),
        Triple("PUBG Mobile", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQDfk0aq97IZZcCNhI_1H5eG_WlqnIaLpoDkxe-TjNmnA&s", "pubg_uc"),
        Triple("Blood Strike", "https://media.pocketgamer.com/artwork/na-36044-1723131768/blood-strike-keyvisual.jpg", "blood_strike"),
        Triple("Arena Breakout", "https://nyxgameawards.com/upload/entry/files/NGE101496/39321695183344.jpg", "arena_breakout"),
        Triple("Delta Force", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRVgLCYVFY3Eyvgi8Cp6UKnRp5BtTx-SR33wh6SZSMVcA&s=10", "delta_force")
    )
    val listState = rememberLazyListState()
    LaunchedEffect(shortcuts.size) {
        while (true) {
            delay(2800)
            val next = (listState.firstVisibleItemIndex + 1) % shortcuts.size
            listState.animateScrollToItem(next)
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text("Welcome${if (username.isNotBlank()) ", $username" else ""}!", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Your gaming top-up destination.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
            BalanceCard("MMK WALLET", String.format("%,.0f Ks", balanceMmk), Modifier.weight(1f))
            BalanceCard("USDT WALLET", String.format(Locale.US, "%.2f USDT", balanceUsdt), Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("POPULAR GAMES", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { onOpenCatalog("") }) { Text("VIEW ALL", color = Purple, fontSize = 10.sp) }
        }
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp),
            modifier = Modifier.fillMaxWidth().height(150.dp)
        ) {
            items(shortcuts, key = { it.third }) { item ->
                Surface(
                    onClick = { onOpenCatalog(item.third) },
                    color = Panel,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(156.dp).fillMaxHeight()
                ) {
                    Column {
                        AsyncImage(model = item.second, contentDescription = item.first, modifier = Modifier.fillMaxWidth().weight(1f), contentScale = ContentScale.Crop)
                        Text(item.first, color = White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            repeat(shortcuts.size) { index ->
                val selected = index == listState.firstVisibleItemIndex.coerceIn(0, shortcuts.lastIndex)
                Box(Modifier.padding(horizontal = 3.dp).size(if (selected) 8.dp else 6.dp).background(if (selected) Cyan else Muted.copy(alpha = 0.45f), CircleShape))
            }
        }
        Spacer(Modifier.height(16.dp))
        HomeCheckIdCard()
        Spacer(Modifier.height(16.dp))
        ShopFooter()
    }
}

@Composable
private fun HomeCheckIdCard() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val regionPrefs = remember(context) { context.getSharedPreferences("eren_catalog_preferences", Context.MODE_PRIVATE) }
    var lastSelectedRegion by remember { mutableStateOf(regionPrefs.getString("last_region_key", "").orEmpty()) }
    var groups by remember { mutableStateOf<List<CatalogGameGroup>>(emptyList()) }
    var selectedGroup by remember { mutableStateOf<CatalogGameGroup?>(null) }
    var selected by remember { mutableStateOf<JSONObject?>(null) }
    var playerId by remember { mutableStateOf("") }
    var serverId by remember { mutableStateOf("") }
    var gameExpanded by remember { mutableStateOf(false) }
    var regionExpanded by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }
    var resultOk by remember { mutableStateOf<Boolean?>(null) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        loading = true
        try {
            val response = ApiClient.catalogGames()
            if (!response.optBoolean("success")) {
                throw Exception(response.optString("message", "Could not load supported games."))
            }
            val array = response.optJSONArray("games") ?: JSONArray()
            val availableGames = (0 until array.length()).mapNotNull { array.optJSONObject(it) }
                .filterNot { game ->
                    val key = game.optString("key").lowercase()
                    key.startsWith("telegram") || key == "capcut" || key == "gemini" ||
                        key.contains("giftcard") || key == "clash_of_clans" || key == "coc"
                }
                .distinctBy { it.optString("key") }
            groups = catalogGameGroups(availableGames)
            selectedGroup = groups.firstOrNull()
            selected = selectedGroup?.games?.firstOrNull {
                it.optString("key") == lastSelectedRegion
            } ?: selectedGroup?.games?.firstOrNull()
        } catch (e: Exception) {
            error = e.message ?: "Could not load games."
        }
        loading = false
    }

    val key = selected?.optString("key").orEmpty()
    val requiresServer = key.startsWith("ml_") || key.startsWith("mcgg_")
    val regionName = selected?.let { regionLabel(it.optString("key")) }.orEmpty()

    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.ManageSearch, contentDescription = null, tint = Cyan)
            Spacer(Modifier.width(8.dp))
            Text("CHECK GAME ID", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))

        Box {
            OutlinedButton(
                onClick = { gameExpanded = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading && groups.isNotEmpty()
            ) {
                Text(
                    selectedGroup?.name ?: if (loading) "Loading games…" else "Select Game",
                    color = White,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = Cyan)
            }
            DropdownMenu(
                expanded = gameExpanded,
                onDismissRequest = { gameExpanded = false },
                modifier = Modifier.heightIn(max = 320.dp).background(Panel)
            ) {
                groups.forEach { group ->
                    DropdownMenuItem(
                        text = { Text(group.name, color = White) },
                        onClick = {
                            selectedGroup = group
                            selected = group.games.firstOrNull {
                                it.optString("key") == lastSelectedRegion
                            } ?: group.games.firstOrNull()
                            gameExpanded = false
                            regionExpanded = false
                            resultText = ""
                            resultOk = null
                            error = ""
                            playerId = ""
                            serverId = ""
                        }
                    )
                }
            }
        }

        if ((selectedGroup?.games?.size ?: 0) > 1) {
            Spacer(Modifier.height(7.dp))
            Box {
                OutlinedButton(
                    onClick = { regionExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Region: $regionName", color = White, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ExpandMore, contentDescription = null, tint = Cyan)
                }
                DropdownMenu(
                    expanded = regionExpanded,
                    onDismissRequest = { regionExpanded = false },
                    modifier = Modifier.heightIn(max = 280.dp).background(Panel)
                ) {
                    selectedGroup?.games.orEmpty().forEach { region ->
                        val regionKey = region.optString("key")
                        DropdownMenuItem(
                            text = { Text(regionLabel(regionKey), color = White) },
                            onClick = {
                                selected = region
                                lastSelectedRegion = regionKey
                                regionPrefs.edit().putString("last_region_key", regionKey).apply()
                                regionExpanded = false
                                resultText = ""
                                resultOk = null
                                error = ""
                                playerId = ""
                                serverId = ""
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = playerId,
            onValueChange = { playerId = it; resultText = ""; resultOk = null },
            label = { Text("Player ID / User ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (requiresServer) {
            Spacer(Modifier.height(7.dp))
            OutlinedTextField(
                value = serverId,
                onValueChange = { serverId = it; resultText = ""; resultOk = null },
                label = { Text("Server / Zone ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val game = selected ?: return@Button
                scope.launch {
                    checking = true
                    error = ""
                    resultText = ""
                    resultOk = null
                    try {
                        val response = ApiClient.checkPlayerId(
                            game.optString("name"),
                            game.optString("key"),
                            playerId.trim(),
                            serverId.trim()
                        )
                        when (response.optString("status")) {
                            "unsupported" -> {
                                resultText = response.optString("message", "This game does not support provider ID verification.")
                                resultOk = null
                            }
                            "valid" -> {
                                resultText = "Verified: ${response.optString("player_name", playerId.trim())}" +
                                    response.optString("region").takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                                resultOk = true
                            }
                            "invalid" -> {
                                resultText = response.optString("message", "The Player ID is invalid.")
                                resultOk = false
                            }
                            else -> {
                                if (response.optBoolean("verified")) {
                                    resultText = "Player ID verified."
                                    resultOk = true
                                } else {
                                    error = response.optString("message", "Verification is temporarily unavailable.")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        error = e.message ?: "ID check failed."
                    }
                    checking = false
                }
            },
            enabled = !checking && !loading && selected != null &&
                playerId.isNotBlank() && (!requiresServer || serverId.isNotBlank()),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF123A50), contentColor = Cyan)
        ) {
            if (checking) CircularProgressIndicator(Modifier.size(16.dp), color = Cyan, strokeWidth = 2.dp)
            else Icon(Icons.Outlined.VerifiedUser, contentDescription = null)
            Spacer(Modifier.width(7.dp))
            Text(if (checking) "CHECKING…" else "CHECK ID")
        }
        if (resultText.isNotBlank()) {
            Text(resultText, color = if (resultOk == true) Color(0xFF45D483) else Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
        }
        if (error.isNotBlank()) {
            Text(error, color = Red, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun ShopFooter() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.VerifiedUser,
            contentDescription = null,
            tint = Cyan,
            modifier = Modifier.size(16.dp)
        )

        Spacer(Modifier.width(6.dp))

        Text(
            "Power By 熱•| єяєη ιѕη'т 4υ",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun BalanceCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Panel, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 13.dp)
    ) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(value, color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

private data class CatalogGameGroup(
    val id: String,
    val name: String,
    val games: List<JSONObject>,
    val imageUrl: String
)

private fun catalogGameGroups(games: List<JSONObject>): List<CatalogGameGroup> {
    val ml = games.filter { it.optString("key").startsWith("ml_") }
    val mcgg = games.filter { it.optString("key").startsWith("mcgg_") }
    return buildList {
        if (ml.isNotEmpty()) add(CatalogGameGroup("ml", "Mobile Legends", ml, gameImage("ml_global")))
        if (mcgg.isNotEmpty()) add(CatalogGameGroup("mcgg", "Magic Chess: Go Go", mcgg, gameImage("mcgg_global")))
        games.filterNot { it.optString("key").startsWith("ml_") || it.optString("key").startsWith("mcgg_") }
            .forEach { game -> add(CatalogGameGroup(game.optString("key"), game.optString("name", "Game"), listOf(game), gameImage(game.optString("key")))) }
    }
}

private fun gameImage(key: String): String = when {
    key == "binance_giftcard" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT2PlJx9-Sw4mnlWfWl4cbol3A9PLnWXn8k6FGiuTIO0w&s=10"
    key == "pubg_giftcard" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ_6aYNgDvj_42S5hss9wjfUpccXWQspL64Xqmrcmy6kg&s=10"
    key.startsWith("ml_") -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSw-cwvUjBxmrrGzIfxiNk-rQWB_1YLhMLs9SCsGwBXEw&s=10"
    key.startsWith("mcgg_") -> "https://gogogo.com/en-my/assets/images/games/1740389645_15ea692d7490ca264ca2.png"
    key.startsWith("pubg_") -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQDfk0aq97IZZcCNhI_1H5eG_WlqnIaLpoDkxe-TjNmnA&s"
    key == "blood_strike" -> "https://media.pocketgamer.com/artwork/na-36044-1723131768/blood-strike-keyvisual.jpg"
    key == "arena_breakout" -> "https://nyxgameawards.com/upload/entry/files/NGE101496/39321695183344.jpg"
    key == "delta_force" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRVgLCYVFY3Eyvgi8Cp6UKnRp5BtTx-SR33wh6SZSMVcA&s=10"
    key == "heartopia" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSwA8gFYUfRpVkLwD_lb-GrpUPz1MjE9p_MpMZ-x_lYPw&s=10"
    key == "capcut" -> "https://cdn.brandfetch.io/idomiSgdNW/w/1579/h/1579/theme/dark/icon.jpeg?c=1bxid64Mup7aczewSAYMX&t=1748875049174"
    key == "racing_master" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTLv1imog6RLczWqqArjzjJdPUVXCjR6jidtW1a_onlJQ&s"
    key.startsWith("telegram") -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS4m-sUzNrO3uCp3deTvjtqrhpUznBqFf8On9JKkVqtwQ&s=10"
    else -> ""
}

private fun productImage(gameKey: String, product: JSONObject, allProducts: List<JSONObject>): String {
    val backendImage = product.optString("image_url", "").trim()
    if (backendImage.isNotBlank() && backendImage != "null") return backendImage

    // Keep product images aligned with the live Website catalog mappings.
    // Never fall back to the game logo: an unmapped product stays on the neutral placeholder.
    val name = product.optString("name", "").lowercase(Locale.ROOT)
    fun url(value: String) = value
    val images = when {
        gameKey.startsWith("ml_") -> mapOf(
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS2YBetTmF1qDfpudLnKEVYlLz55_KGT2lCapzPTJLQ-A&s=10",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ6QgzgrUozmQyvnZYJnFQeB8iX8mDUo-ArRBAc2vplSw&s=10",
            "pass" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQvWCM_jejOdcjUU8L9vQIs_p8Gb_lLBfKe6zjUUdVk1w&s",
            "elite" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSW1WoxPqT8-bl6aFjteFYrtW8CbZwJhkTR8-d1hTHT&s=10",
            "monthly" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTJzsJxEtbePvsDhllIbq9zO-AmpWTScJ2ofOkohhlZVw&s",
            "twilight" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR2oQh8LxRnAPd8vvvmUPG1DUgqZgX8q1DolsNQt9rRMQ&s"
        )
        gameKey == "pubg_uc" -> mapOf(
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTpKFrmW0Giq3YOCkE9pbpFDez2OHoBUT9UfgfI2IYi-w&s=10",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ2WCXDShgzNNHeFJd_SaGunspBvhNsnfhScwyWrxZCTA&s=10"
        )
        gameKey == "pubg_package" -> mapOf("package" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTpvMlJaImuPFhy9RcZowSXZTCB3E5_TZJTcy-oRiVJZA&s=10")
        gameKey == "blood_strike" -> mapOf(
            "levelUp" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT49RHAF4_rX1frIXD2Rn6N35ItCIiR1Ju1oLYdmSqNiA&s=10",
            "strikePremium" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTY-PwThAIJYMgCBJPE8t5-IuUXISp5nj4B4wGW1QOsyA&s=10",
            "strikeElite" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTiMg3hZLoChCulh9k-QeyxAmmYQL0ZBjrPLvU87pJudg&s",
            "luckyBag" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR1JFGJOQspURdHRB-On068xy3s7AC6cPZxB1mwA70kVA&s=10",
            "ultraChest" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT8xB0IATqaiuXTg-eCBslyUxPIcEPjWg0icIzZZTRR&s=10",
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ-wKWXnq9jXMvoE-n3d8K7F0QeR1OKyEFU2Vd2FqSmEw&s=10",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRFJVCM9gUkWjkf703KC7mB6SjgtDcTyildVvLMstQt3g&s=10"
        )
        gameKey == "arena_breakout" -> mapOf(
            "beginner" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSCpKGIyDA_48eLX3aG1x963hSzai9YIbDeNnmVWL-SJg&s=10",
            "bulletProof" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQy0U2ZwryeLJndsMjJ80e17iJ5AE61DEGrySxSf2bVFQ&s=10",
            "composite" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSsVdieL_Cufg4BwTLJQU6MLYa0s-R2b95ULuG18VFfmw&s=10",
            "premiumPass" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSlWJHnxwg5GCLTSctwivm3-lQCbHuF7_0cONvmT-MeFg&s=10",
            "advancePass" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSvsdGbVaRj2wEJnT9CAqrGjgZU3WfciUFkvRmNDrCzww&s=10",
            "quarterlyPass" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ5AwTqJ6SUgW0gflHIn3878AFL0Jsyw6rsU2_jRsCggw&s=10",
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTMw8C0UthH2z1LPhmb1k_Vlk1M6yXAg8AIpGGFeCpdrw&s",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRWMDp4zN6xqZ3F9Ll9P44oh4VLwOPpP0WGBzd4Y_UXtA&s"
        )
        gameKey == "delta_force" -> mapOf(
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSKQz0EvXh54AHNVqyf0XFZSbFgIgSE4qCRhXAQfhVKYA&s",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSnOQp_EHUZptwkGgbtkX-OoD7GbbAMh8z61FXvvFURLg&s"
        )
        gameKey == "heartopia" -> mapOf(
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQiv6TprzZ1MG2vgKjFUgOl5vuYrZuIoHTY08onuabF-Q&s=10",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRuA-JInAB4BqawG3UoT0yO7ywpXFkKMAKEJyhVzZCTDw&s"
        )
        gameKey == "clash_of_clans" -> mapOf(
            "goldpass" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQw7wsi6bfAY5TwaOdNA6FMj3Xtu13dwKHgyhB2zoBmvw&s",
            "heroskin" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTDV4N1LA-h0G-GIHH5P3vvB4D-evl7V8RtWotSCPDtJg&s=10"
        )
        gameKey == "racing_master" -> mapOf(
            "weekly" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQIOywYsHYW2IlCjzhECUpO_J-eXarmVV4lPHkE9PenAQ&s=10",
            "monthly" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRo0NcdZgsTq4LzAgJtwetjcz5IE1Nzd1BSHcJIp-h7CsMWxWvd2quN9ns&s",
            "small" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQxwPioahu_8fJKiEMDK9y7Ln3igFZvggR2dJ5y1WLEnA&s=10",
            "large" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQb71gafIU0alSNvk6UNBkHzrkraEfMqN0QKfseVQx7-w&s=10"
        )
        gameKey.startsWith("telegram") -> mapOf(
            "star" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSOefaD9hsBZCT9hRNw4KPxb1jyGUTWNqgRqEWKMlHQOg&s=10",
            "premium" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTn9NKk_Q_IUVnS9p9WWlb0Abk53xftrUKvDzTD5isPZw&s=10"
        )
        gameKey == "capcut" -> mapOf("default" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTPz-3U1WTd9AnWqrJuevMjpyZfqxdwkB72dkj_GO5-yw&s=10")
        gameKey == "gemini" -> mapOf("default" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSFTpMhPo8ZWOpHwhQ1jDIwSz5VHGl-QgUlqdCbCJL5og&s")
        gameKey == "binance_giftcard" -> mapOf("default" to "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT2PlJx9-Sw4mnlWfWl4cbol3A9PLnWXn8k6FGiuTIO0w&s=10")
        else -> emptyMap()
    }

    if (images.isEmpty()) return ""
    images["default"]?.let { return it }
    if (gameKey == "blood_strike") {
        when {
            "level up" in name -> return images.getValue("levelUp")
            "strike pass" in name && "premium" in name -> return images.getValue("strikePremium")
            "strike pass" in name && "elite" in name -> return images.getValue("strikeElite")
            ("lucky bug" in name || "lucky bag" in name || "bug week" in name) -> return images.getValue("luckyBag")
            "lucky chest" in name || "ultra skin" in name -> return images.getValue("ultraChest")
        }
    }
    if (gameKey == "arena_breakout") {
        when {
            "beginner" in name && "select" in name -> return images.getValue("beginner")
            "bullet proof" in name && "case" in name -> return images.getValue("bulletProof")
            "composite" in name && "case" in name -> return images.getValue("composite")
            "premium" in name && "battle pass" in name -> return images.getValue("premiumPass")
            "advance" in name && "battle pass" in name -> return images.getValue("advancePass")
            "quarterly" in name && "battle pass" in name -> return images.getValue("quarterlyPass")
        }
    }
    if (gameKey == "racing_master") {
        if ("weekly" in name) return images.getValue("weekly")
        if ("monthly" in name) return images.getValue("monthly")
    }
    if (gameKey.startsWith("ml_")) {
        when {
            "elite bundle" in name -> return images.getValue("elite")
            "monthly bundle" in name || "month bundle" in name -> return images.getValue("monthly")
            "twilight" in name -> return images.getValue("twilight")
            "weekly" in name || "week pass" in name || Regex("\\bwp\\b").containsMatchIn(name) -> return images.getValue("pass")
        }
    }
    if (gameKey == "clash_of_clans") return if ("skin" in name) images.getValue("heroskin") else images.getValue("goldpass")
    if (gameKey.startsWith("telegram")) return if ("star" in name) images.getValue("star") else images.getValue("premium")
    if (gameKey == "pubg_package") return images.getValue("package")

    val amounts = allProducts.mapNotNull { p -> Regex("[\\d,]+").find(p.optString("name"))?.value?.replace(",", "")?.toDoubleOrNull() }.sorted()
    val ownAmount = Regex("[\\d,]+").find(name)?.value?.replace(",", "")?.toDoubleOrNull() ?: 0.0
    val median = amounts.getOrNull((amounts.size - 1) / 2) ?: 0.0
    return if (ownAmount > 0 && median > 0 && ownAmount > median) images["large"] ?: images["small"].orEmpty()
    else images["small"] ?: images["large"].orEmpty()
}

private fun regionLabel(key: String): String = when (key) {
    "ml_global", "mcgg_global" -> "Global"
    "ml_sgmy" -> "Singapore / Malaysia"
    "ml_ru", "mcgg_ru" -> "Russia"
    "ml_br" -> "Brazil"
    "ml_exclusive" -> "Exclusive"
    "ml_id" -> "Indonesia"
    "ml_my", "mcgg_my" -> "Malaysia"
    "ml_sg" -> "Singapore"
    "ml_tr", "mcgg_tr" -> "Turkey"
    "ml_us" -> "United States"
    "mcgg_ph" -> "Philippines"
    else -> key.substringAfter('_').replace('_', ' ').replaceFirstChar { it.uppercase() }
}

private fun catalogProductCategory(product: JSONObject): String {
    val name = product.optString("name", "").lowercase(Locale.ROOT)
    val isFirstRecharge = "first" in name && "recharge" in name
    val isDoubleDiamond = "double" in name && "diamond" in name
    val isPass = listOf("pass", "weekly", "monthly", "starlight", "twilight").any { it in name }
    return when {
        isFirstRecharge || isDoubleDiamond -> "Double Diamond"
        isPass -> "Pass"
        "diamond" in name -> "Diamond"
        else -> "Other"
    }
}

@Composable
private fun CatalogScreen(initialGameKey: String?, onInitialGameHandled: () -> Unit, onOrderPlaced: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val regionPrefs = remember(context) { context.getSharedPreferences("eren_catalog_preferences", Context.MODE_PRIVATE) }
    var lastSelectedRegion by remember { mutableStateOf(regionPrefs.getString("last_region_key", "").orEmpty()) }
    var games by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var products by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var selectedGame by remember { mutableStateOf<JSONObject?>(null) }
    var selectedProduct by remember { mutableStateOf<JSONObject?>(null) }
    var gameConfig by remember { mutableStateOf<JSONObject?>(null) }
    var selectedCategory by remember { mutableStateOf("GAME TOP-UP") }
    var regionParent by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var favoriteCodes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var catalogDataStale by remember { mutableStateOf(false) }
    var selectedProductCategory by remember { mutableStateOf("ALL") }

    fun loadGames() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.catalogGames()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not load catalog."))
                val arr = result.optJSONArray("games") ?: JSONArray()
                val raw = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                // The legacy "telegram" key aliases Premium; keep the dedicated Premium and Stars entries.
                val visibleBackendGames = raw.filterNot {
                    val key = it.optString("key").lowercase()
                    val name = it.optString("name").lowercase()
                    key == "telegram" || key == "gemini" || key == "clash_of_clans" || key == "coc" || name.contains("clash of clans")
                }.distinctBy { it.optString("key") }.toMutableList()
                // Gift-card games are intentionally omitted by /api/catalog/games; product details remain live from /api/catalog/products.
                if (visibleBackendGames.none { it.optString("key") == "binance_giftcard" }) {
                    visibleBackendGames.add(JSONObject().put("key", "binance_giftcard").put("name", "Binance (USDT) Gift Card"))
                }
                if (visibleBackendGames.none { it.optString("key") == "pubg_giftcard" }) {
                    visibleBackendGames.add(JSONObject().put("key", "pubg_giftcard").put("name", "PUBG Mobile Gift Card"))
                }
                games = visibleBackendGames
                catalogDataStale = result.optBoolean("offline_cached")
                val fav = ApiClient.getFavorites(codesOnly = true)
                favoriteCodes = (0 until (fav.optJSONArray("items")?.length() ?: 0)).mapNotNull { i ->
                    fav.optJSONArray("items")?.optJSONObject(i)?.let { it.optString("game_key") + "|" + it.optString("product_code") }
                }.toSet()
            } catch (e: Exception) { error = e.message ?: "Catalog connection failed." }
            loading = false
        }
    }
    fun loadProducts(game: JSONObject) {
        scope.launch {
            loading = true; error = ""; products = emptyList(); selectedProductCategory = "ALL"
            try {
                val result = ApiClient.catalogProducts(game.optString("key"))
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not load products."))
                gameConfig = result.optJSONObject("game")
                catalogDataStale = result.optBoolean("offline_cached")
                val arr = result.optJSONArray("products") ?: JSONArray()
                products = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
            } catch (e: Exception) { error = e.message ?: "Products unavailable." }
            loading = false
        }
    }
    fun toggleFavorite(game: JSONObject, product: JSONObject) {
        scope.launch {
            val key = game.optString("key") + "|" + product.optString("code")
            try {
                if (key in favoriteCodes) {
                    val list = ApiClient.getFavorites(codesOnly = false).optJSONArray("items") ?: JSONArray()
                    val match = (0 until list.length()).mapNotNull { list.optJSONObject(it) }.firstOrNull {
                        it.optString("game_key") == game.optString("key") && it.optString("product_code") == product.optString("code")
                    }
                    if (match != null) ApiClient.deleteFavorite(match.optInt("id"))
                    favoriteCodes = favoriteCodes - key
                } else {
                    val result = ApiClient.addFavorite(game.optString("key"), product.optString("code"), product.optString("name"))
                    if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not save favorite."))
                    favoriteCodes = favoriteCodes + key
                }
            } catch (e: Exception) { error = e.message ?: "Favorite update failed." }
        }
    }
    LaunchedEffect(Unit) { loadGames() }
    LaunchedEffect(initialGameKey, games) {
        val requested = initialGameKey?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        if (games.isEmpty()) return@LaunchedEffect
        val match = games.firstOrNull { it.optString("key") == requested }
        if (match != null) {
            selectedGame = match
            regionParent = null
            loadProducts(match)
        }
        onInitialGameHandled()
    }

    val groups = remember(games) { catalogGameGroups(games) }
    val visibleGroups = groups.filter { group ->
        val keys = group.games.map { it.optString("key") }
        when (selectedCategory) {
            "DIGITAL" -> keys.any { it in setOf("capcut", "telegram_premium", "telegram_stars") }
            "GIFT CARD" -> keys.any { it in setOf("binance_giftcard", "pubg_giftcard") }
            else -> keys.none { it in setOf("capcut", "telegram_premium", "telegram_stars", "binance_giftcard", "pubg_giftcard") || it == "clash_of_clans" || it == "coc" }
        }
    }
    val selectedRegionGroup = groups.firstOrNull { it.id == regionParent }
    val isMobileLegends = selectedGame?.optString("key").orEmpty().startsWith("ml_")
    val mobileLegendsCategories = remember(products, isMobileLegends) {
        if (!isMobileLegends) emptyList() else listOf("Double Diamond", "Diamond", "Pass", "Other")
            .filter { category -> products.any { catalogProductCategory(it) == category } }
    }
    val visibleProducts = remember(products, selectedProductCategory, isMobileLegends) {
        if (!isMobileLegends || selectedProductCategory == "ALL") products
        else products.filter { catalogProductCategory(it) == selectedProductCategory }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectedGame != null || regionParent != null) {
                IconButton(onClick = {
                    if (selectedGame != null) { selectedGame = null; products = emptyList(); gameConfig = null }
                    else regionParent = null
                    error = ""
                }) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Cyan) }
            }
            Text(selectedGame?.optString("name") ?: selectedRegionGroup?.name ?: "GAME CATALOG", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { if (selectedGame != null) loadProducts(selectedGame!!) else loadGames() }) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = Muted)
            }
        }
        if (selectedGame == null && regionParent == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("GAME TOP-UP", "DIGITAL", "GIFT CARD").forEach { category ->
                    FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text(category, fontSize = 9.sp) })
                }
            }
            Spacer(Modifier.height(7.dp))
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan, trackColor = Panel)
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp, modifier = Modifier.padding(vertical = 6.dp))
        if (catalogDataStale) Text("SAVED DATA • Prices and stock may be outdated. Refresh when online before ordering.", color = Color(0xFFFFC66D), fontSize = 10.sp, modifier = Modifier.padding(vertical = 5.dp))

        when {
            selectedGame == null && regionParent == null -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    gridItems(visibleGroups, key = { it.id }) { group ->
                        Surface(
                            onClick = { if (group.games.size > 1 || group.id == "ml" || group.id == "mcgg") regionParent = group.id else { selectedGame = group.games.first(); loadProducts(group.games.first()) } },
                            color = Panel, shape = RoundedCornerShape(11.dp), modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                if (group.imageUrl.isNotBlank()) AsyncImage(model = group.imageUrl, contentDescription = group.name, modifier = Modifier.fillMaxWidth().height(112.dp), contentScale = ContentScale.Crop)
                                else Box(Modifier.fillMaxWidth().height(112.dp).background(Color(0xFF1C2B43)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.SportsEsports, contentDescription = null, tint = Cyan, modifier = Modifier.size(38.dp)) }
                                Text(group.name, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 9.dp, vertical = 9.dp))
                            }
                        }
                    }
                    if (!loading && visibleGroups.isEmpty() && error.isBlank()) item { EmptyState("No backend catalog items in this category.") }
                }
            }
            selectedGame == null && regionParent != null -> {
                val choices = selectedRegionGroup?.games.orEmpty()
                LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gridItems(choices, key = { it.optString("key") }) { region ->
                        val regionKey = region.optString("key")
                        val isLastSelected = lastSelectedRegion == regionKey
                        val pulse = rememberInfiniteTransition(label = "region-selected-dot")
                        val dotAlpha by pulse.animateFloat(
                            initialValue = 0.35f, targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
                            label = "region-dot-alpha"
                        )
                        Surface(
                            onClick = {
                                lastSelectedRegion = regionKey
                                regionPrefs.edit().putString("last_region_key", regionKey).apply()
                                selectedGame = region
                                regionParent = null
                                loadProducts(region)
                            },
                            color = Panel,
                            border = BorderStroke(if (isLastSelected) 1.5.dp else 1.dp, if (isLastSelected) Color(0xFF35E88B) else Color(0xFF263C56)),
                            shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Public, contentDescription = null, tint = if (isLastSelected) Color(0xFF35E88B) else Cyan)
                                Spacer(Modifier.width(8.dp))
                                Text(regionLabel(regionKey), color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                if (isLastSelected) Box(Modifier.size(8.dp).background(Color(0xFF35E88B).copy(alpha = dotAlpha), CircleShape))
                            }
                        }
                    }
                }
            }
            else -> {
                Column(Modifier.weight(1f)) {
                    if (isMobileLegends && mobileLegendsCategories.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            (listOf("ALL") + mobileLegendsCategories).forEach { category ->
                                FilterChip(
                                    selected = selectedProductCategory == category,
                                    onClick = { selectedProductCategory = category },
                                    label = { Text(if (category == "ALL") "ALL" else category.uppercase(), fontSize = 9.sp) }
                                )
                            }
                        }
                        if (selectedProductCategory == "Double Diamond") {
                            Surface(
                                color = Panel,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6)),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            ) {
                                Column(Modifier.padding(11.dp)) {
                                    Text("IMPORTANT NOTICE", color = Color(0xFFC4B5FD), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Each account is eligible to purchase Double Diamond / First Recharge Diamond only once. Please check your account before placing an order.", color = White, fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        } else if (selectedProductCategory == "Pass") {
                            Surface(
                                color = Panel,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, Color(0xFF8B5CF6)),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            ) {
                                Column(Modifier.padding(11.dp)) {
                                    Text("IMPORTANT NOTICE", color = Color(0xFFC4B5FD), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Each account is eligible to purchase a maximum of 10 weeks. Any purchase exceeding this limit is at the customer's own risk. Eren's Shop will not be responsible for issues resulting from purchases above the limit.", color = White, fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                    LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gridItems(visibleProducts, key = { it.optString("code") }) { product ->
                        val stock = product.opt("stock")
                        val image = productImage(selectedGame?.optString("key").orEmpty(), product, products)
                        val isSelectedProduct = selectedProduct?.optString("code") == product.optString("code")
                        val selectedPulse = rememberInfiniteTransition(label = "selected-product-indicator")
                        val selectedDotAlpha by selectedPulse.animateFloat(
                            initialValue = 0.25f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
                            label = "selected-product-dot-alpha"
                        )
                        Surface(
                            onClick = { selectedProduct = product },
                            color = Panel,
                            border = if (isSelectedProduct) BorderStroke(1.5.dp, Color(0xFF35E88B)) else null,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                if (image.isNotBlank() && image != "null") {
                                    SubcomposeAsyncImage(model = image, contentDescription = product.optString("name"), modifier = Modifier.fillMaxWidth().height(94.dp), contentScale = ContentScale.Crop) {
                                        if (painter.state is AsyncImagePainter.State.Success) SubcomposeAsyncImageContent()
                                        else Box(Modifier.fillMaxSize().background(Color(0xFF1B2A40)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = Cyan, modifier = Modifier.size(30.dp)) }
                                    }
                                } else Box(Modifier.fillMaxWidth().height(94.dp).background(Color(0xFF1B2A40)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = Cyan, modifier = Modifier.size(30.dp)) }
                                Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelectedProduct) {
                                        Box(Modifier.padding(end = 5.dp).size(8.dp).background(Color(0xFF35E88B).copy(alpha = selectedDotAlpha), CircleShape))
                                    }
                                    Text(product.optString("name", "Product"), color = White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { selectedGame?.let { toggleFavorite(it, product) } }, modifier = Modifier.size(30.dp)) {
                                        Icon(if ((selectedGame?.optString("key") + "|" + product.optString("code")) in favoriteCodes) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorite", tint = Purple, modifier = Modifier.size(17.dp))
                                    }
                                }
                                Text("${product.optString("price", "0")} Ks", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                val usdPrice = product.opt("price_usd")
                                val usdValue = if (usdPrice == null || usdPrice == JSONObject.NULL) null else usdPrice.toString().toDoubleOrNull()
                                if (usdValue != null) Text(String.format(Locale.US, "\$%.2f USD", usdValue), color = Muted, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp))
                                if (stock != null && stock != JSONObject.NULL && stock.toString() != "null") Text(if (stock.toString() == "0") "Out of stock" else "Stock: $stock", color = if (stock.toString() == "0") Red else Muted, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                val purchaseLabel = when (selectedCategory) {
                                    "DIGITAL" -> "BUY NOW"
                                    "GIFT CARD" -> "GET GIFT CARD"
                                    else -> "REVIEW & BUY"
                                }
                                Text(purchaseLabel, color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp))
                            }
                        }
                    }
                    if (!loading && visibleProducts.isEmpty() && error.isBlank()) item { EmptyState("No products available in this category.") }
                    }
                }
            }
        }
        ShopFooter()
    }
    if (selectedProduct != null && selectedGame != null) {
        CatalogOrderDialog(game = selectedGame!!, gameConfig = gameConfig, product = selectedProduct!!,
            onClose = { selectedProduct = null },
            onPlaced = { orderMessage -> selectedProduct = null; error = ""; onOrderPlaced(orderMessage) })
    }
}

@Composable
private fun CatalogOrderDialog(
    game: JSONObject,
    gameConfig: JSONObject?,
    product: JSONObject,
    onClose: () -> Unit,
    onPlaced: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isOnline = hasInternetConnection(context)
    val required = product.optJSONArray("required_fields")?.takeIf { it.length() > 0 }
        ?: gameConfig?.optJSONArray("input_fields") ?: JSONArray()
    val fields = (0 until required.length()).mapNotNull { required.optJSONObject(it) }
    var values by remember(product) { mutableStateOf(List(fields.size) { "" }) }
    var quantity by remember(product) { mutableStateOf(product.optInt("min_qty", 1).coerceAtLeast(1).toString()) }
    var amountUsd by remember(product) { mutableStateOf(product.optString("min_amount_usd", "")) }
    var walletCurrency by remember { mutableStateOf("MMK") }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val kind = product.optString("kind", "fixed")
    val stock = product.opt("stock")
    val outOfStock = stock != null && stock != JSONObject.NULL && stock.toString() == "0"

    AlertDialog(
        onDismissRequest = { if (!submitting) onClose() },
        containerColor = Panel,
        title = { Text(product.optString("name", "Review Order"), color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                Text("${product.optString("price", "0")} Ks", color = Cyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                val detailUsdRaw = product.opt("price_usd")
                val detailUsd = if (detailUsdRaw == null || detailUsdRaw == JSONObject.NULL) null else detailUsdRaw.toString().toDoubleOrNull()
                if (detailUsd != null) Text(String.format(Locale.US, "\$%.2f USD", detailUsd), color = Muted, fontSize = 10.sp)
                Spacer(Modifier.height(10.dp))
                if (kind == "unit") {
                    OutlinedTextField(value = quantity, onValueChange = { quantity = it.filter(Char::isDigit) }, label = { Text("Quantity") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                } else if (kind == "amount") {
                    OutlinedTextField(value = amountUsd, onValueChange = { amountUsd = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("Amount (USD)") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                }
                fields.forEachIndexed { index, field ->
                    val label = field.optString("label", field.optString("name", field.optString("key", "Required information")))
                    OutlinedTextField(
                        value = values[index],
                        onValueChange = { next -> values = values.toMutableList().also { it[index] = next } },
                        label = { Text(label) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(7.dp))
                }
                Text("PAY WITH", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("MMK", "USDT").forEach { currency ->
                        FilterChip(selected = walletCurrency == currency, onClick = { walletCurrency = currency }, label = { Text(currency) })
                    }
                }
                if (!isOnline) Text("You're Offline. Orders are disabled until connection is restored.", color = Red, fontSize = 11.sp)
                if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(enabled = !submitting && !outOfStock && isOnline, onClick = {
                if (!hasInternetConnection(context)) { error = "You're Offline. Connect to the internet before placing an order."; return@TextButton }
                val missing = fields.indices.any { index ->
                    val requiredField = fields[index].optBoolean("required", true)
                    requiredField && values[index].isBlank()
                }
                if (missing) { error = "Please complete all required fields."; return@TextButton }
                if (kind == "unit" && (quantity.toIntOrNull() == null || quantity.toInt() < 1)) { error = "Enter a valid quantity."; return@TextButton }
                if (kind == "amount" && (amountUsd.toDoubleOrNull() == null || amountUsd.toDouble() <= 0)) { error = "Enter a valid USD amount."; return@TextButton }
                scope.launch {
                    submitting = true; error = ""
                    try {
                        val payload = JSONObject()
                            .put("game_key", game.optString("key"))
                            .put("product_code", product.optString("code"))
                            .put("wallet_currency", walletCurrency)
                        val inputArray = JSONArray()
                        fields.forEachIndexed { index, field ->
                            val key = field.optString("key", "field_$index")
                            val value = values[index].trim()
                            inputArray.put(value)
                            when (key.lowercase()) {
                                "player_id", "user_id" -> payload.put("player_id", value)
                                "server_id", "zone_id" -> payload.put("server_id", value)
                                "username", "email", "login" -> payload.put("username", value)
                                else -> Unit
                            }
                        }
                        payload.put("inputs", inputArray)
                        if (kind == "unit") payload.put("quantity", quantity.toInt())
                        if (kind == "amount") payload.put("amount_usd", amountUsd)
                        val result = ApiClient.placeOrder(payload)
                        if (result.optBoolean("success")) {
                            onPlaced(result.optString("message", "Order submitted successfully."))
                        } else error = result.optString("message", "Order could not be submitted.")
                    } catch (e: Exception) { error = e.message ?: "Order failed. Please try again." }
                    submitting = false
                }
            }) { Text(if (submitting) "Submitting..." else if (outOfStock) "Out of Stock" else "PLACE ORDER", color = Cyan) }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !submitting) { Text("CANCEL", color = Muted) } }
    )
}

@Composable
private fun HistoryScreen() {
    AccountRecordsScreen(mode = "history")
}

@Composable
private fun WalletScreen() {
    AccountRecordsScreen(mode = "wallet")
}

@Composable
private fun AccountRecordsScreen(mode: String) {
    var data by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var showDeposit by remember { mutableStateOf(false) }
    var recordsAreCached by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    fun refresh() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.profile()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Unable to load account data."))
                recordsAreCached = result.optBoolean("offline_cached")
                data = result
            } catch (e: Exception) { error = e.message ?: "Connection failed." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { refresh() }
    val profile = data?.optJSONObject("profile")
    val mmk = profile?.optDouble("wallet_balance", 0.0) ?: 0.0
    val usdt = profile?.optDouble("usdt_wallet_balance", 0.0) ?: 0.0
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (mode == "wallet") "MY WALLET" else "ORDER HISTORY", color = Cyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (mode == "wallet") TextButton(enabled = hasInternetConnection(context), onClick = { showDeposit = true }) { Icon(Icons.Outlined.Add, contentDescription = null, tint = if (hasInternetConnection(context)) Cyan else Muted); Text("DEPOSIT", color = if (hasInternetConnection(context)) Cyan else Muted, fontSize = 10.sp) }
            IconButton(onClick = { refresh() }) { Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = Muted) }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan, trackColor = Panel)
        if (recordsAreCached) Text("SAVED DATA • This is your last saved account information; it may be outdated.", color = Color(0xFFFFC66D), fontSize = 10.sp, modifier = Modifier.padding(vertical = 5.dp))
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        if (data != null && mode == "wallet") {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                BalanceCard("MMK WALLET", String.format("%,.0f Ks", mmk), Modifier.weight(1f))
                BalanceCard("USDT WALLET", String.format(Locale.US, "%.2f USDT", usdt), Modifier.weight(1f))
            }
            Spacer(Modifier.height(15.dp))
            Text("DEPOSIT HISTORY", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            val deposits = data?.optJSONArray("deposits") ?: JSONArray()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items((0 until deposits.length()).mapNotNull { deposits.optJSONObject(it) }) { item ->
                    DepositHistoryCard(
                        item,
                        onUpdated = { refresh() },
                        onCreateNewDeposit = { showDeposit = true }
                    )
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    Text("BALANCE TRANSFERS", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                val tx = data?.optJSONArray("transactions") ?: JSONArray()
                items((0 until tx.length()).mapNotNull { tx.optJSONObject(it) }) { item ->
                    RecordCard(item.optString("type", "Wallet transaction"), item.optString("note", item.optString("reference")), "Completed", item.optString("amount"))
                }
                val utx = data?.optJSONArray("usdt_transactions") ?: JSONArray()
                items((0 until utx.length()).mapNotNull { utx.optJSONObject(it) }) { item ->
                    RecordCard(item.optString("type", "USDT transaction"), item.optString("note", item.optString("reference")), "Completed", "${item.optString("amount")} USDT")
                }
                if (!loading && deposits.length() == 0 && tx.length() == 0 && utx.length() == 0) item { EmptyState("No wallet records yet.") }
            }
        } else if (data != null) {
            val orders = data?.optJSONArray("orders") ?: JSONArray()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items((0 until orders.length()).mapNotNull { orders.optJSONObject(it) }) { item ->
                    RecordCard(
                        item.optString("public_id", "Order"),
                        "${item.optString("product")} • ${item.optString("package")}\n${item.optString("created_at")}",
                        item.optString("status"),
                        "${item.optString("amount")} ${item.optString("wallet_currency", "MMK")}"
                    )
                }
                if (!loading && orders.length() == 0) item { EmptyState("No orders yet.") }
            }
        }
    }
    if (showDeposit && hasInternetConnection(LocalContext.current)) DepositDialog(onClose = { showDeposit = false }, onSubmitted = { refresh() })
}

@Composable
private fun DepositHistoryCard(
    item: JSONObject,
    onUpdated: () -> Unit,
    onCreateNewDeposit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var txid by remember(item.optInt("id")) { mutableStateOf(item.optString("txid", "")) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val isUsdt = item.optString("currency").equals("USDT", true)
    val backendStatus = item.optString("status").trim()
    val isExpired = isUsdt && backendStatus.equals("Expired", ignoreCase = true)
    val isPending = backendStatus.equals("Pending", ignoreCase = true)
    val canSubmitTxid = isUsdt && isPending
    val displayStatus = when (backendStatus.lowercase(Locale.ROOT)) {
        "expired" -> "EXPIRED"
        "approved", "confirmed", "success" -> "Confirmed"
        "rejected", "failed" -> "Failed"
        else -> backendStatus
    }
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.optString("public_id", item.optString("method", "Deposit")), color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(displayStatus.uppercase(), color = if (displayStatus == "Confirmed") Cyan else if (isExpired) Red else Muted, fontSize = 9.sp)
        }
        Text("${item.optString("method")} • ${item.optString("amount")} ${item.optString("currency")}", color = Muted, fontSize = 10.sp)
        Text("Wallet credit: ${item.optString("wallet_credit", item.optString("amount"))} ${item.optString("currency")}", color = Cyan, fontSize = 11.sp)
        if (canSubmitTxid) {
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = txid, onValueChange = { txid = it.trim() }, label = { Text("BNB Chain TxID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(enabled = !busy && txid.matches(Regex("0x[a-fA-F0-9]{64}")), onClick = {
                scope.launch {
                    busy = true; message = ""
                    try {
                        val result = ApiClient.submitUsdtTxid(item.optInt("id"), txid)
                        if (!result.optBoolean("success")) throw Exception(result.optString("message", "TxID verification failed."))
                        message = result.optString("message", "TxID submitted.")
                        onUpdated()
                    } catch (e: Exception) { message = e.message ?: "TxID submission failed." }
                    busy = false
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF183B50), contentColor = Cyan)) {
                Text(if (busy) "VERIFYING..." else "SUBMIT / RECHECK TXID")
            }
            if (message.isNotBlank()) Text(message, color = Cyan, fontSize = 10.sp)
            Text("Backend verifies the transaction and checks the expiry window.", color = Muted, fontSize = 9.sp)
        }
        if (isExpired) {
            Spacer(Modifier.height(8.dp))
            Text("This deposit request has expired. The record is kept in your history.", color = Muted, fontSize = 10.sp)
            Text("If you already transferred the money, contact Admin before creating another request.", color = Red, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCreateNewDeposit, modifier = Modifier.weight(1f)) {
                    Text("CREATE NEW DEPOSIT", fontSize = 9.sp)
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/erenwebshopbot")))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("CONTACT ADMIN", fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun RecordCard(title: String, detail: String, status: String, amount: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(status.uppercase(), color = if (status.lowercase() in listOf("completed", "success", "approved")) Cyan else Muted, fontSize = 9.sp)
        }
        Spacer(Modifier.height(5.dp))
        Text(detail, color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(5.dp))
        Text(amount, color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
        Text(message, color = Muted, textAlign = TextAlign.Center, fontSize = 12.sp)
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                tint = Cyan,
                modifier = Modifier.size(42.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                title,
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "This section is being prepared.",
                color = Muted,
                textAlign = TextAlign.Center
            )
        }
    }
}


@Composable
private fun ProfileScreen(
    username: String,
    email: String,
    publicId: String,
    photoUrl: String?,
    onPhotoUploaded: (String?) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSavedIds: () -> Unit,
    onOpenFavorites: () -> Unit,
    onMerchantInfo: () -> Unit,
    onLogout: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var uploading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                uploading = true
                statusMessage = ""

                try {
                    val mimeType = context.contentResolver.getType(uri)

                    if (
                        mimeType !in listOf(
                            "image/jpeg",
                            "image/png",
                            "image/webp"
                        )
                    ) {
                        statusMessage = "Please select a JPG, PNG or WEBP image."
                    } else {
                        val extension = when (mimeType) {
                            "image/jpeg" -> ".jpg"
                            "image/png" -> ".png"
                            "image/webp" -> ".webp"
                            else -> throw Exception("Use a JPG, PNG or WEBP image.")
                        }
                        val tempFile = File.createTempFile(
                            "profile_upload_${System.currentTimeMillis()}_",
                            extension,
                            context.cacheDir
                        )

                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        } ?: throw Exception("Unable to read selected image.")

                        if (tempFile.length() > 5L * 1024L * 1024L) {
                            tempFile.delete()
                            throw Exception("Image size must not exceed 5 MB.")
                        }

                        val result = ApiClient.uploadProfilePhoto(tempFile)

                        if (result.optBoolean("success")) {
                            val returnedUrl = result.optString(
                                "profile_photo_url",
                                result.optString("photo_url", "")
                            )

                            if (returnedUrl.isNotBlank()) {
                                val fullUrl = resolveBackendUrl(returnedUrl)

                                onPhotoUploaded(fullUrl + (if (fullUrl.contains("?")) "&" else "?") + "v=" + System.currentTimeMillis())
                            }

                            statusMessage = result.optString(
                                "message",
                                "Profile photo updated."
                            )
                        } else {
                            statusMessage = result.optString(
                                "message",
                                "Photo upload failed."
                            )
                        }

                        tempFile.delete()
                    }
                } catch (e: Exception) {
                    statusMessage = e.message ?: "Photo upload failed."
                }

                uploading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))

        Text(
            "MY PROFILE",
            color = Cyan,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(112.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile photo",
                        modifier = Modifier
                            .size(104.dp)
                            .background(Panel, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .background(Panel, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = null,
                            tint = Cyan,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        imagePicker.launch("image/*")
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(34.dp)
                        .background(Cyan, CircleShape)
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Change profile photo",
                        tint = Background,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                username.ifBlank { "User" },
                color = White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(email, color = Muted, fontSize = 12.sp)
            if (publicId.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Public ID: $publicId", color = Cyan, fontSize = 11.sp)
                    IconButton(onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Public ID", publicId))
                        Toast.makeText(context, "Public ID copied", Toast.LENGTH_SHORT).show()
                    }, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Public ID", tint = Muted, modifier = Modifier.size(15.dp)) }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    imagePicker.launch("image/*")
                },
                enabled = !uploading,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Cyan
                )
            ) {
                if (uploading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Cyan,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Uploading...")
                } else {
                    Icon(
                        Icons.Outlined.PhotoCamera,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Change Profile Photo")
                }
            }
        }

        if (statusMessage.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                statusMessage,
                color = Cyan,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(28.dp))

        HorizontalDivider(color = Color(0xFF25334A))

        Spacer(Modifier.height(20.dp))

        ProfileAction(Icons.Outlined.Save, "Saved Game IDs", "Manage saved game account details", Cyan, onOpenSavedIds)
        Spacer(Modifier.height(8.dp))
        ProfileAction(Icons.Outlined.FavoriteBorder, "Favorites", "Your saved catalog products", Purple, onOpenFavorites)
        Spacer(Modifier.height(8.dp))
        ProfileAction(Icons.Outlined.Settings, "Settings", "Language and notification preferences", Cyan, onOpenSettings)
        Spacer(Modifier.height(8.dp))
        ProfileAction(Icons.Outlined.Language, "Merchant & API", "Available on the website only", Muted, onMerchantInfo)
        Spacer(Modifier.height(8.dp))

        ProfileAction(
            icon = Icons.Outlined.Logout,
            title = "Log Out",
            subtitle = "Sign out from your account",
            color = Cyan,
            onClick = onLogout
        )

        Spacer(Modifier.height(14.dp))

        ProfileAction(
            icon = Icons.Outlined.DeleteOutline,
            title = "Delete Account",
            subtitle = "Permanently delete your account",
            color = Red,
            onClick = onDeleteClick
        )

        ShopFooter()

        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ProfileAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Panel,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(25.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    subtitle,
                    color = Muted,
                    fontSize = 11.sp
                )
            }

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Muted
            )
        }
    }
}

@Composable
private fun NotificationsDialog(onClose: () -> Unit, onUnreadChanged: (Int) -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    val scope = rememberCoroutineScope()
    fun load() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.getNotifications()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Unable to load notifications."))
                val arr = result.optJSONArray("notifications") ?: JSONArray()
                items = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                onUnreadChanged(result.optInt("unread_count", 0))
            } catch (e: Exception) { error = e.message ?: "Connection failed." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { load() }
    AlertDialog(onDismissRequest = onClose, containerColor = Panel,
        title = { Text("NOTIFICATIONS", color = Cyan, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 440.dp)) {
                if (loading) CircularProgressIndicator(color = Cyan)
                if (error.isNotBlank()) Text(error, color = Red, fontSize = 12.sp)
                if (!loading && items.isEmpty() && error.isBlank()) EmptyState("No notifications yet.")
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.optInt("id") }) { item ->
                        val isUnread = item.isNull("read_at")
                        Surface(color = if (isUnread) Color(0xFF172B40) else Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(11.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.optString("title", "Notification"), color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (isUnread) Box(Modifier.size(7.dp).background(Cyan, CircleShape))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(item.optString("message", ""), color = Muted, fontSize = 11.sp)
                                Text(item.optString("status", ""), color = Purple, fontSize = 9.sp)
                                if (isUnread) TextButton(onClick = {
                                    scope.launch { runCatching { ApiClient.markNotificationRead(item.optInt("id")); load() } }
                                }) { Text("MARK READ", color = Cyan, fontSize = 9.sp) }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = {
            scope.launch { runCatching { ApiClient.markNotificationRead(null); load() } }
        }) { Text("MARK ALL READ", color = Cyan) } },
        dismissButton = { TextButton(onClick = onClose) { Text("CLOSE", color = Muted) } }
    )
}

@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(ShopLanguage) }
    var theme by remember { mutableStateOf(ShopTheme) }
    var orders by remember { mutableStateOf(true) }
    var deposits by remember { mutableStateOf(true) }
    var promotions by remember { mutableStateOf(true) }
    val context = LocalContext.current
    var telegramLinked by remember { mutableStateOf(false) }
    var telegramBusy by remember { mutableStateOf(false) }
    var telegramDialogVisible by remember { mutableStateOf(false) }
    var telegramCode by remember { mutableStateOf("") }
    var telegramMessage by remember { mutableStateOf("") }
    var passkeyRegistered by remember { mutableStateOf(false) }
    var passkeyBusy by remember { mutableStateOf(false) }
    var passkeyMessage by remember { mutableStateOf("") }
    val passkeyPrefs = remember(context) { context.getSharedPreferences("eren_passkey_state", Context.MODE_PRIVATE) }
    val settingsPasskeyPulse = rememberInfiniteTransition(label = "settings-passkey-status")
    val settingsPasskeyAlpha by settingsPasskeyPulse.animateFloat(initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "settings-passkey-dot")
    fun refreshPasskeyStatus() {
        scope.launch {
            try {
                val result = ApiClient.getPasskeys()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not check passkey status."))
                val list = result.optJSONArray("passkeys") ?: result.optJSONArray("credentials") ?: JSONArray()
                passkeyRegistered = list.length() > 0
                passkeyPrefs.edit().putBoolean("passkey_set", passkeyRegistered).apply()
            } catch (e: Exception) {
                passkeyMessage = e.message ?: "Unable to check passkey status."
            }
        }
    }
    fun registerPasskey() {
        if (passkeyBusy) return
        scope.launch {
            passkeyBusy = true
            passkeyMessage = ""
            try {
                val optionsResponse = ApiClient.passkeyRegistrationOptions()
                if (!optionsResponse.optBoolean("success", true)) throw Exception(optionsResponse.optString("message", "Could not prepare passkey registration."))
                val options = optionsResponse.optJSONObject("publicKey") ?: optionsResponse.optJSONObject("options") ?: optionsResponse
                val credentialManager = CredentialManager.create(context)
                val credential = credentialManager.createCredential(context,
                    CreatePublicKeyCredentialRequest(options.toString()))
                if (credential !is androidx.credentials.CreatePublicKeyCredentialResponse) throw Exception("Passkey registration was not completed.")
                val result = ApiClient.verifyPasskeyRegistration(JSONObject().put("credential", JSONObject(credential.registrationResponseJson)))
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not save passkey."))
                passkeyRegistered = true
                passkeyPrefs.edit().putBoolean("passkey_set", true).apply()
                passkeyMessage = "Passkey has been set up successfully."
            } catch (e: Exception) {
                passkeyMessage = e.message ?: "Could not set up passkey."
            } finally { passkeyBusy = false }
        }
    }
    fun refreshTelegramStatus(closeWhenLinked: Boolean = false) {
        scope.launch {
            telegramBusy = true
            try {
                val result = ApiClient.profile()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not check Telegram status."))
                val profile = result.optJSONObject("profile")
                telegramLinked = profile?.optBoolean("telegram_linked", false) == true
                if (telegramLinked) {
                    telegramMessage = "Your Telegram account is connected successfully."
                    if (closeWhenLinked) telegramDialogVisible = false
                } else {
                    telegramMessage = "Telegram is not connected yet. Send the link command to Eren's Shop Bot, then check again."
                }
            } catch (e: Exception) {
                telegramMessage = e.message ?: "Unable to check Telegram connection."
            }
            telegramBusy = false
        }
    }
    fun startTelegramConnection() {
        if (telegramLinked) {
            telegramMessage = "Your Telegram account is already connected."
            telegramDialogVisible = true
            refreshTelegramStatus()
            return
        }
        scope.launch {
            telegramBusy = true
            telegramMessage = ""
            try {
                val result = ApiClient.createTelegramLinkCode()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not create Telegram link code."))
                telegramCode = result.optString("code")
                if (telegramCode.isBlank()) throw Exception("The server did not return a Telegram link code.")
                telegramDialogVisible = true
                telegramMessage = "Send /link $telegramCode to Eren's Shop Bot. This code expires in 10 minutes."
            } catch (e: Exception) {
                telegramMessage = e.message ?: "Could not start Telegram connection."
                telegramDialogVisible = true
            }
            telegramBusy = false
        }
    }
    fun save() {
        scope.launch {
            saving = true; error = ""
            try {
                applyShopTheme(theme)
                ShopLanguage = language
                val result = ApiClient.savePreferences(language, theme, orders, deposits, promotions)
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not save settings."))
            } catch (e: Exception) { error = e.message ?: "Settings could not be saved." }
            saving = false
        }
    }
    LaunchedEffect(Unit) {
        refreshTelegramStatus()
        refreshPasskeyStatus()
        try {
            val result = ApiClient.getPreferences()
            val pref = result.optJSONObject("preferences")
            if (result.optBoolean("success") && pref != null) {
                language = if (pref.optString("language") == "ja") "ja" else "en"
                ShopLanguage = language
                theme = when (pref.optString("theme", "eren")) { "light" -> "light"; "dark" -> "dark"; else -> "eren" }
                applyShopTheme(theme)
                orders = pref.optBoolean("notify_orders", true)
                deposits = pref.optBoolean("notify_deposits", true)
                promotions = pref.optBoolean("notify_promotions", true)
            }
        } catch (e: Exception) { error = e.message ?: "Unable to load settings." }
        loading = false
    }
    val phoneSoonTransition = rememberInfiniteTransition(label = "phone-coming-soon-pulse")
    val phoneSoonAlpha by phoneSoonTransition.animateFloat(initialValue = 0.25f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "phone-coming-soon-alpha")
    val telegramPulse = rememberInfiniteTransition(label = "telegram-status-pulse")
    val telegramDotAlpha by telegramPulse.animateFloat(initialValue = 0.25f, targetValue = 1f, animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "telegram-status-dot-alpha")
    val telegramStatusColor = if (telegramLinked) Color(0xFF35E88B) else Red
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Cyan) }
            Text("SETTINGS", color = Cyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = { registerPasskey() },
            enabled = !passkeyBusy,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 5.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)
        ) {
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Fingerprint, contentDescription = null, tint = Cyan)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (passkeyBusy) "Setting up Passkey…" else if (passkeyRegistered) "Manage Passkey" else "Set Passkey", color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Use fingerprint, face unlock or screen lock", color = Muted, fontSize = 9.sp)
                }
                val statusColor = if (passkeyRegistered) Color(0xFF35E88B) else Red
                Box(Modifier.size(8.dp).background(statusColor.copy(alpha = settingsPasskeyAlpha), CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(if (passkeyRegistered) "SET" else "NOT SET", color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (passkeyMessage.isNotBlank()) {
            Text(passkeyMessage, color = if (passkeyRegistered) Color(0xFF35E88B) else Red, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
        }
        Button(
            onClick = { startTelegramConnection() },
            enabled = !telegramBusy,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 9.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)
        ) {
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Send, contentDescription = null, tint = Cyan)
                Spacer(Modifier.width(10.dp))
                Text("Connect Telegram", color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Box(Modifier.size(8.dp).background(telegramStatusColor.copy(alpha = telegramDotAlpha), CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(if (telegramLinked) "CONNECTED" else "NOT CONNECTED", color = telegramStatusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Surface(
            color = Panel,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF36516B)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp)
        ) {
            Column(Modifier.padding(13.dp)) {
                Text("Telegram Account – Important Notice", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Connect your Telegram account to receive password reset and account verification requests. You must connect Telegram to recover your account if you forget your password.", color = White, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 15.dp)) {
            Row(Modifier.padding(horizontal = 13.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.PhoneAndroid, contentDescription = null, tint = Cyan)
                Spacer(Modifier.width(10.dp))
                Text("Connect Phone Number", color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Box(Modifier.size(7.dp).background(Red.copy(alpha = phoneSoonAlpha), CircleShape))
                Spacer(Modifier.width(5.dp))
                Text("COMING SOON", color = Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("LANGUAGE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        listOf("en" to "English", "ja" to "日本語 (Japanese)").forEach { (code, label) ->
            Surface(onClick = { language = code; ShopLanguage = code; save() }, color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp)) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = White, modifier = Modifier.weight(1f))
                    RadioButton(selected = language == code, onClick = { language = code; ShopLanguage = code; save() }, colors = RadioButtonDefaults.colors(selectedColor = Cyan))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("APPEARANCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        listOf("light" to "Light", "dark" to "Dark", "eren" to "Eren Neon").forEach { (value, label) ->
            Surface(onClick = { theme = value; applyShopTheme(value); save() }, color = Panel,
                shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth().padding(top = 7.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (value == "light") Icons.Outlined.LightMode else Icons.Outlined.DarkMode, contentDescription = null, tint = Cyan)
                    Spacer(Modifier.width(10.dp))
                    Text(label, color = White, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    RadioButton(selected = theme == value, onClick = { theme = value; applyShopTheme(value); save() }, colors = RadioButtonDefaults.colors(selectedColor = Cyan))
                }
            }
        }
        Spacer(Modifier.height(15.dp))
        Text("IN-APP NOTIFICATIONS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Order updates", color = White, modifier = Modifier.weight(1f))
            Switch(checked = orders, onCheckedChange = { orders = it; save() }, colors = SwitchDefaults.colors(checkedThumbColor = Cyan, checkedTrackColor = Color(0xFF245268)))
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Deposit updates", color = White, modifier = Modifier.weight(1f))
            Switch(checked = deposits, onCheckedChange = { deposits = it; save() }, colors = SwitchDefaults.colors(checkedThumbColor = Cyan, checkedTrackColor = Color(0xFF245268)))
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Promotions", color = White, modifier = Modifier.weight(1f))
            Switch(checked = promotions, onCheckedChange = { promotions = it; save() }, colors = SwitchDefaults.colors(checkedThumbColor = Cyan, checkedTrackColor = Color(0xFF245268)))
        }
        Text("These are website in-app notifications. Android system push is not enabled because this project has no configured Firebase / FCM sender service; the app will not show fake push alerts.", color = Muted, fontSize = 10.sp)
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
        if (loading || saving) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
        Spacer(Modifier.height(18.dp)); ShopFooter()
    }
    if (telegramDialogVisible) {
        AlertDialog(
            onDismissRequest = { telegramDialogVisible = false },
            title = { Text(if (telegramLinked) "Telegram Connected" else "Connect Telegram", color = White) },
            text = {
                Column {
                    if (telegramCode.isNotBlank() && !telegramLinked) {
                        Text("Your secure link command", color = Muted, fontSize = 11.sp)
                        Spacer(Modifier.height(7.dp))
                        Surface(color = Background, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFF36516B))) {
                            Text("/link $telegramCode", color = Cyan, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(12.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("1. Open Eren's Shop Bot.\n2. Send the command above.\n3. Return here and tap CHECK CONNECTION.\n\nThis code expires in 10 minutes.", color = White, fontSize = 11.sp, lineHeight = 16.sp)
                    } else {
                        Text(if (telegramLinked) "Your Telegram account is linked to your Eren's Shop account." else telegramMessage, color = White, fontSize = 12.sp)
                    }
                    if (telegramMessage.isNotBlank() && telegramCode.isNotBlank() && !telegramLinked) {
                        Spacer(Modifier.height(8.dp))
                        Text(telegramMessage, color = Muted, fontSize = 10.sp)
                    }
                }
            },
            confirmButton = {
                if (!telegramLinked && telegramCode.isNotBlank()) {
                    TextButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Telegram link command", "/link $telegramCode"))
                        Toast.makeText(context, "Telegram command copied", Toast.LENGTH_SHORT).show()
                    }) { Text("COPY") }
                    TextButton(onClick = {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/erenwebshopbot"))) }
                        catch (_: Exception) { telegramMessage = "Could not open Telegram. Please open the Telegram app manually." }
                    }) { Text("OPEN TELEGRAM") }
                }
                TextButton(onClick = { refreshTelegramStatus(closeWhenLinked = true) }, enabled = !telegramBusy) { Text("CHECK CONNECTION") }
            },
            dismissButton = { TextButton(onClick = { telegramDialogVisible = false }) { Text("CLOSE") } },
            containerColor = Panel
        )
    }
}

@Composable
private fun SavedIdsScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var gameKey by remember { mutableStateOf("ml_global") }
    var label by remember { mutableStateOf("") }
    var playerId by remember { mutableStateOf("") }
    var serverId by remember { mutableStateOf("") }
    fun load() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.getSavedGameIds()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Unable to load saved IDs."))
                val arr = result.optJSONArray("items") ?: JSONArray()
                items = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
            } catch (e: Exception) { error = e.message ?: "Connection failed." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { load() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Cyan) }
            Text("SAVED GAME IDs", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { showAdd = true }) { Icon(Icons.Outlined.Add, contentDescription = "Add saved ID", tint = Cyan) }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(items, key = { it.optInt("id") }) { item ->
                val values = item.optJSONObject("values")
                Surface(color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.optString("label"), color = White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { scope.launch { runCatching { ApiClient.deleteSavedGameId(item.optInt("id")); load() }.onFailure { error = it.message ?: "Delete failed." } } }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = Red) }
                        }
                        Text(item.optString("game_key"), color = Cyan, fontSize = 10.sp)
                        values?.keys()?.forEach { key -> Text("$key: ${values.optString(key)}", color = Muted, fontSize = 11.sp) }
                    }
                }
            }
            if (!loading && items.isEmpty()) item { EmptyState("No saved game IDs yet.") }
        }
        ShopFooter()
    }
    if (showAdd) AlertDialog(
        onDismissRequest = { showAdd = false }, containerColor = Panel,
        title = { Text("SAVE GAME ID", color = White) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = gameKey, onValueChange = { gameKey = it.trim() }, label = { Text("Backend Game Key") }, singleLine = true)
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Saved ID Name") }, singleLine = true)
                OutlinedTextField(value = playerId, onValueChange = { playerId = it }, label = { Text("Player / User ID") }, singleLine = true)
                OutlinedTextField(value = serverId, onValueChange = { serverId = it }, label = { Text("Server / Zone ID (if required)") }, singleLine = true)
                Text("The ID is checked with the backend provider first. Only a confirmed ID is saved to your website account.", color = Muted, fontSize = 10.sp)
            }
        },
        confirmButton = { TextButton(onClick = {
            scope.launch {
                try {
                    val check = ApiClient.checkPlayerId(gameKey, gameKey, playerId.trim(), serverId.trim())
                    if (!check.optBoolean("success") || check.isNull("verified") || !check.optBoolean("verified")) {
                        throw Exception(check.optString("message", "The provider did not verify this game ID. It was not saved."))
                    }
                    val values = JSONObject().put("player_id", playerId.trim())
                    if (serverId.isNotBlank()) values.put("server_id", serverId.trim())
                    val result = ApiClient.saveGameId(gameKey, label, values)
                    if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not save ID."))
                    showAdd = false; label = ""; playerId = ""; serverId = ""; load()
                } catch (e: Exception) { error = e.message ?: "Save failed." }
            }
        }, enabled = gameKey.isNotBlank() && label.isNotBlank() && playerId.isNotBlank()) { Text("SAVE", color = Cyan) } },
        dismissButton = { TextButton(onClick = { showAdd = false }) { Text("CANCEL", color = Muted) } }
    )
}

@Composable
private fun FavoritesScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var imageByKey by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    fun load() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.getFavorites()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Unable to load favorites."))
                val arr = result.optJSONArray("items") ?: JSONArray()
                items = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                val images = mutableMapOf<String, String>()
                items.map { it.optString("game_key") }.distinct().forEach { key ->
                    runCatching {
                        val catalog = ApiClient.catalogProducts(key)
                        val products = catalog.optJSONArray("products") ?: JSONArray()
                        for (i in 0 until products.length()) {
                            val product = products.optJSONObject(i) ?: continue
                            val fav = items.firstOrNull { it.optString("game_key") == key && it.optString("product_code") == product.optString("code") }
                            if (fav != null) images["${fav.optInt("id")}"] = product.optString("image_url", "")
                        }
                    }
                }
                imageByKey = images
            } catch (e: Exception) { error = e.message ?: "Connection failed." }
            loading = false
        }
    }
    LaunchedEffect(Unit) { load() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Cyan) }
            Text("MY FAVORITES", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(items, key = { it.optInt("id") }) { item ->
                Surface(color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        val image = imageByKey[item.optInt("id").toString()].orEmpty()
                        if (image.isNotBlank()) AsyncImage(model = image, contentDescription = null, modifier = Modifier.size(58.dp).clip(RoundedCornerShape(7.dp)), contentScale = ContentScale.Crop)
                        else Box(Modifier.size(58.dp).background(Color(0xFF1C2B43), RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Favorite, contentDescription = null, tint = Purple) }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.optString("product_name", "Product"), color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(item.optString("game_key"), color = Muted, fontSize = 9.sp)
                            val price = item.opt("price")
                            if (price != null && price != JSONObject.NULL) Text("$price Ks", color = Cyan, fontSize = 11.sp)
                            Text("USD price unavailable", color = Muted, fontSize = 9.sp)
                        }
                        IconButton(onClick = { scope.launch { runCatching { ApiClient.deleteFavorite(item.optInt("id")); load() }.onFailure { error = it.message ?: "Remove failed." } } }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove favorite", tint = Red) }
                    }
                }
            }
            if (!loading && items.isEmpty()) item { EmptyState("No favorites saved yet.") }
        }
        ShopFooter()
    }
}

@Composable
private fun PaymentBrandMark(method: String) {
    // USDT uses a clean outline mark; payment processing and method identifiers stay unchanged.
    if (method == "Binance (USDT BEP-20)" || method == "USDT (BEP-20)") {
        UsdtWalletAppMark(Modifier.size(38.dp))
        return
    }
    val logoUrl = when (method) {
        "KPay" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRBmfnGRnPKxd55GxinQ84Jdyb5fNi2RjccKgQAL49ZCQ&s"
        "UAB Pay" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ8lWlbCOgiNc-1BQlVqIkmTS2UWtclHExzFUbRB7lgyA&s=10"
        "AYA Pay" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSBysxTzo4ByQ-weENWWElwPcHVyupmF9dC052TmLLyWg&s"
        else -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSEtPfjWkiiz1vQESNdWoLHduFkKSDB-vHeMzv0tQC6_A&s=10"
    }
    AsyncImage(
        model = logoUrl,
        contentDescription = "$method logo",
        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(7.dp)),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun UsdtWalletAppMark(modifier: Modifier = Modifier) {
    // Wallet App Style: filled wallet with a green USDT coin badge. No emoji assets.
    Box(modifier = modifier.size(42.dp), contentAlignment = Alignment.Center) {
        Icon(
            Icons.Filled.AccountBalanceWallet,
            contentDescription = "USDT wallet",
            tint = Color(0xFFEAF6FF),
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.align(Alignment.Center).offset(x = (-3).dp, y = 1.dp)
                .size(20.dp)
                .background(Color(0xFF16B98A), CircleShape)
                .border(1.dp, Color(0xFF8CF5C8), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("T", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun DepositDialog(onClose: () -> Unit, onSubmitted: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var paymentInfo by remember { mutableStateOf<JSONObject?>(null) }
    var method by remember { mutableStateOf("KPay") }
    var amount by remember { mutableStateOf("") }
    var screenshotUri by remember { mutableStateOf<Uri?>(null) }
    var usdtDepositId by remember { mutableStateOf(0) }
    var txid by remember { mutableStateOf("") }
    var resultMessage by remember { mutableStateOf("") }
    val screenshotPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { screenshotUri = it }
    LaunchedEffect(Unit) {
        try {
            val result = ApiClient.paymentInfo()
            if (result.has("success") && !result.optBoolean("success")) throw Exception(result.optString("message", "Could not load payment details."))
            // The endpoint normally returns {methods, usdt}; tolerate a wrapped data object too.
            paymentInfo = result.optJSONObject("data") ?: result
        } catch (e: Exception) { error = e.message ?: "Could not load payment details." }
        loading = false
    }
    val methods = paymentInfo?.optJSONObject("methods")
        ?: paymentInfo?.optJSONObject("payment_methods")
        ?: paymentInfo?.takeIf { it.has("KPay") || it.has("AYA Pay") || it.has("UAB Pay") }
    val usdt = paymentInfo?.optJSONObject("usdt")
    val isUsdt = method == "Binance (USDT BEP-20)" || method == "USDT (BEP-20)"
    val selectedMethod = methods?.optJSONObject(method)
        ?: methods?.keys()?.asSequence()?.firstOrNull { it.equals(method, ignoreCase = true) }?.let { methods.optJSONObject(it) }
    val minimumAmount = if (isUsdt) {
        usdt?.optString("minimum")?.toDoubleOrNull() ?: 5.0
    } else {
        selectedMethod?.optString("minimum")?.toDoubleOrNull() ?: 27000.0
    }
    val enteredAmount = amount.toDoubleOrNull()
    val choices = listOf("KPay", "AYA Pay", "UAB Pay", "Binance (USDT BEP-20)")
    AlertDialog(
        onDismissRequest = { if (!saving) onClose() },
        containerColor = Panel,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Wallet Deposit", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("Choose your payment method. Transfer first, then submit the required proof.", color = Muted, fontSize = 10.sp)
            }
        },
        text = {
            Column(Modifier.heightIn(max = 540.dp).verticalScroll(rememberScrollState())) {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
                Text("SELECT PAYMENT METHOD", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                choices.chunked(2).forEach { rowChoices ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowChoices.forEach { choice ->
                            val isBinanceChoice = choice == "Binance (USDT BEP-20)"
                            val choiceMethod = methods?.optJSONObject(choice)
                                ?: methods?.keys()?.asSequence()?.firstOrNull { it.equals(choice, ignoreCase = true) }?.let { methods.optJSONObject(it) }
                            val available = if (isBinanceChoice) usdt != null else choiceMethod != null
                            Surface(
                                onClick = { if (available) { method = choice; error = ""; resultMessage = "" } },
                                color = if (method == choice) Color(0xFF17334A) else Color(0xFF0C1525),
                                shape = RoundedCornerShape(11.dp),
                                border = androidx.compose.foundation.BorderStroke(if (method == choice) 1.dp else 0.6.dp, if (method == choice) Cyan else Color(0xFF33445C)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PaymentBrandMark(choice)
                                    Spacer(Modifier.width(7.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                                        if (method == choice) {
                                            val selectedPulse = rememberInfiniteTransition(label = "usdt-selected-dot")
                                            val selectedAlpha by selectedPulse.animateFloat(initialValue = 0.25f, targetValue = 1f,
                                                animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "usdt-selected-alpha")
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(Modifier.size(7.dp).background(Color(0xFF35E88B).copy(alpha = selectedAlpha), CircleShape))
                                                Text("Selected", color = Color(0xFF35E88B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.height(2.dp))
                                        }
                                        Text(choice, color = if (available) White else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                    }
                                }
                            }
                        }
                        if (rowChoices.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(7.dp))
                }
                if (!isUsdt) {
                    Surface(color = Color(0xFF18263A), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Purple.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("MMK Deposit Notice", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Minimum deposit: 27,000 MMK. Transfer the funds and upload your payment screenshot. Your wallet will be credited after admin approval.", color = White, fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (!isUsdt && selectedMethod != null) {
                    Text("TRANSFER TO THIS ACCOUNT", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedMethod.optString("account"), color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { copyShopValue(context, "$method account", selectedMethod.optString("account")) }, enabled = selectedMethod.optString("account").isNotBlank()) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy payment number", tint = Cyan)
                        }
                    }
                    Text("Account Name: ${selectedMethod.optString("name")}", color = Muted, fontSize = 11.sp)
                    val qr = resolveBackendUrl(selectedMethod.optString("qr_url"))
                    if (qr.isNotBlank()) AsyncImage(model = qr, contentDescription = "$method payment QR", modifier = Modifier.fillMaxWidth().height(150.dp).padding(top = 7.dp), contentScale = ContentScale.Fit)
                    val minimum = selectedMethod.optString("minimum")
                    if (minimum.isNotBlank()) Text("Minimum deposit: $minimum Ks", color = Cyan, fontSize = 10.sp)
                } else if (isUsdt && usdt != null) {
                    Text("NETWORK: ${usdt.optString("network", "BNB Smart Chain (BEP-20)")}", color = White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("USDT WALLET ADDRESS", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(usdt.optString("address"), color = White, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { copyShopValue(context, "USDT wallet address", usdt.optString("address")) }, enabled = usdt.optString("address").isNotBlank()) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy USDT address", tint = Cyan)
                        }
                    }
                    val qr = resolveBackendUrl(usdt.optString("qr_url"))
                    if (qr.isNotBlank()) AsyncImage(model = qr, contentDescription = "USDT payment QR", modifier = Modifier.fillMaxWidth().height(150.dp).padding(top = 7.dp), contentScale = ContentScale.Fit)
                    Text("Minimum: ${usdt.optString("minimum")} USDT · Network fee: ${usdt.optString("network_fee")} USDT", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    Surface(color = Color(0xFF18263A), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Important USDT Notice", color = Color(0xFFFFC857), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("USDT deposits must use BNB Smart Chain (BEP-20) only. Minimum deposit: ${usdt.optString("minimum")} USDT. Network fee: ${usdt.optString("network_fee")} USDT (charged separately). Complete each payment request within 30 minutes. Do not send USDT through any other network, and do not send any other coin or token. WARNING: If you select the wrong network, send a different coin or token, or use an incorrect wallet address, your funds may be permanently lost and may not be recoverable. Eren's Shop cannot reverse, recover, or refund funds lost because of an incorrect network, coin/token, or wallet address, and is not responsible for such losses. Carefully verify that the asset is USDT, the network is BNB Smart Chain (BEP-20), and the wallet address is correct before transferring.", color = White, fontSize = 10.sp)
                        }
                    }
                } else if (!loading) {
                    Text("Payment details for this method are currently unavailable.", color = Red, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text(if (isUsdt) "Amount (USDT)" else "Amount (MMK) · Minimum 27,000") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (!isUsdt) {
                    Spacer(Modifier.height(7.dp))
                    OutlinedButton(onClick = { screenshotPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (screenshotUri == null) "Upload Payment Screenshot" else "Payment Screenshot Selected")
                    }
                    screenshotUri?.let { uri ->
                        AsyncImage(model = uri, contentDescription = "Selected payment screenshot", modifier = Modifier.fillMaxWidth().height(110.dp), contentScale = ContentScale.Fit)
                    }
                }
                if (usdtDepositId > 0) {
                    Text("Deposit Request #$usdtDepositId", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = txid, onValueChange = { txid = it.trim() }, label = { Text("BNB Chain TxID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Submit the 0x transaction hash for backend verification. Do not create another request for the same transfer.", color = Muted, fontSize = 10.sp)
                }
                if (resultMessage.isNotBlank()) Text(resultMessage, color = Cyan, fontSize = 11.sp)
                if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(enabled = !saving && enteredAmount != null && enteredAmount >= minimumAmount && (!isUsdt || usdtDepositId == 0 || txid.matches(Regex("0x[a-fA-F0-9]{64}"))), onClick = {
                scope.launch {
                    saving = true; error = ""; resultMessage = ""
                    try {
                        if (isUsdt && usdtDepositId > 0) {
                            val result = ApiClient.submitUsdtTxid(usdtDepositId, txid)
                            if (!result.optBoolean("success")) throw Exception(result.optString("message", "TxID verification failed."))
                            resultMessage = result.optString("message", "TxID submitted for verification.")
                            onSubmitted()
                        } else if (isUsdt) {
                            val result = ApiClient.createUsdtDeposit(amount)
                            if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not create USDT deposit."))
                            usdtDepositId = result.optInt("deposit_id")
                            resultMessage = result.optString("message", "USDT deposit request created.")
                            onSubmitted()
                        } else {
                            val uri = screenshotUri ?: throw Exception("Please upload your payment screenshot.")
                            val mime = context.contentResolver.getType(uri) ?: ""
                            val ext = when (mime) { "image/jpeg" -> ".jpg"; "image/png" -> ".png"; "image/webp" -> ".webp"; else -> throw Exception("Use JPG, PNG or WEBP screenshot.") }
                            val file = File.createTempFile("deposit_${System.currentTimeMillis()}_", ext, context.cacheDir)
                            try {
                                context.contentResolver.openInputStream(uri)?.use { input -> FileOutputStream(file).use { output -> input.copyTo(output) } } ?: throw Exception("Cannot read selected screenshot.")
                                val result = ApiClient.createMmkDeposit(method, amount, file)
                                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Deposit submission failed."))
                                resultMessage = result.optString("message", "Deposit submitted.")
                                onSubmitted()
                            } finally { file.delete() }
                        }
                    } catch (e: Exception) { error = e.message ?: "Deposit request failed." }
                    saving = false
                }
            }) { Text(if (saving) "PLEASE WAIT..." else if (isUsdt && usdtDepositId > 0) "SUBMIT TXID" else if (isUsdt) "CREATE USDT REQUEST" else "SUBMIT DEPOSIT", color = Cyan) }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !saving) { Text("CLOSE", color = Muted) } }
    )
}

@Composable
private fun DeleteAccountDialog(
    onClose: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var confirmation by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Panel,
        title = {
            Text(
                "Delete Account",
                color = Red,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    "This action is permanent. Your account will be deleted.",
                    color = Muted,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "Type DELETE to confirm",
                    color = White,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(7.dp))

                OutlinedTextField(
                    value = confirmation,
                    onValueChange = { confirmation = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text("DELETE")
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Red,
                        unfocusedBorderColor = Muted,
                        cursorColor = Cyan
                    )
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    "Account Password",
                    color = White,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(7.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text("Enter your password")
                    },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                if (passwordVisible)
                                    Icons.Outlined.VisibilityOff
                                else
                                    Icons.Outlined.Visibility,
                                contentDescription = "Toggle password",
                                tint = Muted
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Cyan,
                        unfocusedBorderColor = Muted,
                        cursorColor = Cyan
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(password)
                },
                enabled = confirmation == "DELETE" &&
                    password.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red,
                    contentColor = White
                )
            ) {
                Text("Delete Permanently")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Cancel", color = Muted)
            }
        }
    )
}


@Composable
private fun FaqDialog(
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var faqItems by remember { mutableStateOf(listOf<Pair<String, String>>()) }

    LaunchedEffect(Unit) {
        try {
            val result = ApiClient.getFaq()
            val array = result.optJSONArray("faqs")
                ?: result.optJSONArray("items")
                ?: JSONArray()

            val loaded = mutableListOf<Pair<String, String>>()

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue

                val question = item.optString(
                    "question",
                    item.optString("title", "")
                )

                val answer = item.optString(
                    "answer",
                    item.optString("content", "")
                )

                if (question.isNotBlank()) {
                    loaded.add(question to answer)
                }
            }

            faqItems = loaded
        } catch (e: Exception) {
            error = e.message ?: "Unable to load FAQ."
        }

        loading = false
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Panel,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = Cyan
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    "Frequently Asked Questions",
                    color = White,
                    fontSize = 17.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 430.dp)
            ) {
                when {
                    loading -> {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Cyan)
                        }
                    }

                    error.isNotBlank() -> {
                        Text(error, color = Red)
                    }

                    faqItems.isEmpty() -> {
                        Text(
                            "No FAQ information available.",
                            color = Muted
                        )
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(faqItems) { item ->
                                var expanded by remember {
                                    mutableStateOf(false)
                                }

                                Surface(
                                    color = Color(0xFF18263A),
                                    shape = RoundedCornerShape(9.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                item.first,
                                                color = White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                modifier = Modifier.weight(1f)
                                            )

                                            IconButton(
                                                onClick = {
                                                    expanded = !expanded
                                                }
                                            ) {
                                                Icon(
                                                    if (expanded)
                                                        Icons.Outlined.ExpandLess
                                                    else
                                                        Icons.Outlined.ExpandMore,
                                                    contentDescription = null,
                                                    tint = Cyan
                                                )
                                            }
                                        }

                                        if (expanded) {
                                            Text(
                                                item.second,
                                                color = Muted,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Close", color = Cyan)
            }
        }
    )
}

@Composable
private fun SupportChatDialog(
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val liveTransition = rememberInfiniteTransition(label = "app-support-live")
    val liveAlpha by liveTransition.animateFloat(initialValue = 1f, targetValue = 0.25f, animationSpec = infiniteRepeatable(animation = tween(700), repeatMode = RepeatMode.Reverse), label = "app-support-dot")

    data class ChatMessage(
        val text: String,
        val fromUser: Boolean
    )

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                "Hello! Welcome to Eren's App Support. How can I help you?",
                false
            )
        )
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Panel,
        title = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(
                                Color(0xFF35D07F).copy(alpha = liveAlpha),
                                CircleShape
                            )
                    )

                    Spacer(Modifier.width(9.dp))

                    Text(
                        "Eren's App Support",
                        color = White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }

                Text(
                    "AI Support Assistant",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { message ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (message.fromUser)
                                Arrangement.End
                            else
                                Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 245.dp)
                                    .background(
                                        if (message.fromUser)
                                            Color(0xFF16445A)
                                        else
                                            Color(0xFF1B2940),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(11.dp)
                            ) {
                                Text(
                                    message.text,
                                    color = White,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                if (sending) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "AI is replying...",
                        color = Cyan,
                        fontSize = 11.sp
                    )
                }

                if (error.isNotBlank()) {
                    Spacer(Modifier.height(7.dp))
                    Text(
                        error,
                        color = Red,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                "Type your message...",
                                fontSize = 12.sp
                            )
                        },
                        singleLine = true,
                        enabled = !sending,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = White,
                            unfocusedTextColor = White,
                            focusedBorderColor = Cyan,
                            unfocusedBorderColor = Muted,
                            cursorColor = Cyan
                        )
                    )

                    Spacer(Modifier.width(7.dp))

                    IconButton(
                        enabled = input.isNotBlank() && !sending,
                        onClick = {
                            val question = input.trim()
                            if (question.isNotBlank()) {
                                input = ""
                                error = ""

                                messages.add(
                                    ChatMessage(question, true)
                                )

                                scope.launch {
                                    sending = true

                                    try {
                                        val history = JSONArray()

                                        messages
                                            .dropLast(1)
                                            .takeLast(10)
                                            .forEach { old ->
                                                history.put(
                                                    JSONObject().apply {
                                                        put(
                                                            "role",
                                                            if (old.fromUser)
                                                                "user"
                                                            else
                                                                "assistant"
                                                        )
                                                        put("content", old.text)
                                                    }
                                                )
                                            }

                                        val result =
                                            ApiClient.sendSupportMessage(
                                                question,
                                                history
                                            )

                                        val reply = result.optString("reply", "").trim()

                                        if (result.optBoolean("success") && reply.isNotBlank()) {
                                            messages.add(
                                                ChatMessage(reply, false)
                                            )
                                        } else {
                                            error = result.optString("message").ifBlank {
                                                "The support service returned an empty reply. Please try again."
                                            }
                                        }
                                    } catch (e: Exception) {
                                        error = e.message
                                            ?: "Connection error."
                                    }

                                    sending = false
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Outlined.Send,
                            contentDescription = "Send",
                            tint = if (
                                input.isNotBlank() && !sending
                            ) Cyan else Muted
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://t.me/erenwebshopbot")
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Cyan
                    )
                ) {
                    Icon(
                        Icons.Outlined.SupportAgent,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Contact Admin")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Close", color = Cyan)
            }
        }
    )
}





package com.erenshop.gaming

import android.content.Intent
import android.content.ClipboardManager
import android.content.ClipData
import android.widget.Toast
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private val Background = Color(0xFF080D19)
private val Panel = Color(0xFF111B2D)
private val Cyan = Color(0xFF00E5FF)
private val Purple = Color(0xFF9B6DFF)
private val White = Color(0xFFEAF4FF)
private val Muted = Color(0xFF91A4BD)
private val Red = Color(0xFFFF5577)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.initialize(applicationContext)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = Panel,
                    primary = Cyan,
                    secondary = Purple,
                    onBackground = White,
                    onSurface = White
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

    var loading by remember { mutableStateOf(true) }
    var loggedIn by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Home") }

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
                val result = ApiClient.authStatus()

                loggedIn = result.optBoolean("logged_in", false)
                email = result.optString("email", "")
                publicId = result.optString("public_id", "")
                username = result.optString("account_name", "")
                    .ifBlank {
                        result.optString("username", "")
                    }

                photoUrl = result.optString("profile_photo_url")
                    .takeIf {
                        it.isNotBlank() && it != "null"
                    }
                    ?.let {
                        if (it.startsWith("http")) it
                        else "https://eren-shop.cc.cd$it"
                    }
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
                }
                if (loggedIn) {
                    try {
                        val notificationResult = ApiClient.getNotifications()
                        unreadCount = notificationResult.optInt("unread_count", 0)
                    } catch (_: Exception) { }
                }
            } catch (e: Exception) {
                message = e.message ?: "Connection error."
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshSession()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = Cyan,
                    modifier = Modifier.size(27.dp)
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
                        "Home" -> HomeScreen(username, balanceMmk, balanceUsdt) { selectedTab = "Catalog" }

                        "Catalog" -> CatalogScreen(onOrderPlaced = { orderMessage -> message = orderMessage; refreshSession() })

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

                        else -> HomeScreen(username, balanceMmk, balanceUsdt) { selectedTab = "Catalog" }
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
}


@Composable
private fun AuthScreen(
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit
) {
    var isLogin by remember { mutableStateOf(true) }
    var identity by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var privacyAccepted by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(false) }
    var showConsentWarning by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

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

        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = privacyAccepted,
                onCheckedChange = { privacyAccepted = it },
                modifier = Modifier.size(34.dp),
                colors = CheckboxDefaults.colors(
                    checkedColor = Cyan,
                    uncheckedColor = Muted,
                    checkmarkColor = Background
                )
            )
            Text("I agree to the Privacy Policy", color = Muted, fontSize = 11.sp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = termsAccepted,
                onCheckedChange = { termsAccepted = it },
                modifier = Modifier.size(34.dp),
                colors = CheckboxDefaults.colors(
                    checkedColor = Cyan,
                    uncheckedColor = Muted,
                    checkmarkColor = Background
                )
            )
            Text("I agree to the Terms & Conditions", color = Muted, fontSize = 11.sp)
        }

        if (error.isNotBlank()) {
            Text(error, color = Red, fontSize = 11.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(7.dp))
        Button(
            onClick = {
                error = ""
                if (!privacyAccepted || !termsAccepted) {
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
                privacyAccepted = false
                termsAccepted = false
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

        Spacer(Modifier.weight(1f, fill = true))
        ShopFooter()
        Spacer(Modifier.height(5.dp))
    }

    if (showConsentWarning) {
        AlertDialog(
            onDismissRequest = { showConsentWarning = false },
            title = { Text("Confirmation Required", color = White) },
            text = {
                Text(
                    "You have not accepted the Privacy Policy and Terms & Conditions. Do you want to continue anyway?",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConsentWarning = false
                    submitAuth()
                }) { Text("Confirm", color = Cyan) }
            },
            dismissButton = {
                TextButton(onClick = { showConsentWarning = false }) {
                    Text("Cancel", color = Muted)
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
    onOpenCatalog: () -> Unit
) {
    val shortcuts = listOf(
        Triple("Mobile Legends", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSw-cwvUjBxmrrGzIfxiNk-rQWB_1YLhMLs9SCsGwBXEw&s=10", "ml_global"),
        Triple("Magic Chess: Go Go", "https://gogogo.com/en-my/assets/images/games/1740389645_15ea692d7490ca264ca2.png", "mcgg_global"),
        Triple("PUBG Mobile", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQDfk0aq97IZZcCNhI_1H5eG_WlqnIaLpoDkxe-TjNmnA&s", "pubg_uc"),
        Triple("Blood Strike", "https://media.pocketgamer.com/artwork/na-36044-1723131768/blood-strike-keyvisual.jpg", "blood_strike"),
        Triple("Arena Breakout", "https://nyxgameawards.com/upload/entry/files/NGE101496/39321695183344.jpg", "arena_breakout"),
        Triple("Delta Force", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRVgLCYVFY3Eyvgi8Cp6UKnRp5BtTx-SR33wh6SZSMVcA&s=10", "delta_force")
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text("Welcome${if (username.isNotBlank()) ", $username" else ""}!", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Your gaming top-up destination.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
            BalanceCard("MMK WALLET", String.format("%,.0f Ks", balanceMmk), Modifier.weight(1f))
            BalanceCard("USDT WALLET", String.format("%.8f USDT", balanceUsdt), Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("POPULAR GAMES", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onOpenCatalog) { Text("VIEW ALL", color = Purple, fontSize = 10.sp) }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            gridItems(shortcuts) { item ->
                Surface(onClick = onOpenCatalog, color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        AsyncImage(model = item.second, contentDescription = item.first, modifier = Modifier.fillMaxWidth().height(105.dp), contentScale = ContentScale.Crop)
                        Text(item.first, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp))
                    }
                }
            }
        }
        ShopFooter()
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

private fun gameImage(key: String): String = when {
    key.startsWith("ml_") -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSw-cwvUjBxmrrGzIfxiNk-rQWB_1YLhMLs9SCsGwBXEw&s=10"
    key.startsWith("mcgg_") -> "https://gogogo.com/en-my/assets/images/games/1740389645_15ea692d7490ca264ca2.png"
    key.startsWith("pubg_") -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQDfk0aq97IZZcCNhI_1H5eG_WlqnIaLpoDkxe-TjNmnA&s"
    key == "blood_strike" -> "https://media.pocketgamer.com/artwork/na-36044-1723131768/blood-strike-keyvisual.jpg"
    key == "arena_breakout" -> "https://nyxgameawards.com/upload/entry/files/NGE101496/39321695183344.jpg"
    key == "delta_force" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRVgLCYVFY3Eyvgi8Cp6UKnRp5BtTx-SR33wh6SZSMVcA&s=10"
    key == "heartopia" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSwA8gFYUfRpVkLwD_lb-GrpUPz1MjE9p_MpMZ-x_lYPw&s=10"
    key == "racing_master" -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTLv1imog6RLczWqqArjzjJdPUVXCjR6jidtW1a_onlJQ&s"
    key.startsWith("telegram") -> "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS4m-sUzNrO3uCp3deTvjtqrhpUznBqFf8On9JKkVqtwQ&s=10"
    else -> ""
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

@Composable
private fun CatalogScreen(onOrderPlaced: (String) -> Unit) {
    val scope = rememberCoroutineScope()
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

    fun loadGames() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.catalogGames()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not load catalog."))
                val arr = result.optJSONArray("games") ?: JSONArray()
                val raw = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                // The legacy "telegram" key aliases Premium; keep the dedicated Premium and Stars entries.
                val visibleBackendGames = raw.filterNot { it.optString("key") == "telegram" }
                    .distinctBy { it.optString("key") }.toMutableList()
                // The backend catalog endpoint intentionally omits gift-card games; this key is present in its GAME_CATALOG.
                if (visibleBackendGames.none { it.optString("key") == "pubg_giftcard" }) {
                    visibleBackendGames.add(JSONObject().put("key", "pubg_giftcard").put("name", "PUBG Mobile Gift Card"))
                }
                games = visibleBackendGames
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
            loading = true; error = ""; products = emptyList()
            try {
                val result = ApiClient.catalogProducts(game.optString("key"))
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not load products."))
                gameConfig = result.optJSONObject("game")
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

    val groups = remember(games) {
        val ml = games.filter { it.optString("key").startsWith("ml_") }
        val mcgg = games.filter { it.optString("key").startsWith("mcgg_") }
        buildList {
            if (ml.isNotEmpty()) add(CatalogGameGroup("ml", "Mobile Legends", ml, gameImage("ml_global")))
            if (mcgg.isNotEmpty()) add(CatalogGameGroup("mcgg", "Magic Chess: Go Go", mcgg, gameImage("mcgg_global")))
            games.filterNot { it.optString("key").startsWith("ml_") || it.optString("key").startsWith("mcgg_") }
                .forEach { game -> add(CatalogGameGroup(game.optString("key"), game.optString("name", "Game"), listOf(game), gameImage(game.optString("key")))) }
        }
    }
    val visibleGroups = groups.filter { group ->
        val keys = group.games.map { it.optString("key") }
        when (selectedCategory) {
            "DIGITAL" -> keys.any { it in setOf("capcut", "telegram_premium", "telegram_stars", "gemini") }
            "GIFT CARD" -> keys.any { it in setOf("binance_giftcard", "pubg_giftcard") }
            else -> keys.none { it in setOf("capcut", "telegram_premium", "telegram_stars", "gemini", "binance_giftcard", "pubg_giftcard") }
        }
    }
    val selectedRegionGroup = groups.firstOrNull { it.id == regionParent }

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
                        Surface(onClick = { selectedGame = region; regionParent = null; loadProducts(region) }, color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Public, contentDescription = null, tint = Cyan)
                                Spacer(Modifier.width(8.dp))
                                Text(regionLabel(region.optString("key")), color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    gridItems(products, key = { it.optString("code") }) { product ->
                        val stock = product.opt("stock")
                        val image = product.optString("image_url", "")
                        Surface(onClick = { selectedProduct = product }, color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column {
                                if (image.isNotBlank() && image != "null") AsyncImage(model = image, contentDescription = product.optString("name"), modifier = Modifier.fillMaxWidth().height(94.dp), contentScale = ContentScale.Crop)
                                else Box(Modifier.fillMaxWidth().height(94.dp).background(Color(0xFF1B2A40)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = Cyan, modifier = Modifier.size(30.dp)) }
                                Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(product.optString("name", "Product"), color = White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { selectedGame?.let { toggleFavorite(it, product) } }, modifier = Modifier.size(30.dp)) {
                                        Icon(if ((selectedGame?.optString("key") + "|" + product.optString("code")) in favoriteCodes) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorite", tint = Purple, modifier = Modifier.size(17.dp))
                                    }
                                }
                                Text("${product.optString("price", "0")} Ks", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                if (stock != null && stock != JSONObject.NULL && stock.toString() != "null") Text(if (stock.toString() == "0") "Out of stock" else "Stock: $stock", color = if (stock.toString() == "0") Red else Muted, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                Text("REVIEW & BUY", color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp))
                            }
                        }
                    }
                    if (!loading && products.isEmpty() && error.isBlank()) item { EmptyState("No products available for this game.") }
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
                if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(enabled = !submitting && !outOfStock, onClick = {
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
    val scope = rememberCoroutineScope()
    fun refresh() {
        scope.launch {
            loading = true; error = ""
            try {
                val result = ApiClient.profile()
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Unable to load account data."))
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
            if (mode == "wallet") TextButton(onClick = { showDeposit = true }) { Icon(Icons.Outlined.Add, contentDescription = null, tint = Cyan); Text("DEPOSIT", color = Cyan, fontSize = 10.sp) }
            IconButton(onClick = { refresh() }) { Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = Muted) }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan, trackColor = Panel)
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        if (data != null && mode == "wallet") {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                BalanceCard("MMK WALLET", String.format("%,.0f Ks", mmk), Modifier.weight(1f))
                BalanceCard("USDT WALLET", String.format("%.8f USDT", usdt), Modifier.weight(1f))
            }
            Spacer(Modifier.height(15.dp))
            Text("DEPOSIT HISTORY", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            val deposits = data?.optJSONArray("deposits") ?: JSONArray()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items((0 until deposits.length()).mapNotNull { deposits.optJSONObject(it) }) { item ->
                    DepositHistoryCard(item, onUpdated = { refresh() })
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
    if (showDeposit) DepositDialog(onClose = { showDeposit = false }, onSubmitted = { refresh() })
}

@Composable
private fun DepositHistoryCard(item: JSONObject, onUpdated: () -> Unit) {
    val scope = rememberCoroutineScope()
    var txid by remember(item.optInt("id")) { mutableStateOf(item.optString("txid", "")) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val isUsdt = item.optString("currency").equals("USDT", true)
    val canSubmitTxid = isUsdt && item.optString("status") in listOf("Pending", "Expired")
    val displayStatus = when (item.optString("status").lowercase()) {
        "approved", "confirmed", "success" -> "Confirmed"
        "rejected", "failed" -> "Failed"
        else -> item.optString("status")
    }
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(item.optString("public_id", item.optString("method", "Deposit")), color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(displayStatus.uppercase(), color = if (displayStatus == "Confirmed") Cyan else Muted, fontSize = 9.sp)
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
                                val fullUrl = if (
                                    returnedUrl.startsWith("http")
                                ) returnedUrl
                                else "https://eren-shop.cc.cd$returnedUrl"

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
    var language by remember { mutableStateOf("en") }
    var orders by remember { mutableStateOf(true) }
    var deposits by remember { mutableStateOf(true) }
    var promotions by remember { mutableStateOf(true) }
    fun save() {
        scope.launch {
            saving = true; error = ""
            try {
                val result = ApiClient.savePreferences(language, "eren", orders, deposits, promotions)
                if (!result.optBoolean("success")) throw Exception(result.optString("message", "Could not save settings."))
            } catch (e: Exception) { error = e.message ?: "Settings could not be saved." }
            saving = false
        }
    }
    LaunchedEffect(Unit) {
        try {
            val result = ApiClient.getPreferences()
            val pref = result.optJSONObject("preferences")
            if (result.optBoolean("success") && pref != null) {
                language = if (pref.optString("language") == "ja") "ja" else "en"
                orders = pref.optBoolean("notify_orders", true)
                deposits = pref.optBoolean("notify_deposits", true)
                promotions = pref.optBoolean("notify_promotions", true)
            }
        } catch (e: Exception) { error = e.message ?: "Unable to load settings." }
        loading = false
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Cyan) }
            Text("SETTINGS", color = Cyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Text("LANGUAGE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        listOf("en" to "English", "ja" to "日本語 (Japanese)").forEach { (code, label) ->
            Surface(onClick = { language = code; save() }, color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp)) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = White, modifier = Modifier.weight(1f))
                    RadioButton(selected = language == code, onClick = { language = code; save() }, colors = RadioButtonDefaults.colors(selectedColor = Cyan))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("APPEARANCE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Surface(color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = Cyan)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Dark Neon Cyan / Purple", color = White, fontWeight = FontWeight.SemiBold)
                    Text("The app uses its dark gaming theme.", color = Muted, fontSize = 10.sp)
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
        Text("Remote push notifications require a separate backend push service. This screen controls notifications stored by the website.", color = Muted, fontSize = 10.sp)
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 11.sp)
        if (loading || saving) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Cyan)
        Spacer(Modifier.height(18.dp)); ShopFooter()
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
        try { paymentInfo = ApiClient.paymentInfo() } catch (e: Exception) { error = e.message ?: "Could not load payment details." }
        loading = false
    }
    val methods = paymentInfo?.optJSONObject("methods")
    val usdt = paymentInfo?.optJSONObject("usdt")
    val isUsdt = method == "USDT (BEP-20)"
    val selectedMethod = methods?.optJSONObject(method)
    AlertDialog(onDismissRequest = { if (!saving) onClose() }, containerColor = Panel,
        title = { Text("WALLET DEPOSIT", color = Cyan, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 490.dp).verticalScroll(rememberScrollState())) {
                if (loading) CircularProgressIndicator(color = Cyan)
                Text("Payment Method", color = Muted, fontSize = 11.sp)
                val choices = listOf("KPay", "UAB Pay", "AYA Pay", "USDT (BEP-20)")
                choices.forEach { choice ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = method == choice, onClick = { method = choice; error = "" }, colors = RadioButtonDefaults.colors(selectedColor = Cyan))
                        Text(choice, color = White, fontSize = 12.sp)
                    }
                }
                if (!isUsdt && selectedMethod != null) {
                    Text("Account: ${selectedMethod.optString("account")}", color = White, fontSize = 12.sp)
                    Text("Account Name: ${selectedMethod.optString("name")}", color = Muted, fontSize = 11.sp)
                    val qr = selectedMethod.optString("qr_url")
                    if (qr.isNotBlank()) AsyncImage(model = "https://eren-shop.cc.cd$qr", contentDescription = "Payment QR", modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Fit)
                    Text("Minimum deposit: 27,000 Ks", color = Cyan, fontSize = 11.sp)
                } else if (isUsdt && usdt != null) {
                    Text("Network: ${usdt.optString("network")}", color = White, fontSize = 11.sp)
                    Text("Wallet: ${usdt.optString("address")}", color = Cyan, fontSize = 10.sp)
                    val qr = usdt.optString("qr_url")
                    if (qr.isNotBlank()) AsyncImage(model = "https://eren-shop.cc.cd$qr", contentDescription = "USDT QR", modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Fit)
                    Text("Minimum: ${usdt.optString("minimum")} USDT · Network fee: ${usdt.optString("network_fee")} USDT", color = Muted, fontSize = 10.sp)
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text(if (isUsdt) "Amount (USDT)" else "Amount (MMK)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (!isUsdt) {
                    OutlinedButton(onClick = { screenshotPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.AttachFile, contentDescription = null); Spacer(Modifier.width(6.dp)); Text(if (screenshotUri == null) "Choose Payment Screenshot" else "Screenshot Selected") }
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
            TextButton(enabled = !saving && amount.toDoubleOrNull() != null && amount.toDouble() > 0, onClick = {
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
            }) { Text(if (saving) "PLEASE WAIT..." else if (isUsdt && usdtDepositId > 0) "SUBMIT TXID" else "CONTINUE", color = Cyan) }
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

    data class ChatMessage(
        val text: String,
        val fromUser: Boolean
    )

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                "Hello! Welcome to Eren's Web Support. How can I help you?",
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
                                Color(0xFF35D07F),
                                CircleShape
                            )
                    )

                    Spacer(Modifier.width(9.dp))

                    Text(
                        "Eren's Web Support",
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

                                        val reply = result.optString(
                                            "reply",
                                            result.optString(
                                                "response",
                                                result.optString(
                                                    "message",
                                                    ""
                                                )
                                            )
                                        )

                                        if (
                                            result.optBoolean("success") &&
                                            reply.isNotBlank()
                                        ) {
                                            messages.add(
                                                ChatMessage(reply, false)
                                            )
                                        } else {
                                            error = reply.ifBlank {
                                                "Unable to get a reply. Please try again."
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




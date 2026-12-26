
package com.erenshop.gaming

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    var loading by remember { mutableStateOf(true) }
    var loggedIn by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Home") }

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf<String?>(null) }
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

                if (!loggedIn) {
                    selectedTab = "Home"
                    username = ""
                    email = ""
                    photoUrl = null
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
                    Icon(
                        Icons.Outlined.VerifiedUser,
                        contentDescription = "Logged in",
                        tint = Cyan
                    )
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
                                    refreshSession()
                                } else {
                                    message = result.optString(
                                        "message",
                                        "Registration failed."
                                    )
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
                        "Home" -> HomeScreen(username)

                        "Catalog" -> CatalogScreen(onMessage = { message = it })
                        "History" -> HistoryScreen(onMessage = { message = it })
                        "Wallet" -> WalletScreen(onMessage = { message = it })

                        "Profile" -> ProfileScreen(
                            username = username,
                            email = email,
                            photoUrl = photoUrl,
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

                        else -> HomeScreen(username)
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
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(34.dp))

        Icon(
            Icons.Outlined.Shield,
            contentDescription = null,
            tint = Cyan,
            modifier = Modifier.size(58.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "WELCOME TO EREN'S",
            color = White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "GAMING SHOP",
            color = Cyan,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Game Top-up & Digital Services",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Panel,
                    RoundedCornerShape(12.dp)
                )
                .padding(5.dp)
        ) {
            listOf("Login", "Register").forEach { item ->
                val selected =
                    (item == "Login") == isLogin

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selected) Color(0xFF20344A)
                            else Color.Transparent,
                            RoundedCornerShape(9.dp)
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = {
                            isLogin = item == "Login"
                            error = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            item,
                            color = if (selected) Cyan else Muted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))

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

            Spacer(Modifier.height(13.dp))

            AuthInput(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                icon = Icons.Outlined.Email
            )
        }

        Spacer(Modifier.height(13.dp))

        AuthInput(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            icon = Icons.Outlined.Lock,
            password = true,
            visible = passwordVisible,
            onVisibilityChange = {
                passwordVisible = !passwordVisible
            }
        )

        if (!isLogin) {
            Spacer(Modifier.height(13.dp))

            AuthInput(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                icon = Icons.Outlined.Lock,
                password = true
            )
        }

        if (error.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                error,
                color = Red,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                error = ""

                if (isLogin) {
                    if (identity.isBlank() || password.isBlank()) {
                        error = "Please fill in all fields."
                    } else {
                        onLogin(identity.trim(), password)
                    }
                } else {
                    when {
                        username.isBlank() ||
                            email.isBlank() ||
                            password.isBlank() ||
                            confirmPassword.isBlank() ->
                            error = "Please fill in all fields."

                        password != confirmPassword ->
                            error = "Passwords do not match."

                        password.length < 8 ->
                            error = "Password must be at least 8 characters."

                        else -> onRegister(
                            username.trim(),
                            email.trim(),
                            password
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cyan,
                contentColor = Background
            )
        ) {
            Text(
                if (isLogin) "LOGIN" else "CREATE ACCOUNT",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            if (isLogin)
                "Don't have an account? Register"
            else
                "Already have an account? Login",
            color = Muted,
            fontSize = 12.sp
        )

        TextButton(
            onClick = {
                isLogin = !isLogin
                error = ""
            }
        ) {
            Text(
                if (isLogin) "Create New Account"
                else "Back to Login",
                color = Cyan
            )
        }

        Spacer(Modifier.weight(1f))

        ShopFooter()

        Spacer(Modifier.height(16.dp))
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
                .padding(horizontal = 14.dp, vertical = 15.dp),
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
private fun HomeScreen(username: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            "Welcome${if (username.isNotBlank()) ", $username" else ""}!",
            color = White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(7.dp))

        Text(
            "Your gaming top-up destination.",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "POPULAR GAMES",
            color = Cyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                listOf(
                    "Mobile Legends",
                    "Magic Chess: Go Go",
                    "PUBG Mobile",
                    "Blood Strike",
                    "Arena Breakout",
                    "Delta Force"
                )
            ) { game ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Panel,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.SportsEsports,
                        contentDescription = null,
                        tint = Cyan,
                        modifier = Modifier.size(25.dp)
                    )

                    Spacer(Modifier.width(14.dp))

                    Text(
                        game,
                        color = White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.weight(1f))

                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = Muted
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                ShopFooter()
                Spacer(Modifier.height(16.dp))
            }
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


private data class CatalogGame(val key: String, val name: String)

private fun mobileLegendsRegion(key: String): String = when (key) {
    "ml_global" -> "Global"
    "ml_sgmy" -> "Singapore / Malaysia"
    "ml_ru" -> "Russia"
    "ml_br" -> "Brazil"
    "ml_exclusive" -> "Exclusive"
    "ml_id" -> "Indonesia"
    "ml_my" -> "Malaysia"
    "ml_sg" -> "Singapore"
    "ml_tr" -> "Turkey"
    "ml_us" -> "United States"
    else -> key.removePrefix("ml_").replace('_', ' ').replaceFirstChar { it.uppercase() }
}

@Composable
private fun BlinkingStatusDot(color: Color = Color(0xFF35D07F), size: androidx.compose.ui.unit.Dp = 8.dp) {
    val transition = rememberInfiniteTransition(label = "statusBlink")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "statusAlpha"
    )
    Box(Modifier.size(size).alpha(alpha).background(color, CircleShape))
}

@Composable
private fun CatalogScreen(onMessage: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var games by remember { mutableStateOf(listOf<CatalogGame>()) }
    var selectedGame by remember { mutableStateOf<CatalogGame?>(null) }
    var products by remember { mutableStateOf(listOf<JSONObject>()) }
    var selectedProduct by remember { mutableStateOf<JSONObject?>(null) }
    var gameInfo by remember { mutableStateOf(JSONObject()) }
    var loadingProducts by remember { mutableStateOf(false) }
    var working by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var quotePrice by remember { mutableStateOf<Double?>(null) }
    var quantityText by remember { mutableStateOf("1") }
    var amountUsdText by remember { mutableStateOf("") }
    var walletCurrency by remember { mutableStateOf("MMK") }
    var showConfirm by remember { mutableStateOf(false) }
    val fieldValues = remember { androidx.compose.runtime.mutableStateMapOf<String, String>() }

    fun loadProducts(game: CatalogGame) {
        selectedGame = game
        selectedProduct = null
        quotePrice = null
        quantityText = "1"
        amountUsdText = ""
        fieldValues.clear()
        loadingProducts = true
        note = ""
        scope.launch {
            try {
                val result = ApiClient.catalogProducts(game.key)
                if (!result.optBoolean("success")) throw IllegalStateException(result.optString("message", "Catalog unavailable."))
                val arr = result.optJSONArray("products") ?: org.json.JSONArray()
                val loaded = mutableListOf<JSONObject>()
                for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { loaded.add(it) }
                products = loaded
                gameInfo = result.optJSONObject("game") ?: JSONObject()
                if (loaded.isEmpty()) note = result.optString("message", "No products available for this region.")
            } catch (e: Exception) {
                products = emptyList()
                note = e.message ?: "Unable to load products."
            }
            loadingProducts = false
        }
    }

    LaunchedEffect(Unit) {
        try {
            val result = ApiClient.catalogGames()
            if (!result.optBoolean("success")) throw IllegalStateException(result.optString("message", "Unable to load games."))
            val arr = result.optJSONArray("games") ?: org.json.JSONArray()
            val loaded = mutableListOf<CatalogGame>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                loaded.add(CatalogGame(item.optString("key"), item.optString("name")))
            }
            games = loaded
        } catch (e: Exception) {
            note = e.message ?: "Unable to load catalog."
        }
        loading = false
    }

    val mlRegionKeys = setOf("ml_global", "ml_sgmy", "ml_ru", "ml_br", "ml_exclusive", "ml_id", "ml_my", "ml_sg", "ml_tr", "ml_us")
    val mlGames = games.filter { it.key in mlRegionKeys }
    val otherGames = games.filterNot { it.key in mlRegionKeys }
    val requiredFields = selectedProduct?.optJSONArray("required_fields") ?: org.json.JSONArray()
    val requiredFieldList = (0 until requiredFields.length()).mapNotNull { requiredFields.optJSONObject(it) }
    val playerField = requiredFieldList.firstOrNull { it.optString("key").lowercase() in listOf("player_id", "user_id", "uid") }
    val zoneField = requiredFieldList.firstOrNull { it.optString("key").lowercase() in listOf("server_id", "zone_id") }
    val hasCheckableId = playerField != null

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("GAME CATALOG", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (!loading) Row(verticalAlignment = Alignment.CenterVertically) {
                BlinkingStatusDot()
                Spacer(Modifier.width(6.dp))
                Text("LIVE", color = Muted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (loading) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Cyan) }
        } else if (selectedGame == null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                if (mlGames.isNotEmpty()) {
                    item {
                        Text("MOBILE LEGENDS", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.height(7.dp))
                        Surface(color = Panel, shape = RoundedCornerShape(11.dp), modifier = Modifier.fillMaxWidth().clickable { loadProducts(mlGames.first()) }) {
                            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.SportsEsports, null, tint = Cyan)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Mobile Legends", color = White, fontWeight = FontWeight.Bold)
                                    Text("Choose Global, Malaysia, Singapore and other regions", color = Muted, fontSize = 10.sp)
                                }
                                Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                            }
                        }
                    }
                }
                item { Text("OTHER GAMES & SERVICES", color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                items(otherGames) { game ->
                    Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().clickable { loadProducts(game) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.SportsEsports, null, tint = Cyan)
                            Spacer(Modifier.width(12.dp))
                            Text(game.name, color = White, modifier = Modifier.weight(1f), fontSize = 13.sp)
                            Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                        }
                    }
                }
                item { if (note.isNotBlank()) Text(note, color = Red, fontSize = 12.sp) }
                item { ShopFooter(); Spacer(Modifier.height(10.dp)) }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { selectedGame = null; selectedProduct = null; products = emptyList(); quotePrice = null }) { Text("‹ All Games", color = Cyan) }
                Spacer(Modifier.weight(1f))
                Text(selectedGame!!.name, color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            if (selectedGame!!.key.startsWith("ml_")) {
                Text("SELECT REGION", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(mlGames) { region ->
                        val active = region.key == selectedGame!!.key
                        Surface(color = if (active) Color(0xFF16445A) else Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.clickable { loadProducts(region) }) {
                            Row(Modifier.padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (active) { BlinkingStatusDot(size = 6.dp); Spacer(Modifier.width(6.dp)) }
                                Text(mobileLegendsRegion(region.key), color = if (active) Cyan else White, fontSize = 11.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
            }
            if (loadingProducts) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Cyan) }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    if (selectedProduct == null) {
                        items(products) { product ->
                            val stock = if (product.isNull("stock")) -1 else product.optInt("stock", -1)
                            Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().clickable {
                                selectedProduct = product; quotePrice = null; fieldValues.clear()
                                quantityText = product.optInt("min_qty", 1).coerceAtLeast(1).toString()
                                amountUsdText = product.optString("min_amount_usd", "")
                                val fs = product.optJSONArray("required_fields") ?: org.json.JSONArray()
                                for (i in 0 until fs.length()) fs.optJSONObject(i)?.let { f -> fieldValues[f.optString("key")] = "" }
                            }) {
                                Column(Modifier.padding(13.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val productImage = product.optString("image_url", "")
                                        if (productImage.isNotBlank() && productImage != "null") {
                                            AsyncImage(model = productImage, contentDescription = null, modifier = Modifier.size(42.dp).background(Color(0xFF0B1424), RoundedCornerShape(7.dp)), contentScale = ContentScale.Fit)
                                            Spacer(Modifier.width(10.dp))
                                        }
                                        Text(product.optString("name"), color = White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                        Icon(Icons.Outlined.ChevronRight, null, tint = Cyan)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${product.optString("price", "0")} Ks", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(Modifier.weight(1f))
                                        if (stock >= 0) {
                                            BlinkingStatusDot(if (stock > 0) Color(0xFF35D07F) else Red, 7.dp)
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (stock > 0) "Stock: $stock" else "Out of stock", color = if (stock > 0) Color(0xFF35D07F) else Red, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            TextButton(onClick = { selectedProduct = null; quotePrice = null; fieldValues.clear() }) { Text("‹ Products", color = Cyan) }
                            Text(selectedProduct!!.optString("name"), color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("PAY WITH", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(12.dp))
                                listOf("MMK", "USDT").forEach { currency ->
                                    FilterChip(selected = walletCurrency == currency, onClick = { walletCurrency = currency }, label = { Text(currency) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF16445A), selectedLabelColor = Cyan, labelColor = Muted))
                                    Spacer(Modifier.width(6.dp))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            if (selectedProduct!!.optString("kind") == "unit") {
                                OutlinedTextField(
                                    value = quantityText,
                                    onValueChange = { value -> quantityText = value.filter { it.isDigit() }.take(7) },
                                    label = { Text("Quantity (${selectedProduct!!.optString("unit", "units")})") },
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan, unfocusedBorderColor = Muted, cursorColor = Cyan)
                                )
                            }
                            if (selectedProduct!!.optString("kind") == "amount") {
                                OutlinedTextField(
                                    value = amountUsdText,
                                    onValueChange = { value -> amountUsdText = value.filter { it.isDigit() || it == '.' }.take(12) },
                                    label = { Text("Amount (USD)") },
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan, unfocusedBorderColor = Muted, cursorColor = Cyan)
                                )
                            }
                            requiredFieldList.forEach { field ->
                                val key = field.optString("key")
                                val label = field.optString("label", key.replace('_', ' ').replaceFirstChar { it.uppercase() })
                                OutlinedTextField(
                                    value = fieldValues[key] ?: "",
                                    onValueChange = { fieldValues[key] = it },
                                    label = { Text(label) },
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = White, unfocusedTextColor = White, focusedBorderColor = Cyan, unfocusedBorderColor = Muted, cursorColor = Cyan)
                                )
                            }
                            if (hasCheckableId) {
                                OutlinedButton(onClick = {
                                    val pid = fieldValues[playerField!!.optString("key")].orEmpty().trim()
                                    val zid = zoneField?.let { fieldValues[it.optString("key")].orEmpty().trim() }.orEmpty()
                                    if (pid.isBlank() || (zoneField != null && zid.isBlank())) { note = "Enter Player ID and Zone ID first." }
                                    else {
                                        working = true; note = "Checking Player ID with Arcadezy..."
                                        scope.launch {
                                            try {
                                                val result = ApiClient.checkPlayerId(gameInfo.optString("name", selectedGame!!.name), selectedGame!!.key, pid, zid)
                                                note = when (result.optString("status")) {
                                                    "valid" -> "✓ Verified: ${result.optString("player_name", "Player ID valid")}" 
                                                    "invalid" -> "✕ ${result.optString("message", "Invalid Player ID")}" 
                                                    "unsupported" -> "Verification unsupported by provider. This does not mean the ID is invalid."
                                                    else -> result.optString("message", "Verification unavailable. Please try again.")
                                                }
                                            } catch (e: Exception) { note = e.message ?: "ID check failed." }
                                            working = false
                                        }
                                    }
                                }, enabled = !working) { Text(if (working) "Checking..." else "Check ID", color = Cyan) }
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = {
                                val p = selectedProduct!!
                                val requiredMissing = requiredFieldList.any { f -> f.optBoolean("required", true) && fieldValues[f.optString("key")].orEmpty().isBlank() }
                                if (requiredMissing) { note = "Please complete all required fields."; return@Button }
                                val qty = if (p.optString("kind") == "unit") quantityText.toIntOrNull() else null
                                val amount = if (p.optString("kind") == "amount") amountUsdText else null
                                if (p.optString("kind") == "unit" && (qty == null || qty < p.optInt("min_qty", 1) || (p.optInt("max_qty", 0) > 0 && qty > p.optInt("max_qty")))) { note = "Enter a quantity within the allowed range."; return@Button }
                                if (p.optString("kind") == "amount" && amount.isNullOrBlank()) { note = "Enter the USD amount."; return@Button }
                                working = true; note = "Getting live price..."
                                scope.launch {
                                    try {
                                        val quote = ApiClient.catalogQuote(selectedGame!!.key, p.optString("code"), qty, amount)
                                        if (!quote.optBoolean("success")) throw IllegalStateException(quote.optString("message", "Unable to quote this product."))
                                        quotePrice = quote.optDouble("price_mmk", 0.0)
                                        note = "Live quote received. Confirm to place your order."
                                        showConfirm = true
                                    } catch (e: Exception) { note = e.message ?: "Quote failed." }
                                    working = false
                                }
                            }, enabled = !working, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Background)) { Text(if (working) "Please wait..." else "Review & Buy", fontWeight = FontWeight.Bold) }
                            quotePrice?.let { price ->
                                val shown = if (walletCurrency == "USDT") "$" + "%.8f".format(java.util.Locale.US, price / 5400.0) + " USDT" else "${price.toLong()} Ks"
                                Text("Live Price: $shown", color = Cyan, fontWeight = FontWeight.Bold)
                            }
                            if (note.isNotBlank()) Text(note, color = if (note.startsWith("✓") || note.contains("Verified")) Color(0xFF35D07F) else Muted, fontSize = 11.sp)
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                    if (selectedProduct == null && products.isEmpty()) item { Text(note.ifBlank { "No products available." }, color = Muted) }
                }
            }
        }
    }

    if (showConfirm && selectedGame != null && selectedProduct != null) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = Panel,
            title = { Text("Confirm Order", color = Cyan) },
            text = {
                val price = quotePrice ?: 0.0
                val shown = if (walletCurrency == "USDT") "$" + "%.8f".format(java.util.Locale.US, price / 5400.0) + " USDT" else "${price.toLong()} Ks"
                Text("${selectedProduct!!.optString("name")}\nPrice: $shown\nWallet: $walletCurrency\n\nThe server will revalidate the price and stock, charge your selected wallet and submit the order to Arcadezy. Continue?", color = White)
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    val p = selectedProduct!!
                    val payload = JSONObject().put("game_key", selectedGame!!.key).put("product_code", p.optString("code")).put("wallet_currency", "MMK")
                    val fulfillment = JSONObject()
                    fieldValues.forEach { (key, value) -> fulfillment.put(key, value.trim()) }
                    payload.put("fulfillment_data", fulfillment)
                    payload.put("wallet_currency", walletCurrency)
                    val player = fieldValues.entries.firstOrNull { it.key.lowercase() in listOf("player_id", "user_id", "uid") }?.value.orEmpty()
                    val zone = fieldValues.entries.firstOrNull { it.key.lowercase() in listOf("server_id", "zone_id") }?.value.orEmpty()
                    val user = fieldValues.entries.firstOrNull { it.key.lowercase() in listOf("username", "email", "login") }?.value.orEmpty()
                    if (player.isNotBlank()) payload.put("player_id", player)
                    if (zone.isNotBlank()) payload.put("server_id", zone)
                    if (user.isNotBlank()) payload.put("username", user)
                    if (p.optString("kind") == "unit") payload.put("quantity", quantityText.toIntOrNull() ?: p.optInt("min_qty", 1).coerceAtLeast(1))
                    if (p.optString("kind") == "amount") payload.put("amount_usd", amountUsdText)
                    working = true
                    scope.launch {
                        try {
                            val result = ApiClient.placeOrder(payload)
                            if (result.optBoolean("success")) {
                                onMessage("${result.optString("message", "Order submitted successfully.")}\nOrder ID: ${result.optString("public_order_id", "—")}\nStatus: ${result.optString("status", "Processing")}")
                                selectedProduct = null; quotePrice = null; fieldValues.clear()
                                val refreshed = ApiClient.catalogProducts(selectedGame!!.key)
                                val arr = refreshed.optJSONArray("products") ?: org.json.JSONArray()
                                products = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
                            } else onMessage(result.optString("message", "Order failed."))
                        } catch (e: Exception) { onMessage(e.message ?: "Order failed.") }
                        working = false
                    }
                }) { Text("Confirm & Pay", color = Cyan) }
            },
            dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancel", color = Muted) } }
        )
    }
}

@Composable
private fun HistoryScreen(onMessage: (String) -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var orders by remember { mutableStateOf(listOf<JSONObject>()) }
    var deposits by remember { mutableStateOf(listOf<JSONObject>()) }
    LaunchedEffect(Unit) {
        try {
            val data = ApiClient.profile()
            orders = data.optJSONArray("orders")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } } ?: emptyList()
            deposits = data.optJSONArray("deposits")?.let { a -> (0 until a.length()).mapNotNull { a.optJSONObject(it) } } ?: emptyList()
            if (!data.optBoolean("success")) onMessage(data.optString("message", "Unable to load account history."))
        } catch (e: Exception) { onMessage(e.message ?: "Unable to load history.") }
        loading = false
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp)); Text("ORDER & DEPOSIT HISTORY", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        if (loading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Cyan) }
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item { Text("ORDERS", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            items(orders) { order ->
                Surface(color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(order.optString("product") + " · " + order.optString("package"), color = White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("${order.optString("public_id")}  •  ${order.optString("status")}", color = Cyan, fontSize = 10.sp)
                        Text("${order.optString("amount")} Ks", color = Muted, fontSize = 11.sp)
                    }
                }
            }
            item { Spacer(Modifier.height(5.dp)); Text("DEPOSITS", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            items(deposits) { dep ->
                Surface(color = Panel, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(dep.optString("method") + " · " + dep.optString("amount") + " " + dep.optString("currency"), color = White, fontSize = 12.sp)
                        Text("${dep.optString("public_id")}  •  ${dep.optString("status")}", color = Cyan, fontSize = 10.sp)
                    }
                }
            }
            if (orders.isEmpty() && deposits.isEmpty()) item { Text("No history available yet.", color = Muted) }
        }
    }
}

@Composable
private fun WalletScreen(onMessage: (String) -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var mmk by remember { mutableStateOf("0") }
    var usdt by remember { mutableStateOf("0") }
    LaunchedEffect(Unit) {
        try {
            val data = ApiClient.profile()
            val profile = data.optJSONObject("profile") ?: JSONObject()
            mmk = profile.optString("wallet_balance", "0")
            usdt = profile.optString("usdt_wallet_balance", "0")
            if (!data.optBoolean("success")) onMessage(data.optString("message", "Unable to load wallet."))
        } catch (e: Exception) { onMessage(e.message ?: "Unable to load wallet.") }
        loading = false
    }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("MY WALLET", color = Cyan, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        if (loading) CircularProgressIndicator(color = Cyan)
        else {
            Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("MMK BALANCE", color = Muted, fontSize = 11.sp)
                    Text("${mmk.toDoubleOrNull()?.toLong() ?: mmk} Ks", color = Cyan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp)); HorizontalDivider(color = Color(0xFF25334A)); Spacer(Modifier.height(14.dp))
                    Text("USDT BALANCE", color = Muted, fontSize = 11.sp)
                    Text("${usdt.toDoubleOrNull()?.let { "%.8f".format(it) } ?: usdt} USDT", color = Purple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Deposit requests are available on the Eren's Shop website.", color = Muted, fontSize = 12.sp)
            TextButton(onClick = { onMessage("Please open https://eren-shop.cc.cd to make a deposit.") }) { Text("Open Website Deposit", color = Cyan) }
        }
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
    photoUrl: String?,
    onPhotoUploaded: (String?) -> Unit,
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
                        val tempFile = File(
                            context.cacheDir,
                            "profile_upload_${System.currentTimeMillis()}"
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

                                onPhotoUploaded(fullUrl)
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

            Text(
                email,
                color = Muted,
                fontSize = 12.sp
            )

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

        Spacer(Modifier.weight(1f))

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




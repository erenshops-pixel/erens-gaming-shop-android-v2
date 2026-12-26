
package com.erenshop.gaming

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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

                        else -> PlaceholderScreen(selectedTab)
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
            modifier = Modifier.size(48.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(Modifier.height(5.dp))
        Text("EREN'S GAMING SHOP", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Game Top-up & Digital Services", color = Muted, fontSize = 11.sp)

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(10.dp))
                .padding(4.dp)
        ) {
            listOf("Login", "Register").forEach { item ->
                val selected = (item == "Login") == isLogin
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selected) Color(0xFF20344A) else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = {
                            isLogin = item == "Login"
                            error = ""
                            privacyAccepted = false
                            termsAccepted = false
                            showConsentWarning = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        Text(item, color = if (selected) Cyan else Muted, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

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




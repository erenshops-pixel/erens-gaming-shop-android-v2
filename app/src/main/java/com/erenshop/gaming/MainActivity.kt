
package com.erenshop.gaming

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080B16)
private val SurfaceDark = Color(0xFF12182A)
private val NeonCyan = Color(0xFF00E5FF)
private val NeonPurple = Color(0xFF9C65FF)
private val TextWhite = Color(0xFFF4F7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ErenShopApp()
        }
    }
}

@Composable
fun ErenShopApp() {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        "Home",
        "Catalog",
        "History",
        "Wallet",
        "Profile"
    )

    val icons = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.GridView,
        Icons.Outlined.History,
        Icons.Outlined.AccountBalanceWallet,
        Icons.Outlined.Person
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NeonCyan,
            secondary = NeonPurple,
            background = Background,
            surface = SurfaceDark
        )
    ) {
        Scaffold(
            containerColor = Background,
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceDark,
                    contentColor = TextWhite
                ) {
                    tabs.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = icons[index],
                                    contentDescription = title
                                )
                            },
                            label = {
                                Text(title, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = Color(0xFF243348),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen()
                    1 -> PlaceholderScreen("Game Catalog")
                    2 -> PlaceholderScreen("Order History")
                    3 -> PlaceholderScreen("My Wallet")
                    4 -> PlaceholderScreen("My Profile")
                }
            }
        }
    }
}

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "EREN'S",
                    color = NeonCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Gaming Shop",
                    color = TextWhite,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    Icons.Outlined.AccountCircle,
                    contentDescription = "Profile",
                    tint = NeonCyan,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    SurfaceDark,
                    RoundedCornerShape(16.dp)
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "WELCOME TO",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Text(
                "Eren's Gaming Shop",
                color = TextWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Your trusted game top-up store.",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = Background
                )
            ) {
                Text(
                    "Explore Games",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            "Popular Games",
            color = TextWhite,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Game catalog will load from the official website API.",
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            title,
            color = NeonCyan,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

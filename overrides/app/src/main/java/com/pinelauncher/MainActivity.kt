
package com.pinelauncher

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.microsoft.identity.client.AuthenticationCallback
import com.microsoft.identity.client.IAccount
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.IPublicClientApplication
import com.microsoft.identity.client.ISingleAccountPublicClientApplication
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.SignInParameters
import com.microsoft.identity.client.exception.MsalException

private val PineGreen = Color(0xFF35A66B)
private val PineGold = Color(0xFFFFC83D)
private val DarkBackground = Color(0xFF101411)
private val DarkPanel = Color(0xFF1A211C)
private val MutedText = Color(0xFF9BA99F)

class MainActivity : ComponentActivity() {

    private var msalApp: ISingleAccountPublicClientApplication? = null

    private val accountName = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        initializeMicrosoft()

        setContent {
            PineTheme {
                PineApp(
                    accountName = accountName.value,
                    onLaunch = { launchMinecraft() },
                    onMicrosoftSignIn = { signInMicrosoft() },
                    onMicrosoftSignOut = { signOutMicrosoft() }
                )
            }
        }
    }

    private fun initializeMicrosoft() {
        PublicClientApplication.createSingleAccountPublicClientApplication(
            this,
            R.raw.auth_config,
            object : IPublicClientApplication.ISingleAccountApplicationCreatedListener {

                override fun onCreated(
                    application: ISingleAccountPublicClientApplication
                ) {
                    msalApp = application
                    loadMicrosoftAccount()
                }

                override fun onError(exception: MsalException) {
                    Toast.makeText(
                        this@MainActivity,
                        "Microsoft initialization failed: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    private fun loadMicrosoftAccount() {
        msalApp?.getCurrentAccountAsync(
            object : ISingleAccountPublicClientApplication.CurrentAccountCallback {

                override fun onAccountLoaded(activeAccount: IAccount?) {
                    accountName.value = activeAccount?.username
                }

                override fun onAccountChanged(
                    priorAccount: IAccount?,
                    currentAccount: IAccount?
                ) {
                    accountName.value = currentAccount?.username
                }

                override fun onError(exception: MsalException) {
                    accountName.value = null
                }
            }
        )
    }

    private fun signInMicrosoft() {
        val app = msalApp

        if (app == null) {
            Toast.makeText(
                this,
                "Microsoft is still loading. Try again.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (accountName.value != null) {
            Toast.makeText(
                this,
                "A Microsoft account is already connected.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val parameters = SignInParameters.builder()
            .withActivity(this)
            .withScopes(listOf("User.Read"))
            .withCallback(object : AuthenticationCallback {

                override fun onSuccess(
                    authenticationResult: IAuthenticationResult
                ) {
                    runOnUiThread {
                        accountName.value =
                            authenticationResult.account?.username

                        Toast.makeText(
                            this@MainActivity,
                            "Microsoft account connected!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onError(exception: MsalException) {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Sign-in failed: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onCancel() {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Sign-in cancelled.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })
            .build()

        app.signIn(parameters)
    }

    private fun signOutMicrosoft() {
        val app = msalApp

        if (app == null) return

        app.signOut(
            object : ISingleAccountPublicClientApplication.SignOutCallback {

                override fun onSignOut() {
                    runOnUiThread {
                        accountName.value = null

                        Toast.makeText(
                            this@MainActivity,
                            "Microsoft account disconnected.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onError(exception: MsalException) {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Sign-out failed: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        )
    }

    private fun launchMinecraft() {
        val intent = packageManager.getLaunchIntentForPackage(
            "com.mojang.minecraftpe"
        )

        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(
                this,
                "Minecraft Bedrock is not installed.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

@Composable
fun PineTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PineGreen,
            background = DarkBackground,
            surface = DarkPanel,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@Composable
fun PineappleIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val leaves = Path().apply {
            moveTo(w * 0.5f, h * 0.38f)
            lineTo(w * 0.18f, h * 0.04f)
            lineTo(w * 0.40f, h * 0.32f)
            lineTo(w * 0.35f, h * 0.02f)
            lineTo(w * 0.53f, h * 0.30f)
            lineTo(w * 0.68f, h * 0.02f)
            lineTo(w * 0.62f, h * 0.34f)
            lineTo(w * 0.88f, h * 0.12f)
            lineTo(w * 0.68f, h * 0.42f)
            close()
        }

        drawPath(leaves, PineGreen)

        drawOval(
            color = PineGold,
            topLeft = Offset(w * 0.22f, h * 0.32f),
            size = Size(w * 0.56f, h * 0.62f)
        )

        val lineColor = Color(0xFFB88920)

        for (i in 0..3) {
            val y = h * (0.48f + i * 0.12f)
            drawLine(
                lineColor,
                Offset(w * 0.32f, y),
                Offset(w * 0.68f, y),
                strokeWidth = 2.dp.toPx()
            )
        }

        drawLine(
            lineColor,
            Offset(w * 0.40f, h * 0.40f),
            Offset(w * 0.60f, h * 0.86f),
            strokeWidth = 2.dp.toPx()
        )

        drawLine(
            lineColor,
            Offset(w * 0.60f, h * 0.40f),
            Offset(w * 0.40f, h * 0.86f),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
fun PineApp(
    accountName: String?,
    onLaunch: () -> Unit,
    onMicrosoftSignIn: () -> Unit,
    onMicrosoftSignOut: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Home") }
    var showSettings by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    var darkTheme by remember { mutableStateOf(true) }

    val background = if (darkTheme) DarkBackground else Color(0xFFF3F5F3)
    val panel = if (darkTheme) DarkPanel else Color.White
    val foreground = if (darkTheme) Color.White else Color(0xFF172019)
    val secondary = if (darkTheme) MutedText else Color(0xFF68756C)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PineappleIcon(Modifier.size(42.dp))

                        Spacer(Modifier.width(10.dp))

                        Column {
                            Text(
                                "PINE LAUNCHER",
                                color = foreground,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black
                            )

                            Text(
                                "BEDROCK EDITION",
                                color = secondary,
                                fontSize = 9.sp,
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(30.dp))

                    Text(
                        "WELCOME BACK",
                        color = secondary,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Your world.",
                        color = foreground,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "Your rules.",
                        color = PineGreen,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(Modifier.height(20.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(panel, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                "GAME",
                                color = secondary,
                                fontSize = 10.sp,
                                letterSpacing = 2.sp
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "Minecraft Bedrock",
                                color = foreground,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Ready to play",
                                color = PineGreen,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(panel, RoundedCornerShape(16.dp))
                            .clickable {
                                showAccount = true
                                selectedTab = "Accounts"
                            }
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = PineGreen
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    "MICROSOFT ACCOUNT",
                                    color = secondary,
                                    fontSize = 9.sp
                                )

                                Text(
                                    accountName ?: "Add your account",
                                    color = foreground,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                if (accountName != null) "CONNECTED" else "ADD  +",
                                color = PineGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .background(
                                PineGreen.copy(alpha = 0.10f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        PineappleIcon(Modifier.size(105.dp))
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "MINECRAFT",
                        color = foreground,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )

                    Text(
                        "BEDROCK EDITION",
                        color = secondary,
                        fontSize = 11.sp,
                        letterSpacing = 3.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = onLaunch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PineGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            "▶   PLAY NOW",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Launch Minecraft Bedrock",
                        color = secondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .background(panel, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomItem(
                    title = "Home",
                    selected = selectedTab == "Home",
                    icon = {
                        Icon(Icons.Default.Home, contentDescription = null)
                    },
                    onClick = {
                        selectedTab = "Home"
                        showSettings = false
                        showAccount = false
                    }
                )

                BottomItem(
                    title = "Accounts",
                    selected = selectedTab == "Accounts",
                    icon = {
                        Icon(Icons.Default.Person, contentDescription = null)
                    },
                    onClick = {
                        selectedTab = "Accounts"
                        showAccount = true
                        showSettings = false
                    }
                )

                BottomItem(
                    title = "Settings",
                    selected = selectedTab == "Settings",
                    icon = {
                        Icon(Icons.Default.Settings, contentDescription = null)
                    },
                    onClick = {
                        selectedTab = "Settings"
                        showSettings = true
                        showAccount = false
                    }
                )
            }
        }
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = {
                showSettings = false
                selectedTab = "Home"
            },
            title = { Text("Settings") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Dark theme",
                            modifier = Modifier.weight(1f)
                        )

                        Switch(
                            checked = darkTheme,
                            onCheckedChange = { darkTheme = it }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text("Pine Launcher 0.1.0")
                    Text("Developer: saidgizamov-art")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSettings = false
                    selectedTab = "Home"
                }) {
                    Text("DONE")
                }
            }
        )
    }

    if (showAccount) {
        AlertDialog(
            onDismissRequest = {
                showAccount = false
                selectedTab = "Home"
            },
            title = { Text("Microsoft Account") },
            text = {
                Text(
                    if (accountName != null) {
                        "Connected account:\n$accountName"
                    } else {
                        "Connect your Microsoft account to continue."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showAccount = false

                    if (accountName != null) {
                        onMicrosoftSignOut()
                    } else {
                        onMicrosoftSignIn()
                    }
                }) {
                    Text(
                        if (accountName != null) "SIGN OUT" else "SIGN IN"
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAccount = false
                    selectedTab = "Home"
                }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
fun BottomItem(
    title: String,
    selected: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val tint = if (selected) PineGreen else MutedText

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides tint
        ) {
            icon()
        }

        Spacer(Modifier.width(7.dp))

        Text(
            title,
            color = tint,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

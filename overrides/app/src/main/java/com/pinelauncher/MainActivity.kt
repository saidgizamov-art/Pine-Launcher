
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF35A66B)
private val Gold = Color(0xFFFFC83D)

data class Account(val id: Long, val label: String, val email: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        setContent {
            PineApp(
                onLaunch = { launchMinecraft() },
                onMicrosoftSignIn = { showSignInNotice() }
            )
        }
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

    private fun showSignInNotice() {
        Toast.makeText(
            this,
            "Microsoft sign-in is not connected yet.",
            Toast.LENGTH_LONG
        ).show()
    }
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

        drawPath(leaves, Green)

        drawOval(
            color = Gold,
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
    onLaunch: () -> Unit,
    onMicrosoftSignIn: () -> Unit
) {
    var darkTheme by remember { mutableStateOf(true) }
    var showSettings by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }

    val accounts = remember {
        mutableStateListOf(
            Account(1, "Main Profile", "Add a Microsoft account")
        )
    }

    var selected by remember { mutableLongStateOf(1L) }

    val background = if (darkTheme) Color.Black else Color.White
    val foreground = if (darkTheme) Color.White else Color.Black
    val panel = if (darkTheme) Color(0xFF171717) else Color(0xFFF0F0F0)
    val secondary = if (darkTheme) Color(0xFFAAAAAA) else Color(0xFF666666)

    MaterialTheme(
        colorScheme = if (darkTheme) darkColorScheme(
            primary = Green,
            background = Color.Black,
            surface = Color(0xFF171717)
        ) else lightColorScheme(
            primary = Green,
            background = Color.White,
            surface = Color(0xFFF0F0F0)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = background
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PineappleIcon(Modifier.size(48.dp))

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                "PINE LAUNCHER",
                                color = foreground,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "MINECRAFT BEDROCK",
                                color = secondary,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(Modifier.weight(1f))

                        IconButton(onClick = { showSettings = true }) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = foreground
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Text(
                        "YOUR WORLD.",
                        color = foreground,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        "YOUR RULES.",
                        color = Green,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(20.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "MY ACCOUNTS",
                            color = foreground,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(onClick = { showAdd = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("ADD ACCOUNT")
                        }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts, key = { it.id }) { account ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (account.id == selected)
                                            Green.copy(alpha = 0.18f)
                                        else panel,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selected = account.id }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(34.dp)
                                        .background(
                                            Green.copy(alpha = 0.2f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PineappleIcon(Modifier.size(25.dp))
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(Modifier.weight(1f)) {
                                    Text(
                                        account.label,
                                        color = foreground,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        account.email,
                                        color = secondary,
                                        fontSize = 11.sp
                                    )
                                }

                                if (account.id == selected) {
                                    Text(
                                        "SELECTED",
                                        color = Green,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PineappleIcon(Modifier.size(100.dp))

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "MINECRAFT",
                        color = foreground,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "BEDROCK EDITION",
                        color = secondary,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(28.dp))

                    Button(
                        onClick = onLaunch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            "PLAY",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Launch installed Minecraft Bedrock",
                        color = secondary,
                        fontSize = 10.sp
                    )

                    Spacer(Modifier.height(28.dp))

                    Text(
                        "PINE LAUNCHER • VERSION 0.1.0",
                        color = secondary,
                        fontSize = 9.sp
                    )
                }
            }
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { Text("Settings") },
                text = {
                    Column {
                        Text("Appearance")
                        Spacer(Modifier.height(12.dp))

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

                        Text(
                            if (darkTheme)
                                "Black background and white text"
                            else
                                "White background and black text",
                            color = secondary,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(16.dp))
                        Text("Pine Launcher 0.1.0")
                        Text("Developer: saidgizamov-art")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSettings = false }) {
                        Text("DONE")
                    }
                }
            )
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Microsoft Account") },
                text = {
                    Text(
                        "Microsoft sign-in is currently under development."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showAdd = false
                            onMicrosoftSignIn()
                        }
                    ) {
                        Text("CONTINUE")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAdd = false }) {
                        Text("CANCEL")
                    }
                }
            )
        }
    }
}

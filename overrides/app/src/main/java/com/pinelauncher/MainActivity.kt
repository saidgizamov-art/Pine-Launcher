
package com.pinelauncher

import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.microsoft.identity.client.AcquireTokenParameters
import com.microsoft.identity.client.AuthenticationCallback
import com.microsoft.identity.client.IAccount
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.IMultipleAccountPublicClientApplication
import com.microsoft.identity.client.IPublicClientApplication
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.exception.MsalException

private val Leaf = Color(0xFF3FA66B)
private val PineGold = Color(0xFFFFC83D)
private val Ink = Color(0xFF11170F)
private val CardDark = Color(0xFF20291E)

private enum class Page(val title: String) {
    HOME("Главная"),
    INSTANCES("Экземпляры"),
    ACCOUNTS("Microsoft-аккаунты"),
    NEWS("Новости"),
    SETTINGS("Настройки"),
    ABOUT("О приложении")
}

class MainActivity : ComponentActivity() {

    private var microsoftApp by
        mutableStateOf<IMultipleAccountPublicClientApplication?>(null)

    private var microsoftInitError by
        mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        PublicClientApplication.createMultipleAccountPublicClientApplication(
            applicationContext,
            R.raw.auth_config,
            object : IPublicClientApplication
                .IMultipleAccountApplicationCreatedListener {

                override fun onCreated(
                    application: IMultipleAccountPublicClientApplication
                ) {
                    microsoftApp = application
                }

                override fun onError(exception: MsalException) {
                    microsoftInitError =
                        exception.message ?: "Ошибка подключения Microsoft"
                }
            }
        )

        setContent {
            PineApp(
                microsoftApp = microsoftApp,
                microsoftInitError = microsoftInitError,
                activity = this,
                onLaunch = {
                    val intent = packageManager
                        .getLaunchIntentForPackage("com.mojang.minecraftpe")

                    if (intent != null) {
                        startActivity(intent)
                    } else {
                        Toast.makeText(
                            this,
                            "Minecraft Bedrock не установлен",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            )
        }
    }
}

@Composable
private fun PineApp(
    microsoftApp: IMultipleAccountPublicClientApplication?,
    microsoftInitError: String?,
    activity: ComponentActivity,
    onLaunch: () -> Unit
) {
    var page by remember { mutableStateOf(Page.HOME) }
    var dark by remember { mutableStateOf(true) }

    val bg = if (dark) Ink else Color(0xFFFFFBEA)
    val fg = if (dark) Color(0xFFF7F5E9) else Color(0xFF202719)
    val panel = if (dark) CardDark else Color(0xFFFFF1C4)
    val muted = if (dark) Color(0xFFB8C2AD) else Color(0xFF68745D)

    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = Leaf,
                secondary = PineGold,
                background = bg,
                surface = panel
            )
        } else {
            lightColorScheme(
                primary = Leaf,
                secondary = PineGold,
                background = bg,
                surface = panel
            )
        }
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .background(bg)
                .padding(18.dp)
        ) {
            Column(
                Modifier
                    .width(205.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(panel)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(5.dp)
                ) {
                    PineMark(38)
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text(
                            "PINE",
                            color = fg,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        )
                        Text(
                            "LAUNCHER",
                            color = PineGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Page.values().forEach { item ->
                    val selected = page == item

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) Leaf.copy(alpha = .22f)
                                else Color.Transparent
                            )
                            .clickable { page = item }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            when (item) {
                                Page.HOME -> Icons.Default.Home
                                Page.INSTANCES -> Icons.Default.Folder
                                Page.ACCOUNTS -> Icons.Default.AccountCircle
                                Page.NEWS -> Icons.Default.Newspaper
                                Page.SETTINGS -> Icons.Default.Settings
                                Page.ABOUT -> Icons.Default.Info
                            },
                            contentDescription = null,
                            tint = if (selected) PineGold else muted,
                            modifier = Modifier.size(19.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            item.title,
                            color = if (selected) fg else muted,
                            fontWeight = if (selected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            },
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    "PINE LAUNCHER • 0.3.0",
                    color = muted,
                    fontSize = 9.sp
                )

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Leaf.copy(alpha = .14f))
                        .clickable { page = Page.ABOUT }
                        .padding(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Leaf),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "T",
                            color = Color.White,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Column {
                        Text(
                            "TheBigNose",
                            color = fg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text(
                            "Автор приложения",
                            color = muted,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(Modifier.width(18.dp))

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text(
                    page.title.uppercase(),
                    color = fg,
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp
                )

                Text(
                    "ТВОЙ МИР. ТВОИ ПРАВИЛА.",
                    color = Leaf,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )

                Spacer(Modifier.height(16.dp))

                when (page) {
                    Page.HOME -> HomePage(fg, muted, panel, onLaunch)
                    Page.INSTANCES -> InstancesPage(fg, muted, panel)
                    Page.ACCOUNTS -> MicrosoftAccountsPage(
                        fg = fg,
                        muted = muted,
                        panel = panel,
                        activity = activity,
                        microsoftApp = microsoftApp,
                        initError = microsoftInitError
                    )
                    Page.NEWS -> NewsPage(fg, muted, panel)
                    Page.SETTINGS -> SettingsPage(
                        fg, muted, dark
                    ) { dark = it }
                    Page.ABOUT -> AboutPage(fg, muted, panel)
                }
            }
        }
    }
}

@Composable
private fun HomePage(
    fg: Color,
    muted: Color,
    panel: Color,
    onLaunch: () -> Unit
) {
    Row(
        Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Привет, игрок!",
                color = fg,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "Тропический старт для твоих приключений в Minecraft Bedrock.",
                color = muted,
                fontSize = 13.sp
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "БЫСТРЫЙ ЗАПУСК",
                        color = PineGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Minecraft Bedrock Edition",
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onLaunch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Leaf
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text("ИГРАТЬ", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Box(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(panel),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PineMark(116)
                Spacer(Modifier.height(12.dp))
                Text(
                    "PINE LAUNCHER",
                    color = fg,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    "Расти. Исследуй. Играй.",
                    color = muted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun InstancesPage(
    fg: Color,
    muted: Color,
    panel: Color
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Управляй игровыми профилями и установками.",
            color = muted,
            fontSize = 12.sp
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = panel),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PineMark(42)
                Spacer(Modifier.width(14.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "Minecraft Bedrock",
                        color = fg,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Установленный экземпляр • Android",
                        color = muted,
                        fontSize = 11.sp
                    )
                }

                Text(
                    "ОБНАРУЖЕНИЕ",
                    color = Leaf,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                )
            }
        }

        Text(
            "Пока отображается установленная версия Minecraft.",
            color = muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun MicrosoftAccountsPage(
    fg: Color,
    muted: Color,
    panel: Color,
    activity: ComponentActivity,
    microsoftApp: IMultipleAccountPublicClientApplication?,
    initError: String?
) {
    var accounts by remember {
        mutableStateOf<List<IAccount>>(emptyList())
    }

    var activeUsername by remember {
        mutableStateOf(
            activity.getPreferences(0)
                .getString("active_microsoft_username", null)
        )
    }

    var status by remember {
        mutableStateOf("Подключаем Microsoft…")
    }

    fun saveActive(username: String?) {
        activeUsername = username
        activity.getPreferences(0).edit()
            .putString("active_microsoft_username", username)
            .apply()
    }

    fun refreshAccounts() {
        val app = microsoftApp ?: return

        app.getAccounts(
            object : IPublicClientApplication.LoadAccountsCallback {
                override fun onTaskCompleted(result: List<IAccount>) {
                    accounts = result

                    if (
                        activeUsername == null ||
                        result.none { it.username == activeUsername }
                    ) {
                        saveActive(result.firstOrNull()?.username)
                    }

                    status = if (result.isEmpty()) {
                        "Аккаунты ещё не добавлены"
                    } else {
                        "Найдено аккаунтов: ${result.size}"
                    }
                }

                override fun onError(exception: MsalException) {
                    status = exception.message
                        ?: "Не удалось загрузить аккаунты"
                }
            }
        )
    }

    LaunchedEffect(microsoftApp) {
        if (microsoftApp != null) {
            refreshAccounts()
        } else {
            status = initError ?: "Инициализация Microsoft…"
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = panel),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Text(
                    "MICROSOFT ACCOUNT",
                    color = PineGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "Управление аккаунтами",
                    color = fg,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(status, color = muted, fontSize = 12.sp)

                if (initError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        initError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        val app = microsoftApp

                        if (app == null) {
                            status = initError
                                ?: "Microsoft SDK ещё загружается"
                        } else {
                            val parameters =
                                AcquireTokenParameters.Builder()
                                    .startAuthorizationFromActivity(activity)
                                    .withScopes(listOf("User.Read"))
                                    .withCallback(
                                        object : AuthenticationCallback {
                                            override fun onSuccess(
                                                authenticationResult: IAuthenticationResult
                                            ) {
                                                val username =
                                                    authenticationResult.account.username

                                                saveActive(username)

                                                status =
                                                    "Вход выполнен: ${username ?: "Microsoft account"}"

                                                refreshAccounts()
                                            }

                                            override fun onError(
                                                exception: MsalException
                                            ) {
                                                status = exception.message
                                                    ?: "Ошибка входа Microsoft"
                                            }

                                            override fun onCancel() {
                                                status = "Вход отменён"
                                            }
                                        }
                                    )
                                    .build()

                            app.acquireToken(parameters)
                        }
                    },
                    enabled = microsoftApp != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Leaf
                    )
                ) {
                    Icon(Icons.Default.Login, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "ДОБАВИТЬ MICROSOFT-АККАУНТ",
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = {
                        activity.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://signup.live.com/")
                            )
                        )
                    }
                ) {
                    Text(
                        "Создать аккаунт Microsoft",
                        color = PineGold
                    )
                }
            }
        }

        Text(
            "СОХРАНЁННЫЕ АККАУНТЫ",
            color = PineGold,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )

        if (accounts.isEmpty()) {
            Text(
                "Здесь появятся аккаунты после первого успешного входа.",
                color = muted,
                fontSize = 12.sp
            )
        }

        accounts.forEach { account ->
            val selected = account.username == activeUsername

            Card(
                colors = CardDefaults.cardColors(containerColor = panel),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = if (selected) Leaf else muted,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            account.username ?: "Microsoft account",
                            color = fg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        Text(
                            if (selected) "Выбран в Pine Launcher"
                            else "Сохранён в лаунчере",
                            color = muted,
                            fontSize = 10.sp
                        )
                    }

                    if (selected) {
                        Text(
                            "АКТИВЕН",
                            color = Leaf,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    } else {
                        TextButton(
                            onClick = {
                                saveActive(account.username)
                            }
                        ) {
                            Text("Выбрать")
                        }
                    }

                    IconButton(
                        onClick = {
                            microsoftApp?.removeAccount(
                                account,
                                object :
                                    IMultipleAccountPublicClientApplication.RemoveAccountCallback {

                                    override fun onRemoved() {
                                        if (activeUsername == account.username) {
                                            saveActive(null)
                                        }

                                        status = "Аккаунт удалён"
                                        refreshAccounts()
                                    }

                                    override fun onError(
                                        exception: MsalException
                                    ) {
                                        status = exception.message
                                            ?: "Не удалось удалить аккаунт"
                                    }
                                }
                            )
                        }
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Удалить аккаунт",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        Text(
            "Важно: выбор здесь сохраняет активный профиль в лаунчере. Переключение игрового профиля Minecraft потребует отдельной интеграции Xbox Live и Minecraft Services.",
            color = muted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun NewsPage(
    fg: Color,
    muted: Color,
    panel: Color
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = panel),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "НОВОСТИ PINE LAUNCHER",
                    color = PineGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Тропическое обновление интерфейса",
                    color = fg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Text(
                    "Добавлены управление Microsoft-аккаунтами и обновлённая навигация.",
                    color = muted,
                    fontSize = 12.sp
                )
            }
        }

        Text(
            "Лента новостей пока локальная.",
            color = muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SettingsPage(
    fg: Color,
    muted: Color,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (dark) CardDark else Color(0xFFFFF1C4)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Тёмная тема",
                        color = fg,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Переключение оформления приложения",
                        color = muted,
                        fontSize = 11.sp
                    )
                }

                Switch(
                    checked = dark,
                    onCheckedChange = onDarkChange
                )
            }

            HorizontalDivider(
                Modifier.padding(vertical = 12.dp),
                color = muted.copy(alpha = .25f)
            )

            Text(
                "Версия приложения: 0.3.0",
                color = fg,
                fontSize = 12.sp
            )

            Text(
                "Minecraft Bedrock запускается из уже установленного приложения.",
                color = muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AboutPage(
    fg: Color,
    muted: Color,
    panel: Color
) {
    val uriHandler = LocalUriHandler.current

    Row(
        Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            Modifier.weight(1.15f),
            colors = CardDefaults.cardColors(containerColor = panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(94.dp)
                        .clip(CircleShape)
                        .background(Leaf.copy(alpha = .22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "T",
                        color = PineGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 42.sp
                    )

                    AsyncImage(
                        model = "https://github.com/saidgizamov-art.png",
                        contentDescription = "Аватар автора",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    "АВТОР И РАЗРАБОТЧИК",
                    color = PineGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "TheBigNose",
                    color = fg,
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp
                )

                Text(
                    "@saidgizamov-art",
                    color = Leaf,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                Text(
                    "Создатель Pine Launcher",
                    color = muted,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        uriHandler.openUri(
                            "https://github.com/saidgizamov-art"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Leaf
                    )
                ) {
                    Icon(Icons.Default.Code, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("ОТКРЫТЬ GITHUB")
                }
            }
        }

        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PineMark(82)

            Text(
                "Pine Launcher",
                color = fg,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )

            Text(
                "Лаунчер-компаньон для Minecraft Bedrock на Android.",
                color = muted,
                fontSize = 12.sp
            )

            Text(
                "Создано с нуля в ананасовом стиле.",
                color = PineGold,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Text(
                "Спасибо, что используешь Pine Launcher!",
                color = muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun PineMark(size: Int) {
    Canvas(Modifier.size(size.dp)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * .5f

        val leaf = Path().apply {
            moveTo(cx, h * .38f)
            quadraticTo(w * .18f, h * .23f, w * .27f, h * .04f)
            quadraticTo(w * .48f, h * .08f, cx, h * .34f)
            quadraticTo(w * .55f, h * .02f, w * .78f, h * .04f)
            quadraticTo(w * .84f, h * .25f, cx, h * .38f)
            close()
        }

        drawPath(leaf, Leaf)

        drawOval(
            PineGold,
            topLeft = androidx.compose.ui.geometry.Offset(
                w * .22f, h * .28f
            ),
            size = androidx.compose.ui.geometry.Size(
                w * .56f, h * .66f
            )
        )

        val lineColor = Color(0xFF8C6A19)

        for (i in 0..3) {
            val y = h * (.43f + i * .12f)

            drawLine(
                lineColor,
                androidx.compose.ui.geometry.Offset(w * .30f, y),
                androidx.compose.ui.geometry.Offset(
                    w * .70f, y + h * .12f
                ),
                strokeWidth = (w * .018f).coerceAtLeast(1f)
            )

            drawLine(
                lineColor,
                androidx.compose.ui.geometry.Offset(w * .70f, y),
                androidx.compose.ui.geometry.Offset(
                    w * .30f, y + h * .12f
                ),
                strokeWidth = (w * .018f).coerceAtLeast(1f)
            )
        }

        drawOval(
            Leaf,
            topLeft = androidx.compose.ui.geometry.Offset(
                w * .22f, h * .28f
            ),
            size = androidx.compose.ui.geometry.Size(
                w * .56f, h * .66f
            ),
            style = Stroke(
                width = (w * .035f).coerceAtLeast(1.5f)
            )
        )
    }
}

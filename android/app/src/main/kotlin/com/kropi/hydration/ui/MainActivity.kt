package com.kropi.hydration.ui

import com.kropi.hydration.data.formatMl
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Snackbar
import androidx.compose.ui.res.stringResource
import com.kropi.hydration.R
import android.Manifest
import com.kropi.hydration.widget.updateAllWidgets
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kropi.hydration.data.HydrationRepository
import com.kropi.hydration.notifications.NotificationHelper
import com.kropi.hydration.notifications.NotificationScheduler
import kotlinx.coroutines.launch

// Host app. Mirrors the whole Lovable web plan under src/routes: a bottom-nav
// shell with the home dashboard, the widget size preview, history, and the
// content browser -- plus a Settings tab the web mockup didn't need (goal
// calculator, reminders), all sharing one HydrationRepository-backed state
// like the web's single useHydrationMock() instance.
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(com.kropi.hydration.AppLanguage.wrap(newBase))
        com.kropi.hydration.AppTheme.applyTo(this)
    }

    /** Zakładka z intentu przychodzącego, gdy aplikacja już działa (np. dotknięcie widgetu tygodniowego). */
    private var requestedTab by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        requestedTab = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)
    }

    override fun onStart() {
        super.onStart()
        started++
    }

    override fun onStop() {
        started--
        super.onStop()
    }

    companion object {
        /** Licznik, bo przy otwarciu drugiego ekranu Kropi nowy startuje, zanim poprzedni się zatrzyma. */
        @Volatile
        private var started = 0

        /** Kropi jest na ekranie, więc powiadomienie o nowej wersji poczeka. */
        val onScreen: Boolean get() = started > 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        showAppSplash()
        super.onCreate(savedInstanceState)
        com.kropi.hydration.AppLanguage.correctRestoredScreen(this)
        val repo = HydrationRepository(applicationContext)
        NotificationHelper.ensureChannel(applicationContext)
        NotificationScheduler.schedule(applicationContext)

        setContent {
            val notificationPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { /* no-op, reminders simply do not fire without the permission */ }

            fun askNotificationPermission() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            // null = jeszcze sprawdzamy; powitanie ma własny moment na pytanie o powiadomienia.
            var onboarding by remember { mutableStateOf<Boolean?>(null) }
            LaunchedEffect(Unit) {
                onboarding = repo.needsOnboarding()
                if (onboarding == false) askNotificationPermission()
            }

            KropiTheme {
                val state by repo.state.collectAsState(initial = null)
                val widgetTemplates by repo.widgetTemplates().collectAsState(initial = emptyMap())
                val scope = rememberCoroutineScope()
                LaunchedEffect(Unit) {
                    repo.current()
                    // Prognoza upału z Homebrew Weather i dzisiejsze treningi zmieniają cel; WifiAnchor wraca po restarcie telefonu.
                    repo.refreshOutdoor()
                    repo.syncWorkouts()
                    com.kropi.hydration.notifications.WifiAnchor.sync(applicationContext, repo.current().settings.homeWifiSsid)
                }
                // Zakładka przeżywa obrót ekranu i zmianę języka (rememberSaveable zapisuje indeks).
                var tabIndex by androidx.compose.runtime.saveable.rememberSaveable {
                    mutableIntStateOf((Tab.entries.firstOrNull { it.name == intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB) } ?: Tab.HOME).ordinal)
                }
                val tab = Tab.entries[tabIndex]
                // Pozycja przewijania każdej zakładki jest zapamiętana: powrót nie wyrzuca na górę, a ponowne
                // dotknięcie aktywnej zakładki przewija ją na początek (jak w większości aplikacji).
                val listStates = Tab.entries.associateWith { androidx.compose.foundation.lazy.rememberLazyListState() }
                // „Wstecz" z dowolnej zakładki wraca na ekran główny, a dopiero stamtąd zamyka aplikację.
                androidx.activity.compose.BackHandler(enabled = tab != Tab.HOME) { tabIndex = Tab.HOME.ordinal }

                val snackbar = remember { SnackbarHostState() }
                val haptics = LocalHapticFeedback.current
                val undoLabel = stringResource(R.string.snackbar_undo)
                val restoreLabel = stringResource(R.string.snackbar_restore)

                /** Dolewka z ekranu: wibracja, krótkie potwierdzenie i „Cofnij" — jak na widgecie. */
                fun addWithFeedback(spec: com.kropi.hydration.data.ButtonSpec) {
                    scope.launch {
                        // Ta sama zasada co na widgecie: stały napój z przycisku albo ten zaznaczony na pasku.
                        val drink = repo.takeDrinkFor(spec.drink)
                        val added = repo.addIntake(spec.ml, drink)
                        updateAllWidgets(applicationContext)
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(
                            message = getString(R.string.snackbar_added, amountText(drink, spec.ml)),
                            actionLabel = undoLabel,
                            duration = SnackbarDuration.Short,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            // Dokładnie ten wpis, nawet jeśli w międzyczasie doszedł inny (np. z widgetu).
                            repo.deleteIntake(added)
                            updateAllWidgets(applicationContext)
                        }
                    }
                }

                /** „↺" cofa ostatni łyk od razu, a pomyłkę da się odkręcić przyciskiem „Przywróć" — jak na widgecie. */
                fun undoWithFeedback() {
                    scope.launch {
                        if (!repo.undoLastKeeping()) return@launch
                        val undone = repo.current().undo
                        com.kropi.hydration.widget.UndoExpiryWorker.schedule(applicationContext)
                        updateAllWidgets(applicationContext)
                        snackbar.currentSnackbarData?.dismiss()
                        if (undone == null) return@launch
                        val result = snackbar.showSnackbar(
                            message = getString(R.string.snackbar_undone, amountText(undone.drink, undone.ml)),
                            actionLabel = restoreLabel,
                            duration = SnackbarDuration.Short,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            repo.restoreUndone()
                            updateAllWidgets(applicationContext)
                        }
                    }
                }

                /** Usunięcie wpisu z możliwością przywrócenia, zamiast kasowania bez śladu. */
                fun deleteWithFeedback(id: Long, ml: Int) {
                    scope.launch {
                        if (!repo.deleteIntakeKeeping(id)) return@launch
                        updateAllWidgets(applicationContext)
                        snackbar.currentSnackbarData?.dismiss()
                        val result = snackbar.showSnackbar(
                            message = getString(R.string.snackbar_deleted, formatMl(ml)),
                            actionLabel = restoreLabel,
                            duration = SnackbarDuration.Long,
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            repo.restoreUndone()
                            updateAllWidgets(applicationContext)
                        }
                    }
                }

                var editor by remember { mutableStateOf<EditorTarget?>(null) }
                var editedButton by remember { mutableStateOf<Int?>(null) }
                var dayListOpen by remember { mutableStateOf(false) }
                // „Co nowego" po aktualizacji (opis wydania zapamiętany przy sprawdzaniu aktualizacji).
                var whatsNew by remember { mutableStateOf<Pair<String, String>?>(null) }
                LaunchedEffect(Unit) {
                    whatsNew = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        com.kropi.hydration.update.UpdateManager.pendingWhatsNew(applicationContext)
                    }
                }

                LaunchedEffect(requestedTab) {
                    Tab.entries.firstOrNull { it.name == requestedTab }?.let { tabIndex = it.ordinal }
                    requestedTab = null
                }

                val current = state
                if (onboarding == null) {
                    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize().background(KropiColors.background))
                    return@KropiTheme
                }
                if (onboarding == true && current != null) {
                    OnboardingScreen(
                        initial = current.settings,
                        onRequestNotifications = { askNotificationPermission() },
                        onPinWidget = { pinWidget(com.kropi.hydration.widget.HydrationWidgetReceiver::class.java) },
                        onFinish = { settings ->
                            scope.launch {
                                repo.completeOnboarding(settings)
                                updateAllWidgets(applicationContext)
                                NotificationScheduler.schedule(applicationContext)
                            }
                            onboarding = false
                        },
                        onSkip = {
                            scope.launch { repo.completeOnboarding(null) }
                            onboarding = false
                        },
                    )
                    return@KropiTheme
                }
                whatsNew?.let { (version, notes) ->
                    if (onboarding == false) WhatsNewDialog(version, notes) { whatsNew = null }
                }
                editor?.let { target ->
                    IntakeEditorSheet(
                        initial = target.intake,
                        defaultEpochDay = target.epochDay,
                        typicalMl = { drink -> current?.typicalMl(drink) ?: drink.defaultMl },
                        netHydration = current?.settings?.netHydration ?: true,
                        onSave = { ml, drink, note, day, minute ->
                            scope.launch {
                                if (target.intake == null) repo.addIntake(ml, drink, note, day, minute)
                                else repo.updateIntake(target.intake.id, ml, drink, note, day, minute)
                                updateAllWidgets(applicationContext)
                            }
                            editor = null
                        },
                        onDelete = target.intake?.let { old ->
                            {
                                deleteWithFeedback(old.id, old.ml)
                                editor = null
                                // Lista zasłoniłaby komunikat z „Przywróć".
                                dayListOpen = false
                            }
                        },
                        onDismiss = { editor = null },
                    )
                }
                editedButton?.let { index ->
                    if (current != null) ButtonsEditorSheet(
                        initial = current.buttons,
                        startAt = index,
                        onSave = { slots ->
                            scope.launch { repo.saveHomeButtons(slots); updateAllWidgets(applicationContext) }
                            editedButton = null
                        },
                        onDismiss = { editedButton = null },
                    )
                }
                if (dayListOpen && editor == null && current != null) {
                    DayEntriesSheet(
                        state = current,
                        onEdit = { editor = EditorTarget(it, null) },
                        onAdd = { editor = EditorTarget(null, null) },
                        onDismiss = { dayListOpen = false },
                    )
                }
                Scaffold(
                    containerColor = KropiColors.background,
                    snackbarHost = {
                        SnackbarHost(snackbar) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = KropiColors.secondary,
                                contentColor = KropiColors.foreground,
                                actionColor = KropiColors.aqua,
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(containerColor = KropiColors.card) {
                            Tab.entries.forEach { t ->
                                NavigationBarItem(
                                    selected = tab == t,
                                    onClick = {
                                        if (tab == t) scope.launch { listStates.getValue(t).animateScrollToItem(0) }
                                        else tabIndex = t.ordinal
                                    },
                                    icon = { NavIcon(t.glyph, if (tab == t) KropiColors.aqua else KropiColors.mutedForeground) },
                                    label = { TabLabel(stringResource(t.labelRes), selected = tab == t) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = KropiColors.aqua,
                                        selectedTextColor = KropiColors.aqua,
                                        unselectedIconColor = KropiColors.mutedForeground,
                                        unselectedTextColor = KropiColors.mutedForeground,
                                        indicatorColor = KropiColors.secondary,
                                    ),
                                )
                            }
                        }
                    },
                ) { padding ->
                    if (current != null) {
                        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                            androidx.compose.animation.AnimatedContent(
                                targetState = tab,
                                transitionSpec = {
                                    // Kierunek wjazdu zależy od tego, czy idziemy w prawo, czy w lewo po pasku.
                                    val dir = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                    (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220, delayMillis = 60)) +
                                        androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(280)) { it / 12 * dir })
                                        .togetherWith(
                                            androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120)) +
                                                androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(200)) { -it / 12 * dir },
                                        )
                                },
                                label = "tabs",
                            ) { shownTab ->
                            when (shownTab) {
                                Tab.HOME -> HomeScreen(
                                    state = current,
                                    onAdd = { spec -> addWithFeedback(spec) },
                                    onUndo = { undoWithFeedback() },
                                    onPoke = { scope.launch { repo.poke() } },
                                    onSetGoal = { ml -> scope.launch { repo.setGoal(ml); updateAllWidgets(applicationContext) } },
                                    onAddEntry = { editor = EditorTarget(null, null) },
                                    onEditIntake = { intake -> editor = EditorTarget(intake, null) },
                                    onDeleteIntake = { id -> deleteWithFeedback(id, current.intakes.firstOrNull { it.id == id }?.ml ?: 0) },
                                    onOpenSettings = { tabIndex = Tab.SETTINGS.ordinal },
                                    onCheckIn = { feeling -> scope.launch { repo.answerCheckIn(feeling) } },
                                    onEditButtons = { editedButton = it },
                                    onOpenDay = { dayListOpen = true },
                                    onPickDrink = { drink -> scope.launch { repo.toggleWidgetDrink(drink); updateAllWidgets(applicationContext) } },
                                    listState = listStates.getValue(Tab.HOME),
                                )
                                Tab.WIDGET -> WidgetScreen(
                                    state = current,
                                    onAdd = { spec -> addWithFeedback(spec) },
                                    onUndo = { undoWithFeedback() },
                                    onPoke = { scope.launch { repo.poke() } },
                                    onPin = { pinWidget(com.kropi.hydration.widget.HydrationWidgetReceiver::class.java) },
                                    onPinGlass = { pinWidget(com.kropi.hydration.widget.GlassWidgetReceiver::class.java) },
                                    onPinWeek = { pinWidget(com.kropi.hydration.widget.WeekWidgetReceiver::class.java) },
                                    templates = widgetTemplates,
                                    onForgetTemplates = { scope.launch { repo.clearWidgetTemplates() } },
                                    listState = listStates.getValue(Tab.WIDGET),
                                )
                                Tab.HISTORY -> HistoryScreen(
                                    state = current,
                                    onAddEntryOn = { day -> editor = EditorTarget(null, day) },
                                    onEditIntake = { intake -> editor = EditorTarget(intake, null) },
                                    listState = listStates.getValue(Tab.HISTORY),
                                )
                                Tab.INSIGHTS -> InsightsScreen(state = current, listState = listStates.getValue(Tab.INSIGHTS))
                                Tab.SETTINGS -> SettingsScreen(
                                    initial = current.settings,
                                    onSave = { settings ->
                                        scope.launch {
                                            repo.saveSettings(settings)
                                            com.kropi.hydration.notifications.WifiAnchor.sync(applicationContext, settings.homeWifiSsid)
                                            updateAllWidgets(applicationContext)
                                            NotificationScheduler.schedule(applicationContext)
                                        }
                                    },
                                    onTestNotification = { NotificationScheduler.sendTestNotification(applicationContext) },
                                    state = current,
                                    listState = listStates.getValue(Tab.SETTINGS),
                                )
                            }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun pinWidget(receiver: Class<*>) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val appWidgetManager = getSystemService(AppWidgetManager::class.java)
        val provider = ComponentName(this, receiver)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        }
    }
}

/** „250 ml" dla wody, „☕ 200 ml" dla innego napoju. */
private fun amountText(drink: com.kropi.hydration.data.Drink, ml: Int): String =
    if (drink == com.kropi.hydration.data.Drink.WATER) formatMl(ml) else "${drink.emoji} ${formatMl(ml)}"

/** Cel edytora: null w [intake] = nowy wpis. */
private class EditorTarget(val intake: com.kropi.hydration.data.Intake?, val epochDay: Long?)

private enum class Tab(@androidx.annotation.StringRes val labelRes: Int, val glyph: NavGlyph) {
    HOME(R.string.tab_home, NavGlyph.HOME),
    WIDGET(R.string.tab_widget, NavGlyph.WIDGET),
    HISTORY(R.string.tab_history, NavGlyph.HISTORY),
    INSIGHTS(R.string.tab_insights, NavGlyph.CONTENT),
    SETTINGS(R.string.tab_settings, NavGlyph.SETTINGS),
}

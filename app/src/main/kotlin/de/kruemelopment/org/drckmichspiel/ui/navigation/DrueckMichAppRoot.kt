package de.kruemelopment.org.drckmichspiel.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.kruemelopment.org.drckmichspiel.R
import de.kruemelopment.org.drckmichspiel.data.ImportResult
import de.kruemelopment.org.drckmichspiel.data.ShareHelper
import de.kruemelopment.org.drckmichspiel.ui.screens.EditorScreen
import de.kruemelopment.org.drckmichspiel.ui.screens.GameScreen
import de.kruemelopment.org.drckmichspiel.ui.screens.HomeScreen
import de.kruemelopment.org.drckmichspiel.ui.screens.InfoBottomSheet
import de.kruemelopment.org.drckmichspiel.ui.screens.ManageScreen
import de.kruemelopment.org.drckmichspiel.ui.screens.SettingsScreen
import de.kruemelopment.org.drckmichspiel.ui.theme.DrueckMichTheme
import de.kruemelopment.org.drckmichspiel.ui.theme.LocalNotebookColors
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.EditorViewModel
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.GameViewModel
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.MainViewModel
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.UiMessage
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import androidx.core.net.toUri

sealed interface LaunchAction {
    data object PlayDefault : LaunchAction
    data class PlayByKey(val key: String) : LaunchAction
    data object CreateNew : LaunchAction
    data class ImportUri(val uri: Uri) : LaunchAction
}

private object Routes {
    const val HOME = "home"
    const val GAME = "game"
    const val EDITOR = "editor"
    const val MANAGE = "manage"
    const val SETTINGS = "settings"
}

@Composable
fun DrueckMichAppRoot(
    mainViewModel: MainViewModel,
    gameViewModel: GameViewModel,
    editorViewModel: EditorViewModel,
    launchActions: SharedFlow<LaunchAction>
) {
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val gameState by gameViewModel.uiState.collectAsStateWithLifecycle()
    val editorState by editorViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showInfoSheet by remember { mutableStateOf(false) }

    fun showSnackbar(text: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(text)
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            mainViewModel.importFromUri(uri) { result ->
                when (result) {
                    is ImportResult.Success -> showSnackbar(context.getString(R.string.dm_saved))
                    ImportResult.NotADrueckMich -> showSnackbar(context.getString(R.string.no_dm_error))
                    ImportResult.Failed -> showSnackbar(context.getString(R.string.save_failed))
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        mainViewModel.messages.collect { message ->
            val resolved = when (message) {
                is UiMessage.Text -> message.text
                is UiMessage.Res -> if (message.arg != null) {
                    context.getString(message.resId, message.arg)
                } else {
                    context.getString(message.resId)
                }
            }
            showSnackbar(resolved)
        }
    }

    LaunchedEffect(Unit) {
        launchActions.collect { action ->
            when (action) {
                LaunchAction.PlayDefault -> {
                    val target = mainViewModel.uiState.value.defaultItem
                    if (target != null) {
                        gameViewModel.startGame(target)
                        navController.navigate(Routes.GAME) { launchSingleTop = true }
                    } else {
                        showSnackbar(context.getString(R.string.create_select_dm))
                    }
                }

                is LaunchAction.PlayByKey -> {
                    val target = mainViewModel.findByIdOrTitle(action.key)
                    if (target != null) {
                        gameViewModel.startGame(target)
                        navController.navigate(Routes.GAME) { launchSingleTop = true }
                    } else {
                        showSnackbar(context.getString(R.string.file_not_exists))
                    }
                }

                LaunchAction.CreateNew -> {
                    editorViewModel.startNew()
                    navController.navigate(Routes.EDITOR) { launchSingleTop = true }
                }

                is LaunchAction.ImportUri -> {
                    mainViewModel.importFromUri(action.uri) { result ->
                        when (result) {
                            is ImportResult.Success -> showSnackbar(context.getString(R.string.dm_saved))
                            ImportResult.NotADrueckMich -> showSnackbar(context.getString(R.string.no_dm_error))
                            ImportResult.Failed -> showSnackbar(context.getString(R.string.save_failed))
                        }
                    }
                }
            }
        }
    }

    DrueckMichTheme(themeMode = mainState.themeMode) {
        val isDark = LocalNotebookColors.current.isDark

        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                enterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(320, easing = FastOutSlowInEasing),
                        initialOffsetX = { it / 3 }
                    ) + fadeIn(tween(260)) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
                },
                exitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        targetOffsetX = { -it / 5 }
                    ) + fadeOut(tween(200)) + scaleOut(
                        targetScale = 0.96f,
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    )
                },
                popEnterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        initialOffsetX = { -it / 5 }
                    ) + fadeIn(tween(240)) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        targetOffsetX = { it / 3 }
                    ) + fadeOut(tween(200)) + scaleOut(
                        targetScale = 0.96f,
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    )
                }
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        defaultItem = mainState.defaultItem,
                        totalCount = mainState.items.size,
                        onPlayClick = {
                            val target = mainState.defaultItem
                            if (target != null) {
                                gameViewModel.startGame(target)
                                navController.navigate(Routes.GAME)
                            } else {
                                showSnackbar(context.getString(R.string.create_select_dm))
                            }
                        },
                        onCreateClick = {
                            editorViewModel.startNew()
                            navController.navigate(Routes.EDITOR)
                        },
                        onManageClick = {
                            navController.navigate(Routes.MANAGE)
                        },
                        onSettingsClick = {
                            navController.navigate(Routes.SETTINGS)
                        },
                        onInfoClick = {
                            showInfoSheet = true
                        }
                    )
                }

                composable(Routes.GAME) {
                    GameScreen(
                        state = gameState,
                        onSelectGender = gameViewModel::selectGender,
                        onSelectAction = gameViewModel::selectAction,
                        onToggleNumber = gameViewModel::toggleNumber,
                        onToggleSymbol = gameViewModel::toggleSymbol,
                        onShareResult = { title, action, name ->
                            val ok = ShareHelper.shareResultCard(
                                context = context,
                                drueckMichTitle = title,
                                action = action,
                                personName = name,
                                isDarkTheme = isDark
                            )
                            if (!ok) {
                                showSnackbar(context.getString(R.string.something_gone_wrong))
                            }
                        },
                        onBackStep = {
                            if (!gameViewModel.stepBack()) {
                                gameViewModel.reset()
                                navController.popBackStack()
                            }
                        },
                        onFinishToHome = {
                            gameViewModel.reset()
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        }
                    )
                }

                composable(Routes.EDITOR) {
                    EditorScreen(
                        state = editorState,
                        onTitleChange = editorViewModel::updateTitle,
                        onActionChange = editorViewModel::updateAction,
                        onBoyNameChange = editorViewModel::updateBoyName,
                        onGirlNameChange = editorViewModel::updateGirlName,
                        onNextOrSave = {
                            editorViewModel.nextStepOrSave(
                                onSaved = { _, wasEditing ->
                                    showSnackbar(
                                        context.getString(
                                            if (wasEditing) R.string.changes_saved else R.string.dm_saved
                                        )
                                    )
                                    navController.popBackStack(Routes.HOME, inclusive = false)
                                },
                                onError = {
                                    showSnackbar(
                                        context.getString(
                                            if (editorState.isEditing) R.string.cant_edit_dm else R.string.cant_save_dm
                                        )
                                    )
                                }
                            )
                        },
                        onBack = {
                            if (!editorViewModel.previousStep()) {
                                navController.popBackStack()
                            }
                        }
                    )
                }

                composable(Routes.MANAGE) {
                    ManageScreen(
                        items = mainState.items,
                        defaultItemId = mainState.defaultItem?.id,
                        onSelectDefault = { item ->
                            mainViewModel.selectDefault(item)
                            showSnackbar(context.getString(R.string.dm_selected_feedback, item.title))
                        },
                        onPlayItem = { item ->
                            mainViewModel.selectDefault(item)
                            gameViewModel.startGame(item)
                            navController.navigate(Routes.GAME)
                        },
                        onEditItem = { item ->
                            if (item.isReceived) {
                                showSnackbar(context.getString(R.string.received_dm_no_edit))
                            } else {
                                editorViewModel.startEdit(item)
                                navController.navigate(Routes.EDITOR)
                            }
                        },
                        onShareItem = { item ->
                            val ok = ShareHelper.shareDrueckMich(
                                context = context,
                                dm = item,
                                senderName = mainState.senderName
                            )
                            if (!ok) {
                                showSnackbar(context.getString(R.string.something_gone_wrong))
                            }
                        },
                        onDeleteItem = { item ->
                            mainViewModel.deleteItem(item.id)
                            showSnackbar(context.getString(R.string.dm_deleted_feedback, item.title))
                        },
                        onCreateNew = {
                            editorViewModel.startNew()
                            navController.navigate(Routes.EDITOR)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        senderName = mainState.senderName,
                        themeMode = mainState.themeMode,
                        onSenderNameChange = mainViewModel::updateSenderName,
                        onThemeModeChange = mainViewModel::updateThemeMode,
                        onImportClick = { openDocumentLauncher.launch(arrayOf("*/*")) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(16.dp)
            )
        }

        if (showInfoSheet) {
            InfoBottomSheet(
                onOpenTerms = { openUrlSafe(context, "https://www.kruemelopment-dev.de/nutzungsbedingungen") },
                onOpenPrivacy = { openUrlSafe(context, "https://www.kruemelopment-dev.de/datenschutzerklärung") },
                onContact = {
                    val intent = Intent(Intent.ACTION_SENDTO,
                        "mailto:kontakt@kruemelopment-dev.de".toUri())
                    runCatching { context.startActivity(intent) }
                        .onFailure { showSnackbar(context.getString(R.string.something_gone_wrong)) }
                },
                onDismiss = { showInfoSheet = false }
            )
        }
    }
}

private fun openUrlSafe(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}

package de.kruemelopment.org.drckmichspiel

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import de.kruemelopment.org.drckmichspiel.ui.navigation.DrueckMichAppRoot
import de.kruemelopment.org.drckmichspiel.ui.navigation.LaunchAction
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.EditorViewModel
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.GameViewModel
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.MainViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val app by lazy { application as DrueckMichApp }

    private val mainViewModel: MainViewModel by viewModels {
        MainViewModel.Factory(app.drueckMichRepository, app.preferencesRepository)
    }
    private val gameViewModel: GameViewModel by viewModels()
    private val editorViewModel: EditorViewModel by viewModels {
        EditorViewModel.Factory(app.drueckMichRepository)
    }

    private val launchActions = MutableSharedFlow<LaunchAction>(extraBufferCapacity = 4)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DrueckMichAppRoot(
                mainViewModel = mainViewModel,
                gameViewModel = gameViewModel,
                editorViewModel = editorViewModel,
                launchActions = launchActions,
                onExitApp = { finishAndRemoveTask() }
            )
        }

        if (savedInstanceState == null) {
            dispatchIntent(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchIntent(intent)
    }

    private fun dispatchIntent(intent: Intent?) {
        if (intent == null) return

        lifecycleScope.launch {
            app.drueckMichRepository.initialize()

            val shortcutAction = intent.getStringExtra(EXTRA_SHORTCUT_ACTION)
            val dmExtra = intent.getStringExtra(EXTRA_DRUECK_MICH)

            when {
                shortcutAction == SHORTCUT_PLAY_DEFAULT -> {
                    launchActions.emit(LaunchAction.PlayDefault)
                    intent.removeExtra(EXTRA_SHORTCUT_ACTION)
                }

                shortcutAction == SHORTCUT_CREATE_NEW -> {
                    launchActions.emit(LaunchAction.CreateNew)
                    intent.removeExtra(EXTRA_SHORTCUT_ACTION)
                }

                dmExtra != null -> {
                    if (dmExtra == EXTRA_DEFAULT_VALUE) {
                        launchActions.emit(LaunchAction.PlayDefault)
                    } else {
                        launchActions.emit(LaunchAction.PlayByKey(dmExtra))
                    }
                    intent.removeExtra(EXTRA_DRUECK_MICH)
                }

                (intent.action == Intent.ACTION_VIEW || intent.action == Intent.ACTION_EDIT) &&
                    intent.data != null -> {
                    intent.data?.let { uri ->
                        launchActions.emit(LaunchAction.ImportUri(uri))
                    }
                    intent.action = null
                    intent.data = null
                }
            }
        }
    }

    companion object {
        const val EXTRA_DRUECK_MICH = "Drück mich"
        const val EXTRA_DEFAULT_VALUE = "default"
        const val EXTRA_SHORTCUT_ACTION = "shortcut_action"
        const val SHORTCUT_PLAY_DEFAULT = "play_default"
        const val SHORTCUT_CREATE_NEW = "create_new"
    }
}

package de.kruemelopment.org.drckmichspiel.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.kruemelopment.org.drckmichspiel.R
import de.kruemelopment.org.drckmichspiel.model.Gender
import de.kruemelopment.org.drckmichspiel.model.SymbolType
import de.kruemelopment.org.drckmichspiel.ui.components.NotebookBackground
import de.kruemelopment.org.drckmichspiel.ui.components.SymbolGraphic
import de.kruemelopment.org.drckmichspiel.ui.theme.LocalNotebookColors
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.GameStep
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.GameUiState

@Composable
fun GameScreen(
    state: GameUiState,
    onSelectGender: (Gender) -> Unit,
    onSelectAction: (String) -> Unit,
    onToggleNumber: (Int) -> Unit,
    onToggleSymbol: (SymbolType) -> Unit,
    onShareResult: (title: String, action: String, name: String) -> Unit,
    onBackStep: () -> Unit,
    onFinishToHome: () -> Unit
) {
    BackHandler {
        if (state.step == GameStep.RESULT) {
            onFinishToHome()
        } else {
            onBackStep()
        }
    }

    val dm = state.drueckMich ?: return

    val stepNumber = when (state.step) {
        GameStep.GENDER -> 1
        GameStep.ACTION -> 2
        GameStep.NUMBER_AND_SYMBOL, GameStep.RESULT -> 3
    }
    val stepTitle = when (state.step) {
        GameStep.GENDER -> stringResource(R.string.game_step_gender)
        GameStep.ACTION -> stringResource(R.string.game_step_action)
        GameStep.NUMBER_AND_SYMBOL, GameStep.RESULT -> stringResource(R.string.game_step_number_symbol)
    }

    val windowSize = LocalWindowInfo.current.containerSize
    val isLandscape = windowSize.width > windowSize.height

    NotebookBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Vertical progress rail on the left
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(60.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            FilledTonalIconButton(
                                onClick = onBackStep,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.back),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 12.dp)
                                    .width(8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                for (step in 1..3) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .background(
                                                color = if (step <= stepNumber) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant
                                                },
                                                shape = RoundedCornerShape(50)
                                            )
                                    )
                                }
                            }

                            Text(
                                text = "$stepNumber/3",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dm.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        AnimatedContent(
                            targetState = if (state.step == GameStep.RESULT) GameStep.NUMBER_AND_SYMBOL else state.step,
                            transitionSpec = {
                                val forward = targetState.ordinal >= initialState.ordinal
                                val enter = slideInHorizontally(
                                    animationSpec = tween(280, easing = FastOutSlowInEasing),
                                    initialOffsetX = { if (forward) it / 3 else -it / 3 }
                                ) + fadeIn(tween(240)) + scaleIn(
                                    initialScale = 0.96f,
                                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                                )
                                val exit = slideOutHorizontally(
                                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                                    targetOffsetX = { if (forward) -it / 4 else it / 4 }
                                ) + fadeOut(tween(180))
                                enter togetherWith exit
                            },
                            modifier = Modifier.weight(1f),
                            label = "gameStepContentLand"
                        ) { activeStep ->
                            when (activeStep) {
                                GameStep.GENDER -> GenderSelectionContent(
                                    isLandscape = true,
                                    onSelectGender = onSelectGender
                                )

                                GameStep.ACTION -> ActionSelectionContent(
                                    actions = dm.actions,
                                    isLandscape = true,
                                    onSelectAction = onSelectAction
                                )

                                GameStep.NUMBER_AND_SYMBOL, GameStep.RESULT -> NumberAndSymbolContent(
                                    selectedNumber = state.selectedNumber,
                                    selectedSymbol = state.selectedSymbol,
                                    isLandscape = true,
                                    onToggleNumber = onToggleNumber,
                                    onToggleSymbol = onToggleSymbol
                                )
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilledTonalIconButton(onClick = onBackStep) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dm.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "$stepNumber / 3",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { stepNumber / 3f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedContent(
                        targetState = if (state.step == GameStep.RESULT) GameStep.NUMBER_AND_SYMBOL else state.step,
                        transitionSpec = {
                            val forward = targetState.ordinal >= initialState.ordinal
                            val enter = slideInHorizontally(
                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                initialOffsetX = { if (forward) it / 3 else -it / 3 }
                            ) + fadeIn(tween(240)) + scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(280, easing = FastOutSlowInEasing)
                            )
                            val exit = slideOutHorizontally(
                                animationSpec = tween(240, easing = FastOutSlowInEasing),
                                targetOffsetX = { if (forward) -it / 4 else it / 4 }
                            ) + fadeOut(tween(180))
                            enter togetherWith exit
                        },
                        modifier = Modifier.weight(1f),
                        label = "gameStepContent"
                    ) { activeStep ->
                        when (activeStep) {
                            GameStep.GENDER -> GenderSelectionContent(
                                isLandscape = false,
                                onSelectGender = onSelectGender
                            )

                            GameStep.ACTION -> ActionSelectionContent(
                                actions = dm.actions,
                                isLandscape = false,
                                onSelectAction = onSelectAction
                            )

                            GameStep.NUMBER_AND_SYMBOL, GameStep.RESULT -> NumberAndSymbolContent(
                                selectedNumber = state.selectedNumber,
                                selectedSymbol = state.selectedSymbol,
                                isLandscape = false,
                                onToggleNumber = onToggleNumber,
                                onToggleSymbol = onToggleSymbol
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.step == GameStep.RESULT && state.selectedAction != null && state.resolvedName != null) {
        ResultRevealDialog(
            drueckMichTitle = dm.title,
            action = state.selectedAction,
            personName = state.resolvedName,
            onShare = { onShareResult(dm.title, state.selectedAction, state.resolvedName) },
            onDismiss = onFinishToHome
        )
    }
}

@Composable
private fun GenderSelectionContent(
    isLandscape: Boolean,
    onSelectGender: (Gender) -> Unit
) {
    val notebook = LocalNotebookColors.current

    if (isLandscape) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GenderCard(
                label = stringResource(R.string.gender_boy),
                iconRes = R.drawable.ic_man,
                containerColor = notebook.boyContainer,
                contentColor = notebook.onBoyContainer,
                accentColor = notebook.boyAccent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onSelectGender(Gender.BOY) }
            )
            GenderCard(
                label = stringResource(R.string.gender_girl),
                iconRes = R.drawable.ic_woman,
                containerColor = notebook.girlContainer,
                contentColor = notebook.onGirlContainer,
                accentColor = notebook.girlAccent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = { onSelectGender(Gender.GIRL) }
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GenderCard(
                label = stringResource(R.string.gender_boy),
                iconRes = R.drawable.ic_man,
                containerColor = notebook.boyContainer,
                contentColor = notebook.onBoyContainer,
                accentColor = notebook.boyAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .weight(1f),
                onClick = { onSelectGender(Gender.BOY) }
            )
            GenderCard(
                label = stringResource(R.string.gender_girl),
                iconRes = R.drawable.ic_woman,
                containerColor = notebook.girlContainer,
                contentColor = notebook.onGirlContainer,
                accentColor = notebook.girlAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .weight(1f),
                onClick = { onSelectGender(Gender.GIRL) }
            )
        }
    }
}

@Composable
private fun GenderCard(
    label: String,
    iconRes: Int,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier
    ) {
        Surface(
            color = Color.Transparent,
            border = BorderStroke(2.dp, accentColor.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .size(112.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
private fun ActionSelectionContent(
    actions: List<String>,
    isLandscape: Boolean,
    onSelectAction: (String) -> Unit
) {
    val notebook = LocalNotebookColors.current

    if (isLandscape) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ActionCard(
                    text = actions[0],
                    colors = notebook.actionColors[0],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onSelectAction(actions[0]) }
                )
                ActionCard(
                    text = actions[1],
                    colors = notebook.actionColors[1],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onSelectAction(actions[1]) }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ActionCard(
                    text = actions[2],
                    colors = notebook.actionColors[2],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onSelectAction(actions[2]) }
                )
                ActionCard(
                    text = actions[3],
                    colors = notebook.actionColors[3],
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onClick = { onSelectAction(actions[3]) }
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            actions.forEachIndexed { index, action ->
                ActionCard(
                    text = action,
                    colors = notebook.actionColors[index % notebook.actionColors.size],
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .weight(1f),
                    onClick = { onSelectAction(action) }
                )
            }
        }
    }
}

@Composable
private fun ActionCard(
    text: String,
    colors: Pair<Color, Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = colors.first,
            contentColor = colors.second
        ),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NumberAndSymbolContent(
    selectedNumber: Int?,
    selectedSymbol: SymbolType?,
    isLandscape: Boolean,
    onToggleNumber: (Int) -> Unit,
    onToggleSymbol: (SymbolType) -> Unit
) {
    if (isLandscape) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = stringResource(R.string.pick_number_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..4).forEach { number ->
                    NumberTile(
                        number = number,
                        selected = selectedNumber == number,
                        onClick = { onToggleNumber(number) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.pick_symbol_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SymbolType.entries.forEach { symbol ->
                    SymbolTile(
                        symbol = symbol,
                        selected = selectedSymbol == symbol,
                        onClick = { onToggleSymbol(symbol) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.pick_number_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberTile(
                        number = 1,
                        selected = selectedNumber == 1,
                        onClick = { onToggleNumber(1) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                    NumberTile(
                        number = 2,
                        selected = selectedNumber == 2,
                        onClick = { onToggleNumber(2) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberTile(
                        number = 3,
                        selected = selectedNumber == 3,
                        onClick = { onToggleNumber(3) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                    NumberTile(
                        number = 4,
                        selected = selectedNumber == 4,
                        onClick = { onToggleNumber(4) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.pick_symbol_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SymbolTile(
                        symbol = SymbolType.CIRCLE,
                        selected = selectedSymbol == SymbolType.CIRCLE,
                        onClick = { onToggleSymbol(SymbolType.CIRCLE) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                    SymbolTile(
                        symbol = SymbolType.RECTANGLE,
                        selected = selectedSymbol == SymbolType.RECTANGLE,
                        onClick = { onToggleSymbol(SymbolType.RECTANGLE) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SymbolTile(
                        symbol = SymbolType.SQUARE,
                        selected = selectedSymbol == SymbolType.SQUARE,
                        onClick = { onToggleSymbol(SymbolType.SQUARE) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                    SymbolTile(
                        symbol = SymbolType.SMILEY,
                        selected = selectedSymbol == SymbolType.SMILEY,
                        onClick = { onToggleSymbol(SymbolType.SMILEY) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberTile(
    number: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(22.dp),
            border = if (selected) {
                BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.Center)
                )
                if (selected) {
                    SelectionBadge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SymbolTile(
    symbol: SymbolType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier
    ) {
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(22.dp),
            border = if (selected) {
                BorderStroke(2.5.dp, MaterialTheme.colorScheme.secondary)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                SymbolGraphic(
                    symbol = symbol,
                    tint = if (selected) MaterialTheme.colorScheme.secondary else contentColor,
                    size = 46.dp,
                    modifier = Modifier.align(Alignment.Center)
                )
                if (selected) {
                    SelectionBadge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectionBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier.size(26.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun ResultRevealDialog(
    drueckMichTitle: String,
    action: String,
    personName: String,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 16.dp,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Festive gradient header banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer
                                )
                            )
                        )
                        .padding(vertical = 20.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = drueckMichTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Result body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Du hast gewählt:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = action,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }

                    Text(
                        text = "mit",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = personName,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FilledTonalButton(
                        onClick = onShare,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.share))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.result_never))
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.result_cool))
                        }
                    }
                }
            }
        }
    }
}

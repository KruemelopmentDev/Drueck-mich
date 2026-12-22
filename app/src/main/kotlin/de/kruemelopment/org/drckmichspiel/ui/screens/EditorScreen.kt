package de.kruemelopment.org.drckmichspiel.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.kruemelopment.org.drckmichspiel.R
import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import de.kruemelopment.org.drckmichspiel.model.SymbolType
import de.kruemelopment.org.drckmichspiel.ui.components.NotebookBackground
import de.kruemelopment.org.drckmichspiel.ui.components.SymbolGraphic
import de.kruemelopment.org.drckmichspiel.ui.theme.LocalNotebookColors
import de.kruemelopment.org.drckmichspiel.ui.viewmodel.EditorUiState

@Composable
fun EditorScreen(
    state: EditorUiState,
    onTitleChange: (String) -> Unit,
    onActionChange: (Int, String) -> Unit,
    onBoyNameChange: (SymbolType, Int, String) -> Unit,
    onGirlNameChange: (SymbolType, Int, String) -> Unit,
    onNextOrSave: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val symbol = state.currentSymbol
    val stepTitle = if (symbol == null) {
        stringResource(R.string.editor_step_basics)
    } else {
        stringResource(R.string.editor_step_symbol, stringResource(symbol.labelRes()))
    }

    NotebookBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                // Landscape: Vertical progress rail on the left + zero-scroll compact form on the right
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VerticalProgressRail(
                        currentStep = state.step + 1,
                        totalSteps = state.totalSteps,
                        symbol = symbol,
                        isLastStep = state.isLastStep,
                        isSaving = state.isSaving,
                        onBack = onBack,
                        onNextOrSave = onNextOrSave
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            if (state.showValidationError) {
                                Text(
                                    text = stringResource(R.string.fill_all_fields),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        if (symbol == null) {
                            LandscapeBasicsContent(
                                state = state,
                                onTitleChange = onTitleChange,
                                onActionChange = onActionChange,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        } else {
                            LandscapeNamesContent(
                                symbol = symbol,
                                state = state,
                                onBoyNameChange = { idx, value -> onBoyNameChange(symbol, idx, value) },
                                onGirlNameChange = { idx, value -> onGirlNameChange(symbol, idx, value) },
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }
            } else {
                // Portrait: Clean compact layout aiming to fit without scrolling
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalIconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                        if (symbol != null) {
                            SymbolGraphic(
                                symbol = symbol,
                                tint = MaterialTheme.colorScheme.primary,
                                size = 28.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isEditing) {
                                    stringResource(R.string.editor_title_edit)
                                } else {
                                    stringResource(R.string.editor_title_new)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${state.step + 1} / ${state.totalSteps}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.step + 1f) / state.totalSteps.toFloat() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (symbol == null) {
                            PortraitBasicsContent(
                                state = state,
                                onTitleChange = onTitleChange,
                                onActionChange = onActionChange
                            )
                        } else {
                            PortraitNamesContent(
                                symbol = symbol,
                                state = state,
                                onBoyNameChange = { idx, value -> onBoyNameChange(symbol, idx, value) },
                                onGirlNameChange = { idx, value -> onGirlNameChange(symbol, idx, value) }
                            )
                        }

                        if (state.showValidationError) {
                            Text(
                                text = stringResource(R.string.fill_all_fields),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onNextOrSave,
                            enabled = !state.isSaving,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = if (state.isLastStep) {
                                    stringResource(R.string.save)
                                } else {
                                    stringResource(R.string.next)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (state.isLastStep) {
                                    Icons.Rounded.Check
                                } else {
                                    Icons.AutoMirrored.Rounded.ArrowForward
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalProgressRail(
    currentStep: Int,
    totalSteps: Int,
    symbol: SymbolType?,
    isLastStep: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onNextOrSave: () -> Unit
) {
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
                onClick = onBack,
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
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (symbol != null) {
                    SymbolGraphic(
                        symbol = symbol,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 24.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Vertical stepped progress bar
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .width(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (step in 1..totalSteps) {
                        val active = step <= currentStep
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$currentStep/$totalSteps",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            FilledIconButton(
                onClick = onNextOrSave,
                enabled = !isSaving,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = if (isLastStep) {
                        Icons.Rounded.Check
                    } else {
                        Icons.AutoMirrored.Rounded.ArrowForward
                    },
                    contentDescription = stringResource(if (isLastStep) R.string.save else R.string.next),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun LandscapeBasicsContent(
    state: EditorUiState,
    onTitleChange: (String) -> Unit,
    onActionChange: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactTextField(
                value = state.title,
                onValueChange = onTitleChange,
                placeholder = stringResource(R.string.editor_hint_title),
                suffix = "${state.title.length}/${DrueckMich.MAX_TITLE_LENGTH}",
                isError = state.showValidationError && state.title.isBlank(),
                accentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactTextField(
                    value = state.actions[0],
                    onValueChange = { onActionChange(0, it) },
                    placeholder = stringResource(R.string.editor_hint_action, 1),
                    isError = state.showValidationError && state.actions[0].isBlank(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                    modifier = Modifier.weight(1f)
                )
                CompactTextField(
                    value = state.actions[1],
                    onValueChange = { onActionChange(1, it) },
                    placeholder = stringResource(R.string.editor_hint_action, 2),
                    isError = state.showValidationError && state.actions[1].isBlank(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactTextField(
                    value = state.actions[2],
                    onValueChange = { onActionChange(2, it) },
                    placeholder = stringResource(R.string.editor_hint_action, 3),
                    isError = state.showValidationError && state.actions[2].isBlank(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                    modifier = Modifier.weight(1f)
                )
                CompactTextField(
                    value = state.actions[3],
                    onValueChange = { onActionChange(3, it) },
                    placeholder = stringResource(R.string.editor_hint_action, 4),
                    isError = state.showValidationError && state.actions[3].isBlank(),
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LandscapeNamesContent(
    symbol: SymbolType,
    state: EditorUiState,
    onBoyNameChange: (Int, String) -> Unit,
    onGirlNameChange: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val notebook = LocalNotebookColors.current
    val base = symbol.index * 4
    val symbolLabel = stringResource(symbol.labelRes())

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CompactNameColumnCard(
            header = stringResource(R.string.gender_boys),
            symbolLabel = symbolLabel,
            accentColor = notebook.boyAccent,
            containerColor = notebook.boyContainer.copy(alpha = 0.35f),
            values = state.boyNames.subList(base, base + 4),
            showValidationError = state.showValidationError,
            onValueChange = onBoyNameChange,
            modifier = Modifier.weight(1f)
        )
        CompactNameColumnCard(
            header = stringResource(R.string.gender_girls),
            symbolLabel = symbolLabel,
            accentColor = notebook.girlAccent,
            containerColor = notebook.girlContainer.copy(alpha = 0.35f),
            values = state.girlNames.subList(base, base + 4),
            showValidationError = state.showValidationError,
            onValueChange = onGirlNameChange,
            isLastGroup = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CompactNameColumnCard(
    header: String,
    symbolLabel: String,
    accentColor: Color,
    containerColor: Color,
    values: List<String>,
    showValidationError: Boolean,
    onValueChange: (Int, String) -> Unit,
    isLastGroup: Boolean = false,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = header,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            values.forEachIndexed { idx, value ->
                CompactTextField(
                    value = value,
                    onValueChange = { onValueChange(idx, it) },
                    placeholder = "$symbolLabel ${idx + 1} • $header",
                    isError = showValidationError && value.isBlank(),
                    accentColor = accentColor,
                    containerColor = containerColor,
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = if (isLastGroup && idx == 3) ImeAction.Done else ImeAction.Next,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CompactTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    accentColor: Color,
    containerColor: Color,
    capitalization: KeyboardCapitalization,
    imeAction: ImeAction,
    suffix: String? = null,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        value.isNotBlank() -> accentColor.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = SolidColor(accentColor),
        keyboardOptions = KeyboardOptions(
            capitalization = capitalization,
            imeAction = imeAction
        ),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerColor)
                    .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
                if (suffix != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = suffix,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        modifier = modifier
    )
}

@Composable
private fun PortraitBasicsContent(
    state: EditorUiState,
    onTitleChange: (String) -> Unit,
    onActionChange: (Int, String) -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.editor_hint_title)) },
                suffix = { Text("${state.title.length}/${DrueckMich.MAX_TITLE_LENGTH}") },
                isError = state.showValidationError && state.title.isBlank(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.editor_actions_header),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            state.actions.forEachIndexed { idx, value ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { onActionChange(idx, it) },
                    label = { Text(stringResource(R.string.editor_hint_action, idx + 1)) },
                    isError = state.showValidationError && value.isBlank(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = if (idx == 3) ImeAction.Done else ImeAction.Next
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PortraitNamesContent(
    symbol: SymbolType,
    state: EditorUiState,
    onBoyNameChange: (Int, String) -> Unit,
    onGirlNameChange: (Int, String) -> Unit
) {
    val notebook = LocalNotebookColors.current
    val base = symbol.index * 4
    val symbolLabel = stringResource(symbol.labelRes())

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CompactNameColumnCard(
            header = stringResource(R.string.gender_boys),
            symbolLabel = symbolLabel,
            accentColor = notebook.boyAccent,
            containerColor = notebook.boyContainer.copy(alpha = 0.35f),
            values = state.boyNames.subList(base, base + 4),
            showValidationError = state.showValidationError,
            onValueChange = onBoyNameChange,
            modifier = Modifier.fillMaxWidth()
        )
        CompactNameColumnCard(
            header = stringResource(R.string.gender_girls),
            symbolLabel = symbolLabel,
            accentColor = notebook.girlAccent,
            containerColor = notebook.girlContainer.copy(alpha = 0.35f),
            values = state.girlNames.subList(base, base + 4),
            showValidationError = state.showValidationError,
            onValueChange = onGirlNameChange,
            isLastGroup = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun SymbolType.labelRes(): Int = when (this) {
    SymbolType.CIRCLE -> R.string.symbol_circle
    SymbolType.RECTANGLE -> R.string.symbol_rectangle
    SymbolType.SQUARE -> R.string.symbol_square
    SymbolType.SMILEY -> R.string.symbol_smiley
}

package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text as TvText
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.White90

/** Small pill with translucent red border + red text (web auth headers). */
@Composable
fun AuthPill(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        color = AccentRed,
        modifier = Modifier
            .border(1.dp, AccentRed.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

/**
 * Auth form field: gray uppercase label + OutlinedTextField with
 * #061534 background. White outer ring on focus (D-pad without zoom); the
 * password eye is a focusable IconButton that toggles visibility.
 */
@Composable
fun AuthFieldTv(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    password: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    compact: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    var eyeFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val eyeFocusRequester = remember { FocusRequester() }
    val visualTransformation = if (password && !showPassword) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }
    val keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction)
    val keyboardActions = KeyboardActions(
        onNext = { focusManager.moveFocus(FocusDirection.Down) },
        onDone = { onImeAction() },
    )
    val trailingIcon: @Composable (() -> Unit)? = if (password) {
        {
            IconButton(
                onClick = onTogglePassword,
                // CENTER is intercepted right here: on real TV the
                // event does not always reach the button's clickable.
                // LEFT returns focus to the field. The ring shows
                // when the eye truly has focus.
                modifier = Modifier
                    .focusRequester(eyeFocusRequester)
                    .onFocusChanged { eyeFocused = it.isFocused }
                    .onPreviewKeyEvent { event ->
                        when {
                            event.key == Key.DirectionCenter && event.type == KeyEventType.KeyDown -> {
                                onTogglePassword()
                                true
                            }
                            event.key == Key.DirectionLeft && event.type == KeyEventType.KeyDown -> {
                                focusRequester?.requestFocus()
                                true
                            }
                            else -> false
                        }
                    }
                    .border(
                        width = if (eyeFocused) 2.dp else 0.dp,
                        color = if (eyeFocused) OnBackgroundDark else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                    ),
            ) {
                Icon(
                    imageVector = if (showPassword) {
                        Icons.Filled.VisibilityOff
                    } else {
                        Icons.Filled.Visibility
                    },
                    contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                    tint = Gray400,
                )
            }
        }
    } else {
        null
    }
    val fieldModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = if (compact) 48.dp else 56.dp)
        // The text consumes RIGHT to move the cursor and never releases
        // focus toward the eye: it is intercepted and focus is moved there.
        // DOWN exits the field (single-line: no vertical cursor movement to
        // preserve); with the IME open this event may not reach the field,
        // in which case the keyboard's Next action still advances focus.
        .onPreviewKeyEvent { event ->
            when {
                event.type != KeyEventType.KeyDown -> false
                event.key == Key.DirectionDown -> focusManager.moveFocus(FocusDirection.Down)
                password && event.key == Key.DirectionRight -> {
                    eyeFocusRequester.requestFocus()
                    true
                }
                else -> false
            }
        }
        .onFocusChanged { focused = it.isFocused }
        .border(
            width = if (focused) 2.dp else 0.dp,
            color = if (focused) OnBackgroundDark else Color.Transparent,
            shape = RoundedCornerShape(12.dp),
        )
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
    val labelStyle =
        if (compact) {
            MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 17.sp,
            )
        } else {
            MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
        }
    // Own Column: in a parent Row the label+field unit takes its full
    // weight instead of splitting into 4 children that shrink the inputs.
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = labelStyle,
            color = Gray400,
            maxLines = 1,
            modifier = Modifier.padding(bottom = if (compact) 1.dp else 6.dp),
        )
        if (compact) {
            CompactAuthTextField(
                value = value,
                onChange = onChange,
                hint = hint,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                trailingIcon = trailingIcon,
                modifier = fieldModifier,
            )
        } else {
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                placeholder = { Text(text = hint, color = Gray400, maxLines = 1) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = authFieldColors(),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                trailingIcon = trailingIcon,
                modifier = fieldModifier,
            )
        }
    }
}

/**
 * Compact TV field: same outlined Material look but with 12dp vertical
 * padding so the 24dp min text line fits the 48dp D-pad height target.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactAuthTextField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    visualTransformation: VisualTransformation,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    trailingIcon: @Composable (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val textStyle = MaterialTheme.typography.bodyMedium.copy(color = OnBackgroundDark)
    val colors = authFieldColors()
    BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(OnBackgroundDark),
        decorationBox = { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = innerTextField,
                enabled = true,
                singleLine = true,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                placeholder = {
                    Text(
                        text = hint,
                        style = textStyle,
                        color = Gray400,
                        maxLines = 1,
                    )
                },
                trailingIcon = trailingIcon,
                colors = colors,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = true,
                        isError = false,
                        interactionSource = interactionSource,
                        colors = colors,
                        shape = RoundedCornerShape(12.dp),
                    )
                },
            )
        },
    )
}

@Composable
private fun authFieldColors(): TextFieldColors =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SearchFieldBackground,
        unfocusedContainerColor = SearchFieldBackground,
        focusedBorderColor = AccentRed,
        unfocusedBorderColor = Gray400.copy(alpha = 0.4f),
        focusedTextColor = OnBackgroundDark,
        unfocusedTextColor = OnBackgroundDark,
        cursorColor = OnBackgroundDark,
        focusedLabelColor = Gray400,
        unfocusedLabelColor = Gray400,
    )

/** Auth full red button: red at rest, white on focus, no zoom. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = !loading,
        colors = ButtonDefaults.colors(
            containerColor = AccentRed,
            contentColor = OnBackgroundDark,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
            disabledContainerColor = AccentRed.copy(alpha = 0.5f),
            disabledContentColor = OnBackgroundDark,
        ),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
    ) {
        // Full-width box with centered content: truly centers on X
        // and Y (the button's inner Row does not guarantee both axes).
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = OnBackgroundDark,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                // TvText (not material3): inherits the button's contentColor
                // (white at rest, dark on focus). With m3 the text ended up
                // white on white when focused.
                TvText(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Auth gray outlined button: transparent at rest, white on focus, no zoom. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AuthOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        colors = OutlinedButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = White90,
            focusedContainerColor = OnBackgroundDark,
            focusedContentColor = BackgroundDark,
        ),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            TvText(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Auth text link: gray at rest, red on focus + visible underline. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AuthLinkButton(
    text: AnnotatedString,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = if (focused) AccentRed else Gray400,
            focusedContainerColor = Color.Transparent,
            focusedContentColor = AccentRed,
        ),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = modifier.onFocusChanged { focused = it.isFocused },
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            TvText(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** "o" divider between auth buttons. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AuthDivider(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Gray400.copy(alpha = 0.3f)),
        )
        Text(
            text = "o",
            style = MaterialTheme.typography.bodyMedium,
            color = Gray400,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Gray400.copy(alpha = 0.3f)),
        )
    }
}

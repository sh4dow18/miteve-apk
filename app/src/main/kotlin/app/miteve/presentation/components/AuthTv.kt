package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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

/** Píldora pequeña borde rojo translúcido + texto rojo (cabeceras auth web). */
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
 * Campo de formulario auth: etiqueta mayúscula gris + OutlinedTextField con
 * fondo #061534. Anillo blanco exterior al enfocar (D-pad sin zoom); el ojo
 * de contraseña es un IconButton enfocable que alterna visibilidad.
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
) {
    var focused by remember { mutableStateOf(false) }
    var eyeFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val eyeFocusRequester = remember { FocusRequester() }
    // Columna propia: en un Row padre la unidad etiqueta+campo ocupa su peso
    // completo en vez de partirse en 4 hijos que encogen los inputs.
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = Gray400,
            maxLines = 1,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(text = hint, color = Gray400, maxLines = 1) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SearchFieldBackground,
                unfocusedContainerColor = SearchFieldBackground,
                focusedBorderColor = AccentRed,
                unfocusedBorderColor = Gray400.copy(alpha = 0.4f),
                focusedTextColor = OnBackgroundDark,
                unfocusedTextColor = OnBackgroundDark,
                cursorColor = OnBackgroundDark,
                focusedLabelColor = Gray400,
                unfocusedLabelColor = Gray400,
            ),
            visualTransformation = if (password && !showPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                onDone = { onImeAction() },
            ),
            trailingIcon = if (password) {
                {
                    IconButton(
                        onClick = onTogglePassword,
                        // CENTER se intercepta aquí mismo: en TV real el
                        // evento no siempre llega al clickable del botón.
                        // LEFT devuelve el foco al campo. El anillo muestra
                        // cuándo el ojo tiene el foco de verdad.
                        modifier = Modifier
                            .focusRequester(eyeFocusRequester)
                            .onFocusChanged { eyeFocused = it.isFocused }
                            .onPreviewKeyEvent { event ->
                                when {
                                    event.key == Key.DirectionCenter &&
                                        event.type == KeyEventType.KeyDown -> {
                                        onTogglePassword()
                                        true
                                    }
                                    event.key == Key.DirectionLeft &&
                                        event.type == KeyEventType.KeyDown -> {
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
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                // El texto consume RIGHT para mover el cursor y nunca suelta
                // el foco hacia el ojo: se intercepta y se mueve el foco ahí.
                .then(
                    if (password) {
                        Modifier.onPreviewKeyEvent { event ->
                            if (event.key == Key.DirectionRight && event.type == KeyEventType.KeyDown) {
                                eyeFocusRequester.requestFocus()
                                true
                            } else {
                                false
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .onFocusChanged { focused = it.isFocused }
                .border(
                    width = if (focused) 2.dp else 0.dp,
                    color = if (focused) OnBackgroundDark else Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                )
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
        )
    }
}

/** Botón rojo lleno auth: reposo rojo, foco blanco, sin zoom. */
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
        // Caja a ancho completo con contenido centrado: centra de verdad en X
        // e Y (el Row interno del botón no garantiza ambos ejes).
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
                // TvText (no material3): hereda el contentColor del botón
                // (blanco en reposo, oscuro en foco). Con m3 el texto quedaba
                // blanco sobre blanco al enfocar.
                TvText(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Botón outlined gris auth: reposo transparente, foco blanco, sin zoom. */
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

/** Link de texto auth: reposo gris, foco rojo + subrayado visible. */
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

/** Divisor "o" entre botones auth. */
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

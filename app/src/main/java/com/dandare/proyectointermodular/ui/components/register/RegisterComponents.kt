package com.dandare.proyectointermodular.ui.components.register

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dandare.proyectointermodular.data.model.GameTag
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.automirrored.filled.StarHalf

/**
 * Componentes reutilizables del formulario de registro y edición de elementos.
 *
 * Incluye chips de estado, encabezados de sección, la barra de estrellas interactiva,
 * el selector de etiquetas predefinidas y el sistema de etiquetas de usuario.
 *
 * @author Daniel González Molina
 */

/**
 * Chip de filtro para seleccionar el estado del elemento.
 *
 * @param selected `true` si este chip está seleccionado.
 * @param onClick Callback invocado al pulsar el chip.
 * @param label Texto de la opción de estado.
 * @param selectedColor Color de fondo cuando el chip está seleccionado.
 *
 * @author Daniel González Molina
 */
@Composable
fun StatusChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    selectedColor: Color
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = selectedColor,
            selectedLabelColor = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

/**
 * Encabezado de sección con icono y título en color primario.
 *
 * @param title Texto del título de la sección.
 * @param icon Icono representativo de la sección.
 *
 * @author Daniel González Molina
 */
@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Barra de valoración de 5 estrellas interactiva (escala 0–10).
 *
 * Muestra estrellas completas, medias y vacías. Al tocar la mitad izquierda de una
 * estrella se asigna el valor impar; la mitad derecha asigna el valor par.
 *
 * @param rating Valoración actual en la escala 0.0–10.0.
 * @param onRatingChange Callback invocado con el nuevo valor al pulsar una estrella.
 * @param modifier Modificador opcional de Compose.
 *
 * @author Daniel González Molina
 */
@Composable
fun StarRatingBar(
    rating: Double,
    onRatingChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        for (i in 1..5) {
            val starValue = i.toDouble() * 2
            val icon = when {
                rating >= starValue -> Icons.Filled.Star
                rating >= starValue - 1 -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Filled.StarOutline
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val isLeft = offset.x < size.width / 2
                            val newValue = if (isLeft) starValue - 1 else starValue
                            onRatingChange(newValue)
                        }
                    }
            )
        }
    }
}

/**
 * Selector de etiquetas predefinidas del sistema ([GameTag]).
 *
 * Muestra todas las categorías disponibles como [FilterChip] y permite seleccionar
 * o deseleccionar cada una.
 *
 * @param selectedTags Lista de etiquetas actualmente seleccionadas.
 * @param onTagsChange Callback invocado con la nueva lista al cambiar la selección.
 * @param modifier Modificador opcional de Compose.
 *
 * @author Daniel González Molina
 */
@Composable
fun DefaultTagSelector(
    selectedTags: List<GameTag>,
    onTagsChange: (List<GameTag>) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Game Categories", style = MaterialTheme.typography.labelLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GameTag.entries.forEach { tag ->
                FilterChip(
                    selected = selectedTags.contains(tag),
                    onClick = {
                        if (selectedTags.contains(tag)) {
                            onTagsChange(selectedTags - tag)
                        } else {
                            onTagsChange(selectedTags + tag)
                        }
                    },
                    label = { Text(tag.displayName) }
                )
            }
        }
    }
}

/**
 * Sistema de etiquetas personalizadas del usuario.
 *
 * Permite escribir y confirmar etiquetas (con Enter o el botón +) y eliminarlas
 * individualmente pulsando sobre el chip correspondiente.
 *
 * @param tags Lista de etiquetas actualmente asignadas.
 * @param onTagsChange Callback invocado con la lista actualizada al añadir o eliminar.
 * @param modifier Modificador opcional de Compose.
 *
 * @author Daniel González Molina
 */
@Composable
fun TagSystem(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var tagInput by remember { mutableStateOf("") }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("User Tags", style = MaterialTheme.typography.labelLarge)
        
        OutlinedTextField(
            value = tagInput,
            onValueChange = { tagInput = it },
            label = { Text("Add Tag (Press Enter or Click +)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                if (tagInput.isNotBlank() && !tags.contains(tagInput.trim())) {
                    onTagsChange(tags + tagInput.trim())
                    tagInput = ""
                }
            }),
            trailingIcon = {
                IconButton(onClick = {
                    if (tagInput.isNotBlank() && !tags.contains(tagInput.trim())) {
                        onTagsChange(tags + tagInput.trim())
                        tagInput = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Tag")
                }
            },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            tags.forEach { tag ->
                InputChip(
                    selected = true,
                    onClick = { onTagsChange(tags - tag) },
                    label = { Text(tag) },
                    trailingIcon = {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Remove Tag",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    border = null
                )
            }
        }
    }
}

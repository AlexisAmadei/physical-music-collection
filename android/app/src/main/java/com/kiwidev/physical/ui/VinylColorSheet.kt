package com.kiwidev.physical.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kiwidev.physical.R as AppR
import com.kiwidev.physical.data.Disc
import com.kiwidev.physical.data.VinylColor
import com.kiwidev.physical.data.shownFinish
import com.kiwidev.physical.data.shownSecondColor
import com.kiwidev.physical.data.shownVinylColor
import com.kiwidev.physical.data.waxSeed
import com.kiwidev.physical.data.withVinylColor

/**
 * The "Vinyle couleur" row of the form: a swatch of the wax and its summary ("Noir", "Rouge", "Marbré · Rouge et blanc").
 * Tapping it opens the [VinylColorSheet]. Mirrors the iOS `VinylColorRow`. Shown on vinyl Discs only.
 */
@Composable
fun VinylColorRow(d: Disc, onClick: () -> Unit) {
    val label = stringResource(AppR.string.form_vinyl_color)
    val summary = d.vinylColorSummary()
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                stateDescription = summary
                role = Role.Button
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        val color = d.shownVinylColor
        if (color != null) {
            FinishSwatch(d.shownFinish, color, d.shownSecondColor, d.waxSeed, Modifier.size(24.dp))
        } else {
            Box(Modifier.size(24.dp).clip(CircleShape).background(Color(VinylColor.BLACK.argb)).border(1.dp, Palette.Line, CircleShape))
        }
        Text(summary, color = Palette.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Palette.Line)
    }
}

/**
 * The Vinyl color, Finish and Second color of a Disc, with the Disc drawn on top as it will look out of its sleeve.
 * Works on a copy: OK hands it back, dismissing the sheet drops the changes. Mirrors the iOS `VinylColorSheet`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VinylColorSheet(d: Disc, onDone: (Disc) -> Unit, onDismiss: () -> Unit) {
    var edited by remember { mutableStateOf(d) }
    ModalBottomSheet(onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Palette.Surface) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(AppR.string.form_vinyl_color), style = Type.Title)
            // One slow turn every 8 s; still when animations are off.
            Vinyl(
                edited, spinning = !rememberReducedMotion(),
                Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp), degreesPerSecond = 45f,
            )
            VinylColorField(edited.vinylColor) { edited = edited.withVinylColor(it) }
            FinishField(edited) { edited = it }
            Button(
                { onDone(edited) }, Modifier.height(48.dp).align(Alignment.End), shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(Palette.Ink, Color.White),
                contentPadding = PaddingValues(horizontal = 24.dp),
            ) { Text(stringResource(AppR.string.ok), style = Type.Body, fontWeight = FontWeight.Medium) }
        }
    }
}

/**
 * The value of the "Vinyle couleur" row: "Noir" without a Vinyl color, the color when Solid ("Rouge"), else the Finish and
 * colors ("Marbré · Rouge et blanc"). Mirrors the iOS `Draft.vinylColorSummary(in:)`.
 */
@Composable
fun Disc.vinylColorSummary(): String = finishLine() ?: (shownVinylColor ?: VinylColor.BLACK).displayName()

/** "Vinyle couleur" switch; when on, a row of 24 dp dots, the picked one ringed. Off = black (null). */
@Composable
private fun VinylColorField(color: VinylColor?, onChange: (VinylColor?) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(AppR.string.form_vinyl_color))
        Switch(color != null, { onChange(if (it) VinylColor.RED else null) })
    }
    if (color == null) return
    Row(
        Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        VinylColor.firstChoices.forEach { c ->
            val on = c == color
            val colorName = c.displayName()
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .selectable(on, role = Role.RadioButton) { onChange(c) }
                    .semantics { contentDescription = colorName }
                    .border(2.dp, if (on) Palette.Ink else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(Color(c.argb)).border(1.dp, Palette.Line, CircleShape))
            }
        }
    }
}

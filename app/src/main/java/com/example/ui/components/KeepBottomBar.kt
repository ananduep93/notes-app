package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KeepYellow

@Composable
fun KeepBottomBar(
    onNewNoteClick: () -> Unit,
    onNewChecklistClick: () -> Unit,
    onNewColoredNoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .testTag("keep_bottom_bar"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "Take a note..." clickable pill/area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .clickable(onClick = onNewNoteClick)
                    .padding(horizontal = 16.dp)
                    .testTag("take_a_note_input_trigger"),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Take a note...",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Quick action: New checklist
            IconButton(
                onClick = onNewChecklistClick,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("new_checklist_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckBox,
                    contentDescription = "New checklist",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Quick action: Colored note
            IconButton(
                onClick = onNewColoredNoteClick,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("new_color_note_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = "Pick color for new note",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Keep FAB with + in iconic Google Keep yellow
            FloatingActionButton(
                onClick = onNewNoteClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("new_note_fab"),
                shape = CircleShape,
                containerColor = KeepYellow,
                contentColor = Color(0xFF202124),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create note",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

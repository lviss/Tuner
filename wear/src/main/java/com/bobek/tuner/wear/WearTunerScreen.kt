/*
 * This file is part of Tuner.
 * Copyright (C) 2026 Philipp Bobek <philipp.bobek@mailbox.org>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Tuner is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.bobek.tuner.wear

import android.Manifest.permission.RECORD_AUDIO
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.bobek.tuner.domain.DetectedNote
import com.bobek.tuner.domain.displayName
import com.bobek.tuner.ui.tuner.ITunerViewModel
import com.bobek.tuner.ui.tuner.TunerState
import kotlin.math.abs

@Composable
fun WearTunerScreen(viewModel: ITunerViewModel) {
    val context = LocalContext.current
    val state by viewModel.getTunerStateFlow().collectAsState()
    val referencePitch by viewModel.getReferencePitchFlow().collectAsState()
    val solfegeNotation by viewModel.getSolfegeNotationFlow().collectAsState()

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted) viewModel.startListening()
        }

    DisposableEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, RECORD_AUDIO) == PERMISSION_GRANTED) {
            viewModel.startListening()
        }
        onDispose { viewModel.stopListening() }
    }

    MaterialTheme {
        Box(
            modifier = Modifier.fillMaxSize().keepScreenOn().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                is TunerState.Idle ->
                    IdlePermissionContent(onGrantPermission = { permissionLauncher.launch(RECORD_AUDIO) })

                is TunerState.Listening ->
                    ListeningContent(
                        note = (state as TunerState.Listening).note,
                        solfegeNotation = solfegeNotation,
                        referencePitch = referencePitch,
                    )
            }
        }
    }
}

@Composable
private fun IdlePermissionContent(onGrantPermission: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.tuner_permission_rationale),
            textAlign = TextAlign.Center,
        )
        Button(onClick = onGrantPermission, modifier = Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.tuner_grant_permission))
        }
    }
}

@Composable
private fun ListeningContent(
    note: DetectedNote?,
    solfegeNotation: Boolean,
    referencePitch: Int,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (note != null) {
            val noteColor = centsColor(note.cents)
            Text(
                text = "${note.displayName(solfegeNotation)}${note.octave}",
                fontSize = 40.sp,
                color = noteColor,
            )
            Text(text = centsLabel(note.cents), color = noteColor)
        } else {
            Text(text = stringResource(R.string.tuner_listening))
        }
        Text(
            text = stringResource(R.string.reference_pitch_display, referencePitch),
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun centsColor(cents: Int): Color =
    when {
        abs(cents) < 5 -> MaterialTheme.colorScheme.primary
        abs(cents) < 20 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }

private fun centsLabel(cents: Int): String =
    when {
        cents > 0 -> "+${cents}¢"
        cents < 0 -> "${cents}¢"
        else -> "0¢"
    }

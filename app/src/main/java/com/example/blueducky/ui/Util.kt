package com.example.blueducky.ui

import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role

/** Clickable button with proper role semantics for screen readers. */
fun Modifier.clickableTap(onClick: () -> Unit): Modifier =
    this.clickable(role = Role.Button, onClick = onClick)

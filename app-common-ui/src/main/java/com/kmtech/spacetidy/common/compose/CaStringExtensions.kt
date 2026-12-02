package com.kmtech.spacetidy.common.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.kmtech.spacetidy.common.ca.CaString

@Composable
@ReadOnlyComposable
fun CaString.asComposable(): String = get(LocalContext.current)

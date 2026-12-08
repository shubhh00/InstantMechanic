package com.app.instantmechanic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.app.instantmechanic.resources.Res
import com.app.instantmechanic.resources.app_name
import org.jetbrains.compose.resources.stringResource

// Shown by androidApp until phase 5 and by iosApp until phase 6, which start Koin and use App().
@Composable
fun PlaceholderApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}

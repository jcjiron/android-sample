package com.jcjiron.androidsample.presentation.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jcjiron.androidsample.BuildConfig
import com.jcjiron.androidsample.R
import com.jcjiron.androidsample.presentation.theme.AndroidSampleTheme
import com.jcjiron.androidsample.presentation.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidSampleTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BuildInfoScreen(
                        info = BuildInfo.current(),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

/** Lo que Gradle escribió en BuildConfig al compilar. Cambia según el build type. */
data class BuildInfo(
    val applicationId: String,
    val versionName: String,
    val buildType: String,
    val baseUrl: String,
) {
    companion object {
        fun current() = BuildInfo(
            applicationId = BuildConfig.APPLICATION_ID,
            versionName = BuildConfig.VERSION_NAME,
            buildType = BuildConfig.BUILD_TYPE,
            baseUrl = BuildConfig.BASE_URL,
        )
    }
}

@Composable
fun BuildInfoScreen(info: BuildInfo, modifier: Modifier = Modifier) {
    // Ningún valor suelto: espacios, colores, letras y formas salen del tema.
    val dimens = AppTheme.dimens
    Column(
        modifier = modifier.padding(dimens.spaceLarge),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMedium)
    ) {
        Text(
            text = "Hola, Android",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = dimens.cardElevation),
        ) {
            Column(
                modifier = Modifier.padding(dimens.spaceMedium),
                verticalArrangement = Arrangement.spacedBy(dimens.spaceSmall)
            ) {
                Text(
                    text = stringResource(R.string.build_info_title),
                    style = MaterialTheme.typography.titleMedium
                )
                InfoRow(label = "applicationId", value = info.applicationId)
                InfoRow(label = "versionName", value = info.versionName)
                InfoRow(label = "buildType", value = info.buildType)
                InfoRow(label = "BASE_URL", value = info.baseUrl)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = AppTheme.codeTextStyle)
    }
}

private val PreviewInfo = BuildInfo(
    applicationId = "com.jcjiron.androidsample.debug",
    versionName = "1.0.0-debug",
    buildType = "debug",
    baseUrl = "https://rickandmortyapi.com/api/",
)

@Preview(name = "Claro", showBackground = true)
@Composable
fun BuildInfoScreenPreview() {
    AndroidSampleTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BuildInfoScreen(PreviewInfo)
        }
    }
}

@Preview(name = "Oscuro", showBackground = true)
@Composable
fun BuildInfoScreenDarkPreview() {
    AndroidSampleTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            BuildInfoScreen(PreviewInfo)
        }
    }
}

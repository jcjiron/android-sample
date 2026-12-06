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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jcjiron.androidsample.BuildConfig
import com.jcjiron.androidsample.R
import com.jcjiron.androidsample.presentation.theme.AndroidSampleTheme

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
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Hola, Android",
            style = MaterialTheme.typography.headlineMedium
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun BuildInfoScreenPreview() {
    AndroidSampleTheme {
        BuildInfoScreen(
            BuildInfo(
                applicationId = "com.jcjiron.androidsample.debug",
                versionName = "1.0.0-debug",
                buildType = "debug",
                baseUrl = "https://rickandmortyapi.com/api/",
            )
        )
    }
}

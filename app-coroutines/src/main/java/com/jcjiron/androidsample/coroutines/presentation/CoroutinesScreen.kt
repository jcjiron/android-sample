package com.jcjiron.androidsample.coroutines.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jcjiron.androidsample.coroutines.R
import com.jcjiron.androidsample.core.presentation.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoroutinesScreen(viewModel: CoroutinesViewModel = hiltViewModel()) {
    val log by viewModel.log.collectAsStateWithLifecycle()
    val running by viewModel.running.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.main_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            DemoList(
                running = running,
                onRun = viewModel::run,
                modifier = Modifier.weight(0.55f),
            )
            Console(
                lines = log,
                modifier = Modifier.weight(0.45f),
            )
        }
    }
}

@Composable
private fun DemoList(running: Demo?, onRun: (Demo) -> Unit, modifier: Modifier = Modifier) {
    val dimens = AppTheme.dimens
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(dimens.spaceMedium),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceSmall),
    ) {
        items(Demo.entries, key = { it.name }) { demo ->
            DemoCard(
                demo = demo,
                isRunning = demo == running,
                enabled = running == null,
                onClick = { onRun(demo) },
            )
        }
    }
}

@Composable
private fun DemoCard(demo: Demo, isRunning: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val dimens = AppTheme.dimens
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isRunning) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(dimens.spaceMedium),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceXSmall),
        ) {
            Text(text = demo.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = demo.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(if (isRunning) R.string.demo_running else R.string.demo_tap_to_run),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Consola: cada línea dice cuándo pasó (ms), en qué HILO corrió y qué pasó. */
@Composable
private fun Console(lines: List<LogLine>, modifier: Modifier = Modifier) {
    val dimens = AppTheme.dimens
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(dimens.spaceSmall),
        ) {
            if (lines.isEmpty()) {
                item {
                    Text(stringResource(R.string.console_empty), style = AppTheme.codeTextStyle)
                }
            }
            itemsIndexed(lines) { _, line ->
                Text(
                    text = stringResource(R.string.console_line, line.elapsedMillis, line.thread, line.message),
                    style = AppTheme.codeTextStyle,
                )
            }
        }
    }
}

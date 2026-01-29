package com.beryl.esg.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.beryl.esg.*
import com.beryl.berylandroid.R
import com.beryl.berylandroid.ui.theme.BerylDarkBackground
import com.beryl.berylandroid.ui.theme.BerylDarkText

@Composable
fun ESGCityPeriodScreen(vm: ESGViewModel = viewModel()) {

    val result by vm.result.collectAsState()
    val isDark = isSystemInDarkTheme()
    val backgroundColor = if (isDark) BerylDarkBackground else MaterialTheme.colorScheme.background
    val contentColor = MaterialTheme.colorScheme.onBackground
    val secondaryTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
    val cityToken = stringResource(R.string.esg_city_token)

    LaunchedEffect(Unit) {
        vm.loadFromApi("Abidjan", "2026-01-26")
    }

    Surface(
        color = backgroundColor,
        contentColor = contentColor,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            @Composable
            fun DarkMetricBlock(title: String, value: String, subtitle: String) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                }
            }

            @Composable
            fun DarkMessageBlock(message: String) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Text(
                text = stringResource(R.string.esg_city_period_title),
                style = MaterialTheme.typography.titleLarge,
                color = contentColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            result?.let {
                if (isDark) {
                    DarkMetricBlock(
                        title = stringResource(R.string.esg_city_title),
                        value = it.messageAoq.substringAfter(cityToken).substringBefore(","),
                        subtitle = it.classeImpact.name
                    )
                    DarkMetricBlock(
                        title = stringResource(R.string.esg_period_title),
                        value = stringResource(R.string.esg_period_value),
                        subtitle = stringResource(R.string.esg_period_subtitle)
                    )
                    DarkMetricBlock(
                        title = stringResource(R.string.esg_score_title),
                        value = "${it.scoreEsg}",
                        subtitle = stringResource(R.string.esg_impact_index_subtitle)
                    )
                    Text(
                        text = stringResource(R.string.esg_summary_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    DarkMessageBlock(message = it.messageAoq)
                } else {
                    ESGMetricCard(
                        title = stringResource(R.string.esg_city_title),
                        value = it.messageAoq.substringAfter(cityToken).substringBefore(","),
                        subtitle = it.classeImpact.name
                    )

                    ESGMetricCard(
                        title = stringResource(R.string.esg_period_title),
                        value = stringResource(R.string.esg_period_value),
                        subtitle = stringResource(R.string.esg_period_subtitle)
                    )

                    ESGMetricCard(
                        title = stringResource(R.string.esg_score_title),
                        value = "${it.scoreEsg}",
                        subtitle = stringResource(R.string.esg_impact_index_subtitle)
                    )

                    Text(
                        text = stringResource(R.string.esg_summary_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = secondaryTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    AOQMessageCard(message = it.messageAoq)
                }
            }
        }
    }
}

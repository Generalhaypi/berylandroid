package com.beryl.esg.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.beryl.berylandroid.R
import com.beryl.berylandroid.ui.theme.BerylDarkBackground
import com.beryl.berylandroid.ui.theme.BerylDarkText
import com.beryl.berylandroid.ui.theme.premiumButtonColors
import com.beryl.berylandroid.ui.theme.premiumButtonModifier
import com.beryl.esg.*
import com.beryl.esg.export.*

@Composable
fun ESGDashboardScreen(
    vm: ESGViewModel = viewModel(),
    navController: NavController
) {

    val result by vm.result.collectAsState()
    val context = LocalContext.current
    val isDarkTheme = isSystemInDarkTheme()
    val backgroundColor = if (isDarkTheme) BerylDarkBackground else MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground
    val buttonTextColor = MaterialTheme.colorScheme.onPrimary
    val avoidToken = stringResource(R.string.esg_avoid_token)

    LaunchedEffect(Unit) {
        vm.loadFromApi("Abidjan", "2026-01-26")
    }

    Surface(
        color = backgroundColor,
        contentColor = textColor,
        modifier = Modifier.fillMaxSize()
    ) {
        CompositionLocalProvider(LocalContentColor provides textColor) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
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
                    text = stringResource(R.string.esg_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = textColor
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (result == null) {
                    Text(
                        text = stringResource(R.string.esg_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                } else {
                    result?.let { itResult ->
                        if (isDarkTheme) {
                            DarkMetricBlock(
                                title = stringResource(R.string.esg_score_title),
                                value = "${itResult.scoreEsg}",
                                subtitle = itResult.classeImpact.name
                            )
                            DarkMetricBlock(
                                title = stringResource(R.string.esg_co2_avoided_title),
                                value = "${itResult.messageAoq.substringAfter(avoidToken).substringBefore(" kg")}",
                                subtitle = stringResource(R.string.esg_co2_unit)
                            )
                            DarkMetricBlock(
                                title = stringResource(R.string.esg_impact_priority_title),
                                value = "${itResult.priorite}",
                                subtitle = stringResource(R.string.esg_decision_level_subtitle)
                            )
                            DarkMessageBlock(message = itResult.messageAoq)
                        } else {
                            ESGMetricCard(
                                title = stringResource(R.string.esg_score_title),
                                value = "${itResult.scoreEsg}",
                                subtitle = itResult.classeImpact.name
                            )

                            ESGMetricCard(
                                title = stringResource(R.string.esg_co2_avoided_title),
                                value = "${itResult.messageAoq.substringAfter(avoidToken).substringBefore(" kg")}",
                                subtitle = stringResource(R.string.esg_co2_unit)
                            )

                            ESGMetricCard(
                                title = stringResource(R.string.esg_impact_priority_title),
                                value = "${itResult.priorite}",
                                subtitle = stringResource(R.string.esg_decision_level_subtitle)
                            )

                            AOQMessageCard(message = itResult.messageAoq)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val record = ESGAuditRecord(
                                    ville = "Abidjan",
                                    periode = "Aujourd’hui",
                                    kmVerts = 42.0,
                                    co2EviteKg = 18.0,
                                    scoreEsg = itResult.scoreEsg,
                                    classeImpact = itResult.classeImpact.name,
                                    messageAoq = itResult.messageAoq
                                )

                                val exporter = ESGAuditExporter(context)
                                val file = exporter.exportToCSV(record)

                                Toast.makeText(
                                    context,
                                    context.getString(R.string.esg_export_success, file.name),
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            colors = premiumButtonColors(),
                            modifier = premiumButtonModifier(Modifier.fillMaxWidth())
                        ) {
                            Text(stringResource(R.string.esg_export_report), color = buttonTextColor)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { navController.navigate("esg_co2") },
                            colors = premiumButtonColors(),
                            modifier = premiumButtonModifier(Modifier.fillMaxWidth())
                        ) {
                            Text(stringResource(R.string.esg_view_co2_counter), color = buttonTextColor)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { navController.navigate("esg_city_period") },
                            colors = premiumButtonColors(),
                            modifier = premiumButtonModifier(Modifier.fillMaxWidth())
                        ) {
                            Text(stringResource(R.string.esg_view_city_impact), color = buttonTextColor)
                        }
                    }
                }
            }
        }
    }
}

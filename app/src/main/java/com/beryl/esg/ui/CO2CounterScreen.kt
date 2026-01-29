package com.beryl.esg.ui

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.beryl.esg.*
import com.beryl.berylandroid.R
import com.beryl.berylandroid.ui.theme.BerylDarkBackground
import com.beryl.berylandroid.ui.theme.BerylDarkText
import com.beryl.berylandroid.ui.theme.BerylGreen
import com.beryl.berylandroid.ui.theme.premiumButtonModifier

@Composable
fun CO2CounterScreen(vm: ESGViewModel = viewModel()) {

    val result by vm.result.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    val backgroundColor = if (isDarkTheme) BerylDarkBackground else MaterialTheme.colorScheme.background
    val accentColor = if (isDarkTheme) BerylDarkText else BerylGreen
    val primaryTextColor = MaterialTheme.colorScheme.onBackground
    val secondaryTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
    val dividerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
    val cardBackground = if (isDarkTheme) backgroundColor else MaterialTheme.colorScheme.surface
    val skeletonPrimary = if (isDarkTheme) backgroundColor else Color(0xFFE9EFEA)
    val skeletonSecondary = if (isDarkTheme) backgroundColor else Color(0xFFEFF3EF)
    val skeletonCard = if (isDarkTheme) backgroundColor else Color(0xFFF5F7F5)
    val avoidToken = stringResource(R.string.esg_avoid_token)

    LaunchedEffect(Unit) {
        vm.loadFromApi("Abidjan", "2026-01-26")
    }

    Surface(
        color = backgroundColor,
        contentColor = primaryTextColor,
        modifier = Modifier.fillMaxSize()
    ) {
        val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Button(
                onClick = { backDispatcher?.onBackPressed() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BerylGreen,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = premiumButtonModifier()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_back),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.esg_co2_counter_title),
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (result == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = skeletonPrimary,
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Spacer(modifier = Modifier.size(width = 200.dp, height = 48.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = skeletonSecondary,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Spacer(modifier = Modifier.size(width = 140.dp, height = 20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    color = skeletonCard,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Surface(color = skeletonPrimary, shape = RoundedCornerShape(12.dp)) {
                            Spacer(modifier = Modifier.size(width = 220.dp, height = 14.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(color = skeletonPrimary, shape = RoundedCornerShape(12.dp)) {
                            Spacer(modifier = Modifier.size(width = 180.dp, height = 14.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(color = skeletonPrimary, shape = RoundedCornerShape(12.dp)) {
                            Spacer(modifier = Modifier.size(width = 120.dp, height = 14.dp))
                        }
                    }
                }
            } else {
                val data = result!!
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${data.messageAoq.substringAfter(avoidToken).substringBefore(" kg")}",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.esg_co2_avoided_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = secondaryTextColor,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Divider(
                        thickness = 1.dp,
                        color = dividerColor
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.esg_equivalent_trees, data.priorite * 2),
                        style = MaterialTheme.typography.bodyLarge,
                        color = primaryTextColor
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Divider(thickness = 1.dp, color = dividerColor)

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = cardBackground,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = data.messageAoq,
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryTextColor,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

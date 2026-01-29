package com.beryl.berylandroid.ui.community.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.beryl.berylandroid.ui.theme.BerylDarkText
import com.beryl.berylandroid.ui.theme.BerylGreen
import com.beryl.berylandroid.ui.theme.premiumCardBorder
import com.beryl.berylandroid.ui.theme.premiumCardColors
import com.beryl.berylandroid.viewmodel.community.CommunityViewModel
import com.beryl.berylandroid.ui.community.CommunityDestination
import com.beryl.berylandroid.ui.community.safeNavigate
import com.beryl.berylandroid.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatScreen(navController: NavHostController, viewModel: CommunityViewModel) {
    var search by remember { mutableStateOf("") }
    val isDark = isSystemInDarkTheme()
    val contacts = viewModel.contacts.filter {
        it.contains(search, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        TopAppBar(
            title = {
                Text(
                    stringResource(R.string.new_chat_title),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text(stringResource(R.string.new_chat_search_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.new_chat_search_content_description)) },
            shape = CircleShape
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(contacts) { contact ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (isDark) 12.dp else 6.dp, shape = RoundedCornerShape(20.dp))
                        .clickable {
                        val id = viewModel.createConversation(contact)
                        navController.safeNavigate(CommunityDestination.ChatDetail.createRoute(id)) {
                            launchSingleTop = true
                            popUpTo(CommunityDestination.ChatHome.route) { inclusive = false }
                        }
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = premiumCardColors(),
                    border = premiumCardBorder()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = contact,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            val id = viewModel.createConversation(contact)
                            navController.safeNavigate(CommunityDestination.ChatDetail.createRoute(id)) {
                            launchSingleTop = true
                            popUpTo(CommunityDestination.ChatHome.route) { inclusive = false }
                            }
                        }) {
                            Text(stringResource(R.string.new_chat_start_action), color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
        }
    }
}

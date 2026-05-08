package com.rom.chamaup.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rom.chamaup.data.local.entity.Chama
import com.rom.chamaup.viewmodel.AuthViewModel
import com.rom.chamaup.viewmodel.ChamaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectChamaScreen(
    authViewModel: AuthViewModel,
    chamaViewModel: ChamaViewModel,
    onChamaSelected: () -> Unit,
    onNavigateToRegisterChama: () -> Unit,
    onLogout: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val myChamas by chamaViewModel.myChamas.collectAsState()
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            chamaViewModel.fetchMyChamas(currentUser!!.id)
            isLoading = false
        } else if (!authViewModel.isloggedin()) {
            // If we are not logged in, we shouldn't be here
            onLogout()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Chamas", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                    if (currentUser?.role == "ADMIN") {
                        IconButton(onClick = onNavigateToRegisterChama) {
                            Icon(Icons.Default.Add, contentDescription = "Register New Chama")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentUser?.role == "ADMIN") {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToRegisterChama,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Create New Chama") }
                )
            }
        }
    ) { padding ->
        if (isLoading && currentUser == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (myChamas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Group,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "You don't belong to any Chama yet.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    if (currentUser?.role == "ADMIN") {
                        Text(
                            "As an Admin, you can create your first Chama to get started.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Button(onClick = onNavigateToRegisterChama, modifier = Modifier.padding(top = 24.dp)) {
                            Text("Register First Chama")
                        }
                    } else {
                        Text(
                            "Please contact your Chama Admin to be added to a group.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myChamas) { chama ->
                    ChamaItem(chama = chama) {
                        chamaViewModel.selectChama(chama.id)
                        onChamaSelected()
                    }
                }
            }
        }
    }
}

@Composable
fun ChamaItem(chama: Chama, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Group, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(chama.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (chama.description.isNotBlank()) {
                    Text(
                        chama.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

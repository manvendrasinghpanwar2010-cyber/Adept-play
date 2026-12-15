package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MessageBanner
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageSingleTournamentScreen(viewModel: MainViewModel) {
    val tournamentId = viewModel.selectedAdminTournamentId
    val tournament = viewModel.tournaments.find { it.id == tournamentId }

    var roomIdInput by remember(tournament) { mutableStateOf(tournament?.roomId ?: "") }
    var roomPassInput by remember(tournament) { mutableStateOf(tournament?.roomPassword ?: "") }
    var statusInput by remember(tournament) { mutableStateOf(tournament?.status ?: "Upcoming") }

    var selectedWinnerUserId by remember { mutableStateOf<String?>(null) }
    var expandedDropdown by remember { mutableStateOf(false) }

    val joinedParticipants = viewModel.participants.filter { it.tournamentId == tournamentId }
    val joinedUsers = joinedParticipants.mapNotNull { p -> viewModel.users.find { it.id == p.userId } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tournament?.title ?: "Manage Tournament") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.setScreen("admin_main") }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        if (tournament == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Tournament not found.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MessageBanner(message = viewModel.message, isError = viewModel.isError, onDismiss = { viewModel.clearMessage() })

                // Room Credentials Form
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("🔑 Room Credentials & Status", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)

                        OutlinedTextField(
                            value = roomIdInput,
                            onValueChange = { roomIdInput = it },
                            label = { Text("Room ID") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = roomPassInput,
                            onValueChange = { roomPassInput = it },
                            label = { Text("Room Password") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { statusInput = "Upcoming" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = if (statusInput == "Upcoming") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface)
                            ) {
                                Text("Upcoming")
                            }
                            Button(
                                onClick = { statusInput = "Live" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = if (statusInput == "Live") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surface)
                            ) {
                                Text("Live")
                            }
                            Button(
                                onClick = { statusInput = "Completed" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = if (statusInput == "Completed") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface)
                            ) {
                                Text("Completed")
                            }
                        }

                        Button(
                            onClick = { viewModel.updateTournamentRoom(tournament.id, roomIdInput, roomPassInput, statusInput) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Update Room & Status")
                        }
                    }
                }

                // Participants & Winner Declaration
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("🏆 Declare Winner & Distribute Prize", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Prize Pool: ₹${tournament.prizePool}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)

                        if (joinedUsers.isEmpty()) {
                            Text("No users have joined this tournament yet.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        } else {
                            // Dropdown for winner selection
                            ExposedDropdownMenuBox(
                                expanded = expandedDropdown,
                                onExpandedChange = { expandedDropdown = !expandedDropdown }
                            ) {
                                OutlinedTextField(
                                    value = joinedUsers.find { it.id == selectedWinnerUserId }?.username ?: "Select Winner Participant",
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedDropdown,
                                    onDismissRequest = { expandedDropdown = false }
                                ) {
                                    joinedUsers.forEach { u ->
                                        DropdownMenuItem(
                                            text = { Text("${u.username} (${u.email})") },
                                            onClick = {
                                                selectedWinnerUserId = u.id
                                                expandedDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    if (selectedWinnerUserId != null) {
                                        viewModel.declareWinner(tournament.id, selectedWinnerUserId!!)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = selectedWinnerUserId != null && tournament.status != "Completed",
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Declare Winner & Credit Prize (₹${tournament.prizePool})", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Joined Participants List
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("👥 Joined Participants (${joinedUsers.size})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (joinedUsers.isEmpty()) {
                            Text("None", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            joinedUsers.forEach { u ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(u.username, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    Text("Balance: ₹${u.walletBalance}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

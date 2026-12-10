package com.example.selectivecallforwarder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.content.Context

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("rules", Context.MODE_PRIVATE)
        setContent {
            MaterialTheme {
                var destination by remember { mutableStateOf(prefs.getString("destination", "") ?: "") }
                var newNumber by remember { mutableStateOf("") }
                var whitelist by remember {
                    mutableStateOf(prefs.getStringSet("whitelist", emptySet())?.toList()?.sorted() ?: emptyList())
                }
                var notice by remember { mutableStateOf("Setup only: carrier-side selective forwarding has not been verified.") }

                Scaffold { padding ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text("Selective Call Forwarder", style = MaterialTheme.typography.headlineSmall)
                            Text("Ethio Telecom • Single SIM", style = MaterialTheme.typography.bodyMedium)
                        }
                        item {
                            OutlinedTextField(
                                value = destination,
                                onValueChange = { destination = it },
                                label = { Text("Forwarding destination") },
                                placeholder = { Text("+2519XXXXXXXX") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    prefs.edit().putString("destination", destination.trim()).apply()
                                    notice = "Destination saved locally. No forwarding has been activated."
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) { Text("Save destination") }
                        }
                        item {
                            HorizontalDivider()
                            Text("Numbers that must ring normally", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = newNumber,
                                onValueChange = { newNumber = it },
                                label = { Text("Phone number") },
                                placeholder = { Text("+2519XXXXXXXX") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val n = newNumber.trim()
                                    if (n.isNotBlank() && n !in whitelist) {
                                        whitelist = (whitelist + n).sorted()
                                        prefs.edit().putStringSet("whitelist", whitelist.toSet()).apply()
                                        newNumber = ""
                                        notice = "Whitelist updated."
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) { Text("Add exception") }
                        }
                        items(whitelist) { number ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(number, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    whitelist = whitelist - number
                                    prefs.edit().putStringSet("whitelist", whitelist.toSet()).apply()
                                }) { Text("Remove") }
                            }
                        }
                        item {
                            HorizontalDivider()
                            Text("Forwarding status", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Not active. Android apps cannot redirect an individual cellular call to another number using public Android APIs. The mobile network must provide selective call forwarding. Standard unconditional forwarding would also forward your exception contacts.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(notice, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

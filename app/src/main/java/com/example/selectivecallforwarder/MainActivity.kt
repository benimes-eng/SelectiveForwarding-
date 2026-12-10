package com.example.selectivecallforwarder

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferences = getSharedPreferences("rules", Context.MODE_PRIVATE)

        setContent {
            MaterialTheme {
                var destination by remember {
                    mutableStateOf(preferences.getString("destination", "").orEmpty())
                }
                var newNumber by remember { mutableStateOf("") }
                var whitelist by remember {
                    mutableStateOf<List<String>>(
                        preferences.getStringSet("whitelist", emptySet())
                            .orEmpty()
                            .toList()
                            .sorted()
                    )
                }
                var notice by remember {
                    mutableStateOf("Setup only: carrier-side selective forwarding has not been verified.")
                }

                Scaffold { innerPadding ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Selective Call Forwarder",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Ethio Telecom • Single SIM",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = destination,
                                onValueChange = { destination = it },
                                label = { Text("Forwarding destination") },
                                placeholder = { Text("+2519XXXXXXXX") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    preferences.edit()
                                        .putString("destination", destination.trim())
                                        .apply()
                                    notice = "Destination saved locally. No forwarding has been activated."
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Save destination")
                            }
                        }

                        item {
                            HorizontalDivider()
                            Text(
                                text = "Numbers that must ring normally",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = newNumber,
                                onValueChange = { newNumber = it },
                                label = { Text("Phone number") },
                                placeholder = { Text("+2519XXXXXXXX") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    val number = newNumber.trim()
                                    if (number.isNotEmpty() && number !in whitelist) {
                                        val updated = (whitelist + number).distinct().sorted()
                                        whitelist = updated
                                        preferences.edit()
                                            .putStringSet("whitelist", updated.toSet())
                                            .apply()
                                        newNumber = ""
                                        notice = "Exception list updated."
                                    } else if (number.isEmpty()) {
                                        notice = "Enter a phone number first."
                                    } else {
                                        notice = "That number is already in the exception list."
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Add exception")
                            }
                        }

                        items(items = whitelist, key = { it }) { number ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = number, modifier = Modifier.weight(1f))
                                TextButton(
                                    onClick = {
                                        val updated = whitelist.filterNot { it == number }
                                        whitelist = updated
                                        preferences.edit()
                                            .putStringSet("whitelist", updated.toSet())
                                            .apply()
                                        notice = "Removed $number from the exception list."
                                    }
                                ) {
                                    Text("Remove")
                                }
                            }
                        }

                        item {
                            HorizontalDivider()
                            Text(
                                text = "Forwarding status",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Not active. Android's public call-screening API can allow or block calls, but cannot redirect an individual cellular call to another phone number. The mobile network must provide selective call forwarding. Standard unconditional forwarding would also forward your exception contacts.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = notice,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.matchly.predictions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OddsCalculatorScreen(onBack: () -> Unit) {
    var oddsText by remember { mutableStateOf("") }
    var stakeText by remember { mutableStateOf("") }

    val totalOdds = oddsText.split("+", ",", " ").mapNotNull { it.toDoubleOrNull() }.fold(1.0) { acc, d -> acc * d }
    val possibleWin = if (stakeText.isNotBlank()) totalOdds * (stakeText.toDoubleOrNull() ?: 0.0) else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Earnings Calculator", color = Color.White, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F1216))
            )
        },
        containerColor = Color(0xFF0F1216)
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Calculate, null, tint = Color(0xFF00E676), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = oddsText,
                onValueChange = { oddsText = it },
                label = { Text("Odds (e.g. 1.50 + 2.10)") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Use + or space between odds") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00E676), unfocusedBorderColor = Color.Gray
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = stakeText,
                onValueChange = { stakeText = it },
                label = { Text("Your Stake (Amount)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00E676), unfocusedBorderColor = Color.Gray
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2228)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ESTIMATED RETURN", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = String.format(Locale.US, "%.2f", possibleWin),
                        color = Color(0xFF00E676),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total Odds: ${String.format(Locale.US, "%.2f", totalOdds)}", color = Color.White)
                }
            }
        }
    }
}

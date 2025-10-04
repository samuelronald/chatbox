package com.example.sudoku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(onStart: (String) -> Unit) {
	Column(
		modifier = Modifier.fillMaxSize().padding(24.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
	) {
		Text("Sudoku")
		Button(onClick = { onStart("debutant") }) { Text("Débutant") }
		Button(onClick = { onStart("moyen") }) { Text("Moyen") }
		Button(onClick = { onStart("pro") }) { Text("Pro") }
		Button(onClick = { onStart("expert") }) { Text("Expert") }
	}
}
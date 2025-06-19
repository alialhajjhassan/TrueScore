package org.example.truescore.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.example.truescore.data.model.Team

@Composable
fun TeamSearchBar(
    searchQuery: String,
    searchResults: List<Team>,
    onQueryChange: (String) -> Unit,
    onTeamSelected: (Team) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                onQueryChange(it)
                expanded = true
            },
            label = { Text("Search teams") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        DropdownMenu(
            expanded = expanded && searchResults.isNotEmpty(),
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            searchResults.forEach { team ->
                DropdownMenuItem(
                    text = { Text(team.teamName) },
                    onClick = {
                        onTeamSelected(team)
                        onQueryChange("") // clear search field
                        expanded = false
                    }
                )
            }
        }
    }
}

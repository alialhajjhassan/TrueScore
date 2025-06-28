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
import androidx.compose.ui.platform.LocalContext
import org.example.truescore.R
import org.example.truescore.data.model.Team

//

@Composable
fun TeamSearchBar(
    searchQuery: String,
    searchResults: List<Team>,
    onQueryChange: (String) -> Unit,
    onTeamSelected: (Team) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                onQueryChange(it)
                expanded = true
            },
            label = { Text(context.getString(R.string.search_teams)) },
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

//
//@Composable
//fun TeamSearchBar(
//    searchQuery: String,
//    searchResults: List<Team>,
//    onQueryChange: (String) -> Unit,
//    onTeamSelected: (Team) -> Unit
//) {
//    var expanded by remember { mutableStateOf(false) }
//
//    Column(modifier = Modifier.fillMaxWidth()) {
//        OutlinedTextField(
//            value = searchQuery,
//            onValueChange = {
//                onQueryChange(it)
//                expanded = true
//            },
//            leadingIcon = {
//                Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
//            },
//            label = { Text("Search teams") },
//            shape = RoundedCornerShape(16.dp),
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedBorderColor = MaterialTheme.colorScheme.primary,
//                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
//                cursorColor = MaterialTheme.colorScheme.primary
//            ),
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(8.dp)
//        )
//
//        AnimatedVisibility(
//            visible = expanded && searchResults.isNotEmpty(),
//            enter = expandVertically() + fadeIn(),
//            exit =
//                shrinkVertically() + fadeOut()
//        ) {
//            Surface(
//                tonalElevation = 4.dp,
//                shape = RoundedCornerShape(12.dp),
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 8.dp)
//            ) {
//                Column {
//                    searchResults.forEach { team ->
//                        DropdownMenuItem(
//                            text = { Text(team.teamName) },
//                            onClick = {
//                                onTeamSelected(team)
//                                onQueryChange("")
//                                expanded = false
//                            }
//                        )
//                    }
//                }
//            }
//        }
//    }
//}

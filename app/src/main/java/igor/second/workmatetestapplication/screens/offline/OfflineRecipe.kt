package igor.second.workmatetestapplication.screens.offline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import igor.second.workmatetestapplication.settings.roomDB.DataRoom
import igor.second.workmatetestapplication.settings.roomDB.ViewModelRoom

@Composable
fun OfflineRecipe(
    searchQuery: String,
    onRecipeSelect: (DataRoom) -> Unit,
    viewModelRoom: ViewModelRoom
) {
    val filteredItems by viewModelRoom.filteredItemList.collectAsState()
    val currentFilter by viewModelRoom.currentDishTypeFilter.collectAsState()
    val uniqueDishTypes by remember { mutableStateOf(viewModelRoom.getUniqueDishTypes()) }

    LaunchedEffect(searchQuery) {
        viewModelRoom.searchItems(searchQuery)
    }

    Column {
        if (uniqueDishTypes.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = currentFilter == null,
                        onClick = { viewModelRoom.clearFilters() },
                        label = { Text("All") }
                    )
                }
                items(uniqueDishTypes) { dishType ->

                    FilterChip(
                        selected = currentFilter == dishType,
                        onClick = {
                            viewModelRoom.filterByDishType(
                                if (currentFilter == dishType) null else dishType
                            )
                        },
                        label = { Text("$dishType (${filteredItems.size})") }
                    )
                }
            }
        }

        LazyColumn {
            items(filteredItems) { item ->
                OfflineRecipeCard(
                    item = item,
                    onClick = { onRecipeSelect(item) }
                )
            }
        }
    }
}
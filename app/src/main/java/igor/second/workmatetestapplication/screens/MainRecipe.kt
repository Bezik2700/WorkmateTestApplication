package igor.second.workmatetestapplication.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import igor.second.workmatetestapplication.screens.offline.OfflineRecipe
import igor.second.workmatetestapplication.screens.offline.OfflineRecipeInformation
import igor.second.workmatetestapplication.screens.online.OnlineRecipe
import igor.second.workmatetestapplication.screens.online.OnlineRecipeInformation
import igor.second.workmatetestapplication.settings.api.RecipeViewModel
import igor.second.workmatetestapplication.settings.roomDB.DataRoom
import igor.second.workmatetestapplication.settings.roomDB.ViewModelRoom

@Composable
fun MainRecipe() {

    var selectedRecipeId by remember { mutableStateOf<Int?>(null) }
    var selectedOfflineRecipe by remember { mutableStateOf<DataRoom?>(null) }

    val viewModelRoom: ViewModelRoom = viewModel(factory = ViewModelRoom.factory)
    val recipeViewModel: RecipeViewModel = viewModel()

    val recipes by recipeViewModel.filteredRecipes.collectAsState()
    val categories by recipeViewModel.categories.collectAsState()
    val selectedCategory by recipeViewModel.selectedCategory.collectAsState()
    val isLoading by recipeViewModel.isLoading.collectAsState()
    val error by recipeViewModel.error.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var offlineModeEnabled by remember { mutableStateOf(false) }

    if (selectedRecipeId != null) {
        OnlineRecipeInformation(
            recipeId = selectedRecipeId!!,
            onBackClick = { selectedRecipeId = null }
        )
        return
    }

    val currentOfflineRecipe = selectedOfflineRecipe
    if (currentOfflineRecipe != null) {
        OfflineRecipeInformation(
            item = currentOfflineRecipe,
            onBackClick = { selectedOfflineRecipe = null },
            onClickDelete = {
                viewModelRoom.deleteItem(it)
                selectedOfflineRecipe = null
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    offlineModeEnabled = !offlineModeEnabled
                    selectedOfflineRecipe = null
                    searchQuery = ""
                    if (offlineModeEnabled) {
                        viewModelRoom.clearFilters()
                    } else {
                        recipeViewModel.clearFilters()
                    }
                }
            ) {
                Text(if (offlineModeEnabled) "Online" else "Offline")
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search recipes...") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        if (offlineModeEnabled) {
                            viewModelRoom.clearFilters()
                        } else {
                            recipeViewModel.clearFilters()
                        }
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            }
        )
        Button(
            onClick = {
                if (!offlineModeEnabled) {
                    recipeViewModel.loadRecipes(searchQuery)
                }
                searchQuery = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Search Recipes")
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        if (error != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Error: $error", color = Color.Red)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { recipeViewModel.clearError() }) {
                        Text("Try Again")
                    }
                }
            }
        }

        if (offlineModeEnabled) {
            OfflineRecipe(
                searchQuery = searchQuery,
                onRecipeSelect = { recipe -> selectedOfflineRecipe = recipe },
                viewModelRoom = viewModelRoom
            )
        } else {
            OnlineRecipe(
                recipes = recipes,
                onRecipeClick = { recipeId -> selectedRecipeId = recipeId },
                onSwitchToOffline = { offlineModeEnabled = true },
                isLoading = isLoading,
                error = error,
                categories = categories,
                selectedCategory = selectedCategory,
                onCategorySelected = { category ->
                    recipeViewModel.filterByCategory(category)
                },
                onClearCategory = {
                    recipeViewModel.clearFilters()
                }
            )
        }
    }
}

package igor.second.workmatetestapplication.screens.online

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import igor.second.workmatetestapplication.settings.api.RecipeViewModel
import igor.second.workmatetestapplication.settings.api.Result
import igor.second.workmatetestapplication.settings.roomDB.ViewModelRoom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineRecipeInformation(
    recipeId: Int,
    onBackClick: () -> Unit,
    viewModel: RecipeViewModel = viewModel()
){

    val viewModelRoom: ViewModelRoom = viewModel(factory = ViewModelRoom.factory)
    val detailedRecipeState by viewModel.detailedRecipeState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(recipeId) {
        viewModel.loadRecipeDetails(recipeId)
    }

    Column {
        when (val state = detailedRecipeState) {
            null -> {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is Result.Success -> {
                val recipe = state.data
                LazyColumn(modifier = Modifier.padding()) {
                    item {
                        Row (
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp)
                        ) {
                            Button(onClick = onBackClick) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Button(onClick = {
                                viewModelRoom.dishTypes.value = recipe.dishTypes.joinToString(", ")
                                viewModelRoom.instruction.value = recipe.instructions
                                viewModelRoom.extendedIngredients.value = recipe.extendedIngredients.joinToString("\n")
                                viewModelRoom.image.value = recipe.image
                                viewModelRoom.title.value = recipe.title
                                viewModelRoom.readyInMinutes.value = recipe.readyInMinutes.toString()
                                viewModelRoom.servings.value = recipe.servings.toString()
                                viewModelRoom.insertItem()
                            }) {
                                Text("Save")
                            }
                        }
                    }
                    item {
                        AsyncImage(
                            model = recipe.image,
                            contentDescription = "recipe image",
                            modifier = Modifier.fillMaxWidth().height(250.dp)
                        )
                    }

                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = recipe.title)
                            Row (
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Text("${recipe.readyInMinutes} min")
                                Text("${recipe.servings} servings")
                            }

                            Text(text = "Ingredients")
                            recipe.extendedIngredients.forEach { ingredient ->
                                Text("- ${ingredient.original}")
                            }
                            Text(text = "Instructions", modifier = Modifier.padding(top = 16.dp))
                            Text(recipe.instructions)
                        }
                    }
                }
            }

            is Result.Failure -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Error: ${state.exception.message}")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadRecipeDetails(recipeId) }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}
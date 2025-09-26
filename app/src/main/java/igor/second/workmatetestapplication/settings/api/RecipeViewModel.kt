package igor.second.workmatetestapplication.settings.api

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecipeViewModel : ViewModel() {

    private val repository = RecipeRepository()

    private val _allRecipes = MutableStateFlow<List<Recipe>>(emptyList())

    private val _filteredRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val filteredRecipes: StateFlow<List<Recipe>> = _filteredRecipes.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()


    private val _detailedRecipeState = MutableStateFlow<Result<DetailedRecipe>?>(null)
    val detailedRecipeState: StateFlow<Result<DetailedRecipe>?> = _detailedRecipeState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadRecipes()
    }

    // get all recipe (categories)
    fun loadRecipes(query: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _selectedCategory.value = null

            when (val result = repository.getRecipes(query)) {
                is Result.Success -> {
                    _allRecipes.value = result.data
                    _filteredRecipes.value = result.data
                    _categories.value = repository.getCategoriesFromRecipes(result.data)
                }
                is Result.Failure -> {
                    _error.value = result.exception.message ?: "error"
                }
            }
            _isLoading.value = false
        }
    }

    // recipe info
    fun loadRecipeDetails(recipeId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            when (val result = repository.getRecipeDetails(recipeId)) {
                is Result.Success -> {
                    _detailedRecipeState.value = Result.Success(result.data)
                }
                is Result.Failure -> {
                    _detailedRecipeState.value = Result.Failure(result.exception)
                    _error.value = result.exception.message ?: "error (load recipe info)"
                }
            }
            _isLoading.value = false
        }
    }

    // filter
    fun filterByCategory(category: Category?) {
        _selectedCategory.value = category

        if (category == null) {
            _filteredRecipes.value = _allRecipes.value
        } else {
            _filteredRecipes.value = repository.getRecipesByCategory(
                _allRecipes.value,
                category.id
            )
        }
    }

    // clear filter
    fun clearFilters() {
        _selectedCategory.value = null
        _filteredRecipes.value = _allRecipes.value
    }

    // clear error
    fun clearError() {
        _error.value = null
    }
}

// result class
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()
}
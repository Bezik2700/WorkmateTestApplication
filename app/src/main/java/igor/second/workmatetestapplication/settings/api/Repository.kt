package igor.second.workmatetestapplication.settings.api

class RecipeRepository {

    private val api = RetrofitClient.recipeApi

    // get categories
    fun getCategoriesFromRecipes(recipes: List<Recipe>): List<Category> {

        val allDishTypes = recipes.flatMap { it.dishTypes }.distinct()

        return allDishTypes.map { dishType ->
            val recipeCount = recipes.count { it.dishTypes.contains(dishType) }
            Category(
                id = dishType,
                name = dishType.replaceFirstChar { it.uppercase() },
                recipeCount = recipeCount
            )
        }.sortedByDescending { it.recipeCount }
    }

    // get recipe (categories)
    fun getRecipesByCategory(recipes: List<Recipe>, categoryId: String): List<Recipe> {
        return recipes.filter { it.dishTypes.contains(categoryId) }
    }

    // get all recipe
    suspend fun getRecipes(query: String = ""): Result<List<Recipe>> {
        return try {
            val response = api.searchRecipe(
                apiKey = RecipeApi.API_KEY,
                query = query,
                addRecipeInformation = true,
                number = 50
            )
            if (response.isSuccessful) {
                Result.Success(response.body()?.results ?: emptyList())
            } else {
                Result.Failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }

    // get recipe info
    suspend fun getRecipeDetails(recipeId: Int): Result<DetailedRecipe> {
        return try {
            val response = api.getRecipeDetails(
                recipeId = recipeId,
                apiKey = RecipeApi.API_KEY
            )
            if (response.isSuccessful) {
                Result.Success(response.body()!!)
            } else {
                Result.Failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }
}
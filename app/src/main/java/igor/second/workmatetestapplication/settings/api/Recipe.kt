package igor.second.workmatetestapplication.settings.api

// category
data class Category(
    val id: String,
    val name: String,
    val recipeCount: Int = 0
)

// list data
data class Recipe(
    val id: Int,
    val title: String,
    val image: String,
    val imageType: String,
    val readyInMinutes: Int,
    val servings: Int,
    val sourceUrl: String,
    val dishTypes: List<String> = emptyList()
)

// recipe
data class RecipeResponse(
    val results: List<Recipe>,
    val offset: Int,
    val number: Int,
    val totalResults: Int
)

// card data
data class DetailedRecipe(
    val id: Int,
    val title: String,
    val image: String,
    val summary: String,
    val instructions: String,
    val readyInMinutes: Int,
    val servings: Int,
    val diets: List<String>,
    val cuisines: List<String>,
    val dishTypes: List<String>,
    val extendedIngredients: List<ExtendedIngredient>,
    val sourceUrl: String
)

// ingredients
data class ExtendedIngredient(
    val id: Int,
    val name: String,
    val amount: Double,
    val unit: String,
    val original: String
)

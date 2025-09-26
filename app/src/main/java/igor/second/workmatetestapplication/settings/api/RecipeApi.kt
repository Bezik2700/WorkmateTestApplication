package igor.second.workmatetestapplication.settings.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApi {

    // recipe
    @GET("recipes/complexSearch")
    suspend fun searchRecipe(
        @Query("apiKey") apiKey: String,
        @Query("query") query: String = "",
        @Query("number") number: Int,
        @Query("offset") offset: Int = 0,
        @Query("addRecipeInformation") addRecipeInformation: Boolean = true
    ): Response<RecipeResponse>

    // recipe info
    @GET("recipes/{id}/information")
    suspend fun getRecipeDetails(
        @Path("id") recipeId: Int,
        @Query("apiKey") apiKey: String,
        @Query("includeNutrition") includeNutrition: Boolean = false
    ): Response<DetailedRecipe>

    // API
    companion object {
        const val BASE_URL = "https://api.spoonacular.com/"
        const val API_KEY = "5f5bbbaffb29484ba51116d2d3865901"
    }
}
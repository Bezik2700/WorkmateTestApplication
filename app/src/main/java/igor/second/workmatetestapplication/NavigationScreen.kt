package igor.second.workmatetestapplication

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import igor.second.workmatetestapplication.screens.MainRecipe

sealed class Screens(val route: String){
    data object MainRecipe: Screens("MainRecipe")
}

@Composable
fun NavigationScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
){
    NavHost(
        navController = navController,
        startDestination = Screens.MainRecipe.route,
        modifier = modifier.padding(top = 32.dp)
    ) {
        composable(route = Screens.MainRecipe.route) {
            MainRecipe()
        }
    }
}
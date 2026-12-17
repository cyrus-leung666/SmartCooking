package com.example.smartcooking.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartcooking.R
import com.example.smartcooking.ui.plan.MealPlanScreen
import com.example.smartcooking.ui.profile.ProfileScreen
import com.example.smartcooking.ui.recipe.CalorieCalculatorScreen
import com.example.smartcooking.ui.recipe.RecipeDetailScreen
import com.example.smartcooking.ui.recipe.RecipeListScreen
import com.example.smartcooking.ui.settings.AiSettingsScreen

object Routes {
    const val PROFILE = "profile"
    const val MEAL_PLAN = "meal_plan"
    const val RECIPE_LIST = "recipe_list"
    const val CALCULATOR = "calculator"
    const val AI_SETTINGS = "ai_settings"
    const val RECIPE_DETAIL = "recipe_detail/{recipeId}"
    fun recipeDetail(recipeId: String) = "recipe_detail/$recipeId"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
)

private val bottomItems = listOf(
    BottomNavItem(Routes.PROFILE, "档案", R.drawable.ic_nav_profile),
    BottomNavItem(Routes.MEAL_PLAN, "三餐", R.drawable.ic_nav_plan),
    BottomNavItem(Routes.RECIPE_LIST, "菜谱", R.drawable.ic_nav_recipes),
    BottomNavItem(Routes.CALCULATOR, "计算", R.drawable.ic_nav_calculator)
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentRoute in listOf(Routes.PROFILE, Routes.MEAL_PLAN, Routes.RECIPE_LIST, Routes.CALCULATOR)) {
                LedgerBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.PROFILE,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.PROFILE) {
                ProfileScreen(onOpenAiSettings = { navController.navigate(Routes.AI_SETTINGS) })
            }
            composable(Routes.AI_SETTINGS) {
                AiSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.MEAL_PLAN) {
                MealPlanScreen(
                    onRecipeClick = { recipeId ->
                        navController.navigate(Routes.recipeDetail(recipeId))
                    },
                    onGoToProfile = {
                        navController.navigate(Routes.PROFILE) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Routes.RECIPE_LIST) {
                RecipeListScreen(onRecipeClick = { recipeId ->
                    navController.navigate(Routes.recipeDetail(recipeId))
                })
            }
            composable(Routes.CALCULATOR) { CalorieCalculatorScreen() }
            composable(
                route = Routes.RECIPE_DETAIL,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId").orEmpty()
                RecipeDetailScreen(recipeId = recipeId, onBack = { navController.popBackStack() })
            }
        }
    }
}

/**
 * Flat editorial bottom bar: a single ink hairline on the paper ground and
 * four text-and-line tabs. The active tab is marked by a short forest-green
 * bar and green ink — no floating pill, no elevation.
 */
@Composable
private fun LedgerBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.background) {
        Column(Modifier.navigationBarsPadding()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.onBackground.copy(alpha = 0.65f))
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomItems.forEach { item ->
                    val selected = currentRoute == item.route
                    val tint = if (selected) colors.primary else colors.onSurfaceVariant
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(item.route) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .width(22.dp)
                                .height(2.dp)
                                .background(if (selected) colors.primary else Color.Transparent)
                        )
                        Column(
                            Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(item.iconRes),
                                contentDescription = item.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.4.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = tint
                            )
                        }
                    }
                }
            }
        }
    }
}

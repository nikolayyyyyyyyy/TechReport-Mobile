package com.example.techreport_mobile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.techreport_mobile.ui.login.LoginScreen
import com.example.techreport_mobile.ui.visitations.create.CreateVisitationScreen
import com.example.techreport_mobile.ui.visitations.index.VisitationsScreen

@Composable
fun AppNavHost(){
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LoginRoute
    ) {
        composable<LoginRoute>{
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(VisitationsRoute){
                        popUpTo<LoginRoute>{inclusive = true}
                    }
                }
            )
        }

        composable<VisitationsRoute>{ backStackEntry ->
            val visitationCreated by backStackEntry.savedStateHandle
                .getStateFlow(VISITATION_CREATED, false)
                .collectAsStateWithLifecycle()

            VisitationsScreen(
                visitationCreated = visitationCreated,
                onVisitationCreatedHandled = { backStackEntry.savedStateHandle[VISITATION_CREATED] = false },
                onAddVisitationClick = {
                    navController.navigate(CreateVisitationRoute)
                },
                onLoggedOut = {
                    navController.navigate(LoginRoute){
                        popUpTo<VisitationsRoute>{inclusive = true}
                    }
                }
            )
        }

        composable<CreateVisitationRoute>{
            CreateVisitationScreen(
                onBack = { navController.popBackStack() },
                onSaved = {
                    // Tell the list to refresh, then go back to it.
                    navController.previousBackStackEntry?.savedStateHandle?.set(VISITATION_CREATED, true)
                    navController.popBackStack()
                }
            )
        }
    }
}

private const val VISITATION_CREATED = "visitation_created"

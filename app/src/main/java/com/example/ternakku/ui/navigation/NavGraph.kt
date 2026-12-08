package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HewanListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.viewmodel.*

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "hewan_list"
    const val FORM = "hewan_form?id={id}"
    fun form(id: Int? = null) = if (id == null) "hewan_form" else "hewan_form?id=$id"
}

@Composable
fun AppNavGraph(container: AppContainer) {
    val factory = remember { ViewModelFactory(container) }
    val authVm: AuthViewModel = viewModel(factory = factory)
    val session by authVm.session.collectAsStateWithLifecycle()

    if (session == SessionState.Loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        NavContent(container, authVm, session == SessionState.LoggedIn)
    }
}

@Composable
private fun NavContent(container: AppContainer, authVm: AuthViewModel, startLoggedIn: Boolean) {
    val nav = rememberNavController()
    val session by authVm.session.collectAsStateWithLifecycle()
    val start = remember { if (startLoggedIn) Routes.LIST else Routes.LOGIN }

    // Guard: session berubah (login sukses / logout / token expired) -> arahkan layar
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    LaunchedEffect(session, route) {
        val inAuth = route == Routes.LOGIN || route == Routes.REGISTER
        if (session == SessionState.LoggedIn && inAuth) {
            nav.navigate(Routes.LIST) { popUpTo(0) { inclusive = true } }
        } else if (session == SessionState.LoggedOut && route != null && !inAuth) {
            nav.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(authVm, onGoRegister = { nav.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(authVm, onBack = { nav.popBackStack() })
        }
        composable(Routes.LIST) {
            val vm: HewanViewModel = viewModel(factory = ViewModelFactory(container))
            HewanListScreen(
                vm = vm,
                authVm = authVm,
                onAdd = { nav.navigate(Routes.form()) },
                onEdit = { nav.navigate(Routes.form(it)) }
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { entry ->
            val id = entry.arguments?.getInt("id")?.takeIf { it != -1 }
            val vm: HewanFormViewModel = viewModel(factory = ViewModelFactory(container, id))
            HewanFormScreen(vm = vm, onDone = { nav.popBackStack() })
        }
    }
}

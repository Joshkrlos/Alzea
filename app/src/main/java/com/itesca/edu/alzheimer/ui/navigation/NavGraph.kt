package com.itesca.edu.alzheimer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.itesca.edu.alzheimer.ui.screens.AddEditPatientScreen
import com.itesca.edu.alzheimer.ui.screens.DashboardScreen
import com.itesca.edu.alzheimer.ui.screens.EvaluationHistoryScreen
import com.itesca.edu.alzheimer.ui.screens.InstrumentScreen
import com.itesca.edu.alzheimer.ui.screens.LoginScreen
import com.itesca.edu.alzheimer.ui.screens.PatientDetailScreen
import com.itesca.edu.alzheimer.ui.screens.RegisterScreen
import com.itesca.edu.alzheimer.viewmodel.AuthViewModel
import com.itesca.edu.alzheimer.viewmodel.EvaluationViewModel
import com.itesca.edu.alzheimer.viewmodel.PatientViewModel

object Route {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val ADD_PATIENT = "add_patient"
    const val EDIT_PATIENT = "edit_patient/{patientId}"
    const val PATIENT_DETAIL = "patient_detail/{patientId}"
    const val INSTRUMENT = "instrument/{patientId}/{type}"
    const val HISTORY = "history/{patientId}"

    fun editPatient(id: String) = "edit_patient/$id"
    fun patientDetail(id: String) = "patient_detail/$id"
    fun instrument(id: String, type: String) = "instrument/$id/$type"
    fun history(id: String) = "history/$id"
}

@Composable
fun AlzheimerNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val patientViewModel: PatientViewModel = viewModel()
    val evalViewModel: EvaluationViewModel = viewModel()

    val start = if (authViewModel.isLoggedIn) Route.DASHBOARD else Route.LOGIN

    NavHost(navController = navController, startDestination = start) {

        composable(Route.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onSuccess = {
                    navController.navigate(Route.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Route.REGISTER) }
            )
        }

        composable(Route.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onSuccess = {
                    navController.navigate(Route.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.DASHBOARD) {
            DashboardScreen(
                viewModel = patientViewModel,
                authViewModel = authViewModel,
                onAddPatient = { navController.navigate(Route.ADD_PATIENT) },
                onPatient = { navController.navigate(Route.patientDetail(it.id)) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Route.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Registrar paciente → al guardar, regresa al Dashboard (Recientes)
        composable(Route.ADD_PATIENT) {
            AddEditPatientScreen(
                viewModel = patientViewModel,
                patientId = null,
                onBack = { navController.popBackStack() },
                onSaved = {
                    patientViewModel.loadAll()
                    navController.navigate(Route.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Editar paciente → al guardar, regresa al Dashboard (Recientes)
        composable(
            route = Route.EDIT_PATIENT,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStack ->
            AddEditPatientScreen(
                viewModel = patientViewModel,
                patientId = backStack.arguments?.getString("patientId"),
                onBack = { navController.popBackStack() },
                onSaved = {
                    patientViewModel.loadAll()
                    navController.navigate(Route.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Route.PATIENT_DETAIL,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStack ->
            val pid = backStack.arguments?.getString("patientId") ?: ""
            PatientDetailScreen(
                patientViewModel = patientViewModel,
                evaluationViewModel = evalViewModel,
                patientId = pid,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Route.editPatient(pid)) },
                onStartMMSE = { navController.navigate(Route.instrument(pid, "MMSE")) },
                onStartTinetti = { navController.navigate(Route.instrument(pid, "TINETTI")) },
                onHistory = { navController.navigate(Route.history(pid)) }
            )
        }

        // Guardar evaluación → al guardar, regresa al Dashboard (Recientes)
        composable(
            route = Route.INSTRUMENT,
            arguments = listOf(
                navArgument("patientId") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType }
            )
        ) { backStack ->
            InstrumentScreen(
                viewModel = evalViewModel,
                patientId = backStack.arguments?.getString("patientId") ?: "",
                type = backStack.arguments?.getString("type") ?: "MMSE",
                onBack = { navController.popBackStack() },
                onDone = {
                    patientViewModel.loadAll()
                    navController.navigate(Route.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Route.HISTORY,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) { backStack ->
            EvaluationHistoryScreen(
                viewModel = evalViewModel,
                patientViewModel = patientViewModel,
                patientId = backStack.arguments?.getString("patientId") ?: "",
                onBack = { navController.popBackStack() }
            )
        }
    }
}

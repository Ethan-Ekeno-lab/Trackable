package com.example.trackable.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.trackable.data.AuthViewModel
import com.example.trackable.data.Job
import com.example.trackable.data.LogisticsViewModel
import com.example.trackable.ui.screens.loadingscreens.*

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUT_SPLASH
) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    val logisticsViewModel = remember { LogisticsViewModel(context) }
    
    var jobs by remember { mutableStateOf<List<Job>>(emptyList()) }
    val currentUserId = authViewModel.getCurrentUserId()
    var userRole by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUserId) {
        if (currentUserId != null) {
            authViewModel.getUserData(currentUserId) { data ->
                userRole = data?.get("role") as? String
            }
        }
    }

    DisposableEffect(Unit) {
        val listener = logisticsViewModel.observeJobs {
            jobs = it
        }
        onDispose {
            logisticsViewModel.removeObserver(listener)
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ROUT_SPLASH) {
            SplashScreen(navController = navController)
        }
        composable(ROUT_LOGIN) {
            LoginScreen(navController = navController)
        }
        composable(ROUT_SIGNUP) {
            RegisterScreen(navController = navController)
        }
        composable("$ROUT_MFA/{identifier}/{isEmail}") { backStackEntry ->
            val identifier = backStackEntry.arguments?.getString("identifier") ?: ""
            val isEmail = backStackEntry.arguments?.getString("isEmail")?.toBoolean() ?: false
            MFAScreen(navController = navController, identifier = identifier, isEmail = isEmail)
        }
        
        composable(ROUT_HOME) {
            if (userRole == "Driver") {
                val driverJobs = jobs.filter { it.driverId == currentUserId || it.status == "Pending" }
                val pendingCount = driverJobs.count { it.status == "Pending" }
                val deliveredCount = jobs.count { it.driverId == currentUserId && it.status == "Delivered" }
                
                DriverHomeScreen(
                    navController = navController,
                    assignedCount = pendingCount,
                    finishedCount = deliveredCount,
                    onViewJobs = { navController.navigate(ROUT_JOB_LIST) },
                    onStatusChange = { navController.navigate(ROUT_STATUS) },
                    onSettingsClick = { navController.navigate(ROUT_SETTINGS) }
                )
            } else {
                val userJobs = jobs.filter { it.senderId == currentUserId }
                val activeCount = userJobs.count { it.status == "In Transit" }
                val pendingCount = userJobs.count { it.status == "Pending" }
                
                UserHomeScreen(
                    navController = navController,
                    activeCount = activeCount,
                    pendingCount = pendingCount,
                    onCreateDelivery = { navController.navigate(ROUT_CREATE_DELIVERY) },
                    onViewHistory = { navController.navigate(ROUT_JOB_LIST) },
                    onTrackDelivery = { navController.navigate(ROUT_LIVE_LOCATION) },
                    onViewSummary = { },
                    onSettingsClick = { navController.navigate(ROUT_SETTINGS) }
                )
            }
        }

        composable(ROUT_USER_HOME) {
            val userJobs = jobs.filter { it.senderId == currentUserId }
            val activeCount = userJobs.count { it.status == "In Transit" }
            val pendingCount = userJobs.count { it.status == "Pending" }

            UserHomeScreen(
                navController = navController,
                activeCount = activeCount,
                pendingCount = pendingCount,
                onCreateDelivery = { navController.navigate(ROUT_CREATE_DELIVERY) },
                onViewHistory = { navController.navigate(ROUT_JOB_LIST) },
                onTrackDelivery = { navController.navigate(ROUT_LIVE_LOCATION) },
                onViewSummary = {},
                onSettingsClick = { navController.navigate(ROUT_SETTINGS) }
            )
        }
        composable(ROUT_CREATE_DELIVERY) {
            CreateDeliveryScreen(
                onNext = { origin, destination, customer ->
                    logisticsViewModel.createJob(Job(
                        senderId = currentUserId ?: "",
                        origin = origin,
                        destination = destination,
                        customerName = customer,
                        status = "Pending"
                    )) {
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUT_DRIVER_HOME) {
            val driverJobs = jobs.filter { it.driverId == currentUserId || it.status == "Pending" }
            val pendingCount = driverJobs.count { it.status == "Pending" }
            val deliveredCount = jobs.count { it.driverId == currentUserId && it.status == "Delivered" }
            
            DriverHomeScreen(
                navController = navController,
                assignedCount = pendingCount,
                finishedCount = deliveredCount,
                onViewJobs = { navController.navigate(ROUT_JOB_LIST) },
                onStatusChange = { navController.navigate(ROUT_STATUS) },
                onSettingsClick = { navController.navigate(ROUT_SETTINGS) }
            )
        }
        composable(ROUT_SETTINGS) {
            ProfileSettingsScreen(navController = navController)
        }
        composable(ROUT_STATUS) {
            DriverStatusScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUT_JOB_LIST) {
            if (userRole == "Driver") {
                val driverJobs = jobs.filter { it.driverId == currentUserId || it.status == "Pending" }
                JobListScreen(
                    jobs = driverJobs,
                    onSelect = { jobId ->
                        navController.navigate("$ROUT_JOB_DETAILS/$jobId")
                    }
                )
            } else {
                val userJobs = jobs.filter { it.senderId == currentUserId }
                DeliveryHistoryScreen(
                    jobs = userJobs,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("$ROUT_JOB_DETAILS/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailScreen(
                jobId = jobId,
                onNavigate = { navController.navigate(ROUT_LIVE_LOCATION) },
                onDeliver = { 
                    logisticsViewModel.updateJobStatus(jobId, "Delivered", currentUserId)
                    navController.navigate(ROUT_PROOF) 
                }
            )
        }
        composable(ROUT_LIVE_LOCATION) {
            LiveLocationScreen(navController = navController)
        }
        composable(ROUT_PROOF) {
            ProofOfDeliveryScreen(navController = navController)
        }
    }
}

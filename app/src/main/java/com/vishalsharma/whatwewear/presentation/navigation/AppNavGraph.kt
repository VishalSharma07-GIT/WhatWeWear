package com.vishalsharma.whatwewear.presentation.navigation

import android.net.Uri
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextStyle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vishalsharma.whatwewear.presentation.add.AddClothingViewModel
import com.vishalsharma.whatwewear.presentation.add.AddItemSheet
import com.vishalsharma.whatwewear.presentation.add.CameraCaptureSheet
import com.vishalsharma.whatwewear.presentation.add.NewItemSheet
import com.vishalsharma.whatwewear.presentation.auth.LoginScreen
import com.vishalsharma.whatwewear.presentation.clothingdetails.ClothingDetailsScreen
import com.vishalsharma.whatwewear.presentation.editclothing.EditClothingScreen
import com.vishalsharma.whatwewear.presentation.forgotpassword.ForgotPasswordScreen
import com.vishalsharma.whatwewear.presentation.home.HomeScreen
import com.vishalsharma.whatwewear.presentation.onboarding.OnboardingScreen
import com.vishalsharma.whatwewear.presentation.profile.ProfileScreen
import com.vishalsharma.whatwewear.presentation.signup.SignupScreen
import com.vishalsharma.whatwewear.presentation.splash.SplashScreen
import com.vishalsharma.whatwewear.presentation.wardrobe.WardrobeScreen
import com.vishalsharma.whatwewear.presentation.wardrobe.WardrobeViewModel
import com.vishalsharma.whatwewear.presentation.worn.WornScreen
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import java.time.LocalDate

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val wardrobeViewModel: WardrobeViewModel = hiltViewModel()
    val addViewModel: AddClothingViewModel = hiltViewModel()

    var showAddSheet by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    // The photos waiting to be added. Each one gets its own "New item" sheet.
    var photoQueue by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var queueIndex by remember { mutableStateOf(0) }

    fun startAdding(photos: List<Uri>) {
        addViewModel.reset()
        queueIndex = 0
        photoQueue = photos
    }

    fun finishAdding() {
        photoQueue = emptyList()
        addViewModel.reset()
    }

    ProvideTextStyle(TextStyle(fontFamily = AppFonts.Sans)) {

        NavHost(
            navController = navController,
            startDestination = NavRoutes.Splash
        ) {

            composable(NavRoutes.Splash) {
                SplashScreen(
                    onNavigationDecided = { hasCompletedOnboarding, isLoggedIn ->
                        when {
                            !hasCompletedOnboarding -> {
                                navController.navigate(NavRoutes.Onboarding) {
                                    popUpTo(NavRoutes.Splash) { inclusive = true }
                                }
                            }
                            isLoggedIn -> {
                                navController.navigate(NavRoutes.Home) {
                                    popUpTo(NavRoutes.Splash) { inclusive = true }
                                }
                            }
                            else -> {
                                navController.navigate(NavRoutes.Login) {
                                    popUpTo(NavRoutes.Splash) { inclusive = true }
                                }
                            }
                        }
                    }
                )
            }

            composable(NavRoutes.Onboarding) {
                OnboardingScreen(navController = navController)
            }

            composable(NavRoutes.Login) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(NavRoutes.Home) {
                            popUpTo(NavRoutes.Login) { inclusive = true }
                        }
                    },
                    onSignupClick = { navController.navigate(NavRoutes.Signup) },
                    onForgotPasswordClick = { navController.navigate(NavRoutes.ForgotPassword) }
                )
            }

            composable(NavRoutes.Signup) {
                SignupScreen(
                    onLoginClick = { navController.popBackStack() },
                    onSignupSuccess = {
                        navController.navigate(NavRoutes.Home) {
                            popUpTo(NavRoutes.Login) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.ForgotPassword) {
                ForgotPasswordScreen(
                    onEmailSent = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.Home) {
                MainAppScaffold(
                    navController = navController,
                    onAddClick = { showAddSheet = true }
                ) {
                    HomeScreen(
                        onAddClothingClick = { showAddSheet = true },
                        onTakePhoto = { showCamera = true },
                        onPhotosPicked = { uris -> startAdding(uris) },
                        onWardrobeClick = { navController.navigate(NavRoutes.Wardrobe) },
                        onClothingClick = { id ->
                            navController.navigate("${NavRoutes.ClothingDetails}/$id")
                        }
                    )
                }
            }

            composable(NavRoutes.Wardrobe) {
                val clothingItems by wardrobeViewModel.clothingItems.collectAsStateWithLifecycle()
                val isLoading by wardrobeViewModel.isLoading.collectAsStateWithLifecycle()
                val loadError by wardrobeViewModel.loadError.collectAsStateWithLifecycle()

                MainAppScaffold(
                    navController = navController,
                    onAddClick = { showAddSheet = true }
                ) {
                    WardrobeScreen(
                        clothingItems = clothingItems,
                        isLoading = isLoading,
                        loadError = loadError,
                        onRetry = { wardrobeViewModel.retry() },
                        onAddClothingClick = { showAddSheet = true },
                        onClothingClick = { clothingId ->
                            navController.navigate("${NavRoutes.ClothingDetails}/$clothingId")
                        }
                    )
                }
            }

            composable(NavRoutes.Worn) {
                MainAppScaffold(
                    navController = navController,
                    onAddClick = { showAddSheet = true }
                ) {
                    WornScreen(
                        onClothingClick = { id ->
                            navController.navigate("${NavRoutes.ClothingDetails}/$id")
                        }
                    )
                }
            }

            composable(NavRoutes.Profile) {
                MainAppScaffold(
                    navController = navController,
                    onAddClick = { showAddSheet = true }
                ) {
                    ProfileScreen(
                        onLoggedOut = {
                            navController.navigate(NavRoutes.Login) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            composable(route = "${NavRoutes.ClothingDetails}/{clothingId}") { backStackEntry ->
                val clothingId = backStackEntry.arguments?.getString("clothingId")
                val items by wardrobeViewModel.clothingItems.collectAsStateWithLifecycle()
                val wearLogs by wardrobeViewModel.wearLogs.collectAsStateWithLifecycle()
                val clothingItem = items.firstOrNull { it.id == clothingId }
                val todayKey = LocalDate.now().toString()

                if (clothingItem != null) {
                    ClothingDetailsScreen(
                        clothingItem = clothingItem,
                        isWornToday = wearLogs.any {
                            it.date == todayKey && clothingItem.id in it.itemIds
                        },
                        onToggleFavorite = {
                            wardrobeViewModel.setFavorite(clothingItem.id, !clothingItem.isFavorite)
                        },
                        onMarkWorn = { onResult ->
                            wardrobeViewModel.markWornToday(clothingItem, onResult)
                        },
                        onUnmarkWorn = { onResult ->
                            wardrobeViewModel.unmarkWornToday(clothingItem, onResult)
                        },
                        onEditClick = {
                            navController.navigate("${NavRoutes.EditClothing}/${clothingItem.id}")
                        },
                        onDeleteClick = {
                            wardrobeViewModel.deleteClothing(clothingItem.id)
                            navController.popBackStack()
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
            composable(route = "${NavRoutes.EditClothing}/{clothingId}") { backStackEntry ->
                val clothingId = backStackEntry.arguments?.getString("clothingId")
                val clothingItem = clothingId?.let { wardrobeViewModel.getClothingById(it) }

                if (clothingItem != null) {
                    EditClothingScreen(
                        clothingItem = clothingItem,
                        onClothingUpdated = { updatedItem ->
                            wardrobeViewModel.updateClothing(updatedItem)
                            navController.popBackStack()
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }

        // "Add an item": take a photo, or choose one or many from the gallery
        if (showAddSheet) {
            AddItemSheet(
                onDismiss = { showAddSheet = false },
                onTakePhoto = {
                    showAddSheet = false
                    showCamera = true
                },
                onPhotosPicked = { uris ->
                    showAddSheet = false
                    startAdding(uris)
                }
            )
        }

        if (showCamera) {
            CameraCaptureSheet(
                onDismiss = { showCamera = false },
                onPhotoReady = { uri ->
                    showCamera = false
                    startAdding(listOf(uri))
                }
            )
        }

        // "New item": one sheet per photo, in order
        if (photoQueue.isNotEmpty()) {
            key(queueIndex) {
                NewItemSheet(
                    photo = photoQueue[queueIndex],
                    positionLabel = if (photoQueue.size > 1) {
                        "${queueIndex + 1} of ${photoQueue.size}"
                    } else null,
                    viewModel = addViewModel,
                    onDismiss = { finishAdding() },
                    onSave = { item, onResult ->
                        wardrobeViewModel.addClothing(item) { success ->
                            onResult(success)
                            if (success) {
                                if (queueIndex + 1 < photoQueue.size) {
                                    addViewModel.reset()
                                    queueIndex += 1
                                } else {
                                    finishAdding()
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
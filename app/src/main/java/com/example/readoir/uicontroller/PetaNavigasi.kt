package com.example.readoir.uicontroller

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.readoir.R
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.readoir.uicontroller.routes.DestinasiDetailBuku
import com.example.readoir.uicontroller.routes.DestinasiDetailJournal
import com.example.readoir.uicontroller.routes.DestinasiDetailKategori
import com.example.readoir.uicontroller.routes.DestinasiDetailReview
import com.example.readoir.uicontroller.routes.DestinasiDetailTracker
import com.example.readoir.uicontroller.routes.DestinasiEditBuku
import com.example.readoir.uicontroller.routes.DestinasiEditJournal
import com.example.readoir.uicontroller.routes.DestinasiEditReview
import com.example.readoir.uicontroller.routes.DestinasiEditTracker
import com.example.readoir.uicontroller.routes.DestinasiHome
import com.example.readoir.uicontroller.routes.DestinasiJournal
import com.example.readoir.uicontroller.routes.DestinasiKategori
import com.example.readoir.uicontroller.routes.DestinasiLibrary
import com.example.readoir.uicontroller.routes.DestinasiLogin
import com.example.readoir.uicontroller.routes.DestinasiProfile
import com.example.readoir.uicontroller.routes.DestinasiRegister
import com.example.readoir.uicontroller.routes.DestinasiReview
import com.example.readoir.uicontroller.routes.DestinasiSplash
import com.example.readoir.uicontroller.routes.DestinasiStatistik
import com.example.readoir.uicontroller.routes.DestinasiTambahBuku
import com.example.readoir.uicontroller.routes.DestinasiTambahJournal
import com.example.readoir.uicontroller.routes.DestinasiTambahReview
import com.example.readoir.uicontroller.routes.DestinasiTambahTracker
import com.example.readoir.uicontroller.routes.DestinasiTracker
import com.example.readoir.view.HalamanDetailBuku
import com.example.readoir.view.HalamanDetailJournal
import com.example.readoir.view.HalamanDetailKategori
import com.example.readoir.view.HalamanDetailReview
import com.example.readoir.view.HalamanDetailTracker
import com.example.readoir.view.HalamanHome
import com.example.readoir.view.HalamanJournal
import com.example.readoir.view.HalamanKategori
import com.example.readoir.view.HalamanLibrary
import com.example.readoir.view.HalamanLogin
import com.example.readoir.view.HalamanProfile
import com.example.readoir.view.HalamanRegister
import com.example.readoir.view.HalamanReview
import com.example.readoir.view.HalamanSplash
import com.example.readoir.view.HalamanStatistik
import com.example.readoir.view.HalamanTambahEditBuku
import com.example.readoir.view.HalamanTambahEditJournal
import com.example.readoir.view.HalamanTambahEditReview
import com.example.readoir.view.HalamanTambahEditTracker
import com.example.readoir.view.HalamanTracker
import com.example.readoir.view.ReadoirTopAppBar
import com.example.readoir.viewmodel.AuthViewModel
import com.example.readoir.viewmodel.CategoryViewModel
import com.example.readoir.viewmodel.JournalViewModel
import com.example.readoir.viewmodel.LibraryViewModel
import com.example.readoir.viewmodel.PenyediaViewModel
import com.example.readoir.viewmodel.ReviewViewModel
import com.example.readoir.viewmodel.StatisticsViewModel
import com.example.readoir.viewmodel.TrackerViewModel

private data class BottomNavItem(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun ReadoirApp(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory),
    libraryViewModel: LibraryViewModel = viewModel(factory = PenyediaViewModel.Factory),
    categoryViewModel: CategoryViewModel = viewModel(factory = PenyediaViewModel.Factory),
    trackerViewModel: TrackerViewModel = viewModel(factory = PenyediaViewModel.Factory),
    reviewViewModel: ReviewViewModel = viewModel(factory = PenyediaViewModel.Factory),
    journalViewModel: JournalViewModel = viewModel(factory = PenyediaViewModel.Factory),
    statisticsViewModel: StatisticsViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem(DestinasiHome.route, R.string.nav_beranda, Icons.Default.Home),
        BottomNavItem(DestinasiLibrary.route, R.string.nav_buku, Icons.AutoMirrored.Filled.LibraryBooks),
        BottomNavItem(DestinasiTracker.route, R.string.nav_tracker, Icons.Default.Timer),
        BottomNavItem(DestinasiJournal.route, R.string.nav_jurnal, Icons.Default.Book),
        BottomNavItem(DestinasiProfile.route, R.string.nav_profil, Icons.Default.Person)
    )

    val mainTabRoutes = bottomNavItems.map { it.route }
    val showMainChrome = currentRoute in mainTabRoutes

    fun navigateToTab(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(DestinasiHome.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(isLoggedIn, currentRoute) {
        if (!isLoggedIn && currentRoute != null &&
            currentRoute != DestinasiSplash.route &&
            currentRoute != DestinasiLogin.route &&
            currentRoute != DestinasiRegister.route
        ) {
            libraryViewModel.resetSessionState()
            categoryViewModel.resetSessionState()
            trackerViewModel.resetSessionState()
            reviewViewModel.resetSessionState()
            journalViewModel.resetSessionState()
            statisticsViewModel.resetSessionState()
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            if (showMainChrome) {
                val titleRes = bottomNavItems.firstOrNull { it.route == currentRoute }?.labelRes
                    ?: R.string.app_name
                ReadoirTopAppBar(
                    title = stringResource(titleRes),
                    canNavigateBack = false
                )
            }
        },
        bottomBar = {
            if (showMainChrome) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    bottomNavItems.forEach { item ->
                        val label = stringResource(item.labelRes)
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateToTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = label) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiSplash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(DestinasiSplash.route) {
                HalamanSplash(
                    isLoggedIn = isLoggedIn,
                    onNavigateToHome = {
                        navController.navigate(DestinasiHome.route) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(DestinasiSplash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(DestinasiLogin.route) {
                HalamanLogin(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(DestinasiHome.route) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(DestinasiRegister.route)
                    }
                )
            }

            composable(DestinasiRegister.route) {
                HalamanRegister(
                    authViewModel = authViewModel,
                    onRegisterSuccess = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DestinasiHome.route) {
                HalamanHome(
                    authViewModel = authViewModel,
                    statisticsViewModel = statisticsViewModel,
                    onOpenLibrary = { navigateToTab(DestinasiLibrary.route) },
                    onOpenCategories = { navController.navigate(DestinasiKategori.route) },
                    onOpenTracker = { navigateToTab(DestinasiTracker.route) },
                    onOpenJournal = { navigateToTab(DestinasiJournal.route) },
                    onOpenReviews = { navController.navigate(DestinasiReview.route) },
                    onOpenStatistics = { navController.navigate(DestinasiStatistik.route) },
                    onOpenBookDetail = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    }
                )
            }

            composable(DestinasiLibrary.route) {
                HalamanLibrary(
                    libraryViewModel = libraryViewModel,
                    onBookClick = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    },
                    onAddBookClick = {
                        navController.navigate(DestinasiTambahBuku.route)
                    },
                    onOpenCategories = {
                        navController.navigate(DestinasiKategori.route)
                    }
                )
            }

            composable(
                route = DestinasiDetailBuku.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailBuku.bookIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getInt(DestinasiDetailBuku.bookIdArg) ?: 0
                HalamanDetailBuku(
                    bookId = bookId,
                    libraryViewModel = libraryViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditClick = { id ->
                        navController.navigate("${DestinasiEditBuku.route}/$id")
                    },
                    onAddReviewClick = { id ->
                        navController.navigate("${DestinasiTambahReview.route}?${DestinasiTambahReview.bookIdArg}=$id")
                    },
                    onOpenReviewDetail = { reviewId ->
                        navController.navigate("${DestinasiDetailReview.route}/$reviewId")
                    }
                )
            }

            composable(DestinasiTambahBuku.route) {
                HalamanTambahEditBuku(
                    bookId = null,
                    libraryViewModel = libraryViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiEditBuku.routeWithArgs,
                arguments = listOf(navArgument(DestinasiEditBuku.bookIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getInt(DestinasiEditBuku.bookIdArg) ?: 0
                HalamanTambahEditBuku(
                    bookId = bookId,
                    libraryViewModel = libraryViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DestinasiKategori.route) {
                HalamanKategori(
                    categoryViewModel = categoryViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onCategoryClick = { categoryId ->
                        navController.navigate("${DestinasiDetailKategori.route}/$categoryId")
                    }
                )
            }

            composable(
                route = DestinasiDetailKategori.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailKategori.categoryIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getInt(DestinasiDetailKategori.categoryIdArg) ?: 0
                HalamanDetailKategori(
                    categoryId = categoryId,
                    categoryViewModel = categoryViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onBookClick = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    }
                )
            }

            composable(DestinasiTracker.route) {
                HalamanTracker(
                    trackerViewModel = trackerViewModel,
                    onSessionClick = { sessionId ->
                        navController.navigate("${DestinasiDetailTracker.route}/$sessionId")
                    },
                    onAddSessionClick = {
                        navController.navigate(DestinasiTambahTracker.route)
                    }
                )
            }

            composable(
                route = DestinasiDetailTracker.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailTracker.sessionIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getInt(DestinasiDetailTracker.sessionIdArg) ?: 0
                HalamanDetailTracker(
                    sessionId = sessionId,
                    trackerViewModel = trackerViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditClick = { id ->
                        navController.navigate("${DestinasiEditTracker.route}/$id")
                    },
                    onOpenBookDetail = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    }
                )
            }

            composable(DestinasiTambahTracker.route) {
                HalamanTambahEditTracker(
                    sessionId = null,
                    trackerViewModel = trackerViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiEditTracker.routeWithArgs,
                arguments = listOf(navArgument(DestinasiEditTracker.sessionIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getInt(DestinasiEditTracker.sessionIdArg) ?: 0
                HalamanTambahEditTracker(
                    sessionId = sessionId,
                    trackerViewModel = trackerViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DestinasiReview.route) {
                HalamanReview(
                    reviewViewModel = reviewViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onReviewClick = { reviewId ->
                        navController.navigate("${DestinasiDetailReview.route}/$reviewId")
                    },
                    onAddReviewClick = {
                        navController.navigate(DestinasiTambahReview.route)
                    }
                )
            }

            composable(
                route = DestinasiDetailReview.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailReview.reviewIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val reviewId = backStackEntry.arguments?.getInt(DestinasiDetailReview.reviewIdArg) ?: 0
                HalamanDetailReview(
                    reviewId = reviewId,
                    reviewViewModel = reviewViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditClick = { id ->
                        navController.navigate("${DestinasiEditReview.route}/$id")
                    },
                    onOpenBookDetail = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    }
                )
            }

            composable(
                route = DestinasiTambahReview.routeWithOptionalBook,
                arguments = listOf(
                    navArgument(DestinasiTambahReview.bookIdArg) {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val preBookId = backStackEntry.arguments
                    ?.getInt(DestinasiTambahReview.bookIdArg)
                    ?.takeIf { it > 0 }
                HalamanTambahEditReview(
                    reviewId = null,
                    preselectedBookId = preBookId,
                    reviewViewModel = reviewViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiEditReview.routeWithArgs,
                arguments = listOf(navArgument(DestinasiEditReview.reviewIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val reviewId = backStackEntry.arguments?.getInt(DestinasiEditReview.reviewIdArg) ?: 0
                HalamanTambahEditReview(
                    reviewId = reviewId,
                    reviewViewModel = reviewViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DestinasiJournal.route) {
                HalamanJournal(
                    journalViewModel = journalViewModel,
                    onJournalClick = { journalId ->
                        navController.navigate("${DestinasiDetailJournal.route}/$journalId")
                    },
                    onAddJournalClick = {
                        navController.navigate(DestinasiTambahJournal.route)
                    }
                )
            }

            composable(
                route = DestinasiDetailJournal.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDetailJournal.journalIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val journalId = backStackEntry.arguments?.getInt(DestinasiDetailJournal.journalIdArg) ?: 0
                HalamanDetailJournal(
                    journalId = journalId,
                    journalViewModel = journalViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onEditClick = { id ->
                        navController.navigate("${DestinasiEditJournal.route}/$id")
                    },
                    onOpenBookDetail = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    }
                )
            }

            composable(DestinasiTambahJournal.route) {
                HalamanTambahEditJournal(
                    journalId = null,
                    journalViewModel = journalViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = DestinasiEditJournal.routeWithArgs,
                arguments = listOf(navArgument(DestinasiEditJournal.journalIdArg) { type = NavType.IntType })
            ) { backStackEntry ->
                val journalId = backStackEntry.arguments?.getInt(DestinasiEditJournal.journalIdArg) ?: 0
                HalamanTambahEditJournal(
                    journalId = journalId,
                    journalViewModel = journalViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(DestinasiStatistik.route) {
                HalamanStatistik(
                    statisticsViewModel = statisticsViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenBookDetail = { bookId ->
                        navController.navigate("${DestinasiDetailBuku.route}/$bookId")
                    }
                )
            }

            composable(DestinasiProfile.route) {
                HalamanProfile(
                    authViewModel = authViewModel,
                    onOpenCategories = { navController.navigate(DestinasiKategori.route) },
                    onOpenReviews = { navController.navigate(DestinasiReview.route) },
                    onOpenStatistics = { navController.navigate(DestinasiStatistik.route) }
                )
            }
        }
    }
}

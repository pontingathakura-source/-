package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.components.BottomNavigationBar
import com.example.ui.components.FloatingCrazyAi
import com.example.ui.screens.*
import com.example.ui.theme.CrazyCollectionTheme
import com.example.ui.viewmodel.CrazyAiViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val crazyAiViewModel: CrazyAiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val userProfile by mainViewModel.userProfile.collectAsState()
            val isDarkMode = userProfile?.isDarkMode ?: false

            CrazyCollectionTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val currentScreen by mainViewModel.currentScreen.collectAsState()
                    val cartItems by mainViewModel.cartItems.collectAsState()
                    val isHindi = userProfile?.savedLanguage == "HI"
                    val isAutoLoggedIn = userProfile?.isAutoLoggedIn ?: false

                    // Toast message listener
                    LaunchedEffect(Unit) {
                        mainViewModel.toastMessage.collectLatest { msg ->
                            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                        }
                    }

                    Scaffold(
                        bottomBar = {
                            if (currentScreen in listOf(
                                    Screen.Home,
                                    Screen.Categories,
                                    Screen.Cart,
                                    Screen.Orders,
                                    Screen.Profile
                                )
                            ) {
                                BottomNavigationBar(
                                    currentScreen = currentScreen,
                                    cartCount = cartItems.sumOf { it.cartEntity.quantity },
                                    isHindi = isHindi,
                                    onNavigate = { screen -> mainViewModel.navigateTo(screen) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentScreen) {
                                Screen.Splash -> {
                                    SplashScreen(
                                        isAutoLoggedIn = isAutoLoggedIn,
                                        onNavigateNext = { autoLogged ->
                                            if (autoLogged) {
                                                mainViewModel.navigateTo(Screen.Home)
                                            } else {
                                                mainViewModel.navigateTo(Screen.Home) // Open directly to Home for seamless customer browsing!
                                            }
                                        }
                                    )
                                }

                                Screen.Login -> {
                                    LoginScreen(
                                        onLogin = { mobile, pass, remember ->
                                            mainViewModel.login(mobile, pass, remember)
                                        },
                                        onNavigateRegister = { mainViewModel.navigateTo(Screen.Register) },
                                        onNavigateForgotPassword = { mainViewModel.navigateTo(Screen.ForgotPassword) }
                                    )
                                }

                                Screen.Register -> {
                                    RegisterScreen(
                                        onRegister = { mobile, name, pass ->
                                            mainViewModel.register(mobile, name, pass)
                                        },
                                        onNavigateLogin = { mainViewModel.navigateTo(Screen.Login) }
                                    )
                                }

                                Screen.ForgotPassword -> {
                                    ForgotPasswordScreen(
                                        onNavigateLogin = { mainViewModel.navigateTo(Screen.Login) }
                                    )
                                }

                                Screen.Home -> {
                                    HomeScreen(
                                        viewModel = mainViewModel,
                                        onNavigate = { screen -> mainViewModel.navigateTo(screen) }
                                    )
                                }

                                Screen.Categories -> {
                                    CategoriesScreen(
                                        viewModel = mainViewModel,
                                        onBack = { mainViewModel.navigateTo(Screen.Home) }
                                    )
                                }

                                Screen.Search -> {
                                    SearchScreen(
                                        viewModel = mainViewModel,
                                        onBack = { mainViewModel.navigateTo(Screen.Home) }
                                    )
                                }

                                Screen.ProductDetail -> {
                                    ProductDetailScreen(
                                        viewModel = mainViewModel,
                                        onBack = { mainViewModel.navigateTo(Screen.Home) },
                                        onNavigateCart = { mainViewModel.navigateTo(Screen.Cart) }
                                    )
                                }

                                Screen.Cart -> {
                                    CartScreen(
                                        viewModel = mainViewModel,
                                        onBack = { mainViewModel.navigateTo(Screen.Home) },
                                        onCheckout = { mainViewModel.navigateTo(Screen.Checkout) }
                                    )
                                }

                                Screen.Checkout -> {
                                    CheckoutScreen(
                                        viewModel = mainViewModel,
                                        onBack = { mainViewModel.navigateTo(Screen.Cart) }
                                    )
                                }

                                Screen.Orders -> {
                                    OrdersScreen(viewModel = mainViewModel)
                                }

                                Screen.Profile -> {
                                    ProfileScreen(
                                        viewModel = mainViewModel,
                                        onNavigateSpin = { mainViewModel.navigateTo(Screen.SpinAndWin) }
                                    )
                                }

                                Screen.SpinAndWin -> {
                                    SpinAndWinScreen(
                                        viewModel = mainViewModel,
                                        onBack = { mainViewModel.navigateTo(Screen.Profile) }
                                    )
                                }

                                Screen.OwnerLogin -> {
                                    OwnerLoginScreen(
                                        onLoginSuccess = { mobile, pass ->
                                            mainViewModel.ownerLogin(mobile, pass)
                                        },
                                        onNavigateHome = { mainViewModel.navigateTo(Screen.Home) }
                                    )
                                }

                                Screen.OwnerDashboard -> {
                                    OwnerDashboardScreen(viewModel = mainViewModel)
                                }
                            }

                            // Movable Floating Crazy AI Assistant overlay across all screens
                            if (currentScreen != Screen.Splash) {
                                FloatingCrazyAi(viewModel = crazyAiViewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.smartpark.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartpark.data.LocalPreferences
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val localPrefs = remember { LocalPreferences(context.applicationContext) }
    val state = remember { SmartParkState(localPrefs) }
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val triggerNotification: (String) -> Unit = { text ->
        scope.launch {
            state.islandNotification = text
            delay(4000)
            if (state.islandNotification == text) state.islandNotification = null
        }
    }

    // Establish the Firebase (anonymous) session and load/seed Firestore state.
    LaunchedEffect(Unit) { state.initialize() }

    LaunchedEffect(currentRoute) {
        if (currentRoute == "active_timer") {
            while (state.timerSeconds > 0) {
                delay(1000)
                state.timerSeconds -= 1
                if (state.timerSeconds == 0) triggerNotification("Parking session has expired!")
            }
        }
    }

    val tabRoutes = listOf("home_map", "bookings_history", "wallet", "profile")
    val showBottomBar = tabRoutes.contains(currentRoute)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) 72.dp else 0.dp)
        ) {
            NavHost(
                navController = navController,
                startDestination = "splash",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("splash") { SplashScreen(onFinished = { navController.navigate(if (state.isLoggedIn) "home_map" else "onboard1") { popUpTo("splash") { inclusive = true } } }) }
                composable("onboard1") { OnboardingScreen(1, onNext = { navController.navigate("onboard2") }, onSkip = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }) }
                composable("onboard2") { OnboardingScreen(2, onNext = { navController.navigate("onboard3") }, onSkip = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }) }
                composable("onboard3") { OnboardingScreen(3, onNext = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }, onSkip = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }) }
                composable("login") { LoginScreen(state, onSuccess = { navController.navigate("location_permission") { popUpTo("login") { inclusive = true } } }, onSignup = { navController.navigate("signup") }) }
                composable("signup") { SignupScreen(state, onBack = { navController.popBackStack() }, onSuccess = { navController.navigate("location_permission") { popUpTo("login") { inclusive = true } } }) }
                composable("location_permission") { LocationPermissionScreen(onAllow = { navController.navigate("vehicle_type") }) }
                composable("vehicle_type") { VehicleTypeScreen(state, onBack = { navController.popBackStack() }, onConfirm = { navController.navigate("home_map") { popUpTo("vehicle_type") { inclusive = true } } }) }

                composable("home_map") {
                    HomeScreen(
                        state,
                        onProfileClick = { navController.navigate("profile") },
                        onSearchFocus = { navController.navigate("search_dest") },
                        onBookClick = { navController.navigate("detail") },
                        onCategory = { cat ->
                            when (cat) {
                                "ev" -> navController.navigate("ev_detail")
                                "vip" -> navController.navigate("vip_info")
                                "emergency" -> navController.navigate("emergency_info")
                                "ai" -> navController.navigate("ai_recommendation")
                                else -> navController.navigate("listings")
                            }
                        },
                        triggerNotification = triggerNotification,
                    )
                }
                composable("search_dest") { SearchDestinationScreen(state, onBack = { navController.popBackStack() }, onSelect = { navController.navigate("listings") }, triggerNotification = triggerNotification) }
                composable("listings") { ListingsScreen(state, onBack = { navController.popBackStack() }, onSelect = { navController.navigate("detail") }, onFilter = { navController.navigate("filter") }) }
                composable("filter") { FilterSheetScreen(onBack = { navController.popBackStack() }, onApply = { navController.popBackStack() }) }
                composable("detail") { ParkingDetailScreen(state, onBack = { navController.popBackStack() }, onBookNow = { navController.navigate("duration_picker") }, onIndoorMap = { navController.navigate("indoor_map") }, triggerNotification = triggerNotification) }
                composable("ai_recommendation") { AiRecommendationScreen(state, onBack = { navController.popBackStack() }, onSelect = { navController.navigate("detail") }) }

                composable("duration_picker") { DurationPickerScreen(state, onBack = { navController.popBackStack() }, onNext = { navController.navigate("zone_selection") }) }
                composable("zone_selection") { ZoneSelectionScreen(state, onBack = { navController.popBackStack() }, onNext = { navController.navigate("slot_selection") }) }
                composable("slot_selection") { SlotSelectionScreen(state, onBack = { navController.popBackStack() }, onConfirm = { navController.navigate("summary") }, triggerNotification = triggerNotification) }
                composable("summary") { BookingSummaryScreen(state, onBack = { navController.popBackStack() }, onPay = { navController.navigate("payment_method") }) }
                composable("payment_method") { PaymentMethodScreen(state, onBack = { navController.popBackStack() }, onSuccess = { navController.navigate("success") { popUpTo("summary") { inclusive = true } } }, triggerNotification = triggerNotification) }
                composable("success") { SuccessScreen(state, onNext = { navController.navigate("qr_pass") { popUpTo("success") { inclusive = true } } }) }

                composable("qr_pass") { QrPassScreen(state, onHome = { navController.navigate("home_map") { popUpTo("home_map") { inclusive = true } } }, onGateOpen = { navController.navigate("gate_entry") }, triggerNotification = triggerNotification) }
                composable("gate_entry") { GateEntryScreen(state, onNavigate = { navController.navigate("route_to_slot") }) }
                composable("route_to_slot") { RouteToSlotScreen(state, onFinished = { navController.navigate("active_timer") { popUpTo("route_to_slot") { inclusive = true } } }, onIndoorMap = { navController.navigate("indoor_map") }, triggerNotification = triggerNotification) }
                composable("indoor_map") { IndoorMapScreen(state, onBack = { navController.popBackStack() }, onArrived = { navController.navigate("active_timer") { popUpTo("route_to_slot") { inclusive = true } } }) }
                composable("active_timer") { ActiveTimerScreen(state, onNavigateClick = { navController.navigate("route_to_slot") }, onExtend = { navController.navigate("extend_parking") }, onEnd = { state.completeActiveBooking(); navController.navigate("receipt") }, triggerNotification = triggerNotification) }
                composable("extend_parking") { ExtendParkingScreen(state, onBack = { navController.popBackStack() }, onConfirm = { navController.popBackStack() }, triggerNotification = triggerNotification) }
                composable("receipt") { ReceiptScreen(state, onBack = { navController.navigate("home_map") { popUpTo("home_map") { inclusive = true } } }, onRate = { navController.navigate("rating") }) }
                composable("rating") { RatingScreen(onBack = { navController.popBackStack() }, onSubmit = { navController.navigate("home_map") { popUpTo("home_map") { inclusive = true } } }, triggerNotification = triggerNotification) }

                composable("wallet") { WalletScreen(state) }
                composable("bookings_history") { BookingsHistoryScreen(state, onOpen = { navController.navigate("receipt") }, onRate = { navController.navigate("rating") }) }
                composable("profile") { ProfileScreen(state, onManageFleet = { navController.navigate("manage_fleet") }, onVip = { navController.navigate("vip_info") }, onLogout = { state.signOut(); navController.navigate("login") { popUpTo(0) { inclusive = true } } }, triggerNotification = triggerNotification) }
                composable("manage_fleet") { ManageFleetScreen(state, onBack = { navController.popBackStack() }, onAdd = { navController.navigate("add_vehicle") }, triggerNotification = triggerNotification) }
                composable("add_vehicle") { AddVehicleScreen(state, onBack = { navController.popBackStack() }, triggerNotification = triggerNotification) }

                composable("ev_detail") { EvParkingDetailScreen(state, onBack = { navController.popBackStack() }, onSelectCharger = { navController.navigate("ev_charger") }) }
                composable("ev_charger") { EvChargerSelectionScreen(state, onBack = { navController.popBackStack() }, onConfirm = { navController.navigate("ev_summary") }) }
                composable("ev_summary") { EvBookingSummaryScreen(state, onBack = { navController.popBackStack() }, onPay = { navController.navigate("payment_method") }) }
                composable("vip_info") { VipInfoScreen(state, onBack = { navController.popBackStack() }, onActivate = { navController.popBackStack() }, triggerNotification = triggerNotification) }
                composable("emergency_info") { EmergencyInfoScreen(onBack = { navController.popBackStack() }, triggerNotification = triggerNotification) }
            }
        }

        // Dynamic-island style notification
        AnimatedVisibility(
            visible = state.islandNotification != null,
            enter = slideInVertically(initialOffsetY = { -150 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -150 }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(28.dp), spotColor = BrandBlue)
                    .clip(RoundedCornerShape(28.dp))
                    .background(TextPrimary)
                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.NotificationsActive, "Alert", tint = BrandBlueBright, modifier = Modifier.size(20.dp))
                Text(
                    state.islandNotification ?: "",
                    color = Color.White,
                    fontFamily = Inter,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                )
                Box(
                    Modifier.size(28.dp).clip(CircleShape).clickable { state.islandNotification = null },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, "Dismiss", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                }
            }
        }

        if (showBottomBar) {
            BottomBar(
                currentRoute = currentRoute,
                modifier = Modifier.align(Alignment.BottomCenter),
                onTab = { route ->
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo("home_map") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                onScan = { navController.navigate("qr_pass") },
            )
        }
    }
}

@Composable
private fun BottomBar(currentRoute: String?, onTab: (String) -> Unit, onScan: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, spotColor = Color(0x1F0F172A))
            .background(Surface)
            .drawBehind { drawLine(BorderStrong, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BottomNavItem("Home", Icons.Rounded.Map, currentRoute == "home_map") { onTab("home_map") }
        BottomNavItem("Bookings", Icons.Rounded.ReceiptLong, currentRoute == "bookings_history") { onTab("bookings_history") }
        BottomNavItem("Scan", Icons.Rounded.QrCodeScanner, false, onScan)
        BottomNavItem("Wallet", Icons.Rounded.AccountBalanceWallet, currentRoute == "wallet") { onTab("wallet") }
        BottomNavItem("Profile", Icons.Rounded.Person, currentRoute == "profile") { onTab("profile") }
    }
}

@Composable
private fun BottomNavItem(title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val content = if (selected) Color(0xFFEEEFFF) else Color(0xFF434655)
    Column(
        modifier = Modifier
            .clip(CircleShape)
            .then(if (selected) Modifier.background(BrandBlueBright) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = if (selected) 16.dp else 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, title, tint = content, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(title, color = content, fontFamily = Inter, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
    }
}

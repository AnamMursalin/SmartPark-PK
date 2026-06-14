package com.example.smartpark.ui.main

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.Booking
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.data.Vehicle
import com.example.smartpark.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.smartpark.data.LocalPreferences

// Screen enum mapping
enum class SmartParkScreen {
    SPLASH,
    ONBOARD1, ONBOARD2, ONBOARD3,
    LOGIN, OTP, LOCATION_PERMISSION, VEHICLE_TYPE,
    HOME_MAP, SEARCH_DEST, LISTINGS, DETAIL,
    DURATION_PICKER, ZONE_SELECTION, SLOT_SELECTION,
    SUMMARY, PAYMENT_METHOD, SUCCESS,
    QR_PASS, GATE_ENTRY, ROUTE_TO_SLOT, ACTIVE_TIMER,
    WALLET, BOOKINGS_HISTORY, PROFILE,
    MANAGE_FLEET, ADD_VEHICLE
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val localPrefs = remember { LocalPreferences(context.applicationContext) }
    val state = remember { SmartParkState(localPrefs) }
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Dynamic Island notification system trigger helper
    val triggerNotification: (String) -> Unit = { text ->
        scope.launch {
            state.islandNotification = text
            delay(4000)
            if (state.islandNotification == text) {
                state.islandNotification = null
            }
        }
    }

    // Launch active session countdown timer globally
    LaunchedEffect(currentRoute) {
        if (currentRoute == "active_timer") {
            while (state.timerSeconds > 0) {
                delay(1000)
                state.timerSeconds -= 1
                if (state.timerSeconds == 0) {
                    triggerNotification("Parking session has expired!")
                }
            }
        }
    }

    val showBottomBar = listOf("home_map", "bookings_history", "wallet", "profile").contains(currentRoute)
    val needsSystemPadding = currentRoute != null && currentRoute != "splash" && currentRoute != "home_map" && !currentRoute.startsWith("onboard")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        // --- Viewport Content Switcher ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (needsSystemPadding) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
                .padding(bottom = if (showBottomBar) 80.dp else 0.dp)
        ) {
            NavHost(
                navController = navController,
                startDestination = "splash",
                modifier = Modifier.fillMaxSize()
            ) {
                composable("splash") { SplashScreen(onFinished = { navController.navigate("onboard1") { popUpTo("splash") { inclusive = true } } }) }
                composable("onboard1") { OnboardingScreen(step = 1, onNext = { navController.navigate("onboard2") }, onSkip = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }) }
                composable("onboard2") { OnboardingScreen(step = 2, onNext = { navController.navigate("onboard3") }, onSkip = { navController.navigate("login") { popUpTo("onboard2") { inclusive = true } } }) }
                composable("onboard3") { OnboardingScreen(step = 3, onNext = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }, onSkip = { navController.navigate("login") { popUpTo("onboard1") { inclusive = true } } }) }
                composable("login") { LoginScreen(onContinue = { navController.navigate("otp") }, onGuest = { navController.navigate("location_permission") }, triggerNotification = triggerNotification) }
                composable("otp") { OtpScreen(onBack = { navController.popBackStack() }, onVerify = { navController.navigate("location_permission") }, triggerNotification = triggerNotification) }
                composable("location_permission") { LocationPermissionScreen(onAllow = { navController.navigate("vehicle_type") }) }
                composable("vehicle_type") { VehicleTypeScreen(state = state, onBack = { navController.popBackStack() }, onConfirm = { navController.navigate("home_map") { popUpTo("vehicle_type") { inclusive = true } } }) }
                composable("home_map") { HomeScreen(state = state, onProfileClick = { navController.navigate("profile") }, onSearchFocus = { navController.navigate("search_dest") }, onBookClick = { navController.navigate("detail") }, triggerNotification = triggerNotification) }
                composable("search_dest") { SearchDestinationScreen(state = state, onBack = { navController.popBackStack() }, onSelect = { navController.navigate("detail") }, triggerNotification = triggerNotification) }
                composable("listings") { ListingsScreen(state = state, onBack = { navController.popBackStack() }, onSelect = { navController.navigate("detail") }) }
                composable("detail") { ParkingDetailScreen(state = state, onBack = { navController.popBackStack() }, onBookNow = { navController.navigate("duration_picker") }, triggerNotification = triggerNotification) }
                composable("duration_picker") { DurationPickerScreen(state = state, onBack = { navController.popBackStack() }, onNext = { navController.navigate("zone_selection") }) }
                composable("zone_selection") { ZoneSelectionScreen(state = state, onBack = { navController.popBackStack() }, onNext = { navController.navigate("slot_selection") }) }
                composable("slot_selection") { SlotSelectionScreen(state = state, onBack = { navController.popBackStack() }, onConfirm = { navController.navigate("summary") }, triggerNotification = triggerNotification) }
                composable("summary") { BookingSummaryScreen(state = state, onBack = { navController.popBackStack() }, onPay = { navController.navigate("payment_method") }) }
                composable("payment_method") { PaymentMethodScreen(state = state, onBack = { navController.popBackStack() }, onSuccess = { navController.navigate("success") { popUpTo("summary") { inclusive = true } } }, triggerNotification = triggerNotification) }
                composable("success") { SuccessScreen(state = state, onNext = { navController.navigate("qr_pass") { popUpTo("success") { inclusive = true } } }) }
                composable("qr_pass") { QrPassScreen(state = state, onHome = { navController.navigate("home_map") { popUpTo("home_map") { inclusive = true } } }, onGateOpen = { navController.navigate("gate_entry") }, triggerNotification = triggerNotification) }
                composable("gate_entry") { GateEntryScreen(state = state, onNavigate = { navController.navigate("route_to_slot") }) }
                composable("route_to_slot") { RouteToSlotScreen(state = state, onFinished = { navController.navigate("active_timer") { popUpTo("route_to_slot") { inclusive = true } } }, triggerNotification = triggerNotification) }
                composable("active_timer") { ActiveTimerScreen(state = state, onNavigateClick = { navController.navigate("route_to_slot") }, triggerNotification = triggerNotification) }
                composable("wallet") { WalletScreen(state = state) }
                composable("bookings_history") { BookingsHistoryScreen(state = state) }
                composable("profile") { ProfileScreen(state = state, onManageFleet = { navController.navigate("manage_fleet") }, onLogout = { navController.navigate("login") { popUpTo(0) { inclusive = true } } }, triggerNotification = triggerNotification) }
                composable("manage_fleet") { ManageFleetScreen(state = state, onBack = { navController.popBackStack() }, onAdd = { navController.navigate("add_vehicle") }, triggerNotification = triggerNotification) }
                composable("add_vehicle") { AddVehicleScreen(state = state, onBack = { navController.popBackStack() }, triggerNotification = triggerNotification) }
            }
        }

        // --- Dynamic Island Notification Banner Overlay ---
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
                    .height(50.dp)
                    .background(Color.Black, shape = CircleShape)
                    .border(1.dp, BorderGlass, shape = CircleShape)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Alert",
                    tint = Primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = state.islandNotification ?: "",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                IconButton(onClick = { state.islandNotification = null }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // --- Custom Bottom Navigation Bar ---
        if (showBottomBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .align(Alignment.BottomCenter)
                    .background(BgDark)
                    .drawBehind {
                        drawLine(
                            color = BorderGlass,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    title = "Home",
                    icon = Icons.Rounded.Map,
                    isSelected = currentRoute == "home_map",
                    onClick = {
                        if (currentRoute != "home_map") {
                            navController.navigate("home_map") {
                                popUpTo("home_map") { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                )
                BottomNavItem(
                    title = "Bookings",
                    icon = Icons.Rounded.Schedule,
                    isSelected = currentRoute == "bookings_history",
                    onClick = {
                        if (currentRoute != "bookings_history") {
                            navController.navigate("bookings_history") {
                                launchSingleTop = true
                            }
                        }
                    }
                )
                BottomNavItem(
                    title = "Wallet",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    isSelected = currentRoute == "wallet",
                    onClick = {
                        if (currentRoute != "wallet") {
                            navController.navigate("wallet") {
                                launchSingleTop = true
                            }
                        }
                    }
                )
                BottomNavItem(
                    title = "Profile",
                    icon = Icons.Rounded.Person,
                    isSelected = currentRoute == "profile",
                    onClick = {
                        if (currentRoute != "profile") {
                            navController.navigate("profile") {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isSelected) Primary else TextMuted,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            color = if (isSelected) Primary else TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ==========================================
// INDIVIDUAL SCREENS
// ==========================================

// 1. Splash Screen
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring()
        )
        delay(1500)
        onFinished()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Primary)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalParking,
                contentDescription = "Logo",
                tint = Color.White,
                modifier = Modifier.size(56.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "SmartPark PK",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Smart Parking, Made Simple",
            color = TextSub,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(80.dp))
        Text(
            text = "Precision Urbanist UI • v2.4.0",
            color = TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

// 2-4. Onboarding
@Composable
fun OnboardingScreen(
    step: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val stepConfigs = listOf(
        Triple("Find Nearby Parking", "Find parking easily in malls, hospitals, offices, universities, and busy city areas across Pakistan.", Icons.Rounded.Map),
        Triple("Reserve Your Slot", "No more circling around. Book your preferred parking slot for minutes, hours, or a full day in advance.", Icons.Rounded.EventSeat),
        Triple("Instant Payment", "Pay seamlessly using JazzCash, Easypaisa, Raast, or State Bank QR directly inside the app.", Icons.Rounded.Payments)
    )
    val config = stepConfigs[step - 1]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
            Text(
                text = "Skip",
                color = TextMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(onClick = onSkip)
                    .padding(8.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1.2f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .background(PrimaryLight, shape = CircleShape)
            )
            Icon(
                imageVector = config.third,
                contentDescription = "Onboarding",
                tint = Primary,
                modifier = Modifier.size(84.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = config.first,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = config.second,
                color = TextSub,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 1..3) {
                    val isSelected = i == step
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (isSelected) 18.dp else 6.dp)
                            .background(if (isSelected) Primary else BorderGlass, shape = CircleShape)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Primary)
                    .clickable(onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (step == 3) Icons.Default.Done else Icons.Default.ArrowForward,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// 5. Phone Login
@Composable
fun LoginScreen(
    onContinue: () -> Unit,
    onGuest: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    var phoneInput by remember { mutableStateOf("300 1234567") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalParking,
                contentDescription = "Parking",
                tint = Primary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Welcome to SmartPark",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Enter your phone number to continue",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Phone Number",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "+92",
                    color = TextSub,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(end = 8.dp)
                )
                BasicTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = {
                if (phoneInput.length >= 9) {
                    onContinue()
                } else {
                    triggerNotification("Invalid Phone Number")
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Continue", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "OR",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onGuest,
            colors = ButtonDefaults.buttonColors(containerColor = CardBg),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, BorderGlass),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Continue with Google", color = Color.White)
        }

        Button(
            onClick = onGuest,
            colors = ButtonDefaults.buttonColors(containerColor = CardBg),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, BorderGlass),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Continue as Guest", color = Color.White)
        }

        Text(
            text = "By continuing, you agree to our Terms of Service and Privacy Policy",
            color = TextMuted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp,
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

// 6. OTP Screen
@Composable
fun OtpScreen(
    onBack: () -> Unit,
    onVerify: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    var otpInput by remember { mutableStateOf("4821") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "OTP Verification",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    tint = Primary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "We've sent a 4-digit OTP code to +92 300 1234567",
                    color = TextMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Verification Code",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            letterSpacing = 8.sp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    if (otpInput == "4821") {
                        triggerNotification("OTP Verified Successfully")
                        onVerify()
                    } else {
                        triggerNotification("Incorrect OTP")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Verify & Continue", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 7. Location Permission
@Composable
fun LocationPermissionScreen(onAllow: () -> Unit) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            onAllow()
        } else {
            onAllow()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.MyLocation,
            contentDescription = "Location",
            tint = Primary,
            modifier = Modifier
                .size(84.dp)
                .padding(bottom = 24.dp)
        )
        Text(
            text = "Enable Precise Location",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "SmartPark needs your precise location to show nearby available slots and enable seamless navigation.",
            color = TextSub,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                permissionLauncher.launch(
                    arrayOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Allow Location Access", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onAllow,
            colors = ButtonDefaults.buttonColors(containerColor = CardBg),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, BorderGlass),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("No, Select Location Manually", color = Color.White)
        }
    }
}

// 8. Vehicle Type Selection
@Composable
fun VehicleTypeScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Select Vehicle",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Text(
                text = "Choose the vehicle you're driving to find the best-suited parking spot in the city.",
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            listOf("car", "bike", "ev", "vip").forEach { vType ->
                val isSelected = state.bookingSession.vehicleType == vType
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(
                            if (isSelected) PrimaryLight else CardBg,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) Primary else BorderGlass,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            state.bookingSession = state.bookingSession.copy(vehicleType = vType)
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (vType) {
                            "car" -> Icons.Rounded.DirectionsCar
                            "bike" -> Icons.Rounded.TwoWheeler
                            "ev" -> Icons.Rounded.ElectricCar
                            else -> Icons.Rounded.Stars
                        },
                        contentDescription = vType,
                        tint = when (vType) {
                            "ev" -> AccentGreen
                            "vip" -> VipGold
                            else -> Primary
                        },
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vType.uppercase(),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (vType) {
                                "car" -> "Standard size civilian slots"
                                "bike" -> "Two-wheeler parking spaces"
                                "ev" -> "Equipped with 22kW/50kW charging ports"
                                else -> "Prime proximity slots with RFID gates"
                            },
                            color = TextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Confirm Vehicle Selection", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 9. Home Map Screen
@Composable
fun HomeScreen(
    state: SmartParkState,
    onProfileClick: () -> Unit,
    onSearchFocus: () -> Unit,
    onBookClick: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Map Background Canvas Mockup
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = Color(0xFF0A1420))
            
            // Draw grid line decorations
            val interval = 120f
            for (i in 0..(size.width / interval).toInt()) {
                drawLine(
                    color = Color(0x06FFFFFF),
                    start = Offset(i * interval, 0f),
                    end = Offset(i * interval, size.height),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
            for (i in 0..(size.height / interval).toInt()) {
                drawLine(
                    color = Color(0x06FFFFFF),
                    start = Offset(0f, i * interval),
                    end = Offset(size.width, i * interval),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
        }

        // Map Pins
        MapPin(
            title = "Emporium (15 spots)",
            top = 160f,
            left = 50f,
            isAi = false,
            onClick = {
                state.bookingSession = state.bookingSession.copy(location = "Emporium Mall P1", address = "Johar Town, Lahore")
                onBookClick()
            }
        )
        MapPin(
            title = "★ AI Centaurus (24 spots)",
            top = 320f,
            left = 220f,
            isAi = true,
            onClick = {
                state.bookingSession = state.bookingSession.copy(location = "Centaurus Mall P1", address = "Jinnah Avenue, F-8, Islamabad")
                onBookClick()
            }
        )
        MapPin(
            title = "Dolmen Mall (8 spots)",
            top = 480f,
            left = 90f,
            isAi = false,
            onClick = {
                state.bookingSession = state.bookingSession.copy(location = "Dolmen Mall Clifton", address = "Clifton, Karachi")
                onBookClick()
            }
        )

        // Top Floating Search Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, start = 12.dp, end = 12.dp)
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xF1071220), shape = CircleShape)
                    .border(1.dp, BorderGlass, shape = CircleShape)
                    .clickable(onClick = onSearchFocus)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = TextMuted)
                Text("Search destination...", color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xF1071220), shape = CircleShape)
                    .border(1.dp, BorderGlass, shape = CircleShape)
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Person, contentDescription = "Profile", tint = Color.White)
            }
        }

        // Bottom Floating Detail Overlay Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFB071220)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderGlass),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Centaurus Mall P1", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Jinnah Avenue, F-8, Islamabad", color = TextMuted, fontSize = 11.sp)
                    }
                    Text("★ 4.8", color = VipGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x06FFFFFF), shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Occupancy Status: 24 spots free", color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }

                Button(
                    onClick = {
                        state.bookingSession = state.bookingSession.copy(location = "Centaurus Mall P1", address = "Jinnah Avenue, F-8, Islamabad")
                        onBookClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(38.dp)
                ) {
                    Text("Book Slot Now", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun MapPin(
    title: String,
    top: Float,
    left: Float,
    isAi: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = left.dp, y = top.dp)
            .clickable(onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .background(Color.Black, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, if (isAi) AccentGreenNeon else Primary, shape = RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = title,
                    color = if (isAi) AccentGreenNeon else Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (isAi) AccentGreenNeon else Primary, shape = CircleShape)
            )
        }
    }
}

// 10. Search Destination
@Composable
fun SearchDestinationScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onSelect: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    var searchVal by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Search Destination",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = TextMuted)
                BasicTextField(
                    value = searchVal,
                    onValueChange = { searchVal = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp)
                )
            }

            Text("Popular Categories", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("👜 Malls", "🏥 Hospitals", "🍔 Foods", "💼 Offices").forEach { cat ->
                    Box(
                        modifier = Modifier
                            .background(CardBg, shape = RoundedCornerShape(15.dp))
                            .border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp))
                            .clickable {
                                state.bookingSession = state.bookingSession.copy(location = "Centaurus Mall P1", address = "Jinnah Avenue, F-8, Islamabad")
                                onSelect()
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(cat, color = TextSub, fontSize = 11.sp)
                    }
                }
            }

            Text("Recent Searches", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            
            Column {
                listOf(
                    Pair("Centaurus Mall P1", "Jinnah Avenue, F-8, Islamabad"),
                    Pair("Emporium Mall Parking", "Johar Town, Lahore")
                ).forEach { search ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                state.bookingSession = state.bookingSession.copy(location = search.first, address = search.second)
                                onSelect()
                            }
                            .padding(vertical = 12.dp)
                            .drawBehind {
                                drawLine(
                                    color = BorderGlass,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.History, contentDescription = "Recent", tint = TextMuted, modifier = Modifier.padding(end = 8.dp))
                            Text(search.first, color = Color.White, fontSize = 14.sp)
                        }
                        Icon(imageVector = Icons.Default.NorthWest, contentDescription = "Go", tint = TextMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// 11. Listings Screen
@Composable
fun ListingsScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onSelect: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Parking Listings",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            listOf(
                Triple("Centaurus Mall P1", "Jinnah Avenue, Islamabad", "24 spots"),
                Triple("Emporium Mall Parking", "Johar Town, Lahore", "15 spots"),
                Triple("Dolmen Mall Clifton", "Clifton, Karachi", "8 spots")
            ).forEach { lst ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardBg, shape = RoundedCornerShape(10.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(10.dp))
                        .clickable {
                            state.bookingSession = state.bookingSession.copy(location = lst.first, address = lst.second)
                            onSelect()
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lst.first, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(lst.second, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text(lst.third, color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

// 12. Detail Screen
@Composable
fun ParkingDetailScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onBookNow: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Parking Details",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(BgDark, shape = RoundedCornerShape(10.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Map Preview Context: ${state.bookingSession.location}", color = TextSub, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(state.bookingSession.location, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(state.bookingSession.address, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Text("★ 4.8", color = VipGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Opening Hours", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("Open 24/7", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Available Spots", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("24 Spots Free", color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Features", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.background(CardBg, shape = RoundedCornerShape(15.dp)).border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { Text("⚡ EV Charger", color = TextSub, fontSize = 11.sp) }
                Box(modifier = Modifier.background(CardBg, shape = RoundedCornerShape(15.dp)).border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { Text("♿ Disabled Slots", color = TextSub, fontSize = 11.sp) }
                Box(modifier = Modifier.background(CardBg, shape = RoundedCornerShape(15.dp)).border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { Text("🛡️ Security Guard", color = TextSub, fontSize = 11.sp) }
            }

            Spacer(modifier = Modifier.height(48.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { triggerNotification("Calling office...") },
                    colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, BorderGlass),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Call", tint = Color.White)
                }
                Button(
                    onClick = onBookNow,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(3f).height(48.dp)
                ) {
                    Text("Book Slot Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 13. Duration picker
@Composable
fun DurationPickerScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var startHours by remember { mutableStateOf("14:00") }
    var endHours by remember { mutableStateOf("16:00") }

    val calculatePrice: (String, String) -> Unit = { start, end ->
        startHours = start
        endHours = end
        
        val startVal = start.split(":")[0].toDoubleOrNull() ?: 0.0
        val endVal = end.split(":")[0].toDoubleOrNull() ?: 0.0
        var diff = endVal - startVal
        if (diff <= 0) diff = 1.0

        val hourlyRate = 100.0
        val finalPrice = diff * hourlyRate

        state.bookingSession = state.bookingSession.copy(
            startTime = start,
            endTime = end,
            duration = diff,
            price = finalPrice
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Booking Duration",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryLight, shape = RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, Primary), shape = RoundedCornerShape(8.dp))
                    .drawBehind {
                        drawLine(
                            color = Primary,
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 4.dp.toPx()
                        )
                    }
                    .padding(12.dp)
            ) {
                Column {
                    Text("SELECTED LOCATION", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(state.bookingSession.location, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Date Selection", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Date", tint = TextMuted, modifier = Modifier.padding(end = 8.dp))
                    Text("Today (Oct 24, 2023)", color = Color.White, fontSize = 14.sp)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Start Time", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(CardBg, shape = RoundedCornerShape(8.dp))
                            .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = startHours,
                            onValueChange = { calculatePrice(it, endHours) },
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("End Time", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(CardBg, shape = RoundedCornerShape(8.dp))
                            .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = endHours,
                            onValueChange = { calculatePrice(startHours, it) },
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ESTIMATED PRICE", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("PKR ${state.bookingSession.price.toInt()}", color = Primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Text("${state.bookingSession.duration.toInt()} Hours (@ PKR 100/hr)", color = TextMuted, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Select Zone", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 14. Zone Selection
@Composable
fun ZoneSelectionScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Select Zone",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Text(
                text = "Choose your preferred parking area in ${state.bookingSession.location}",
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            listOf(
                Triple("Civilian A", "Standard slots (Level B1)", "24 spots"),
                Triple("EV Zone", "Type-2 Chargers (Level B1)", "8 spots"),
                Triple("VIP Gated", "RFID Gated close to entrance", "12 spots")
            ).forEach { zone ->
                val isSelected = state.bookingSession.zone == zone.first
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(
                            if (isSelected) PrimaryLight else CardBg,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) Primary else BorderGlass,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            state.bookingSession = state.bookingSession.copy(zone = zone.first)
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (zone.first == "EV Zone") "⚡ " + zone.first else if (zone.first == "VIP Gated") "⭐ " + zone.first else zone.first,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(zone.second, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text(zone.third, color = AccentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Next: Select Slot", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 15. Slot Selection Grid
@Composable
fun SlotSelectionScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    val slots = listOf(
        Pair("A-21", "booked"),
        Pair("A-22", "booked"),
        Pair("A-23", "booked"),
        Pair("A-24", "available"),
        Pair("A-25", "available"),
        Pair("A-26", "booked"),
        Pair("A-27", "available"),
        Pair("A-28", "booked")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Select Slot",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Zone: ${state.bookingSession.zone}", color = TextMuted, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Primary, shape = CircleShape)
                            .padding(end = 6.dp)
                    )
                    Text("Selected", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
                }
            }

            // Grid of Slots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (col in 0..3) {
                            val slot = slots[row * 4 + col]
                            val isSelected = state.bookingSession.slot == slot.first
                            val isBooked = slot.second == "booked"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(
                                        if (isBooked) Color.Transparent else if (isSelected) Primary else CardBg,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) Primary else if (isBooked) BorderGlass else PrimaryLight,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable(!isBooked) {
                                        state.bookingSession = state.bookingSession.copy(slot = slot.first)
                                        triggerNotification("Selected: ${slot.first}")
                                    }
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (isBooked) Icons.Default.Block else Icons.Default.DirectionsCar,
                                        contentDescription = "Slot",
                                        tint = if (isSelected) Color.White else if (isBooked) TextMuted else Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(slot.first, color = if (isSelected) Color.White else TextMain, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(slot.second.uppercase(), color = if (isSelected) Color.White else Primary, fontSize = 7.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Selected Slot", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(state.bookingSession.slot ?: "None", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Button(
                    onClick = onConfirm,
                    enabled = state.bookingSession.slot != null,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.width(100.dp).height(38.dp)
                ) {
                    Text("Confirm", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

// 16. Booking Summary
@Composable
fun BookingSummaryScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onPay: () -> Unit
) {
    val defaultVeh = state.vehicles.find { it.isDefault } ?: state.vehicles[0]

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Booking Summary",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column {
                        Text("Active Selection", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(state.bookingSession.location, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Zone", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(state.bookingSession.zone, color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Slot", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(state.bookingSession.slot ?: "A-24", color = Primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Duration", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("${state.bookingSession.startTime} - ${state.bookingSession.endTime}", color = TextMain, fontSize = 13.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vehicle", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(defaultVeh.plate, color = TextMain, fontSize = 13.sp)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Bill", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("PKR ${state.bookingSession.price.toInt()}", color = Primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = onPay,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Proceed to Payment", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 17. Payment Methods Selection
@Composable
fun PaymentMethodScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Payment Method",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("TOTAL AMOUNT TO PAY", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("PKR ${state.bookingSession.price.toInt()}", color = Primary, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                Text("Valid for 15:00 mins", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }

            Text("Select Method", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            
            val handlePaymentProcess = {
                if (state.walletBalance < state.bookingSession.price) {
                    triggerNotification("Insufficient wallet balance. Please add funds first!")
                } else {
                    triggerNotification("Processing Payment...")
                    state.walletBalance -= state.bookingSession.price
                    
                    val newB = Booking(
                        id = "#SP-${Math.floor(10000 + Math.random() * 90000).toInt()}",
                        location = state.bookingSession.location,
                        slot = state.bookingSession.slot ?: "A-24",
                        date = "Today, Oct 24",
                        time = "${state.bookingSession.startTime} - ${state.bookingSession.endTime}",
                        price = state.bookingSession.price,
                        status = "upcoming"
                    )
                    state.bookings = listOf(newB) + state.bookings
                    state.timerSeconds = 7200 // reset 2 hours
                    onSuccess()
                }
            }

            listOf("jazzcash", "easypaisa", "raast").forEach { pm ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .clickable { handlePaymentProcess() }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pm == "jazzcash") "JazzCash" else if (pm == "easypaisa") "Easypaisa" else "Raast",
                        color = if (pm == "jazzcash") Color(0xFFF59E0B) else if (pm == "easypaisa") Color(0xFF10B981) else Color(0xFF3B82F6),
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column {
                        Text(
                            text = if (pm == "jazzcash") "JazzCash Wallet" else if (pm == "easypaisa") "Easypaisa Wallet" else "Raast Instant Pay",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Deduct directly from mobile account", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// 18. Success Screen
@Composable
fun SuccessScreen(
    state: SmartParkState,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Success",
            tint = AccentGreen,
            modifier = Modifier.size(84.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Payment Successful!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Your booking at ${state.bookingSession.location} is confirmed.", color = TextSub, fontSize = 13.sp, textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBg, shape = RoundedCornerShape(8.dp))
                .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("BOOKING DETAILS", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Parking Slot:", color = TextMuted, fontSize = 12.sp)
                    Text(state.bookingSession.slot ?: "A-24", color = Primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Duration:", color = TextMuted, fontSize = 12.sp)
                    Text("${state.bookingSession.startTime} - ${state.bookingSession.endTime}", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("View Entry Pass", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// 19. QR Pass Screen
@Composable
fun QrPassScreen(
    state: SmartParkState,
    onHome: () -> Unit,
    onGateOpen: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onHome) {
                Icon(imageVector = Icons.Default.Home, contentDescription = "Home", tint = TextSub)
            }
            Text(
                text = "Entry Pass",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(CardBg, shape = RoundedCornerShape(15.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("BOOKING ID: #SP-98234", color = TextSub, fontSize = 11.sp)
            }

            // Mock QR Box
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .background(Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B1C30), shape = RoundedCornerShape(4.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("[MOCK QR PATTERN]", color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
            }

            Text(
                text = "Scan this at the entry gate barrier to open the gate automatically.",
                color = TextSub,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Parking Lot:", color = TextMuted, fontSize = 12.sp)
                        Text(state.bookingSession.location, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Slot Number:", color = TextMuted, fontSize = 12.sp)
                        Text(state.bookingSession.slot ?: "A-24", color = Primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    triggerNotification("Scanning QR Ticket...")
                    onGateOpen()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Simulate Gate Scanner", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 20. Gate Entry Screen
@Composable
fun GateEntryScreen(
    state: SmartParkState,
    onNavigate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Toll,
            contentDescription = "Gate",
            tint = AccentGreen,
            modifier = Modifier.size(84.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Gate Opened Successfully", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Welcome to SmartPark, Ahmed Khan. Your session has started.", color = TextSub, fontSize = 13.sp, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBg, shape = RoundedCornerShape(8.dp))
                .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ENTRY TIME:", color = TextMuted, fontSize = 12.sp)
                    Text("14:05 PM", color = TextMain, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("DESIGNATED SLOT:", color = TextMuted, fontSize = 12.sp)
                    Text(state.bookingSession.slot ?: "Slot A-24", color = Primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onNavigate,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Open Indoor Map", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// 21. Route navigation to slot (Indoor routing)
@Composable
fun RouteToSlotScreen(
    state: SmartParkState,
    onFinished: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    // Local routing state animation
    var carTop by remember { mutableStateOf(250) }
    var carLeft by remember { mutableStateOf(120) }
    var progressVal by remember { mutableStateOf(20) }
    var routeLabel by remember { mutableStateOf("Starting route...") }
    var routeInstruct by remember { mutableStateOf("Drive forward 20m following the blue markers.") }

    LaunchedEffect(Unit) {
        delay(3000)
        carTop = 150
        progressVal = 60
        routeLabel = "50% Complete"
        routeInstruct = "Turn right in 5 meters."
        
        delay(3000)
        carLeft = 210
        progressVal = 100
        routeLabel = "Arrived"
        routeInstruct = "Welcome! Park inside Slot A-24."
        triggerNotification("Arrived at Slot A-24!")
        
        delay(2000)
        onFinished()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onFinished) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSub)
            }
            Text(
                text = "Routing to Slot A-24",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1.5f)
                .background(BgDarker)
        ) {
            // Draw grid line mockup
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = BgDarker)
            }

            // Draw Target box
            Box(
                modifier = Modifier
                    .offset(x = 210.dp, y = 140.dp)
                    .border(1.5.dp, Primary, shape = RoundedCornerShape(4.dp))
                    .background(PrimaryLight, shape = RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text("Slot A-24", fontSize = 9.sp, color = Primary, fontWeight = FontWeight.Bold)
            }

            // Moving Car Navigator indicator
            Box(
                modifier = Modifier
                    .offset(x = carLeft.dp, y = carTop.dp)
                    .size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.Navigation, contentDescription = "Car", tint = Primary, modifier = Modifier.size(28.dp))
            }
        }

        Column(
            modifier = Modifier
                .background(BgDark)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(routeLabel, fontSize = 11.sp, color = TextMuted)
                        Text("Live Tracking", fontSize = 11.sp, color = AccentGreen, fontWeight = FontWeight.Bold)
                    }
                    Text(routeInstruct, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    
                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Color(0x15FFFFFF), shape = CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressVal / 100f)
                                .background(Primary, shape = CircleShape)
                        )
                    }
                }
            }
        }
    }
}

// 22. Active Timer Screen
@Composable
fun ActiveTimerScreen(
    state: SmartParkState,
    onNavigateClick: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    val hrs = Math.floor(state.timerSeconds / 3600.0).toInt()
    val mins = Math.floor((state.timerSeconds % 3600.0) / 60.0).toInt()
    val secs = (state.timerSeconds % 60)
    val formattedTime = "${if (hrs < 10) "0$hrs" else hrs}:${if (mins < 10) "0$mins" else mins}:${if (secs < 10) "0$secs" else secs}"

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active Parking Session",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Circular Progress Timer
            Box(
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .size(140.dp)
                    .border(4.dp, Primary, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formattedTime, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Remaining", fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Location:", color = TextMuted, fontSize = 12.sp)
                        Text("Centaurus Mall P1", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Assigned Slot:", color = TextMuted, fontSize = 12.sp)
                        Text(state.bookingSession.slot ?: "Slot A-24", color = Primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cost (Est.):", color = TextMuted, fontSize = 12.sp)
                        Text("RS. 150", color = AccentOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onNavigateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                    border = BorderStroke(1.dp, BorderGlass),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Find Slot", color = Color.White)
                }
                Button(
                    onClick = {
                        state.timerSeconds += 1800 // add 30 mins
                        triggerNotification("Parking Extended 30 mins!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Extend Time", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 22. Wallet Screen
@Composable
fun WalletScreen(state: SmartParkState) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SmartPark Wallet",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(listOf(Primary, Secondary)),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text("TOTAL BALANCE", color = Color(0xB3FFFFFF), fontSize = 11.sp)
                    Text("PKR ${state.walletBalance.toInt()}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                    Text("Ahmad Khan • Premium Member", color = Color(0xCCFFFFFF), fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Saved Wallet", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text("Easypaisa Wallet (0300****567)", color = TextMain, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Recent Transactions", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            
            Column(modifier = Modifier.padding(top = 8.dp)) {
                state.bookings.forEach { b ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .drawBehind {
                                drawLine(
                                    color = BorderGlass,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(b.location, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Slot ${b.slot} • ${b.date}", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                        Text("- PKR ${b.price.toInt()}", color = AccentOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 23. Bookings History Tab Screen
@Composable
fun BookingsHistoryScreen(state: SmartParkState) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Bookings",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.background(PrimaryLight, shape = RoundedCornerShape(15.dp)).border(1.dp, Primary, shape = RoundedCornerShape(15.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { Text("Upcoming", color = Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                Box(modifier = Modifier.background(CardBg, shape = RoundedCornerShape(15.dp)).border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { Text("Completed", color = TextSub, fontSize = 11.sp) }
                Box(modifier = Modifier.background(CardBg, shape = RoundedCornerShape(15.dp)).border(1.dp, BorderGlass, shape = RoundedCornerShape(15.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { Text("Cancelled", color = TextSub, fontSize = 11.sp) }
            }

            state.bookings.forEach { b ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(CardBg, shape = RoundedCornerShape(10.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(b.location, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Slot ${b.slot} • ${b.date}", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        Text(b.time, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = b.status.uppercase(),
                            color = when (b.status) {
                                "upcoming" -> Primary
                                "completed" -> AccentGreen
                                else -> Color.Red
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text("PKR ${b.price.toInt()}", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

// 24. Profile Screen
@Composable
fun ProfileScreen(
    state: SmartParkState,
    onManageFleet: () -> Unit,
    onLogout: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Profile",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Primary, shape = CircleShape)
                        .border(2.dp, BorderGlass, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("AK", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text("Ahmad Khan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 8.dp))
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .background(if (state.isVip) BgDarker else VipGold, shape = RoundedCornerShape(15.dp))
                        .border(1.dp, VipGold, shape = RoundedCornerShape(15.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (state.isVip) "★ VIP Platinum Member" else "Premium Member",
                        color = VipGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Phone Number:", color = TextMuted, fontSize = 12.sp)
                        Text("+92 300 1234567", color = TextMain, fontSize = 12.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Reserved Parks:", color = TextMuted, fontSize = 12.sp)
                        Text("${state.bookings.size} Sessions", color = TextMain, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Fleet click card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .clickable(onClick = onManageFleet)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🚗 Manage Fleet", color = TextMain, fontSize = 14.sp)
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Fleet", tint = TextMuted)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg, shape = RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                    .clickable { triggerNotification("Support Center opened") }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎧 Help & Support", color = TextMain, fontSize = 14.sp)
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Support", tint = TextMuted)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = CardBg),
                border = BorderStroke(1.dp, Color.Red),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Log Out", color = Color.Red)
            }
        }
    }
}

// 25. Manage Fleet Screen
@Composable
fun ManageFleetScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Manage Fleet",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
            IconButton(onClick = onAdd) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = TextSub)
            }
        }

        ScrollView(modifier = Modifier.fillMaxSize(), contentContainerStyle = Modifier.padding(16.dp)) {
            Text(
                text = "Switch between your primary vehicles easily for quick bookings.",
                color = TextMuted,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            state.vehicles.forEachIndexed { idx, veh ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(
                            if (veh.isDefault) PrimaryLight else CardBg,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            1.dp,
                            if (veh.isDefault) Primary else BorderGlass,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            val newList = state.vehicles.mapIndexed { index, v -> v.copy(isDefault = index == idx) }
                            state.vehicles = newList
                            triggerNotification("Default vehicle: ${veh.name}")
                        }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(veh.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(veh.plate, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    if (veh.isDefault) {
                        Box(
                            modifier = Modifier
                                .background(Primary, shape = RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("DEFAULT", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// 26. Add Vehicle
@Composable
fun AddVehicleScreen(
    state: SmartParkState,
    onBack: () -> Unit,
    triggerNotification: (String) -> Unit
) {
    var newVehName by remember { mutableStateOf("") }
    var newVehPlate by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BgDark)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSub)
            }
            Text(
                text = "Add Vehicle",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Vehicle Name", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = newVehName,
                        onValueChange = { newVehName = it },
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("License Plate Number", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(CardBg, shape = RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGlass, shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = newVehPlate,
                        onValueChange = { newVehPlate = it },
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    if (newVehName.isNotEmpty() && newVehPlate.isNotEmpty()) {
                        state.vehicles = state.vehicles + Vehicle(newVehName, newVehPlate, false)
                        triggerNotification("Added Vehicle: $newVehName")
                        onBack()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Save Vehicle", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ScrollView(
    modifier: Modifier = Modifier,
    contentContainerStyle: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .then(contentContainerStyle),
        content = content
    )
}

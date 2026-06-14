package com.example.smartpark.ui.main

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.data.Vehicle
import com.example.smartpark.theme.*
import kotlinx.coroutines.delay

// ---------------------------------------------------------------------------
// Splash
// ---------------------------------------------------------------------------
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring())
        delay(1400)
        onFinished()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF0B3FA8)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.scale(scale.value).size(96.dp).clip(RoundedCornerShape(26.dp)).background(Color(0xFF3B82F6)),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(64.dp).clip(CircleShape).border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape), contentAlignment = Alignment.Center) {
                    Text("P", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("SmartPark PK", color = Color.White, fontFamily = Inter, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Smart Parking, Made Simple", color = Color.White.copy(alpha = 0.85f), fontFamily = Inter, fontSize = 14.sp)
        }
        Text(
            "V 2.4.0 • Precision Urbanist UI",
            color = Color.White.copy(alpha = 0.6f), fontFamily = Inter, fontSize = 11.sp,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 28.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Onboarding (3 steps)
// ---------------------------------------------------------------------------
@Composable
fun OnboardingScreen(step: Int, onNext: () -> Unit, onSkip: () -> Unit) {
    val titles = listOf("Find Nearby Parking", "Reserve Your Slot", "Pay Digitally & Get Reminders")
    val bodies = listOf(
        "Find parking easily in malls, hospitals, offices, universities, and busy city areas across Pakistan.",
        "No more circling around. Book your preferred parking slot for minutes, hours, or a full day in advance.",
        "Seamless payments via JazzCash, Easypaisa, Raast QR, or Card. Get timely reminders before your time expires.",
    )
    Column(
        Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp),
    ) {
        // Header
        if (step == 3) {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                LogoMark(); Spacer(Modifier.width(8.dp))
                Text("SmartPark PK", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Text("SKIP", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onSkip))
            }
        } else {
            Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.CenterEnd) {
                Text("Skip", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.clickable(onClick = onSkip))
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (step) {
                1 -> HeroFind()
                2 -> HeroReserve()
                else -> HeroPay()
            }
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(titles[step - 1], color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = if (step == 3) 20.sp else 24.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(bodies[step - 1], color = TextSecondary, fontFamily = Inter, fontSize = 16.sp, lineHeight = 26.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(24.dp))
        PaginationDots(3, step - 1, Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(20.dp))
        PrimaryButton(if (step == 3) "Get Started" else "Next", icon = if (step == 3) Icons.Filled.Done else Icons.Rounded.ArrowForward, onClick = onNext)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable private fun LogoMark(size: Int = 32) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape((size / 3.5).dp)).background(BrandBlue), contentAlignment = Alignment.Center) {
        Text("P", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = (size / 1.8).sp)
    }
}

@Composable private fun HeroFind() {
    Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(BrandBlueSoft, BrandBlueTint))), contentAlignment = Alignment.Center) {
        Box(Modifier.size(116.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Map, null, tint = BrandBlue, modifier = Modifier.size(72.dp))
        }
        Row(Modifier.align(Alignment.TopStart).padding(24.dp).clip(RoundedCornerShape(12.dp)).background(BrandBlue).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.LocationOn, null, tint = Color.White, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(4.dp))
            Text("Mall One", color = Color.White, fontFamily = Inter, fontSize = 10.sp)
        }
        Row(Modifier.align(Alignment.BottomEnd).padding(24.dp).clip(RoundedCornerShape(14.dp)).background(Color.White).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.DirectionsCar, background = BrandBlueSoft, tint = BrandBlue, size = 34, radius = 8, iconSize = 16)
            Spacer(Modifier.width(8.dp))
            Column { Text("Parking Available", color = TextPrimary, fontFamily = Inter, fontSize = 11.sp, fontWeight = FontWeight.SemiBold); Text("24 Spots free", color = Success, fontFamily = Inter, fontSize = 10.sp) }
        }
    }
}

@Composable private fun HeroReserve() {
    Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(24.dp)).background(BrandBlueTint), contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) { col ->
                        val isBooked = row == 0 && col == 1
                        val isCar = (row == 1 && col == 1) || (row == 0 && col == 0)
                        Box(
                            Modifier.size(58.dp).clip(RoundedCornerShape(10.dp))
                                .background(if (isBooked) BrandBlue else Color.White.copy(alpha = 0.6f))
                                .border(1.dp, if (isBooked) BrandBlue else BorderColor, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                isBooked -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("BOOKED", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 8.sp)
                                    Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text("SLOT A2", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 9.sp)
                                }
                                isCar -> Icon(Icons.Rounded.DirectionsCar, null, tint = TextFaint, modifier = Modifier.size(26.dp))
                                else -> Icon(Icons.Rounded.Add, null, tint = BorderStrong, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun HeroPay() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(
            Triple("JazzCash", "Mobile Wallet", WarningSoft),
            Triple("Easypaisa", "Instant Pay", EvGreenSoft),
            Triple("Raast ID", "State Bank QR", BrandBlueSoft),
        ).forEachIndexed { i, (title, sub, bg) ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(if (i == 2) Icons.Rounded.QrCode2 else Icons.Rounded.AccountBalanceWallet, background = bg, tint = if (i == 0) Warning else if (i == 1) EvGreen else BrandBlue, size = 40, radius = 10, iconSize = 20)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) { Text(title, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text(sub, color = TextMuted, fontFamily = Inter, fontSize = 11.sp) }
                if (i == 0) Icon(Icons.Rounded.CheckCircle, null, tint = BrandBlue, modifier = Modifier.size(22.dp))
            }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BrandBlue).padding(16.dp)) {
            Text("TOTAL DUE", color = Color.White.copy(alpha = 0.8f), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            Text("Rs. 150.00", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.2f)).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                Text("PAY NOW", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.5.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Login (email / password)
// ---------------------------------------------------------------------------
@Composable
fun LoginScreen(state: SmartParkState, onSuccess: () -> Unit, onSignup: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(28.dp))
        LogoMark(56)
        Spacer(Modifier.height(20.dp))
        Text("Welcome Back", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Spacer(Modifier.height(4.dp))
        Text("Log in to your SmartPark account", color = TextMuted, fontFamily = Inter, fontSize = 15.sp)
        Spacer(Modifier.height(24.dp))
        AuthField("EMAIL", email, { email = it }, "you@example.com", Icons.Rounded.MailOutline, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(16.dp))
        AuthField("PASSWORD", password, { password = it }, "••••••••", Icons.Rounded.Lock, isPassword = true)
        Spacer(Modifier.height(8.dp))
        Text("Forgot password?", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.align(Alignment.End).clickable {
            if (email.isBlank()) state.islandNotification = "Enter your email first"
            else state.resetPassword(email) { err -> state.islandNotification = err ?: "Password reset email sent" }
        })
        Spacer(Modifier.height(20.dp))
        PrimaryButton(if (loading) "Logging in…" else "Log In", icon = Icons.Rounded.ChevronRight, enabled = !loading) {
            if (email.isBlank() || password.isBlank()) { state.islandNotification = "Enter your email and password"; return@PrimaryButton }
            loading = true
            state.signIn(email, password) { ok -> loading = false; if (ok) onSuccess() }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Don't have an account? ", color = TextMuted, fontFamily = Inter, fontSize = 14.sp)
            Text("Sign Up", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable(onClick = onSignup))
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ---------------------------------------------------------------------------
// Sign Up (email / password)
// ---------------------------------------------------------------------------
@Composable
fun SignupScreen(state: SmartParkState, onBack: () -> Unit, onSuccess: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Box(Modifier.size(40.dp).clip(CircleShape).background(SurfaceMuted).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Create Account", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Spacer(Modifier.height(4.dp))
        Text("Join SmartPark in seconds", color = TextMuted, fontFamily = Inter, fontSize = 15.sp)
        Spacer(Modifier.height(24.dp))
        AuthField("FULL NAME", name, { name = it }, "Ahmad Khan", Icons.Rounded.PersonOutline)
        Spacer(Modifier.height(16.dp))
        AuthField("EMAIL", email, { email = it }, "you@example.com", Icons.Rounded.MailOutline, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(16.dp))
        AuthField("PASSWORD", password, { password = it }, "At least 6 characters", Icons.Rounded.Lock, isPassword = true)
        Spacer(Modifier.height(16.dp))
        AuthField("CONFIRM PASSWORD", confirm, { confirm = it }, "Re-enter password", Icons.Rounded.Lock, isPassword = true)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(if (loading) "Creating account…" else "Sign Up", icon = Icons.Rounded.ChevronRight, enabled = !loading) {
            when {
                email.isBlank() || password.isBlank() -> state.islandNotification = "Enter email and password"
                password.length < 6 -> state.islandNotification = "Password must be at least 6 characters"
                password != confirm -> state.islandNotification = "Passwords do not match"
                else -> { loading = true; state.signUp(name, email, password) { ok -> loading = false; if (ok) onSuccess() } }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Already have an account? ", color = TextMuted, fontFamily = Inter, fontSize = 14.sp)
            Text("Log In", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable(onClick = onBack))
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun AuthField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String, leading: ImageVector, isPassword: Boolean = false, keyboardType: KeyboardType = KeyboardType.Text) {
    var visible by remember { mutableStateOf(false) }
    Column {
        Text(label, color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.6.sp)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderStrong, RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(leading, null, tint = TextMuted, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) Text(placeholder, color = TextFaint, fontFamily = Inter, fontSize = 15.sp)
                BasicTextField(
                    value, onValueChange, singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontFamily = Inter, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                    keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
                    visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(BrandBlue),
                )
            }
            if (isPassword) Icon(if (visible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, "toggle", tint = TextMuted, modifier = Modifier.size(20.dp).clickable { visible = !visible })
        }
    }
}

// ---------------------------------------------------------------------------
// OTP
// ---------------------------------------------------------------------------
@Composable
fun OtpScreen(onBack: () -> Unit, onVerify: () -> Unit, triggerNotification: (String) -> Unit) {
    var otp by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        // Wordmark header
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.CenterStart) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlue, modifier = Modifier.size(22.dp))
            }
            Text("SmartPark", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(40.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(16.dp)).background(BrandBlueSoft), contentAlignment = Alignment.Center) {
                Box(Modifier.size(60.dp).clip(CircleShape).background(BrandBlueTint), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.SimCard, null, tint = BrandBlue, modifier = Modifier.size(40.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Verify Your Phone", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(Modifier.height(8.dp))
            Text("We've sent a 6-digit code to +92 300 1234567. Please enter it below to secure your account.", color = TextSecondary, fontFamily = Inter, fontSize = 15.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(24.dp))
            BasicTextField(
                value = otp,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) otp = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(6) { i ->
                            val ch = otp.getOrNull(i)?.toString() ?: ""
                            val active = i == otp.length
                            Box(
                                Modifier.weight(1f).height(50.dp).clip(RoundedCornerShape(12.dp)).background(Surface).border(if (ch.isNotEmpty() || active) 2.dp else 1.dp, if (ch.isNotEmpty() || active) BrandBlue else BorderStrong, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) { Text(ch, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp) }
                        }
                    }
                },
            )
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Didn't receive the code?", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text("Resend Code (29s)", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Verify") { if (otp.length == 6) { triggerNotification("OTP Verified Successfully"); onVerify() } else triggerNotification("Enter the 6-digit code") }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(14.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Info, null, tint = BrandBlue, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("The code is valid for 10 minutes. For security, do not share this code with anyone, including SmartPark staff.", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp, lineHeight = 19.sp)
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, null, tint = TextFaint, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(6.dp))
                Text("SECURE VERIFICATION", color = TextFaint, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.8.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Location Permission
// ---------------------------------------------------------------------------
@Composable
fun LocationPermissionScreen(onAllow: () -> Unit) {
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> onAllow() }
    Column(
        Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Illustration: phone with a map + pin card
        Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(BrandBlueSoft, BrandBlueTint))), contentAlignment = Alignment.Center) {
            Box(Modifier.size(76.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MyLocation, null, tint = BrandBlue, modifier = Modifier.size(48.dp))
            }
            Row(Modifier.align(Alignment.TopEnd).padding(20.dp).clip(RoundedCornerShape(10.dp)).background(Color.White).border(1.dp, BorderColor, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(EvGreen)); Spacer(Modifier.width(5.dp))
                Text("EV Ready", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
            }
            Row(Modifier.align(Alignment.BottomStart).padding(20.dp).clip(RoundedCornerShape(10.dp)).background(BrandBlue).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, null, tint = Color.White, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(4.dp))
                Text("Spot A-24", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("Enable Location Services", color = TextPrimary, fontFamily = Inter, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text("To find the nearest parking spots and guide you to your reserved slot, we need access to your location.", color = TextSecondary, fontFamily = Inter, fontSize = 15.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        PrimaryButton("Allow Location Access", icon = Icons.Rounded.Navigation) {
            launcher.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
        }
        Spacer(Modifier.height(12.dp))
        SecondaryButton("Enter Location Manually", onAllow, icon = Icons.Rounded.EditLocationAlt, contentColor = TextSecondary)
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Lock, null, tint = TextFaint, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(6.dp))
            Text("PRIVACY GUARANTEED • SMARTPARK PK", color = TextFaint, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 10.sp, letterSpacing = 0.5.sp)
        }
    }
}

// ---------------------------------------------------------------------------
// Vehicle Type Selection (2-column grid)
// ---------------------------------------------------------------------------
private data class VType(val id: String, val label: String, val icon: ImageVector, val tint: Color, val bg: Color)

@Composable
fun VehicleTypeScreen(state: SmartParkState, onBack: () -> Unit, onConfirm: () -> Unit) {
    val options = listOf(
        VType("car", "Car", Icons.Rounded.DirectionsCar, BrandBlue, BrandBlueSoft),
        VType("bike", "Bike", Icons.Rounded.TwoWheeler, Purple, PurpleSoft),
        VType("ev", "EV Car", Icons.Rounded.ElectricCar, EvGreen, EvGreenSoft),
        VType("evbike", "EV Bike", Icons.Rounded.ElectricBike, EvGreen, EvGreenSoft),
        VType("vip", "VIP Car", Icons.Rounded.WorkspacePremium, VipGoldBright, VipGoldSoft),
        VType("ambulance", "Ambulance", Icons.Rounded.Emergency, EmergencyRed, EmergencyRedSoft),
        VType("disabled", "Disabled-access", Icons.Rounded.Accessible, EvGreen, EvGreenSoft),
    )
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlue, modifier = Modifier.size(22.dp).clickable(onClick = onBack))
            Spacer(Modifier.width(12.dp))
            Text("SmartPark", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.AccountCircle, "Profile", tint = BrandBlue, modifier = Modifier.size(26.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Select Your Vehicle Type", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text("Choose the vehicle you're driving to find the best-suited parking spot in the city.", color = TextMuted, fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(20.dp))
            options.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { opt -> VTypeCard(Modifier.weight(1f), opt, state.bookingSession.vehicleType == opt.id) { state.bookingSession = state.bookingSession.copy(vehicleType = opt.id) } }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Box(Modifier.padding(20.dp)) { PrimaryButton("Confirm Vehicle Selection", onClick = onConfirm) }
    }
}

@Composable
private fun VTypeCard(modifier: Modifier, opt: VType, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(if (selected) BrandBlueSoft else Surface).border(if (selected) 2.dp else 1.dp, if (selected) BrandBlue else BorderColor, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(opt.bg), contentAlignment = Alignment.Center) {
            Icon(opt.icon, null, tint = opt.tint, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(opt.label, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

// ---------------------------------------------------------------------------
// Add Vehicle
// ---------------------------------------------------------------------------
@Composable
fun AddVehicleScreen(state: SmartParkState, onBack: () -> Unit, triggerNotification: (String) -> Unit) {
    var plate by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(0) }
    val swatches = listOf(Color.White, Color(0xFF111827), Color(0xFF9CA3AF), Color(0xFFDC2626), Color(0xFF2563EB))
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        AppHeader("Add New Vehicle", onBack = onBack, trailing = {
            Box(Modifier.size(36.dp).clip(CircleShape).background(Surface).border(1.dp, BorderColor, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.HelpOutline, null, tint = TextMuted, modifier = Modifier.size(18.dp))
            }
        })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(BrandBlueSoft, BrandBlueTint))), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Register your vehicle for automated\nentry and hassle-free parking.", color = TextSecondary, fontFamily = Inter, fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("VEHICLE PLATE NUMBER", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(8.dp))
            AppTextField(plate, { plate = it.uppercase() }, "e.g. LEA-1234", leading = Icons.Rounded.PinDrop)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, null, tint = BrandBlue, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(6.dp))
                Text("Ensure plate number matches your registration.", color = TextMuted, fontFamily = Inter, fontSize = 12.sp)
            }
            Spacer(Modifier.height(18.dp))
            Text("VEHICLE MODEL", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(8.dp))
            AppTextField(model, { model = it }, "e.g. Toyota Corolla", leading = Icons.Rounded.DirectionsCar)
            Spacer(Modifier.height(18.dp))
            Text("VEHICLE COLOR", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                swatches.forEachIndexed { i, c ->
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(c).border(if (color == i) 3.dp else 1.dp, if (color == i) BrandBlue else BorderStrong, CircleShape).clickable { color = i },
                    )
                }
                Box(Modifier.size(36.dp).clip(CircleShape).border(1.dp, BorderStrong, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfaceMuted).padding(14.dp)) {
                Text("By adding this vehicle, you permit SmartPark Pakistan to use license plate recognition (LPR) for automatic gate access at participating smart facilities.", color = TextMuted, fontFamily = Inter, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
        Box(Modifier.padding(20.dp)) {
            PrimaryButton("Save Vehicle", icon = Icons.Rounded.DirectionsCar) {
                if (plate.isNotBlank()) {
                    state.addVehicle(Vehicle(model.ifBlank { "My Vehicle" }, plate.trim()))
                    triggerNotification("Vehicle added to your fleet"); onBack()
                } else triggerNotification("Please enter the plate number")
            }
        }
    }
}

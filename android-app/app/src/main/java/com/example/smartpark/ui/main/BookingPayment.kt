package com.example.smartpark.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.Booking
import com.example.smartpark.data.BookingStatus
import com.example.smartpark.data.SmartParkState
import kotlin.random.Random
import com.example.smartpark.theme.*

// Shared centered wordmark/back header used across booking screens
@Composable
private fun CenterHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Text(title, color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
    }
}

@Composable
private fun BottomCtaBar(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(16.dp, spotColor = Color(0x1A0F172A)).background(Surface).padding(16.dp)) { content() }
}

// ---------------------------------------------------------------------------
// Booking Duration
// ---------------------------------------------------------------------------
@Composable
fun DurationPickerScreen(state: SmartParkState, onBack: () -> Unit, onNext: () -> Unit) {
    var start by remember { mutableStateOf(state.bookingSession.startTime) }
    var end by remember { mutableStateOf(state.bookingSession.endTime) }
    var quick by remember { mutableStateOf("2 hours") }
    fun apply(s: String, e: String, hours: Int) {
        start = s; end = e
        state.bookingSession = state.bookingSession.copy(startTime = s, endTime = e, duration = hours.toDouble(), price = hours * 100)
    }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        CenterHeader("Booking Duration", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            // Location banner
            Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1E3A66), Color(0xFF0B1C30))))) {
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("LOCATION HUB", color = Color.White.copy(alpha = 0.7f), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.5.sp)
                    Text(state.bookingSession.location, color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(state.bookingSession.address, color = Color.White.copy(alpha = 0.85f), fontFamily = Inter, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TimeField(Modifier.weight(1f), "Start Time", "Today", start, Icons.Rounded.Schedule, false)
                TimeField(Modifier.weight(1f), "End Time", "Today", end, Icons.Rounded.CalendarToday, true)
            }
            Spacer(Modifier.height(20.dp))
            Text("Quick Select", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("30 min" to 1, "1 hour" to 1, "2 hours" to 2, "Full Day" to 8).forEach { (label, h) ->
                    SelectableChip(label, quick == label, onClick = { quick = label; apply("14:00", "%02d:00".format(14 + h), h) })
                }
            }
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(16.dp)) {
                InfoRow("Total Duration", "${state.bookingSession.duration.toInt()} Hours")
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Estimated Price", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp)
                    Text("PKR ${state.bookingSession.price}", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(SurfaceMuted).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, null, tint = TextMuted, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                Text("Note: You will be notified 15 minutes before your time expires.", color = TextSecondary, fontFamily = Inter, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
        BottomCtaBar { PrimaryButton("Proceed to Summary", icon = Icons.Rounded.ChevronRight, onClick = onNext) }
    }
}

@Composable
private fun TimeField(modifier: Modifier, label: String, day: String, time: String, icon: ImageVector, active: Boolean) {
    Column(modifier) {
        Text(label, color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Surface).border(if (active) 1.5.dp else 1.dp, if (active) BrandBlueBright else BorderStrong, RoundedCornerShape(10.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Column { Text(day, color = TextSecondary, fontFamily = Inter, fontSize = 11.sp); Text(time, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp) }
        }
    }
}

// ---------------------------------------------------------------------------
// Zone Selection
// ---------------------------------------------------------------------------
private data class ZoneInfo(val name: String, val category: String, val avail: String, val pct: Int, val icon: ImageVector, val color: Color, val soft: Color)

@Composable
fun ZoneSelectionScreen(state: SmartParkState, onBack: () -> Unit, onNext: () -> Unit) {
    val zones = listOf(
        ZoneInfo("Civilian Zone", "Standard", "45/100 Available", 45, Icons.Rounded.DirectionsCar, Color(0xFF1E40AF), Color(0xFFDCE6FF)),
        ZoneInfo("Bike Zone", "Two-Wheel", "12/50 Available", 24, Icons.Rounded.TwoWheeler, Purple, PurpleSoft),
        ZoneInfo("VIP Zone", "PREMIUM", "2/10 Available", 20, Icons.Rounded.WorkspacePremium, Color(0xFFD69E2E), Color(0xFFFFF4D6)),
        ZoneInfo("EV Charging", "Eco-Friendly", "4/8 Available", 50, Icons.Rounded.EvStation, Success, EvGreenSoft),
        ZoneInfo("Emergency", "Restricted", "2/2 Available", 100, Icons.Rounded.Emergency, Color(0xFFE53E3E), Color(0xFFFCE0E0)),
        ZoneInfo("Disabled-access", "Accessibility", "1/5 Available", 20, Icons.Rounded.Accessible, Teal, TealSoft),
    )
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        CenterHeader("Select Zone", onBack, trailing = { Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = TextPrimary, modifier = Modifier.size(20.dp)) })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Choose your preferred parking area in", color = TextSecondary, fontFamily = Inter, fontSize = 15.sp)
            Text(state.bookingSession.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Box(Modifier.padding(top = 4.dp).width(40.dp).height(2.dp).background(BrandBlue))
            Spacer(Modifier.height(16.dp))
            zones.forEach { z ->
                val selected = state.bookingSession.zone == z.name
                Column(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(14.dp)).background(Surface).border(if (selected) 2.dp else 1.dp, if (selected) BrandBlue else BorderColor, RoundedCornerShape(14.dp)).clickable { state.bookingSession = state.bookingSession.copy(zone = z.name) }.padding(16.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(z.icon, background = z.soft, tint = z.color, size = 40, radius = 10, iconSize = 20)
                        Spacer(Modifier.weight(1f))
                        StatusPill(z.category, z.color, z.soft)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(z.name, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(z.avail, color = TextSecondary, fontFamily = Inter, fontSize = 13.sp)
                        Text("${z.pct}%", color = z.color, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(BrandBlueSoft)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(z.pct / 100f).clip(CircleShape).background(z.color))
                    }
                }
            }
        }
        BottomCtaBar { PrimaryButton("Next: Select Slot", icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onNext) }
    }
}

// ---------------------------------------------------------------------------
// Slot Selection
// ---------------------------------------------------------------------------
private sealed class Slot {
    data class Normal(val id: String, val status: String) : Slot() // available | occupied
    data class Special(val kind: String) : Slot() // vip | ev | emergency
}

@Composable
fun SlotSelectionScreen(state: SmartParkState, onBack: () -> Unit, onConfirm: () -> Unit, triggerNotification: (String) -> Unit) {
    val grid = listOf(
        Slot.Normal("A-01", "occupied"), Slot.Normal("A-02", "available"), Slot.Normal("A-03", "occupied"), Slot.Special("vip"),
        Slot.Special("ev"), Slot.Normal("A-06", "available"), Slot.Special("emergency"), Slot.Normal("A-08", "available"),
        Slot.Normal("A-21", "occupied"), Slot.Normal("A-22", "available"), Slot.Special("ev"), Slot.Normal("A-24", "available"),
        Slot.Normal("A-25", "occupied"), Slot.Special("vip"), Slot.Normal("A-27", "occupied"), Slot.Normal("A-28", "available"),
    )
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        AppHeader("Select Slot", onBack = onBack, subtitle = "Zone: ${state.bookingSession.zone}", trailing = {
            Box(Modifier.size(36.dp).clip(CircleShape).background(BrandBlueSoft), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Info, null, tint = BrandBlue, modifier = Modifier.size(18.dp)) }
        })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFEEF3FF)).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Text("ENTRANCE", color = Color(0xFF8A90A6), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(12.dp))
                grid.chunked(4).forEachIndexed { rowIdx, row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { slot ->
                            SlotTile(Modifier.weight(1f), slot, state.bookingSession.slot) { id ->
                                state.bookingSession = state.bookingSession.copy(slot = id); triggerNotification("Selected: $id")
                            }
                        }
                    }
                    if (rowIdx == 1) {
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderStrong))
                        Spacer(Modifier.height(10.dp))
                    } else Spacer(Modifier.height(12.dp))
                }
                Text("EXIT", color = Color(0xFF8A90A6), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.sp, modifier = Modifier.align(Alignment.End))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LegendItem(Surface, BrandBlue, "Available"); LegendItem(Color(0xFFD9DCE6), Color(0xFFD9DCE6), "Occupied"); LegendItem(BrandBlue, BrandBlue, "Selected")
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LegendItem(Surface, Color(0xFFD69E2E), "VIP"); LegendItem(Surface, Success, "EV"); LegendItem(Surface, Color(0xFFE53E3E), "Emergency")
            }
            Spacer(Modifier.height(8.dp))
        }
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(28.dp)).background(BrandBlueSoft).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, null, tint = BrandBlue, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text(state.bookingSession.slot?.let { "Slot $it selected" } ?: "Select a slot", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text("Rs. 150/hr", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(12.dp))
            BottomCtaBar {
                if (state.bookingSession.slot != null) PrimaryButton("Confirm Slot", icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onConfirm)
                else SecondaryButton("Confirm Slot", {}, contentColor = TextFaint)
            }
        }
    }
}

@Composable
private fun SlotTile(modifier: Modifier, slot: Slot, selectedId: String?, onSelect: (String) -> Unit) {
    when (slot) {
        is Slot.Normal -> {
            val selected = slot.id == selectedId
            val occupied = slot.status == "occupied"
            val bg = when { selected -> BrandBlue; occupied -> Color(0xFFD9DCE6); else -> Surface }
            val border = when { selected -> BrandBlue; occupied -> Color(0xFFD9DCE6); else -> BrandBlue }
            Box(modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(bg).border(1.5.dp, border, RoundedCornerShape(12.dp)).clickable(enabled = !occupied) { onSelect(slot.id) }, contentAlignment = Alignment.Center) {
                Text(slot.id, color = if (selected) Color.White else if (occupied) Color(0xFF9AA0B0) else BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        is Slot.Special -> {
            val (icon, color) = when (slot.kind) {
                "vip" -> Icons.Rounded.Star to Color(0xFFE0A82E)
                "ev" -> Icons.Rounded.EvStation to Success
                else -> Icons.Rounded.Emergency to Color(0xFFE53E3E)
            }
            Box(modifier.aspectRatio(1f).clip(RoundedCornerShape(12.dp)).background(Surface).border(1.5.dp, color, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun LegendItem(fill: Color, border: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(fill).border(1.5.dp, border, RoundedCornerShape(4.dp))); Spacer(Modifier.width(6.dp))
        Text(label, color = TextSecondary, fontFamily = Inter, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------------
// Booking Summary
// ---------------------------------------------------------------------------
@Composable
fun BookingSummaryScreen(state: SmartParkState, onBack: () -> Unit, onPay: () -> Unit) {
    val veh = state.vehicles.find { it.isDefault } ?: state.vehicles[0]
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        AppHeader("Booking Summary", onBack = onBack, trailing = { Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = TextMuted, modifier = Modifier.size(20.dp)) })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1E3A66), Color(0xFF0B1C30))))) {
                StatusPill("✓ Verified", Color.White, BrandBlueBright, Modifier.align(Alignment.TopEnd).padding(12.dp))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("ACTIVE SELECTION", color = Color.White.copy(alpha = 0.7f), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.5.sp)
                    Text(state.bookingSession.location, color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniInfoCard(Modifier.weight(1f), Icons.Rounded.GridView, "Zone", state.bookingSession.zone)
                MiniInfoCard(Modifier.weight(1f), Icons.Rounded.LocalParking, "Slot", state.bookingSession.slot ?: "A-24")
            }
            Spacer(Modifier.height(12.dp))
            LeadingCard(Icons.Rounded.DirectionsCar, "Vehicle", "${veh.name} (${veh.plate})", "Change")
            Spacer(Modifier.height(12.dp))
            LeadingCard(Icons.Rounded.Schedule, "Duration (${state.bookingSession.duration.toInt()} Hours)", "${state.bookingSession.startTime} - ${state.bookingSession.endTime}", "Edit")
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(16.dp)) {
                Text("PAYMENT SUMMARY", color = Color(0xFF8A90A6), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(12.dp))
                InfoRow("Base Rate", "PKR ${(state.bookingSession.price * 0.9).toInt()}")
                Spacer(Modifier.height(8.dp))
                InfoRow("Service Fee", "PKR ${(state.bookingSession.price * 0.1).toInt()}")
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(BorderStrong))
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total Amount", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("PKR ${state.bookingSession.price}", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.CheckBox, null, tint = BrandBlueBright, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
                Text("By confirming, you agree to our terms of service and parking regulations of ${state.bookingSession.location}.", color = TextSecondary, fontFamily = Inter, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
        BottomCtaBar { PrimaryButton("Confirm Booking", icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onPay) }
    }
}

@Composable
fun MiniInfoCard(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).padding(14.dp)) {
        Icon(icon, null, tint = BrandBlueBright, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(label, color = TextSecondary, fontFamily = Inter, fontSize = 12.sp)
        Text(value, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

@Composable
private fun LeadingCard(icon: ImageVector, label: String, value: String, action: String) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, size = 40, radius = 10, iconSize = 20)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) { Text(label, color = TextSecondary, fontFamily = Inter, fontSize = 12.sp); Text(value, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
        Text(action, color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------------
// Payment Method
// ---------------------------------------------------------------------------
private data class Method(val key: String, val title: String, val sub: String, val icon: ImageVector, val bonus: Boolean = false)

@Composable
fun PaymentMethodScreen(state: SmartParkState, onBack: () -> Unit, onSuccess: () -> Unit, triggerNotification: (String) -> Unit) {
    var selected by remember { mutableStateOf("raast") }
    val methods = listOf(
        Method("jazzcash", "JazzCash", "Instant mobile wallet", Icons.Rounded.AccountBalanceWallet),
        Method("easypaisa", "Easypaisa", "Pay via mobile number", Icons.Rounded.Payments),
        Method("raast", "Raast QR", "Instant Govt. Payment", Icons.Rounded.QrCode2),
        Method("card", "Debit/Credit Card", "Visa, Mastercard, PayPak", Icons.Rounded.CreditCard),
        Method("wallet", "Wallet Balance", "Current: PKR ${state.walletBalance}.00", Icons.Rounded.AccountBalanceWallet, bonus = true),
        Method("cash", "Cash at Counter", "Pay at exit point", Icons.Rounded.PointOfSale),
    )
    fun pay() {
        if (selected == "wallet" && state.walletBalance < state.bookingSession.price) { triggerNotification("Insufficient wallet balance"); return }
        triggerNotification("Processing Payment...")
        if (selected == "wallet") state.deductWallet(state.bookingSession.price)
        state.addBooking(Booking("#SP-${10000 + Random.nextInt(90000)}", state.bookingSession.location, state.bookingSession.slot ?: "A-24", "Today, Oct 24", "${state.bookingSession.startTime} - ${state.bookingSession.endTime}", state.bookingSession.price, BookingStatus.UPCOMING))
        state.timerSeconds = 7200
        onSuccess()
    }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        CenterHeader("Payment Method", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(BrandBlueBright, BrandBlue))).padding(20.dp)) {
                Text("TOTAL AMOUNT TO PAY", color = Color.White.copy(alpha = 0.7f), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("PKR ${state.bookingSession.price}", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("Incl. Tax", color = Color.White.copy(alpha = 0.7f), fontFamily = Inter, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.15f)).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = Color.White, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(6.dp))
                    Text("Valid for 15:00 mins", color = Color.White, fontFamily = Inter, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Select Method", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            methods.forEach { m ->
                val on = selected == m.key
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(12.dp)).background(if (on) Color(0xFFEFF4FF) else Surface).border(if (on) 1.5.dp else 1.dp, if (on) BrandBlueBright else BorderColor, RoundedCornerShape(12.dp)).clickable { selected = m.key }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(m.icon, background = if (on) BrandBlue else BrandBlueSoft, tint = if (on) Color.White else BrandBlueBright, size = 40, radius = 10, iconSize = 20)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(m.title, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            if (m.bonus) { Spacer(Modifier.width(8.dp)); StatusPill("BONUS", BrandBlueBright, BrandBlueSoft) }
                        }
                        Text(m.sub, color = TextSecondary, fontFamily = Inter, fontSize = 13.sp)
                    }
                    Box(Modifier.size(22.dp).clip(CircleShape).background(if (on) BrandBlue else Color.Transparent).border(if (on) 0.dp else 2.dp, BorderStrong, CircleShape), contentAlignment = Alignment.Center) {
                        if (on) Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, null, tint = TextFaint, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(6.dp))
                Text("Secure SSL Encrypted Payment", color = TextFaint, fontFamily = Inter, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
        BottomCtaBar { PrimaryButton("Pay PKR ${state.bookingSession.price}", icon = Icons.AutoMirrored.Rounded.ArrowForward) { pay() } }
    }
}

// ---------------------------------------------------------------------------
// Payment Success
// ---------------------------------------------------------------------------
@Composable
fun SuccessScreen(state: SmartParkState, onNext: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Menu, null, tint = BrandBlue, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Text("SmartPark", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.AccountCircle, null, tint = BrandBlue, modifier = Modifier.size(26.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Box(Modifier.size(96.dp).clip(CircleShape).background(BrandBlueSoft), contentAlignment = Alignment.Center) {
                Box(Modifier.size(72.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
            }
            Spacer(Modifier.height(20.dp))
            Text("Payment Successful!", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text("Your booking at ${state.bookingSession.location} is confirmed.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalParking, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                    Text("BOOKING DETAILS", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.5.sp, modifier = Modifier.weight(1f))
                    StatusPill("CONFIRMED", Success, SuccessSoft)
                }
                Spacer(Modifier.height(14.dp))
                InfoRow("Parking Slot", "Slot ${state.bookingSession.slot ?: "A-24"}")
                Spacer(Modifier.height(10.dp))
                InfoRow("Time Duration", "${state.bookingSession.startTime} - ${state.bookingSession.endTime}")
                Spacer(Modifier.height(10.dp))
                InfoRow("Total Amount", "PKR ${state.bookingSession.price}", valueColor = BrandBlueBright)
                Spacer(Modifier.height(14.dp))
                Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFE8EDF5)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Place, null, tint = BrandBlueBright, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton("View QR Pass", icon = Icons.Rounded.QrCode2, onClick = onNext)
            Spacer(Modifier.height(12.dp))
            Text("Back to Home", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.clickable(onClick = onNext))
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BrandBlueSoft).padding(12.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Info, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                Text("Show your QR code at the entrance sensor to lift the barrier automatically.", color = TextSecondary, fontFamily = Inter, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

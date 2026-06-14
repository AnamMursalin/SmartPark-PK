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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.Booking
import com.example.smartpark.data.BookingStatus
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.theme.*

@Composable
private fun WordmarkHeader(title: String = "SmartPark", trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Menu, null, tint = BrandBlue, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.weight(1f))
        if (trailing != null) trailing() else Icon(Icons.Rounded.AccountCircle, null, tint = BrandBlue, modifier = Modifier.size(30.dp))
    }
}

// ---------------------------------------------------------------------------
// Wallet & Payment History
// ---------------------------------------------------------------------------
@Composable
fun WalletScreen(state: SmartParkState) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding()) {
        WordmarkHeader()
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFF3460E0), BrandBlue))).padding(20.dp)) {
                Text("Total Balance", color = Color(0xFFDCE6FF), fontFamily = Inter, fontSize = 13.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("PKR ", color = Color.White, fontFamily = Inter, fontSize = 16.sp, modifier = Modifier.padding(bottom = 3.dp))
                    Text("%,d.00".format(state.walletBalance), color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color.White).clickable { state.addFunds(500) }.padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AddCircleOutline, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                        Text("Add Money", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF3B62D6)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.ReceiptLong, null, tint = Color.White, modifier = Modifier.size(22.dp)) }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Saved Payment Methods", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PayTile(Modifier.weight(1f), Icons.Rounded.Payments, "EasyPaisa", Color(0xFF16A34A), Color(0xFFE7F7EE))
                PayTile(Modifier.weight(1f), Icons.Rounded.CreditCard, "JazzCash", Color(0xFFDC2626), Color(0xFFFDEAEA))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.CreditCard, size = 40, radius = 10, iconSize = 20); Spacer(Modifier.width(12.dp))
                Text("**** 4242", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recent Transactions", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("View All", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
            Spacer(Modifier.height(12.dp))
            if (state.bookings.isEmpty()) {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(20.dp), horizontalArrangement = Arrangement.Center) {
                    Text("No transactions yet — book a slot to get started.", color = TextMuted, fontFamily = Inter, fontSize = 13.sp)
                }
            } else {
                state.bookings.forEach { b ->
                    val refunded = b.status == BookingStatus.CANCELLED
                    TxnRow(
                        if (refunded) Icons.AutoMirrored.Rounded.Undo else Icons.Rounded.NorthEast,
                        b.location, "Slot ${b.slot} • ${b.date}",
                        if (refunded) "+ PKR ${b.price}" else "- PKR ${b.price}",
                        if (refunded) BrandBlueBright else Danger,
                        b.status.name.lowercase().replaceFirstChar { it.uppercase() },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BrandBlueSoft).padding(14.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Info, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp))
                Text("You have 1 pending refund request for \"Blue Area Lot B\". Estimated arrival: 24-48 hours.", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PayTile(modifier: Modifier, icon: ImageVector, label: String, tint: Color, soft: Color) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(soft), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.height(8.dp))
        Text(label, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}

@Composable
private fun TxnRow(icon: ImageVector, title: String, time: String, amount: String, amountColor: Color, sub: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(14.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, size = 40, radius = 10, iconSize = 18); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) { Text(title, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text(time, color = TextSecondary, fontFamily = Inter, fontSize = 13.sp) }
        Column(horizontalAlignment = Alignment.End) { Text(amount, color = amountColor, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp); Text(sub, color = TextSecondary, fontFamily = Inter, fontSize = 12.sp) }
    }
}

// ---------------------------------------------------------------------------
// Bookings (Upcoming / Completed / Cancelled)
// ---------------------------------------------------------------------------
@Composable
fun BookingsHistoryScreen(state: SmartParkState, onOpen: () -> Unit, onRate: () -> Unit) {
    var tab by remember { mutableStateOf(BookingStatus.UPCOMING) }
    val filtered = state.bookings.filter { it.status == tab }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding()) {
        WordmarkHeader("SmartPark")
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            SegTab("Upcoming", tab == BookingStatus.UPCOMING) { tab = BookingStatus.UPCOMING }
            SegTab("Completed", tab == BookingStatus.COMPLETED) { tab = BookingStatus.COMPLETED }
            SegTab("Cancelled", tab == BookingStatus.CANCELLED) { tab = BookingStatus.CANCELLED }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            if (filtered.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(top = 60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.EventNote, null, tint = BorderStrong, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp)); Text("No ${tab.name.lowercase()} bookings", color = TextMuted, fontFamily = Inter, fontSize = 14.sp)
                }
            }
            filtered.forEach { b ->
                when (b.status) {
                    BookingStatus.UPCOMING -> UpcomingCard(b, onOpen) { state.cancelBooking(b.id) }
                    BookingStatus.COMPLETED -> CompletedCard(b, onRate)
                    BookingStatus.CANCELLED -> CancelledCard(b, onOpen)
                }
            }
            if (tab == BookingStatus.UPCOMING && filtered.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BrandBlueBright).padding(20.dp)) {
                    StatusPill("PRO TIP", Color.White, Color(0xFF3B62D6))
                    Spacer(Modifier.height(10.dp))
                    Text("Arriving early? Update your slot status.", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text("Get 10% off on extended parking hours when booked 2 hours in advance.", color = Color(0xFFC9D7FF), fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RowScope.SegTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.weight(1f).clickable(onClick = onClick).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = if (selected) BrandBlueBright else TextSecondary, fontFamily = Inter, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(2.dp).background(if (selected) BrandBlueBright else Color.Transparent))
    }
}

@Composable
private fun UpcomingCard(b: Booking, onOpen: () -> Unit, onCancel: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp).clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp))) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(Success))
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(b.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Row(Modifier.clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ConfirmationNumber, null, tint = BrandBlue, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(4.dp))
                    Text("Slot ${b.slot}", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailIconCol(Modifier.weight(1f), Icons.Rounded.CalendarMonth, "DATE", b.date)
                DetailIconCol(Modifier.weight(1f), Icons.Rounded.Schedule, "TIME", b.time.substringBefore(" -"))
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { PrimaryButton("View Details", onClick = onOpen) }
                Box(Modifier.weight(1f)) { SecondaryButton("Cancel", onCancel, contentColor = TextPrimary) }
            }
        }
    }
}

@Composable
private fun DetailIconCol(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, size = 40, radius = 10, iconSize = 20); Spacer(Modifier.width(8.dp))
        Column { Text(label, color = TextSecondary, fontFamily = Inter, fontSize = 11.sp); Text(value, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
    }
}

@Composable
private fun CompletedCard(b: Booking, onRate: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp).clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(BrandBlueSoft), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.LocalParking, null, tint = BrandBlue, modifier = Modifier.size(30.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(b.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    StatusPill("COMPLETED", Success, SuccessSoft)
                }
                Text("${b.date} • ${b.time}", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PKR ${b.price}", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Filled.Star, null, tint = Color(0xFF1F2937), modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp))
                    Text("4.8", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Row(Modifier.weight(1f).clickable(onClick = onRate), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FileDownload, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                Text("Download Receipt", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
            Box(Modifier.width(1.dp).height(20.dp).background(BorderColor))
            Row(Modifier.weight(1f).clickable(onClick = onRate), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.RateReview, null, tint = TextSecondary, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                Text("Rate & Review", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun CancelledCard(b: Booking, onOpen: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp).clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)).background(SurfaceMuted), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.LocalParking, null, tint = TextMuted, modifier = Modifier.size(26.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(b.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    StatusPill("CANCELLED", Danger, DangerSoft)
                }
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.CalendarMonth, null, tint = TextSecondary, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(4.dp)); Text("${b.date} • ${b.time.substringBefore(" -")}", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp) }
            }
        }
        Spacer(Modifier.height(12.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) { Text("SLOT", color = TextSecondary, fontFamily = Inter, fontSize = 11.sp); Text("${b.slot} (Basement)", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
            Column(Modifier.weight(1f)) { Text("FEE REFUNDED", color = TextSecondary, fontFamily = Inter, fontSize = 11.sp); Text("PKR ${b.price}.00", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { PrimaryButton("Rebook Now", icon = Icons.Rounded.Replay, onClick = onOpen) }
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Surface).border(1.dp, BorderStrong, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MoreVert, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// Profile & Support
// ---------------------------------------------------------------------------
@Composable
fun ProfileScreen(state: SmartParkState, onManageFleet: () -> Unit, onVip: () -> Unit, onLogout: () -> Unit, triggerNotification: (String) -> Unit) {
    var showEdit by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf("") }
    val initials = state.profileName.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "U" }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding()) {
        WordmarkHeader()
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFE9EFFB)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(Modifier.size(96.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Text(initials, color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 32.sp) }
                    Box(Modifier.size(28.dp).clip(CircleShape).background(BrandBlueBright).border(2.dp, Color(0xFFE9EFFB), CircleShape).clickable { nameDraft = state.profileName; showEdit = true }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Edit, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                }
                Spacer(Modifier.height(12.dp))
                Text(state.profileName, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(state.profilePhone, color = TextSecondary, fontFamily = Inter, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFCFDDF6)).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGold, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp))
                    Text(if (state.isVip) "VIP Platinum" else "Premium Member", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(Modifier.weight(1f), "TOTAL PARKS", "${state.bookings.size}"); StatTile(Modifier.weight(1f), "CREDITS", "Rs ${state.walletBalance}")
            }
            Spacer(Modifier.height(20.dp))
            Text("Account Management", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp))) {
                ProfileRow(Icons.Rounded.DirectionsCar, "Saved Vehicles", onManageFleet, true)
                ProfileRow(Icons.Rounded.Payments, "Payment Methods", { triggerNotification("Payment methods") }, true)
                ProfileRow(Icons.Rounded.WorkspacePremium, "VIP Membership", onVip, true)
                ProfileRow(Icons.AutoMirrored.Rounded.HelpOutline, "Help & Support", { triggerNotification("Support center opened") }, false)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(DangerSoft).clickable(onClick = onLogout).padding(vertical = 16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = Danger, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
                Text("Logout", color = Danger, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("Version 2.4.1 (Build 108)", color = TextSecondary, fontFamily = Inter, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(20.dp))
        }
        if (showEdit) {
            AlertDialog(
                onDismissRequest = { showEdit = false },
                title = { Text("Edit Profile", fontFamily = Inter, fontWeight = FontWeight.Bold) },
                text = { OutlinedTextField(nameDraft, { nameDraft = it }, singleLine = true, label = { Text("Full name") }) },
                confirmButton = { TextButton(onClick = { state.saveProfile(nameDraft.trim().ifBlank { state.profileName }, state.profilePhone); showEdit = false; triggerNotification("Profile updated") }) { Text("Save") } },
                dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Cancel") } },
            )
        }
    }
}

@Composable
private fun StatTile(modifier: Modifier, label: String, value: String) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(BrandBlueSoft).padding(16.dp)) {
        Text(label, color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Text(value, color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, label: String, onClick: () -> Unit, divider: Boolean) {
    Column {
        Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, size = 40, radius = 10, iconSize = 20); Spacer(Modifier.width(14.dp))
            Text(label, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.ChevronRight, null, tint = BorderStrong)
        }
        if (divider) Box(Modifier.fillMaxWidth().padding(start = 70.dp).height(1.dp).background(BorderColor))
    }
}

// ---------------------------------------------------------------------------
// Manage Vehicles
// ---------------------------------------------------------------------------
@Composable
fun ManageFleetScreen(state: SmartParkState, onBack: () -> Unit, onAdd: () -> Unit, triggerNotification: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        AppHeader("My Vehicles", onBack = onBack, trailing = { Icon(Icons.Rounded.AccountCircle, null, tint = BrandBlueBright, modifier = Modifier.size(26.dp)) })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("Manage Fleet", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text("Switch between your primary vehicles easily for quick bookings.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            state.vehicles.forEachIndexed { idx, veh ->
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp).clip(RoundedCornerShape(14.dp)).background(Surface).border(if (veh.isDefault) 1.5.dp else 1.dp, if (veh.isDefault) BrandBlue else BorderColor, RoundedCornerShape(14.dp)).clickable { state.setDefaultVehicle(idx); triggerNotification("Default vehicle: ${veh.name}") }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(BrandBlueSoft), contentAlignment = Alignment.Center) { Icon(if (veh.type == "bike") Icons.Rounded.TwoWheeler else Icons.Rounded.DirectionsCar, null, tint = BrandBlueBright, modifier = Modifier.size(26.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(veh.name, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (veh.isDefault) { Spacer(Modifier.width(8.dp)); StatusPill("Default", TextSecondary, BrandBlueSoft) }
                        }
                        Text(veh.plate, color = TextSecondary, fontFamily = Inter, fontSize = 14.sp)
                    }
                    Icon(Icons.Rounded.DeleteOutline, null, tint = if (state.vehicles.size > 1) Danger else TextFaint, modifier = Modifier.size(20.dp).clickable {
                        if (state.vehicles.size > 1) { state.removeVehicle(idx); triggerNotification("Vehicle removed") } else triggerNotification("Keep at least one vehicle")
                    })
                }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BrandBlueSoft).padding(16.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Info, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(10.dp))
                Text("The default vehicle is automatically selected when you start a new parking session.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, lineHeight = 19.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(Modifier.padding(16.dp)) { PrimaryButton("Add New Vehicle", icon = Icons.Rounded.Add, onClick = onAdd) }
    }
}

// ---------------------------------------------------------------------------
// Rating & Review
// ---------------------------------------------------------------------------
@Composable
fun RatingScreen(onBack: () -> Unit, onSubmit: () -> Unit, triggerNotification: (String) -> Unit) {
    var lotRating by remember { mutableStateOf(5) }
    var appRating by remember { mutableStateOf(5) }
    var review by remember { mutableStateOf("") }
    val tags = remember { mutableStateMapOf("Cleanliness" to true, "Security" to true, "Navigation" to false, "Slot Accuracy" to false, "EV Charger Working" to false, "Staff Behavior" to false) }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Close, "Close", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Text("SmartPark", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Box(Modifier.size(28.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Text("AK", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("How was your experience?", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Your feedback helps us make parking effortless in Pakistan's busiest districts.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            RatingCard("Parking Lot", lotRating) { lotRating = it }
            Spacer(Modifier.height(12.dp))
            RatingCard("App Experience", appRating) { appRating = it }
            Spacer(Modifier.height(20.dp))
            Text("What went well?", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            FlowChips(tags)
            Spacer(Modifier.height(20.dp))
            Text("Additional Comments", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().heightIn(min = 96.dp).clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderStrong, RoundedCornerShape(12.dp)).padding(14.dp)) {
                if (review.isEmpty()) Text("Tell us more about your experience...", color = TextFaint, fontFamily = Inter, fontSize = 14.sp)
                androidx.compose.foundation.text.BasicTextField(review, { review = it }, textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontFamily = Inter, fontSize = 14.sp), cursorBrush = androidx.compose.ui.graphics.SolidColor(BrandBlue), modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(16.dp))
        }
        Column(Modifier.fillMaxWidth().background(Surface).padding(16.dp)) {
            PrimaryButton("Submit Review") { triggerNotification("Thanks for your $lotRating★ review!"); onSubmit() }
        }
    }
}

@Composable
private fun RatingCard(label: String, rating: Int, onRate: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFEDF2FC)).padding(16.dp)) {
        Text(label, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 1..5) Icon(if (i <= rating) Icons.Filled.Star else Icons.Filled.StarBorder, null, tint = if (i <= rating) Amber else BorderStrong, modifier = Modifier.size(28.dp).clickable { onRate(i) })
        }
    }
}

@Composable
private fun FlowChips(tags: MutableMap<String, Boolean>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tags.keys.toList().chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    val on = tags[key] == true
                    Box(Modifier.weight(1f).clip(CircleShape).background(if (on) BrandBlueSoft else Surface).border(1.dp, if (on) BrandBlue else BorderStrong, CircleShape).clickable { tags[key] = !on }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(key, color = if (on) BrandBlue else TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

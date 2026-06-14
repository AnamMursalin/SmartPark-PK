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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.theme.*

@Composable
private fun SpecialtyHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Text(title, color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
    }
}

// ---------------------------------------------------------------------------
// EV Parking Detail (green theme)
// ---------------------------------------------------------------------------
@Composable
fun EvParkingDetailScreen(state: SmartParkState, onBack: () -> Unit, onSelectCharger: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        SpecialtyHeader("EV Charging", onBack, trailing = { Icon(Icons.Rounded.EvStation, null, tint = Success, modifier = Modifier.size(22.dp)) })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(Success, Color(0xFF0EA371))))) {
                Icon(Icons.Rounded.ElectricCar, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.align(Alignment.Center).size(72.dp))
                Row(Modifier.align(Alignment.BottomStart).padding(16.dp).clip(RoundedCornerShape(8.dp)).background(Success).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, null, tint = Color.White, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(5.dp))
                    Text("FAST CHARGING", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
            Column(Modifier.padding(16.dp).offset(y = (-30).dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text("Centaurus Mall EV Zone", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) { Text("PKR 15", color = Success, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text("per kWh", color = TextSecondary, fontFamily = Inter, fontSize = 11.sp) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(13.dp)); Text(" Blue Area, Islamabad, PK", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp) }
                Spacer(Modifier.height(12.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.EvStation, null, tint = Success, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("12 Chargers Available", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("● 8 Available", Success, SuccessSoft); StatusPill("3 Occupied", BrandBlueBright, BrandBlueSoft); StatusPill("1 Out of Service", Danger, DangerSoft)
                }
            }
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text("FACILITIES & FEATURES", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FacilityPill(Modifier.weight(1f), Icons.Rounded.Power, "Type 2 Connector"); FacilityPill(Modifier.weight(1f), Icons.Rounded.EvStation, "CCS2")
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FacilityPill(Modifier.weight(1f), Icons.Rounded.Bolt, "Fast Charging"); FacilityPill(Modifier.weight(1f), Icons.Rounded.Shield, "24/7 Security")
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("SELECT SPOT", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("View Map", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp))) {
                    Box(Modifier.width(4.dp).fillMaxHeight().background(Success))
                    Row(Modifier.padding(16.dp).weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text("Level 1 - Premium", color = TextSecondary, fontFamily = Inter, fontSize = 11.sp); Text("Spot #EV-01", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text("Ultra Fast (150kW)", color = Success, fontFamily = Inter, fontSize = 13.sp) }
                        Icon(Icons.Rounded.CheckCircle, null, tint = Success, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
        Row(Modifier.fillMaxWidth().background(Surface).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { PrimaryButton("Select Charger", icon = Icons.Rounded.Bolt, onClick = onSelectCharger) }
            Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BrandBlueBright, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Navigation, null, tint = BrandBlueBright, modifier = Modifier.size(22.dp)) }
        }
    }
}

@Composable
private fun FacilityPill(modifier: Modifier, icon: ImageVector, label: String) {
    Row(modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFEEF2FC)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
        Text(label, color = TextSecondary, fontFamily = Inter, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------------
// EV Charger Selection
// ---------------------------------------------------------------------------
@Composable
fun EvChargerSelectionScreen(state: SmartParkState, onBack: () -> Unit, onConfirm: () -> Unit) {
    var selected by remember { mutableStateOf("50") }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        SpecialtyHeader("Select Your Charger", onBack, trailing = { Box(Modifier.size(26.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Text("AK", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp) } })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(8.dp).clip(CircleShape).background(Success)); Spacer(Modifier.width(6.dp)); Text("AVAILABLE AT MALL OF ISLAMABAD", color = Success, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.3.sp) }
            Spacer(Modifier.height(8.dp))
            Text("Choose the charging speed that fits your schedule. Rapid charging is recommended for quick stops.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            ChargerCard("7", "7 kW", "Standard", "Type 2", "~6 hrs", null, selected == "7") { selected = "7" }
            Spacer(Modifier.height(12.dp))
            ChargerCard("22", "22 kW", "Semi-Fast", "Type 2", "~2 hrs", null, selected == "22") { selected = "22" }
            Spacer(Modifier.height(12.dp))
            ChargerCard("50", "50 kW", "Rapid", "CCS2", "45 mins to 80%", "Rs. 85", selected == "50") { selected = "50" }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(14.dp)) {
                Text("URBAN PULSE LIVE", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                Text("Grid stability: High", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.3f, 0.5f, 0.4f, 0.7f, 0.6f, 1f).forEachIndexed { i, h -> Box(Modifier.width(10.dp).height((40 * h).dp).clip(RoundedCornerShape(2.dp)).background(if (i == 5) BrandBlueBright else BrandBlueBright.copy(alpha = 0.4f))) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Box(Modifier.fillMaxWidth().background(Surface).padding(16.dp)) { PrimaryButton("Book This Charger", icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onConfirm) }
    }
}

@Composable
private fun ChargerCard(id: String, power: String, tier: String, connector: String, time: String, price: String?, selected: Boolean, onClick: () -> Unit) {
    Box {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Surface).border(if (selected) 2.dp else 1.dp, if (selected) BrandBlue else BorderColor, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column { Text(power, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(tier, color = if (selected) BrandBlueBright else TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp) }
                Icon(if (power.startsWith("50")) Icons.Rounded.Bolt else Icons.Rounded.EvStation, null, tint = if (selected) BrandBlueBright else TextFaint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Power, null, tint = TextSecondary, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp)); Text(connector, color = TextPrimary, fontFamily = Inter, fontSize = 13.sp) }
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Timer, null, tint = if (selected) BrandBlueBright else TextSecondary, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp)); Text(time, color = if (selected) BrandBlueBright else TextSecondary, fontFamily = Inter, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, fontSize = 13.sp) }
            }
            if (price != null) {
                Spacer(Modifier.height(10.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Price per kWh", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp); Text(price, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
        }
        if (selected) Box(Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(topEnd = 14.dp, bottomStart = 8.dp)).background(BrandBlueBright).padding(horizontal = 10.dp, vertical = 4.dp)) { Text("SELECTED", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
    }
}

// ---------------------------------------------------------------------------
// EV Booking Summary
// ---------------------------------------------------------------------------
@Composable
fun EvBookingSummaryScreen(state: SmartParkState, onBack: () -> Unit, onPay: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        SpecialtyHeader("Booking Summary", onBack, trailing = { Box(Modifier.size(26.dp).clip(CircleShape).border(2.dp, BrandBlueBright, CircleShape)) })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BrandBlueSoft).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(BrandBlueBright)); Spacer(Modifier.width(8.dp))
                Text("REVIEWING SESSION DETAILS", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.5.sp)
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(12.dp)).background(Brush.verticalGradient(listOf(Success, Color(0xFF0B5E3F))))) {
                StatusPill("Rapid Charge", Color.White, BrandBlue, Modifier.align(Alignment.TopEnd).padding(12.dp))
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) { Text("ASSIGNED SLOT", color = Color.White.copy(alpha = 0.7f), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp); Text("Slot EV-04", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniInfoCard(Modifier.weight(1f), Icons.Rounded.Bolt, "Power Output", "50 kW Rapid"); MiniInfoCard(Modifier.weight(1f), Icons.Rounded.EvStation, "Connector", "CCS2 Type")
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).padding(16.dp)) {
                Text("DURATION & SCHEDULE", color = Color(0xFF8A90A6), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp)); InfoRow("Duration", "2 Hours"); Spacer(Modifier.height(8.dp)); InfoRow("Arrival Time", "14:30 Today")
            }
            Spacer(Modifier.height(12.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(16.dp)) {
                Text("PAYMENT BREAKDOWN", color = Color(0xFF8A90A6), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp)); InfoRow("Parking Base Fee", "PKR 100"); Spacer(Modifier.height(8.dp)); InfoRow("Charging Estimate", "PKR 450")
                Spacer(Modifier.height(12.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderStrong)); Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("TOTAL PAYABLE", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("PKR 550", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFF6E6)).padding(12.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Info, null, tint = Amber, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                Text("Price may vary based on actual energy consumed. Final adjustment will be applied at the end of the session.", color = TextSecondary, fontFamily = Inter, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(Modifier.fillMaxWidth().background(Surface).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(0.4f)) { SecondaryButton("Cancel", onBack) }
            Box(Modifier.weight(0.6f)) { PrimaryButton("Confirm & Pay", icon = Icons.Rounded.ChevronRight, onClick = onPay) }
        }
    }
}

// ---------------------------------------------------------------------------
// VIP Parking Info (gold theme)
// ---------------------------------------------------------------------------
@Composable
fun VipInfoScreen(state: SmartParkState, onBack: () -> Unit, onActivate: () -> Unit, triggerNotification: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        SpecialtyHeader("VIP Membership Parking", onBack, trailing = { Box(Modifier.size(26.dp).clip(CircleShape).background(Color(0xFF1A1A1A)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.WorkspacePremium, null, tint = VipGoldBright, modifier = Modifier.size(15.dp)) } })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF20242C), Color(0xFF0B0D12))))) {
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Brush.horizontalGradient(listOf(VipGoldBright, VipGold))).padding(horizontal = 10.dp, vertical = 4.dp)) { Text("PLATINUM EXCLUSIVE", color = Color(0xFF1A1A1A), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    Spacer(Modifier.height(8.dp))
                    Text("Elevate Your Urban Journey", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF0F1B2E), Color(0xFF1C2A44)))).padding(20.dp)) {
                Text("Join VIP Platinum for Rs. 5,000/month", color = Color(0xFFE9EEF7), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) { Text("ACCESS LEVEL", color = Color(0xFF8A97AD), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp); Text("Unrestricted", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                    Column(Modifier.weight(1f)) { Text("PRIORITY", color = Color(0xFF8A97AD), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp); Text("Tier 1", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BenefitCard(Modifier.weight(1f), Icons.Rounded.LocalParking, "Reserved Prime Slots", "Located right at the main mall entrances.", BrandBlueBright, true)
                BenefitCard(Modifier.weight(1f), Icons.Rounded.Sensors, "RFID Gated", "Seamless touchless entry.", VipGold, false)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BenefitCard(Modifier.weight(1f), Icons.Rounded.RoomService, "Valet Option", "On-demand curbside service.", VipGold, false)
                BenefitCard(Modifier.weight(1f), Icons.Rounded.OpenInFull, "Extra-wide", "Wider slots for your luxury car.", VipGold, false)
            }
            Spacer(Modifier.height(12.dp))
            BenefitCard(Modifier.fillMaxWidth(), Icons.Rounded.SupportAgent, "Concierge", "Dedicated 24/7 support line.", VipGold, false)
            Spacer(Modifier.height(20.dp))
            PrimaryButton(if (state.isVip) "VIP Active ✓" else "Apply for VIP Access", icon = Icons.Rounded.ChevronRight) { state.updateVip(true); triggerNotification("Welcome to VIP Platinum!"); onActivate() }
            Spacer(Modifier.height(12.dp))
            SecondaryButton("View VIP Locations", { triggerNotification("Loading VIP locations…") }, contentColor = BrandBlueBright, borderColor = BrandBlueBright)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BenefitCard(modifier: Modifier, icon: ImageVector, title: String, body: String, tint: Color, highlighted: Boolean) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Surface).border(if (highlighted) 1.5.dp else 1.dp, if (highlighted) BrandBlueBright else BorderColor, RoundedCornerShape(14.dp)).padding(16.dp)) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(if (highlighted) BrandBlueSoft else VipGoldSoft), contentAlignment = Alignment.Center) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.height(10.dp))
        Text(title, color = if (highlighted) BrandBlueBright else TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(body, color = TextSecondary, fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

// ---------------------------------------------------------------------------
// Emergency Access Info (red theme)
// ---------------------------------------------------------------------------
@Composable
fun EmergencyInfoScreen(onBack: () -> Unit, triggerNotification: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        SpecialtyHeader("Emergency Access", onBack, trailing = { Box(Modifier.size(26.dp).clip(CircleShape).background(Color(0xFF1A1A1A)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.LocalHospital, null, tint = Danger, modifier = Modifier.size(15.dp)) } })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(DangerSoft)) {
                Box(Modifier.width(4.dp).fillMaxHeight().background(Danger))
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.ReportProblem, null, tint = Danger, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("RESTRICTED ACCESS", color = Danger, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    Spacer(Modifier.height(6.dp))
                    Text("Emergency zones are strictly reserved for ambulances and verified medical responders.", color = Color(0xFFB0392F), fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Red Zone Location", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp); Text("Hospital Entrance A-4", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFE8EDF5))) {
                Box(Modifier.align(Alignment.Center).size(80.dp).clip(CircleShape).background(Danger.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Place, null, tint = Danger, modifier = Modifier.size(36.dp)) }
                Row(Modifier.align(Alignment.TopEnd).padding(12.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF1A1A1A)).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Danger)); Spacer(Modifier.width(5.dp)); Text("LIVE MONITOR ACTIVE", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFEAF0FB)).padding(16.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Gavel, null, tint = Danger, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp))
                Column { Text("Strict Enforcement", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp); Text("Unauthorized parking in these zones will result in immediate towing and heavy municipal fines exceeding PKR 15,000. Vehicle sensors are monitored 24/7 by hospital security and traffic police.", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).clickable { triggerNotification("Upload credentials") }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.VerifiedUser, size = 40, radius = 10, iconSize = 20); Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) { Text("Verify Your Responder Status", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("Upload medical ID or department credentials", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp) }
                Icon(Icons.Rounded.ChevronRight, null, tint = BorderStrong)
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Request Emergency Access", icon = Icons.Rounded.PhotoCamera) { triggerNotification("Emergency access requested") }
            Spacer(Modifier.height(12.dp))
            SecondaryButton("Call Emergency Dispatch", { triggerNotification("Calling 1122…") }, icon = Icons.Rounded.Call, contentColor = Danger, borderColor = Danger)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Info, null, tint = TextSecondary, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp)); Text("Policy Updated: Today", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp) }
                Text("View Rules ↗", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

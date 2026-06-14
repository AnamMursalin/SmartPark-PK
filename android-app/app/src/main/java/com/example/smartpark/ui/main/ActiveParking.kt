package com.example.smartpark.ui.main

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.theme.*
import kotlinx.coroutines.delay

@Composable
private fun DashedDivider() {
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(Color(0xFFC3C6D7), Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    }
}

// ---------------------------------------------------------------------------
// QR Entry Pass
// ---------------------------------------------------------------------------
@Composable
fun QrPassScreen(state: SmartParkState, onHome: () -> Unit, onGateOpen: () -> Unit, triggerNotification: (String) -> Unit) {
    val veh = state.vehicles.find { it.isDefault } ?: state.vehicles[0]
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onHome))
            Text("Your Entry Pass", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Share, "Share", tint = TextPrimary, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(20.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("BOOKING ID", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                    Row(Modifier.clip(CircleShape).background(BrandBlueBright).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White)); Spacer(Modifier.width(5.dp))
                        Text("ACTIVE", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
                Text(state.bookings.firstOrNull()?.id ?: "#SP-98234", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(Modifier.height(16.dp)); DashedDivider(); Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(12.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0B2A6B)))), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(170.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp)) { QrMock(Modifier.fillMaxSize()) }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                    Text("Scan this at the entry gate to open the barrier.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp)
                }
                Spacer(Modifier.height(16.dp)); DashedDivider(); Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth()) {
                    DetailCol(Modifier.weight(1f), "PARKING LOT", state.bookingSession.location); DetailCol(Modifier.weight(1f), "SLOT", state.bookingSession.slot ?: "A-24", BrandBlueBright)
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth()) {
                    DetailCol(Modifier.weight(1f), "VEHICLE", veh.plate); DetailCol(Modifier.weight(1f), "VALIDITY", "Today")
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BrandBlueSoft).padding(12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                    Text("${state.bookingSession.startTime} - ${state.bookingSession.endTime}", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Navigate to Parking", icon = Icons.Rounded.Explore, onClick = onGateOpen)
            Spacer(Modifier.height(12.dp))
            SecondaryButton("Contact Support", { triggerNotification("Connecting to support…") }, icon = Icons.Rounded.SupportAgent, contentColor = BrandBlueBright, borderColor = BrandBlueBright)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color.White), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.EmojiObjects, null, tint = Amber, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(12.dp))
                Column { Text("Pro Tip", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 14.sp); Text("Keep your brightness high while scanning for faster entry recognition at the gate.", color = TextSecondary, fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailCol(modifier: Modifier, label: String, value: String, valueColor: Color = TextPrimary) {
    Column(modifier) {
        Text(label, color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Text(value, color = valueColor, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun QrMock(modifier: Modifier) {
    Canvas(modifier) {
        val n = 21; val cell = size.width / n
        for (r in 0 until n) for (c in 0 until n) {
            val on = ((r * 7 + c * 13 + r * c) % 3 == 0)
            val finder = (r < 7 && c < 7) || (r < 7 && c >= n - 7) || (r >= n - 7 && c < 7)
            if (on || finder) drawRect(Color(0xFF0B1C30), Offset(c * cell, r * cell), Size(cell, cell))
        }
        listOf(Offset(0f, 0f), Offset((n - 7) * cell, 0f), Offset(0f, (n - 7) * cell)).forEach { o ->
            drawRect(Color.White, Offset(o.x + cell, o.y + cell), Size(cell * 5, cell * 5))
            drawRect(Color(0xFF0B1C30), Offset(o.x + cell * 2, o.y + cell * 2), Size(cell * 3, cell * 3))
        }
    }
}

// ---------------------------------------------------------------------------
// Gate Entry Confirmation
// ---------------------------------------------------------------------------
@Composable
fun GateEntryScreen(state: SmartParkState, onNavigate: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Menu, null, tint = BrandBlue, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp)); Text("SmartPark", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.AccountCircle, null, tint = BrandBlue, modifier = Modifier.size(26.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.size(92.dp).clip(CircleShape).background(BrandBlueSoft), contentAlignment = Alignment.Center) {
                Box(Modifier.size(70.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.MeetingRoom, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
                Icon(Icons.Rounded.CheckCircle, null, tint = Success, modifier = Modifier.align(Alignment.BottomEnd).size(26.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Gate Opened Successfully", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 26.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Welcome to SmartPark, ${state.profileName}. Your session has started.", color = TextSecondary, fontFamily = Inter, fontSize = 15.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoStatCard(Modifier.weight(1f), "ENTRY TIME", "10:05 AM", Icons.Rounded.Schedule)
                InfoStatCard(Modifier.weight(1f), "ASSIGNED ZONE", state.bookingSession.zone, Icons.Rounded.Apartment)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BrandBlueBright).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("DESIGNATED SLOT", color = Color.White.copy(alpha = 0.7f), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text(state.bookingSession.slot ?: "A-24", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                }
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF3B7BFF)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(28.dp)) }
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF0F1B2E), Color(0xFF05080F))))) {
                Row(Modifier.align(Alignment.TopStart).padding(16.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NearMe, null, tint = BrandBlueBright, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(6.dp))
                    Text("Follow the blue path", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Canvas(Modifier.fillMaxSize()) {
                    drawLine(Color(0xFF22D3EE), Offset(size.width * 0.3f, size.height), Offset(size.width * 0.5f, size.height * 0.4f), 6f, cap = StrokeCap.Round)
                    drawLine(Color(0xFF22D3EE), Offset(size.width * 0.5f, size.height * 0.4f), Offset(size.width * 0.75f, size.height * 0.35f), 6f, cap = StrokeCap.Round)
                }
                Icon(Icons.Rounded.Place, null, tint = BrandBlueBright, modifier = Modifier.align(Alignment.Center).size(34.dp))
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Open Indoor Map", icon = Icons.Rounded.Map, onClick = onNavigate)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoStatCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).padding(16.dp)) {
        Text(label, color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Text(value, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Icon(icon, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp).align(Alignment.End))
    }
}

// ---------------------------------------------------------------------------
// Route to Slot
// ---------------------------------------------------------------------------
@Composable
fun RouteToSlotScreen(state: SmartParkState, onFinished: () -> Unit, onIndoorMap: () -> Unit, triggerNotification: (String) -> Unit) {
    val target = state.bookingSession.slot ?: "A-24"
    LaunchedEffect(Unit) { delay(6000); triggerNotification("Arrived at Slot $target!"); delay(1500); onFinished() }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onFinished))
            Spacer(Modifier.width(12.dp)); Text("SmartPark", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.AccountCircle, null, tint = BrandBlueBright, modifier = Modifier.size(26.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("YOUR ROUTE", color = TextSecondary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("75% Complete", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color(0xFFDCE4F7))) { Box(Modifier.fillMaxHeight().fillMaxWidth(0.75f).clip(CircleShape).background(BrandBlueBright)) }
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(110.dp).clip(CircleShape).background(Color(0xFFEEF3FF)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.TurnRight, null, tint = BrandBlue, modifier = Modifier.size(56.dp)) }
                Spacer(Modifier.height(16.dp))
                Text("In 40 meters", color = TextMuted, fontFamily = Inter, fontSize = 15.sp)
                Row { Text("Turn right to ", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 24.sp); Text("Slot $target", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 24.sp) }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RouteStat(Modifier.weight(1f), Icons.Rounded.Straighten, "REMAINING", "120 Meters", BrandBlueBright)
                RouteStat(Modifier.weight(1f), Icons.Rounded.Schedule, "EST. TIME", "~45 Sec", Color(0xFFEA8C2B))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B2A45)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF22C55E))); Spacer(Modifier.width(10.dp))
                Text("Live slot tracking active for A-Zone", color = Color.White, fontFamily = Inter, fontSize = 14.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
        Row(Modifier.fillMaxWidth().background(Surface).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) { SecondaryButton("Open Full Map", onIndoorMap, icon = Icons.Rounded.Map, contentColor = BrandBlueBright, borderColor = BrandBlueBright) }
            Box(Modifier.weight(1f)) { PrimaryButton("Arrived", icon = Icons.Rounded.CheckCircle, onClick = onFinished) }
        }
    }
}

@Composable
private fun RouteStat(modifier: Modifier, icon: ImageVector, label: String, value: String, tint: Color) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFEEF3FF)).padding(16.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Text(value, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

// ---------------------------------------------------------------------------
// Indoor Parking Map
// ---------------------------------------------------------------------------
@Composable
fun IndoorMapScreen(state: SmartParkState, onBack: () -> Unit, onArrived: () -> Unit) {
    val target = state.bookingSession.slot ?: "A-24"
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Menu, null, tint = BrandBlue, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Spacer(Modifier.width(12.dp)); Text("Indoor Map", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.AccountCircle, null, tint = BrandBlueBright, modifier = Modifier.size(26.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFE9EEFB))) {
            // floor plan
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Text("LEVEL B2", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp)).background(Color.White).border(1.dp, BorderStrong, RoundedCornerShape(8.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("A-21","A-22","A-23","A-24","A-25","A-26","A-27","A-28").chunked(4).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { id ->
                                val t = id == target
                                Box(Modifier.weight(1f).height(46.dp).clip(RoundedCornerShape(6.dp)).background(if (t) BrandBlueSoft else SurfaceMuted).border(1.dp, if (t) BrandBlueBright else BorderColor, RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                                    Text(id, color = if (t) BrandBlueBright else TextMuted, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Row(Modifier.clip(RoundedCornerShape(6.dp)).background(BrandBlue).padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Login, null, tint = Color.White, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(4.dp))
                            Text("ENTRANCE", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                }
            }
            // zoom controls
            Column(Modifier.align(Alignment.TopEnd).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MapCtrl(Icons.Rounded.Add); MapCtrl(Icons.Rounded.Remove)
                Box(Modifier.size(44.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.GpsFixed, null, tint = Color.White, modifier = Modifier.size(22.dp)) }
            }
        }
        Row(Modifier.fillMaxWidth().background(Surface).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text("Target Slot", color = TextMuted, fontFamily = Inter, fontSize = 12.sp); Text("$target (Near Lift C)", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            Column(horizontalAlignment = Alignment.End) { Text("Distance", color = TextMuted, fontFamily = Inter, fontSize = 12.sp); Text("45 meters", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
        Box(Modifier.background(Surface).padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { PrimaryButton("I've Parked · Start Session", onClick = onArrived) }
    }
}

@Composable
private fun MapCtrl(icon: ImageVector) {
    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(1.dp, BorderColor, CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = TextPrimary, modifier = Modifier.size(20.dp)) }
}

// ---------------------------------------------------------------------------
// Active Parking Timer
// ---------------------------------------------------------------------------
@Composable
fun ActiveTimerScreen(state: SmartParkState, onNavigateClick: () -> Unit, onExtend: () -> Unit, onEnd: () -> Unit, triggerNotification: (String) -> Unit) {
    val total = 7200f
    val h = state.timerSeconds / 3600; val m = (state.timerSeconds % 3600) / 60; val s = state.timerSeconds % 60
    val time = "%02d:%02d:%02d".format(h, m, s)
    val sweep = (state.timerSeconds / total).coerceIn(0f, 1f)
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Close, "Close", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onEnd))
            Text("Active Session", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = TextSecondary, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.size(196.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val st = 10.dp.toPx()
                    drawArc(Color(0xFFE5EAF4), -90f, 360f, false, style = Stroke(st, cap = StrokeCap.Round), size = Size(size.width - st, size.height - st), topLeft = Offset(st / 2, st / 2))
                    drawArc(BrandBlue, -90f, 360f * sweep, false, style = Stroke(st, cap = StrokeCap.Round), size = Size(size.width - st, size.height - st), topLeft = Offset(st / 2, st / 2))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TIME REMAINING", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.5.sp)
                    Text(time, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(8.dp).clip(CircleShape).background(BrandBlueBright)); Spacer(Modifier.width(6.dp)); Text("Live Tracking", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp) }
                }
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.clip(CircleShape).background(BrandBlueBright).padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalParking, null, tint = Color.White, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(6.dp))
                    Text("Active Slot", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(state.bookingSession.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.DirectionsCar, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Slot ${state.bookingSession.slot ?: "A-24"}", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp) }
                Spacer(Modifier.height(12.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Text("STARTED", color = TextMuted, fontFamily = Inter, fontSize = 12.sp); Text(state.bookingSession.startTime, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                    Box(Modifier.width(1.dp).height(36.dp).background(BorderColor))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Text("COST (EST.)", color = TextMuted, fontFamily = Inter, fontSize = 12.sp); Text("PKR ${state.bookingSession.price}", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                }
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Extend Time", icon = Icons.Rounded.MoreTime, onClick = onExtend)
            Spacer(Modifier.height(12.dp))
            SecondaryButton("Navigate to Car", onNavigateClick, icon = Icons.Rounded.NearMe, contentColor = BrandBlueBright, borderColor = BrandBlueBright)
            Spacer(Modifier.height(12.dp))
            Text("End Session", color = Danger, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.clickable(onClick = onEnd))
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Extend Parking
// ---------------------------------------------------------------------------
@Composable
fun ExtendParkingScreen(state: SmartParkState, onBack: () -> Unit, onConfirm: () -> Unit, triggerNotification: (String) -> Unit) {
    var add by remember { mutableStateOf(60) }
    var pay by remember { mutableStateOf("raast") }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Text("Extend Parking", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Rounded.HelpOutline, null, tint = TextSecondary, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(12.dp))) {
                Box(Modifier.width(4.dp).height(96.dp).background(BrandBlue))
                Column(Modifier.padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("CURRENT SESSION", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        StatusPill("ACTIVE", Color.White, BrandBlueBright)
                    }
                    Text("Lucky One Mall - P3", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) { Text("Time Remaining", color = TextMuted, fontFamily = Inter, fontSize = 12.sp); Text("14:32 min", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                        Column(Modifier.weight(1f)) { Text("Current Price", color = TextMuted, fontFamily = Inter, fontSize = 12.sp); Text("PKR 150", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color(0xFFDCE4F7))) { Box(Modifier.fillMaxHeight().fillMaxWidth(0.65f).clip(CircleShape).background(BrandBlue)) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Add Extra Time", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(Triple(30, "30 min", "+PKR 50"), Triple(60, "1 hour", "+PKR 100"), Triple(120, "2 hours", "+PKR 180")).forEach { (mins, label, price) ->
                    val on = add == mins
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (on) BrandBlueBright else Surface).border(1.dp, if (on) BrandBlueBright else BorderStrong, RoundedCornerShape(12.dp)).clickable { add = mins }.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, color = if (on) Color.White else TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(price, color = if (on) Color.White.copy(alpha = 0.85f) else TextMuted, fontFamily = Inter, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            val extra = if (add == 30) 50 else if (add == 60) 100 else 180
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(16.dp)) {
                InfoRow("New Total Time", "01:14:32"); Spacer(Modifier.height(8.dp)); InfoRow("Current Base", "PKR 150")
                Spacer(Modifier.height(12.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderStrong)); Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Updated Price", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("PKR ${150 + extra}", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Payment Method", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            listOf(Triple("raast", "Raast QR", "Instant bank transfer"), Triple("jazzcash", "JazzCash", "0345 •••• 789"), Triple("visa", "Visa Card", "Ending in 4242")).forEach { (key, title, sub) ->
                val on = pay == key
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(12.dp)).background(Surface).border(if (on) 1.5.dp else 1.dp, if (on) BrandBlueBright else BorderColor, RoundedCornerShape(12.dp)).clickable { pay = key }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(if (key == "raast") Icons.Rounded.QrCode2 else Icons.Rounded.CreditCard, size = 40, radius = 8, iconSize = 20)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(title, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text(sub, color = TextMuted, fontFamily = Inter, fontSize = 12.sp) }
                    Box(Modifier.size(20.dp).clip(CircleShape).background(if (on) BrandBlue else Color.Transparent).border(if (on) 0.dp else 2.dp, BorderStrong, CircleShape), contentAlignment = Alignment.Center) { if (on) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Column(Modifier.fillMaxWidth().background(Surface).padding(16.dp)) {
            PrimaryButton("Confirm Extension", icon = Icons.AutoMirrored.Rounded.ArrowForward) { state.timerSeconds += add * 60; triggerNotification("Parking extended by $add mins!"); onConfirm() }
        }
    }
}

// ---------------------------------------------------------------------------
// Receipt
// ---------------------------------------------------------------------------
@Composable
fun ReceiptScreen(state: SmartParkState, onBack: () -> Unit, onRate: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Text("SmartPark", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Share, null, tint = BrandBlueBright, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.size(64.dp).clip(CircleShape).background(BrandBlueBright), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(34.dp)) }
            Spacer(Modifier.height(14.dp))
            Text("Payment Success", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("Your parking slot is confirmed", color = TextSecondary, fontFamily = Inter, fontSize = 15.sp)
            Spacer(Modifier.height(20.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(16.dp)).padding(20.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("PAYMENT RECEIPT", color = TextMuted, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp); Text(state.bookings.firstOrNull()?.id ?: "#TXN-7721", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    Column(horizontalAlignment = Alignment.End) { Text("Date", color = TextMuted, fontFamily = Inter, fontSize = 11.sp); Text("Oct 24, 2023", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
                Spacer(Modifier.height(14.dp)); DashedDivider(); Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Place, size = 36, radius = 8, iconSize = 18); Spacer(Modifier.width(10.dp))
                    Column { Text("Parking Location", color = TextMuted, fontFamily = Inter, fontSize = 11.sp); Text(state.bookingSession.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
                Spacer(Modifier.height(14.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(14.dp))
                InfoRow("Duration", "${state.bookingSession.duration.toInt()} Hours"); Spacer(Modifier.height(10.dp))
                InfoRow("Base Charges", "PKR ${(state.bookingSession.price * 0.9).toInt()}"); Spacer(Modifier.height(10.dp))
                InfoRow("Service Fee", "PKR ${(state.bookingSession.price * 0.1).toInt()}")
                Spacer(Modifier.height(14.dp)); DashedDivider(); Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total Paid", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("PKR ${state.bookingSession.price}", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color.White), contentAlignment = Alignment.Center) { Text("J", color = Color(0xFFE11D48), fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) { Text("Payment Method", color = TextMuted, fontFamily = Inter, fontSize = 11.sp); Text("JazzCash", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                    Icon(Icons.Rounded.VerifiedUser, null, tint = Success, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(14.dp))
                Canvas(Modifier.fillMaxWidth().height(40.dp)) {
                    var x = 0f
                    while (x < size.width) { val w = (3 + (x.toInt() % 4)).toFloat(); drawRect(Color(0xFF5A5A5A), Offset(x, 0f), Size(w, size.height)); x += w + 4f }
                }
                Text("7721 0241 1234 9087", color = TextMuted, fontFamily = Inter, fontSize = 12.sp, letterSpacing = 2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Download Receipt", icon = Icons.Rounded.FileDownload) { onRate() }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) { SecondaryButton("Rate", onRate, icon = Icons.Rounded.Star, contentColor = BrandBlueBright, borderColor = BrandBlueBright) }
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(BrandBlueSoft).clickable(onClick = onBack).padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Home, null, tint = BrandBlueBright, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Dashboard", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

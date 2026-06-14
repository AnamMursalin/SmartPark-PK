package com.example.smartpark.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartpark.data.SmartParkState
import com.example.smartpark.theme.*

// ---------------------------------------------------------------------------
// Home Map
// ---------------------------------------------------------------------------
@Composable
fun HomeScreen(
    state: SmartParkState,
    onProfileClick: () -> Unit,
    onSearchFocus: () -> Unit,
    onBookClick: () -> Unit,
    onCategory: (String) -> Unit,
    triggerNotification: (String) -> Unit,
) {
    var selectedChip by remember { mutableStateOf("Car") }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(BrandBlue), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.LocalParking, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text("SmartPark", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.2).sp)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(40.dp).clip(CircleShape).background(BrandBlueSoft).clickable(onClick = onProfileClick), contentAlignment = Alignment.Center) {
                Text("AK", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFE8EDF5))) {
            OsmMap(
                modifier = Modifier.matchParentSize(),
                centerLat = 33.7077, centerLng = 73.0563, zoom = 13.5,
                markers = listOf(
                    MapMarker(33.7077, 73.0498, "Centaurus Mall P1") { state.bookingSession = state.bookingSession.copy(location = "Centaurus Mall P1", address = "Jinnah Avenue, F-8, Islamabad"); onBookClick() },
                    MapMarker(33.7167, 73.0610, "Safa Gold Mall") { state.bookingSession = state.bookingSession.copy(location = "Safa Gold Mall", address = "College Road, F-7, Islamabad"); onBookClick() },
                    MapMarker(33.7005, 73.0720, "Blue Area Lot B") { state.bookingSession = state.bookingSession.copy(location = "Blue Area Lot B", address = "Jinnah Avenue, Islamabad"); onBookClick() },
                    MapMarker(33.6995, 73.0440, "F-8 EV Hub") { onCategory("ev") },
                ),
            )
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(12.dp), spotColor = Color(0x140F172A)).clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderStrong, RoundedCornerShape(12.dp)).clickable(onClick = onSearchFocus).padding(horizontal = 17.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, "Search", tint = TextSecondary, modifier = Modifier.size(20.dp))
                    Text("Where are you going?", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
                    Icon(Icons.Rounded.Tune, "Filter", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("Car", Icons.Rounded.DirectionsCar, "car"), Triple("Bike", Icons.Rounded.TwoWheeler, "bike"),
                        Triple("EV", Icons.Rounded.Bolt, "ev"), Triple("VIP", Icons.Rounded.Stars, "vip"),
                        Triple("Emergency", Icons.Rounded.Emergency, "emergency"), Triple("Covered", Icons.Rounded.Garage, "covered"),
                        Triple("Cheapest", Icons.Rounded.Payments, "cheapest"), Triple("Nearest", Icons.Rounded.NearMe, "nearest"),
                    ).forEach { (label, icon, key) ->
                        FilterChip(label, icon, selectedChip == label) {
                            when (key) { "ev" -> onCategory("ev"); "vip" -> onCategory("vip"); "emergency" -> onCategory("emergency"); else -> selectedChip = label }
                        }
                    }
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 110.dp).size(56.dp).shadow(8.dp, CircleShape, spotColor = Color(0x22000000)).clip(CircleShape).background(Surface).border(1.dp, BorderStrong, CircleShape).clickable { triggerNotification("Centering on your location…") }, contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MyLocation, "My location", tint = BrandBlue, modifier = Modifier.size(26.dp))
            }
            Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp).shadow(16.dp, RoundedCornerShape(12.dp), spotColor = Color(0x1A0F172A)).clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderStrong, RoundedCornerShape(12.dp)).clickable { state.bookingSession = state.bookingSession.copy(location = "Centaurus Mall P1", address = "Jinnah Avenue, F-8, Islamabad"); onBookClick() }.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(BrandBlueSoft), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.LocalParking, null, tint = BrandBlue, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Text("Centaurus Mall P1", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Row(Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFDCFCE7)).padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF16A34A))); Spacer(Modifier.width(4.dp))
                            Text("12 Spots", color = Color(0xFF15803D), fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 11.sp)
                        }
                    }
                    Text("4.2 km • Blue Area, Islamabad", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("PKR 100/hr", color = BrandBlue, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(BrandBlue).padding(horizontal = 16.dp, vertical = 6.dp)) { Text("Book Now", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 0.6.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.clip(CircleShape).background(if (selected) BrandBlueBright else Surface).border(1.dp, if (selected) BrandBlueBright else BorderStrong, CircleShape).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (selected) Color(0xFFEEEFFF) else TextSecondary, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (selected) Color(0xFFEEEFFF) else TextSecondary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 0.6.sp)
    }
}

@Composable
private fun MapPin(color: Color, top: androidx.compose.ui.unit.Dp, left: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Box(Modifier.offset(x = left, y = top).size(38.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Place, null, tint = color, modifier = Modifier.size(38.dp))
        Box(Modifier.offset(y = (-4).dp).size(11.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
private fun DiscoveryHeader(title: String, onBack: () -> Unit, centered: Boolean = true, trailing: (@Composable () -> Unit)? = null) {
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Text(title, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, textAlign = if (centered) TextAlign.Center else TextAlign.Start, modifier = Modifier.weight(1f).padding(start = 12.dp))
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
    }
}

// ---------------------------------------------------------------------------
// Search Destination
// ---------------------------------------------------------------------------
@Composable
fun SearchDestinationScreen(state: SmartParkState, onBack: () -> Unit, onSelect: () -> Unit, triggerNotification: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Surface).statusBarsPadding().navigationBarsPadding()) {
        DiscoveryHeader("Search Destination", onBack, trailing = { Icon(Icons.Rounded.MoreVert, null, tint = TextPrimary, modifier = Modifier.size(22.dp)) })
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.5.dp, BrandBlueBright, RoundedCornerShape(12.dp)).clickable { onSelect() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, null, tint = BrandBlueBright, modifier = Modifier.size(20.dp))
                Text("Where would you like to park?", color = TextTertiary, fontFamily = Inter, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(start = 10.dp))
                Icon(Icons.Rounded.Mic, null, tint = BrandBlueBright, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Popular Destinations", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("View All", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PopularCat(Modifier.weight(1f), Icons.Rounded.ShoppingBag, "Shopping") { onSelect() }
                PopularCat(Modifier.weight(1f), Icons.Rounded.Restaurant, "Dining") { onSelect() }
                PopularCat(Modifier.weight(1f), Icons.Rounded.BusinessCenter, "Business") { onSelect() }
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recent Searches", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text("Clear", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
            Spacer(Modifier.height(10.dp))
            RecentRow("Giga Mall", "DHA Phase 2, Islamabad") { state.bookingSession = state.bookingSession.copy(location = "Giga Mall", address = "DHA Phase 2, Islamabad"); onSelect() }
            RecentRow("Liberty Market", "Gulberg III, Lahore") { state.bookingSession = state.bookingSession.copy(location = "Liberty Market", address = "Gulberg III, Lahore"); onSelect() }
            Spacer(Modifier.height(14.dp))
            Text("Nearby Landmarks", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))
            LandmarkRow(Icons.Rounded.Mosque, BrandBlueSoft, BrandBlue, "Faisal Mosque", "Islamabad • 2.4 km away", "PKR 50/hr", BrandBlueBright) { onSelect() }
            LandmarkRow(Icons.Rounded.Map, Color(0xFFFCE7D8), Color(0xFFE2A23B), "M.M. Alam Road", "Gulberg, Lahore • 1.8 km away", "PKR 80/hr", Color(0xFFE2A23B)) { onSelect() }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(16.dp)).background(Brush.verticalGradient(listOf(Color(0xFF1E3A66), Color(0xFF0B1C30)))).clickable { onSelect() }) {
                Row(Modifier.align(Alignment.BottomStart).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Map, null, tint = Color.White, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp))
                    Text("Explore using map view", color = Color.White, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PopularCat(modifier: Modifier, icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(56.dp).clip(CircleShape).background(BrandBlueSoft), contentAlignment = Alignment.Center) { Icon(icon, null, tint = BrandBlueBright, modifier = Modifier.size(26.dp)) }
        Spacer(Modifier.height(8.dp))
        Text(label, color = TextPrimary, fontFamily = Inter, fontSize = 12.sp)
    }
}

@Composable
private fun RecentRow(name: String, addr: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(Icons.Rounded.History, background = BrandBlueSoft, tint = BrandBlueBright, size = 36, radius = 8, iconSize = 18); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) { Text(name, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 14.sp); Text(addr, color = TextTertiary, fontFamily = Inter, fontSize = 12.sp) }
        Icon(Icons.Rounded.NorthEast, null, tint = TextTertiary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun LandmarkRow(icon: ImageVector, soft: Color, tint: Color, name: String, sub: String, price: String, priceColor: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, background = soft, tint = tint, size = 40, radius = 10, iconSize = 20); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) { Text(name, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Spacer(Modifier.width(6.dp)); Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF22C55E))) }
            Text(sub, color = TextTertiary, fontFamily = Inter, fontSize = 12.sp)
        }
        Text(price, color = priceColor, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------------
// Parking Listing
// ---------------------------------------------------------------------------
private data class Listing(val name: String, val price: String, val sub: String, val ev: Boolean)

@Composable
fun ListingsScreen(state: SmartParkState, onBack: () -> Unit, onSelect: () -> Unit, onFilter: () -> Unit) {
    var sort by remember { mutableStateOf("Nearest") }
    val listings = listOf(
        Listing("Emporium Mall Parking", "Rs. 50/hr", "0.4 km • 24 spots free", true),
        Listing("Amanah Mall Base", "Rs. 80/hr", "1.2 km • 15 spots free", false),
        Listing("Packages Plaza", "Rs. 90/hr", "3.0 km • 31 spots free", true),
        Listing("Dolmen Mall Clifton", "Rs. 120/hr", "2.1 km • 8 spots free", false),
    )
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Spacer(Modifier.width(12.dp)); Text("SmartPark", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Box(Modifier.size(40.dp).clip(CircleShape).background(BrandBlueSoft).clickable(onClick = onFilter), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Notifications, null, tint = BrandBlue, modifier = Modifier.size(20.dp)) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).border(1.dp, BorderStrong, RoundedCornerShape(12.dp)).clickable(onClick = onFilter).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, null, tint = TextTertiary, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp))
                Text("Search parking near Emporium Mall…", color = TextTertiary, fontFamily = Inter, fontSize = 14.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Nearest" to Icons.Rounded.NearMe, "Cheapest" to Icons.Rounded.Payments, "Highest Rated" to Icons.Rounded.Star).forEach { (label, icon) ->
                    val on = sort == label
                    Row(Modifier.clip(CircleShape).background(if (on) BrandBlue else Surface).border(1.dp, if (on) BrandBlue else BorderStrong, CircleShape).clickable { sort = label }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = if (on) Color.White else TextSecondary, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp))
                        Text(label, color = if (on) Color.White else TextSecondary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            listings.forEach { l ->
                Column(Modifier.fillMaxWidth().padding(bottom = 14.dp).shadow(6.dp, RoundedCornerShape(16.dp), spotColor = Color(0x14000000)).clip(RoundedCornerShape(16.dp)).background(Surface).clickable { state.bookingSession = state.bookingSession.copy(location = l.name, address = l.sub); onSelect() }) {
                    Box(Modifier.fillMaxWidth().height(96.dp).background(Brush.verticalGradient(listOf(Color(0xFFE8EDF5), Color(0xFFD9E2F2))))) {
                        Icon(Icons.Rounded.LocalParking, null, tint = BrandBlue.copy(alpha = 0.4f), modifier = Modifier.align(Alignment.Center).size(40.dp))
                        if (l.ev) Row(Modifier.align(Alignment.TopStart).padding(10.dp).clip(CircleShape).background(Color(0xFFE6F7EC)).padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bolt, null, tint = Color(0xFF16A34A), modifier = Modifier.size(13.dp)); Spacer(Modifier.width(4.dp)); Text("EV Ready", color = Color(0xFF16A34A), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                    }
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(l.name, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                            Text(l.price, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Place, null, tint = TextTertiary, modifier = Modifier.size(13.dp)); Text(" ${l.sub}", color = Color(0xFF16A34A), fontFamily = Inter, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Filter Bottom Sheet
// ---------------------------------------------------------------------------
@Composable
fun FilterSheetScreen(onBack: () -> Unit, onApply: () -> Unit) {
    var vehicle by remember { mutableStateOf("Car") }
    var available by remember { mutableStateOf(true) }
    val features = remember { mutableStateMapOf("EV Charging" to true, "VIP Parking" to false, "Covered" to false, "CCTV Secured" to false) }
    Box(Modifier.fillMaxSize().background(Color(0x1F0B1C30)), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.fillMaxSize().clickable(onClick = onBack))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).background(Surface).navigationBarsPadding().padding(20.dp).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Box(Modifier.width(40.dp).height(4.dp).clip(CircleShape).background(Color(0xFFD5D8E2))) }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Filter Parking", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFEEF1F8)).clickable(onClick = onBack), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, null, tint = TextSecondary, modifier = Modifier.size(18.dp)) }
            }
            Spacer(Modifier.height(20.dp))
            Text("Vehicle Type", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Car" to Icons.Rounded.DirectionsCar, "Bike" to Icons.Rounded.TwoWheeler, "Rickshaw" to Icons.Rounded.AirportShuttle, "Van" to Icons.Rounded.LocalShipping).forEach { (label, icon) ->
                    val on = vehicle == label
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(Surface).border(if (on) 1.5.dp else 1.dp, if (on) BrandBlueBright else BorderStrong, RoundedCornerShape(14.dp)).clickable { vehicle = label }.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(icon, null, tint = if (on) BrandBlueBright else TextSecondary, modifier = Modifier.size(22.dp)); Spacer(Modifier.height(6.dp))
                        Text(label, color = if (on) BrandBlueBright else TextSecondary, fontFamily = Inter, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Distance", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text("Within 2.5 km", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(BrandBlueSoft)) { Box(Modifier.fillMaxHeight().fillMaxWidth(0.4f).clip(CircleShape).background(BrandBlueBright)) }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { listOf("0 km", "5 km", "10+ km").forEach { Text(it, color = TextTertiary, fontFamily = Inter, fontSize = 12.sp) } }
            Spacer(Modifier.height(20.dp))
            Text("Price Range (per hour)", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PriceField(Modifier.weight(1f), "Min", "PKR 50")
                Text("  —  ", color = TextTertiary, fontFamily = Inter)
                PriceField(Modifier.weight(1f), "Max", "PKR 300")
            }
            Spacer(Modifier.height(20.dp))
            Text("Features", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            features.keys.toList().chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { key ->
                        val on = features[key] == true
                        Row(Modifier.weight(1f).clip(CircleShape).background(if (on) BrandBlueBright else Color(0xFFE8EEFC)).clickable { features[key] = !on }.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = if (on) Color.White else BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                            Text(key, color = if (on) Color.White else BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("Minimum Rating", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) Icon(Icons.Filled.Star, null, tint = if (i <= 4) Color(0xFFEA580C) else Color(0xFFD5D8E2), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp)); Text("4.0+", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Available Now", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp)
                Box(Modifier.width(46.dp).height(26.dp).clip(CircleShape).background(if (available) BrandBlueBright else Color(0xFFD5D8E2)).clickable { available = !available }, contentAlignment = if (available) Alignment.CenterEnd else Alignment.CenterStart) {
                    Box(Modifier.padding(3.dp).size(20.dp).clip(CircleShape).background(Color.White))
                }
            }
            Spacer(Modifier.height(20.dp)); Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor)); Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Reset", color = TextTertiary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp, modifier = Modifier.clickable(onClick = onBack))
                Spacer(Modifier.width(16.dp))
                Box(Modifier.weight(1f)) { PrimaryButton("Apply Filters", onClick = onApply) }
            }
        }
    }
}

@Composable
private fun PriceField(modifier: Modifier, label: String, value: String) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFF4F6FB)).border(1.dp, BorderColor, RoundedCornerShape(12.dp)).padding(14.dp)) {
        Text(label, color = TextTertiary, fontFamily = Inter, fontSize = 11.sp); Text(value, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }
}

// ---------------------------------------------------------------------------
// Parking Lot Detail
// ---------------------------------------------------------------------------
@Composable
fun ParkingDetailScreen(state: SmartParkState, onBack: () -> Unit, onBookNow: () -> Unit, onIndoorMap: () -> Unit, triggerNotification: (String) -> Unit) {
    var plan by remember { mutableStateOf("hourly") }
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding().navigationBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(185.dp).background(Brush.verticalGradient(listOf(Color(0xFF1E3A66), Color(0xFF0B1C30))))) {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x33FFFFFF)).clickable(onClick = onBack), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x33FFFFFF)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Share, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
                StatusPill("Open 24/7", Color.White, BrandBlueBright, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 64.dp, end = 16.dp))
            }
            Column(Modifier.offset(y = (-24).dp).padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface).border(1.dp, BorderColor, RoundedCornerShape(20.dp)).padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(state.bookingSession.location, color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Row(Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFF6E6)).padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Star, null, tint = Amber, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(3.dp)); Text("4.8", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Place, null, tint = TextTertiary, modifier = Modifier.size(14.dp)); Text(" ${state.bookingSession.address}", color = TextTertiary, fontFamily = Inter, fontSize = 13.sp) }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    DetailStat(Modifier.weight(1f), "DISTANCE", "4.2 km"); VDivider(); DetailStat(Modifier.weight(1f), "SLOTS", "12 Free"); VDivider(); DetailStat(Modifier.weight(1f), "REVIEWS", "1.2k")
                }
            }
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text("Pricing Plans", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PriceCard(Modifier.weight(1f), "HOURLY", "PKR 100", "/hr", plan == "hourly") { plan = "hourly" }
                    PriceCard(Modifier.weight(1f), "DAY PASS", "PKR 800", "/day", plan == "day") { plan = "day" }
                }
                Spacer(Modifier.height(20.dp))
                Text("Facilities", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Facility(Icons.Rounded.Bolt, "EV Charging"); Facility(Icons.Rounded.Videocam, "CCTV Secured"); Facility(Icons.Rounded.Garage, "Covered"); Facility(Icons.Rounded.WorkspacePremium, "VIP")
                }
                Spacer(Modifier.height(20.dp))
                Text("About this facility", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text("${state.bookingSession.location} offers premium, multi-level underground parking with state-of-the-art security systems. Monitored 24/7 by high-definition CCTV and onsite personnel, it provides the safest environment for your vehicle in the heart of Islamabad.", color = TextSecondary, fontFamily = Inter, fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) { SecondaryButton("Call Office", { triggerNotification("Calling office…") }, icon = Icons.Rounded.Call, contentColor = BrandBlueBright, borderColor = BrandBlueBright) }
                    Box(Modifier.weight(1f)) { SecondaryButton("Navigate", onIndoorMap, icon = Icons.Rounded.Navigation, contentColor = BrandBlueBright, borderColor = BrandBlueBright) }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
        Box(Modifier.fillMaxWidth().shadow(16.dp, spotColor = Color(0x1A0F172A)).background(Surface).padding(16.dp)) { PrimaryButton("Book Slot Now", icon = Icons.Rounded.Bolt, onClick = onBookNow) }
    }
}

@Composable private fun VDivider() { Box(Modifier.width(1.dp).height(34.dp).background(Color(0xFFECEEF5))) }

@Composable
private fun DetailStat(modifier: Modifier, label: String, value: String) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextTertiary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Text(value, color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun PriceCard(modifier: Modifier, label: String, value: String, unit: String, selected: Boolean, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(if (selected) BrandBlueSoft else Surface).border(if (selected) 1.5.dp else 1.dp, if (selected) BrandBlueBright else BorderColor, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(14.dp)) {
        Text(label, color = TextTertiary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Row(verticalAlignment = Alignment.Bottom) { Text(value, color = if (selected) BrandBlue else TextPrimary, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp); Text(unit, color = TextSecondary, fontFamily = Inter, fontSize = 12.sp) }
    }
}

@Composable
private fun Facility(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconBadge(icon, background = SurfaceMuted, tint = BrandBlueBright, size = 52, radius = 16, iconSize = 24); Spacer(Modifier.height(6.dp)); Text(label, color = TextMuted, fontFamily = Inter, fontSize = 11.sp)
    }
}

// ---------------------------------------------------------------------------
// AI Recommendation
// ---------------------------------------------------------------------------
@Composable
fun AiRecommendationScreen(state: SmartParkState, onBack: () -> Unit, onSelect: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Background).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Menu, null, tint = BrandBlueBright, modifier = Modifier.size(24.dp).clickable(onClick = onBack))
            Spacer(Modifier.width(12.dp)); Text("SmartPark", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Notifications, null, tint = TextPrimary, modifier = Modifier.size(22.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BorderColor))
        Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFFE8EDF5))) {
            OsmMap(
                modifier = Modifier.matchParentSize(),
                centerLat = 33.7077, centerLng = 73.0498, zoom = 15.0,
                markers = listOf(MapMarker(33.7077, 73.0498, "Centaurus Parking") { onSelect() }),
            )
            Box(Modifier.align(Alignment.Center).offset(y = (-40).dp)) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(BrandBlue), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(22.dp)) }
            }
            // Recommendation card
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(12.dp).shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Color(0x22000000)).clip(RoundedCornerShape(20.dp)).background(Surface).padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.AutoAwesome, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("AI RECOMMENDED", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 0.5.sp) }
                    Column(horizontalAlignment = Alignment.End) { Text("Rs. 50/hr", color = BrandBlueBright, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text("Best Value", color = TextTertiary, fontFamily = Inter, fontSize = 11.sp) }
                }
                Spacer(Modifier.height(8.dp))
                Text("Centaurus Parking", color = TextPrimary, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Jinnah Avenue, Blue Area, Islamabad", color = TextTertiary, fontFamily = Inter, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AiTile(Modifier.weight(1f), Icons.Rounded.Schedule, "Arrival", "6 min away", BrandBlueBright)
                    AiTile(Modifier.weight(1f), Icons.Rounded.LocalParking, "Availability", "42 slots available", BrandBlueBright)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AiTile(Modifier.weight(1f), Icons.Rounded.TrendingDown, "Price Drop", "Lower hourly rate", Color(0xFF16A34A))
                    AiTile(Modifier.weight(1f), Icons.Rounded.EvStation, "Facility", "EV charger available", BrandBlueBright)
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) { PrimaryButton("Book Now", icon = Icons.Rounded.BookmarkBorder) { state.bookingSession = state.bookingSession.copy(location = "Centaurus Mall P1", address = "Jinnah Avenue, F-8, Islamabad"); onSelect() } }
                    Box(Modifier.weight(1f)) { SecondaryButton("Navigate", onSelect, icon = Icons.Rounded.Navigation, contentColor = BrandBlueBright, borderColor = BrandBlueBright) }
                }
            }
        }
    }
}

@Composable
private fun AiTile(modifier: Modifier, icon: ImageVector, label: String, value: String, valueColor: Color) {
    Row(modifier.clip(RoundedCornerShape(12.dp)).background(SurfaceMuted).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(BrandBlueSoft), contentAlignment = Alignment.Center) { Icon(icon, null, tint = BrandBlueBright, modifier = Modifier.size(16.dp)) }
        Spacer(Modifier.width(8.dp))
        Column { Text(label, color = TextTertiary, fontFamily = Inter, fontSize = 11.sp); Text(value, color = valueColor, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
    }
}

package com.example.smartpark.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * In-memory app state shared across the navigation graph, backed by Compose
 * [mutableStateOf] so screens recompose on change, and persisted to Firebase
 * Firestore via [FirebaseRepository]. Mutations go through the helper methods so
 * every change is written to the backend.
 */
class SmartParkState(private val prefs: LocalPreferences) {

    private val repo = FirebaseRepository()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** True once we have an authenticated Firebase session and have loaded state. */
    var backendReady by mutableStateOf(false)
        private set
    /** Null until the Anonymous auth provider is enabled + sign-in succeeds. */
    var uid by mutableStateOf<String?>(null)
        private set

    var profileName by mutableStateOf("Ahmad Khan")
    var profilePhone by mutableStateOf("+92 300 1234567")

    var walletBalance by mutableStateOf(1250)
        private set
    var isVip by mutableStateOf(false)
        private set
    var islandNotification by mutableStateOf<String?>(null)
    var timerSeconds by mutableStateOf(7200) // 2 hours

    // A brand-new account starts clean: one default vehicle, no bookings.
    var vehicles by mutableStateOf(
        listOf(Vehicle("White Corolla", "LEA-1234", isDefault = true, type = "car"))
    )
        private set

    var bookings by mutableStateOf(emptyList<Booking>())
        private set

    var bookingSession by mutableStateOf(
        BookingSession(
            location = "Centaurus Mall P1",
            address = "Jinnah Avenue, F-8, Islamabad",
            startTime = "14:00",
            endTime = "16:00",
            duration = 2.0,
            price = 200,
            zone = "Civilian A",
            slot = null,
            vehicleType = "car",
        )
    )

    val isLoggedIn: Boolean get() = repo.isLoggedIn

    // ----- Backend lifecycle --------------------------------------------------

    /** If a user is already signed in (persisted session), load their data. */
    fun initialize() {
        if (!repo.isLoggedIn) return
        uid = repo.uid
        scope.launch { loadOrSeed() }
    }

    private suspend fun loadOrSeed() {
        val data = repo.load()
        if (data == null) persist() else applyRemote(data)
        backendReady = true
        // Keep state live: any change in Firestore reflects immediately.
        repo.listen { remote -> if (remote != null) applyRemote(remote) }
    }

    /** Create an account, then load/seed the user document. */
    fun signUp(name: String, email: String, password: String, onResult: (Boolean) -> Unit) {
        scope.launch {
            val outcome = repo.signUp(email, password)
            if (outcome.uid != null) {
                uid = outcome.uid
                profileName = name.ifBlank { email.substringBefore("@") }
                profilePhone = email
                repo.sendEmailVerification()
                loadOrSeed()
                onResult(true)
            } else {
                islandNotification = outcome.error
                onResult(false)
            }
        }
    }

    /** Sign in, then load the user document. */
    fun signIn(email: String, password: String, onResult: (Boolean) -> Unit) {
        scope.launch {
            val outcome = repo.signIn(email, password)
            if (outcome.uid != null) {
                uid = outcome.uid
                profilePhone = email
                loadOrSeed()
                onResult(true)
            } else {
                islandNotification = outcome.error
                onResult(false)
            }
        }
    }

    fun signOut() {
        repo.signOut()
        uid = null
        backendReady = false
    }

    @Suppress("UNCHECKED_CAST")
    private fun applyRemote(data: Map<String, Any?>) {
        (data["walletBalance"] as? Number)?.let { walletBalance = it.toInt() }
        (data["isVip"] as? Boolean)?.let { isVip = it }
        (data["name"] as? String)?.let { profileName = it }
        (data["phone"] as? String)?.let { profilePhone = it }
        (data["vehicles"] as? List<Map<String, Any?>>)?.let { list ->
            if (list.isNotEmpty()) vehicles = list.map(::vehicleFromMap)
        }
        (data["bookings"] as? List<Map<String, Any?>>)?.let { list ->
            bookings = list.map(::bookingFromMap)
        }
    }

    private fun persist() {
        scope.launch {
            repo.save(
                mapOf(
                    "name" to profileName,
                    "phone" to profilePhone,
                    "walletBalance" to walletBalance,
                    "isVip" to isVip,
                    "vehicles" to vehicles.map { it.toMap() },
                    "bookings" to bookings.map { it.toMap() },
                )
            )
        }
    }

    // ----- Mutations (persisted) ---------------------------------------------

    fun saveProfile(name: String, phone: String) {
        profileName = name; profilePhone = phone; persist()
    }

    fun addVehicle(v: Vehicle) { vehicles = vehicles + v; persist() }

    fun setDefaultVehicle(index: Int) {
        vehicles = vehicles.mapIndexed { i, v -> v.copy(isDefault = i == index) }; persist()
    }

    /** Removes a vehicle; keeps at least one and re-assigns default if needed. */
    fun removeVehicle(index: Int) {
        if (vehicles.size <= 1 || index !in vehicles.indices) return
        val list = vehicles.toMutableList()
        val removed = list.removeAt(index)
        if (removed.isDefault && list.isNotEmpty()) list[0] = list[0].copy(isDefault = true)
        vehicles = list; persist()
    }

    fun addBooking(b: Booking) { bookings = listOf(b) + bookings; persist() }

    fun addFunds(amount: Int) { walletBalance += amount; persist() }

    fun deductWallet(amount: Int) { walletBalance = (walletBalance - amount).coerceAtLeast(0); persist() }

    fun updateVip(value: Boolean) { isVip = value; persist() }

    /** Mark the most recent active booking as completed (session ended). */
    fun completeActiveBooking() {
        val idx = bookings.indexOfFirst { it.status == BookingStatus.UPCOMING }
        if (idx >= 0) {
            bookings = bookings.toMutableList().also { it[idx] = it[idx].copy(status = BookingStatus.COMPLETED) }
            persist()
        }
    }

    fun cancelBooking(id: String) {
        bookings = bookings.map { if (it.id == id) it.copy(status = BookingStatus.CANCELLED) else it }
        persist()
    }

    fun resetPassword(email: String, onDone: (String?) -> Unit) {
        scope.launch { onDone(repo.sendPasswordReset(email)) }
    }
}

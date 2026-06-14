package com.example.smartpark.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/** Result of an auth attempt. [uid] non-null on success, else [error] holds a message. */
data class AuthOutcome(val uid: String?, val error: String? = null)

/**
 * Real Firebase backend: email/password Authentication establishes a uid, Cloud
 * Firestore persists the user's profile, wallet, vehicles and bookings under
 * `users/{uid}`. Payment, SMS, image upload and maps tiles are out of scope here.
 */
class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    var uid: String? = auth.currentUser?.uid
        private set

    val isLoggedIn: Boolean get() = auth.currentUser != null
    fun currentEmail(): String? = auth.currentUser?.email

    suspend fun signUp(email: String, password: String): AuthOutcome = try {
        uid = auth.createUserWithEmailAndPassword(email.trim(), password).await().user?.uid
        AuthOutcome(uid)
    } catch (e: Exception) {
        AuthOutcome(null, e.localizedMessage ?: "Sign up failed")
    }

    suspend fun signIn(email: String, password: String): AuthOutcome = try {
        uid = auth.signInWithEmailAndPassword(email.trim(), password).await().user?.uid
        AuthOutcome(uid)
    } catch (e: Exception) {
        AuthOutcome(null, e.localizedMessage ?: "Login failed")
    }

    fun signOut() {
        detach()
        auth.signOut()
        uid = null
    }

    suspend fun sendPasswordReset(email: String): String? = try {
        auth.sendPasswordResetEmail(email.trim()).await(); null
    } catch (e: Exception) {
        e.localizedMessage ?: "Could not send reset email"
    }

    fun sendEmailVerification() {
        auth.currentUser?.sendEmailVerification()
    }

    private fun doc() = uid?.let { db.collection("users").document(it) }

    suspend fun load(): Map<String, Any?>? {
        val snap = doc()?.get()?.await() ?: return null
        return if (snap.exists()) snap.data else null
    }

    suspend fun save(data: Map<String, Any?>) {
        doc()?.set(data, SetOptions.merge())?.await()
    }

    // --- Real-time sync ---
    private var registration: ListenerRegistration? = null

    fun listen(onChange: (Map<String, Any?>?) -> Unit) {
        val d = doc() ?: return
        registration?.remove()
        registration = d.addSnapshotListener { snap, _ ->
            onChange(if (snap != null && snap.exists()) snap.data else null)
        }
    }

    fun detach() {
        registration?.remove()
        registration = null
    }
}

// --- (De)serialization helpers between domain models and Firestore maps ---

fun Vehicle.toMap(): Map<String, Any?> =
    mapOf("name" to name, "plate" to plate, "isDefault" to isDefault, "type" to type)

fun Booking.toMap(): Map<String, Any?> =
    mapOf("id" to id, "location" to location, "slot" to slot, "date" to date, "time" to time, "price" to price, "status" to status.name)

fun vehicleFromMap(m: Map<String, Any?>) = Vehicle(
    name = m["name"] as? String ?: "",
    plate = m["plate"] as? String ?: "",
    isDefault = m["isDefault"] as? Boolean ?: false,
    type = m["type"] as? String ?: "car",
)

fun bookingFromMap(m: Map<String, Any?>) = Booking(
    id = m["id"] as? String ?: "",
    location = m["location"] as? String ?: "",
    slot = m["slot"] as? String ?: "",
    date = m["date"] as? String ?: "",
    time = m["time"] as? String ?: "",
    price = (m["price"] as? Number)?.toInt() ?: 0,
    status = runCatching { BookingStatus.valueOf(m["status"] as? String ?: "UPCOMING") }.getOrDefault(BookingStatus.UPCOMING),
)

package com.raktavahini.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.DocumentChange
import com.raktavahini.data.local.Donor
import com.raktavahini.data.local.EmergencyAlert
import kotlinx.coroutines.tasks.await
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class DonorRepository {

    private val db = FirebaseFirestore.getInstance()
    private val donorsCollection = db.collection("donors")
    private val emergenciesCollection = db.collection("emergencies")
    private val requestsCollection = db.collection("requests")

    suspend fun sendBloodRequest(request: com.raktavahini.data.local.BloodRequest) {
        val docRef = requestsCollection.document()
        val requestWithId = request.copy(id = docRef.id)
        docRef.set(requestWithId).await()
    }

    suspend fun updateRequestStatus(requestId: String, status: String) {
        requestsCollection.document(requestId).update("status", status).await()
    }

    suspend fun getRequestsForDonor(donorId: String): List<com.raktavahini.data.local.BloodRequest> {
        val snapshot = requestsCollection.whereEqualTo("donorId", donorId).get().await()
        return snapshot.toObjects(com.raktavahini.data.local.BloodRequest::class.java)
    }

    suspend fun getRequestsForReceiver(receiverId: String): List<com.raktavahini.data.local.BloodRequest> {
        val snapshot = requestsCollection.whereEqualTo("receiverId", receiverId).get().await()
        return snapshot.toObjects(com.raktavahini.data.local.BloodRequest::class.java)
    }

    suspend fun registerDonor(donor: Donor): String {
        val docRef = donorsCollection.document()
        val donorWithId = donor.copy(id = docRef.id)
        docRef.set(donorWithId).await()
        return docRef.id
    }

    suspend fun deleteDonor(id: String) {
        if (id.isNotEmpty()) {
            donorsCollection.document(id).delete().await()
        }
    }

    suspend fun updateDonor(donor: Donor) {
        if (donor.id.isNotEmpty()) {
            donorsCollection.document(donor.id).set(donor).await()
        }
    }

    suspend fun getDonorById(id: String): Donor? {
        val snapshot = donorsCollection.document(id).get().await()
        return snapshot.toObject(Donor::class.java)
    }

    suspend fun getDonorByPhoneOrEmail(identifier: String): Donor? {
        val field = if (identifier.contains("@")) "email" else "phoneNumber"
        val snapshot = donorsCollection.whereEqualTo(field, identifier).limit(1).get().await()
        if (snapshot.documents.isNotEmpty()) {
            return snapshot.documents[0].toObject(Donor::class.java)
        }
        return null
    }

    suspend fun searchDonors(
        bloodGroup: String,
        maxDistanceKm: Double,
        userLat: Double,
        userLng: Double
    ): List<Donor> {
        val snapshot = donorsCollection
            .whereEqualTo("bloodGroup", bloodGroup)
            .get()
            .await()
        
        val allDonors = snapshot.toObjects(Donor::class.java)
        val currentTime = System.currentTimeMillis()
        val ninetyDaysMillis = 90L * 24 * 60 * 60 * 1000

        return allDonors.filter { donor ->
            // Smart Safety: Filter by eligibility, 90-day cooldown, and trust (report count)
            donor.isEligible && 
            (currentTime - donor.lastDonationDate) >= ninetyDaysMillis &&
            donor.reportCount < 3 && // Safe: Automatically hide users with multiple reports
            calculateDistance(userLat, userLng, donor.latitude, donor.longitude) <= maxDistanceKm
        }
    }

    suspend fun postEmergencyAlert(alert: EmergencyAlert) {
        val docRef = emergenciesCollection.document()
        val alertWithId = alert.copy(id = docRef.id)
        docRef.set(alertWithId).await()
    }

    fun listenForEmergencies(onNewAlert: (EmergencyAlert) -> Unit): ListenerRegistration {
        val startTime = System.currentTimeMillis()
        return emergenciesCollection
            .whereGreaterThan("timestamp", startTime)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                snapshot?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        val alert = change.document.toObject(EmergencyAlert::class.java)
                        if (alert != null) onNewAlert(alert)
                    }
                }
            }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

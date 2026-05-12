package com.raktavahini.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.raktavahini.data.DonorRepository
import com.raktavahini.data.SessionManager
import com.raktavahini.data.local.Donor
import com.raktavahini.data.local.EmergencyAlert
import com.raktavahini.data.local.DonationCamp
import com.raktavahini.data.local.ChatMessage
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: DonorRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _currentDonor = MutableStateFlow<Donor?>(null)
    val currentDonor: StateFlow<Donor?> = _currentDonor

    private val _searchResults = MutableStateFlow<List<Donor>>(emptyList())
    val searchResults: StateFlow<List<Donor>> = _searchResults

    private val _receivedAlerts = MutableStateFlow<List<EmergencyAlert>>(emptyList())
    val receivedAlerts: StateFlow<List<EmergencyAlert>> = _receivedAlerts.asStateFlow()

    private val _receivedRequests = MutableStateFlow<List<com.raktavahini.data.local.BloodRequest>>(emptyList())
    val receivedRequests: StateFlow<List<com.raktavahini.data.local.BloodRequest>> = _receivedRequests.asStateFlow()

    private val _sentRequests = MutableStateFlow<List<com.raktavahini.data.local.BloodRequest>>(emptyList())
    val sentRequests: StateFlow<List<com.raktavahini.data.local.BloodRequest>> = _sentRequests.asStateFlow()

    private val _donationCamps = MutableStateFlow<List<DonationCamp>>(
        listOf(
            DonationCamp(
                id = "camp_1",
                title = "Mega Blood Donation Drive",
                organizer = "Lions Club & Red Cross",
                address = "Community Hall, Indiranagar, Bangalore",
                dateStr = "15 May 2026",
                startTime = "09:00 AM",
                endTime = "04:00 PM",
                availableBloodTypes = listOf("A+", "B+", "O+", "AB+"),
                timeSlots = listOf("09:00 AM - 11:00 AM", "11:00 AM - 01:00 PM", "02:00 PM - 04:00 PM")
            ),
            DonationCamp(
                id = "camp_2",
                title = "Rotary Life Savers Camp",
                organizer = "Rotary Bangalore Central",
                address = "Tech Park Auditorium, Whitefield",
                dateStr = "18 May 2026",
                startTime = "10:00 AM",
                endTime = "05:00 PM",
                availableBloodTypes = listOf("O-", "B-", "A-", "AB-"),
                timeSlots = listOf("10:00 AM - 12:00 PM", "01:00 PM - 03:00 PM", "03:00 PM - 05:00 PM")
            ),
            DonationCamp(
                id = "camp_3",
                title = "Youth For Causes Blood Camp",
                organizer = "City General Hospital",
                address = "Government College Campus, Jayanagar",
                dateStr = "22 May 2026",
                startTime = "08:30 AM",
                endTime = "02:30 PM",
                availableBloodTypes = listOf("A+", "B+", "O+", "O-"),
                timeSlots = listOf("08:30 AM - 10:30 AM", "10:30 AM - 12:30 PM", "12:30 PM - 02:30 PM")
            )
        )
    )
    val donationCamps: StateFlow<List<DonationCamp>> = _donationCamps.asStateFlow()

    private val _bookedCampSlot = MutableStateFlow<Pair<String, String>?>(null)
    val bookedCampSlot: StateFlow<Pair<String, String>?> = _bookedCampSlot.asStateFlow()

    fun bookCampSlot(campId: String, slot: String) {
        _bookedCampSlot.value = Pair(campId, slot)
    }

    fun cancelCampBooking() {
        _bookedCampSlot.value = null
    }

    private val _activeChatPeerId = MutableStateFlow<String>("")
    val activeChatPeerId: StateFlow<String> = _activeChatPeerId.asStateFlow()

    private val _activeChatPeerName = MutableStateFlow<String>("")
    val activeChatPeerName: StateFlow<String> = _activeChatPeerName.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(id = "m1", senderId = "peer", senderName = "Donor", receiverId = "me", messageText = "Hi, I saw your emergency request. I can reach the hospital in 20 minutes.", timestamp = System.currentTimeMillis() - 600000),
            ChatMessage(id = "m2", senderId = "me", senderName = "Me", receiverId = "peer", messageText = "Thank you so much! Please come to Ward 3, 2nd Floor.", timestamp = System.currentTimeMillis() - 300000)
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    fun setActiveChatPeer(peerId: String, peerName: String) {
        _activeChatPeerId.value = peerId
        _activeChatPeerName.value = peerName
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val currentUserId = _currentDonor.value?.id ?: "me"
        val currentUserName = _currentDonor.value?.name ?: "Me"
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderId = currentUserId,
            senderName = currentUserName,
            receiverId = _activeChatPeerId.value,
            messageText = text.trim(),
            timestamp = System.currentTimeMillis()
        )
        _chatMessages.value = _chatMessages.value + msg

        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            val reply = ChatMessage(
                id = "reply_${System.currentTimeMillis()}",
                senderId = _activeChatPeerId.value,
                senderName = _activeChatPeerName.value.ifBlank { "Donor" },
                receiverId = currentUserId,
                messageText = "Got it! I am on my way now.",
                timestamp = System.currentTimeMillis()
            )
            _chatMessages.value = _chatMessages.value + reply
        }
    }

    private var emergencyListener: ListenerRegistration? = null

    init {
        val savedUserId = sessionManager.getLoggedInUserId()
        if (savedUserId != null) {
            loadCurrentUser(savedUserId)
        }
        startEmergencyListener { /* Global listener initialized */ }
    }

    fun loadCurrentUser(id: String) {
        viewModelScope.launch {
            _currentDonor.value = repository.getDonorById(id)
        }
    }

    fun login(phoneOrEmail: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val donor = repository.getDonorByPhoneOrEmail(phoneOrEmail.trim())
                if (donor != null && donor.password == pass) {
                    sessionManager.loginUser(donor.id)
                    _currentDonor.value = donor
                    onSuccess()
                } else {
                    onError("Invalid phone/email or password")
                }
            } catch (e: Exception) {
                onError("Login failed: ${e.message}")
            }
        }
    }

    fun signup(
        name: String,
        bloodGroup: String,
        phone: String,
        email: String,
        address: String,
        password: String,
        lat: Double,
        lng: Double,
        lastDonationDate: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                kotlinx.coroutines.withTimeout(10000) {
                    val trimmedName = name.trim()
                    val trimmedPhone = phone.trim()
                    val trimmedEmail = email.trim()
                    val trimmedAddress = address.trim()

                    if (trimmedName.isEmpty() || trimmedPhone.isEmpty() || trimmedEmail.isEmpty() || trimmedAddress.isEmpty() || password.isEmpty()) {
                        onError("Please fill all fields correctly")
                        return@withTimeout
                    }

                    // Check for existing phone number
                    val existingByPhone = repository.getDonorByPhoneOrEmail(trimmedPhone)
                    if (existingByPhone != null) {
                        onError("Phone number already registered. Please login or use a different number.")
                        return@withTimeout
                    }

                    // Check for existing email
                    val existingByEmail = repository.getDonorByPhoneOrEmail(trimmedEmail)
                    if (existingByEmail != null) {
                        onError("Email address already registered. Please login or use a different email.")
                        return@withTimeout
                    }

                    val newDonor = Donor(
                        name = trimmedName,
                        bloodGroup = bloodGroup,
                        phoneNumber = trimmedPhone,
                        email = trimmedEmail,
                        address = trimmedAddress,
                        password = password,
                        latitude = lat,
                        longitude = lng,
                        lastDonationDate = lastDonationDate,
                        isEligible = true
                    )
                    val id = repository.registerDonor(newDonor)
                    // Auto-login removed as requested by flow change (Redirect to Login)
                    onSuccess()
                }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                onError("Registration timed out (10s). Please check your internet.")
            } catch (e: Exception) {
                onError("Signup failed: ${e.message}")
            }
        }
    }

    fun updateProfile(
        name: String,
        phone: String,
        email: String,
        address: String,
        bloodGroup: String,
        lastDonationDate: Long,
        isEligible: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val donor = _currentDonor.value ?: return
        viewModelScope.launch {
            try {
                kotlinx.coroutines.withTimeout(10000) {
                    val updatedDonor = donor.copy(
                        name = name.trim(),
                        phoneNumber = phone.trim(),
                        email = email.trim(),
                        address = address.trim(),
                        bloodGroup = bloodGroup,
                        lastDonationDate = lastDonationDate,
                        isEligible = isEligible
                    )
                    repository.updateDonor(updatedDonor)
                    _currentDonor.value = updatedDonor
                    onSuccess()
                }
            } catch (e: Exception) {
                onError("Update failed: ${e.message}")
            }
        }
    }

    fun toggleAvailability(isAvailable: Boolean) {
        val donor = _currentDonor.value ?: return
        // Optimistic update
        val updatedDonor = donor.copy(isEligible = isAvailable)
        _currentDonor.value = updatedDonor
        
        viewModelScope.launch {
            try {
                repository.updateDonor(updatedDonor)
            } catch (e: Exception) {
                // Rollback on failure
                _currentDonor.value = donor
                e.printStackTrace()
            }
        }
    }

    fun confirmHealthDeclaration(onSuccess: () -> Unit) {
        val donor = _currentDonor.value ?: run {
            onSuccess()
            return
        }
        val updatedDonor = donor.copy(
            isEligible = true,
            lastHealthDeclarationDate = System.currentTimeMillis()
        )
        // Immediate UI Update
        _currentDonor.value = updatedDonor
        onSuccess()
        
        // Background sync
        viewModelScope.launch {
            try {
                repository.updateDonor(updatedDonor)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun logDonation(date: Long, onSuccess: () -> Unit) {
        val donor = _currentDonor.value ?: return
        val newHistory = (donor.donationHistory + date).sortedDescending()
        val updatedDonor = donor.copy(
            lastDonationDate = newHistory.first(),
            donationHistory = newHistory
        )
        
        // Immediate feedback
        _currentDonor.value = updatedDonor
        onSuccess()
        
        // Background sync
        viewModelScope.launch {
            try {
                repository.updateDonor(updatedDonor)
            } catch (e: Exception) {
                e.printStackTrace()
                // Fail silently in background to not disturb the "immediate" feel
            }
        }
    }

    fun logout() {
        sessionManager.logoutUser()
        _currentDonor.value = null
    }

    fun deleteAccount(onComplete: () -> Unit) {
        val donor = _currentDonor.value ?: return
        viewModelScope.launch {
            repository.deleteDonor(donor.id)
            logout()
            onComplete()
        }
    }

    fun searchDonors(bloodGroup: String, radius: Double, lat: Double, lng: Double) {
        viewModelScope.launch {
            _searchResults.value = repository.searchDonors(bloodGroup, radius, lat, lng)
        }
    }

    fun loadRequests() {
        val donor = _currentDonor.value ?: return
        viewModelScope.launch {
            try {
                _receivedRequests.value = repository.getRequestsForDonor(donor.id)
                _sentRequests.value = repository.getRequestsForReceiver(donor.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun sendRequestToDonor(targetDonor: Donor) {
        val currentUser = _currentDonor.value ?: return
        viewModelScope.launch {
            try {
                val request = com.raktavahini.data.local.BloodRequest(
                    receiverId = currentUser.id,
                    receiverName = currentUser.name,
                    receiverPhone = currentUser.phoneNumber,
                    donorId = targetDonor.id,
                    donorName = targetDonor.name,
                    donorPhone = targetDonor.phoneNumber,
                    bloodGroup = targetDonor.bloodGroup,
                    status = "Pending"
                )
                repository.sendBloodRequest(request)
                loadRequests()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateRequestStatus(requestId: String, newStatus: String) {
        viewModelScope.launch {
            try {
                repository.updateRequestStatus(requestId, newStatus)
                
                // If donor marks as completed, automatically log it in their history
                if (newStatus == "Completed") {
                    val request = _receivedRequests.value.find { it.id == requestId }
                    if (request != null) {
                        logDonation(System.currentTimeMillis(), 
                            onSuccess = { /* Donation history updated automatically */ }
                        )
                    }
                }
                
                loadRequests()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun broadcastEmergency(bloodGroup: String, urgency: String, lat: Double, lng: Double, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val currentUser = _currentDonor.value
                val alert = EmergencyAlert(
                    bloodGroup = bloodGroup,
                    urgency = urgency,
                    latitude = lat,
                    longitude = lng,
                    senderId = currentUser?.id ?: "",
                    senderName = currentUser?.name ?: "Unknown",
                    senderPhone = currentUser?.phoneNumber ?: ""
                )
                
                _receivedAlerts.value = listOf(alert) + _receivedAlerts.value
                repository.postEmergencyAlert(alert)
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun startEmergencyListener(onAlertReceived: (EmergencyAlert) -> Unit) {
        if (emergencyListener == null) {
            emergencyListener = repository.listenForEmergencies { alert ->
                if (alert.senderId != _currentDonor.value?.id) {
                    _receivedAlerts.value = listOf(alert) + _receivedAlerts.value
                    onAlertReceived(alert)
                }
            }
        }
    }

    fun rateDonor(donorId: String, newRating: Float, onComplete: () -> Unit) {
        // Immediate close
        onComplete()
        
        // Optimistic search result update
        val currentResults = _searchResults.value.toMutableList()
        val index = currentResults.indexOfFirst { it.id == donorId }
        if (index != -1) {
            val donor = currentResults[index]
            val currentTotal = donor.rating * donor.ratingCount
            val newCount = donor.ratingCount + 1
            val updatedRating = (currentTotal + newRating) / newCount
            currentResults[index] = donor.copy(rating = updatedRating, ratingCount = newCount)
            _searchResults.value = currentResults
        }

        if (donorId.startsWith("m")) return
        
        viewModelScope.launch {
            try {
                val donor = repository.getDonorById(donorId) ?: return@launch
                val currentTotal = donor.rating * donor.ratingCount
                val newCount = donor.ratingCount + 1
                val updatedRating = (currentTotal + newRating) / newCount
                
                val updatedDonor = donor.copy(
                    rating = updatedRating,
                    ratingCount = newCount
                )
                repository.updateDonor(updatedDonor)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun reportDonor(donorId: String, reason: String, onComplete: () -> Unit) {
        android.util.Log.d("MainViewModel", "Reporting donor $donorId for reason: $reason")
        
        // Immediate close
        onComplete()
        
        // Optimistic search result update
        val currentResults = _searchResults.value.toMutableList()
        val index = currentResults.indexOfFirst { it.id == donorId }
        if (index != -1) {
            val donor = currentResults[index]
            currentResults[index] = donor.copy(
                reportCount = donor.reportCount + 1,
                reportReasons = donor.reportReasons + reason.trim()
            )
            _searchResults.value = currentResults
        }

        if (donorId.startsWith("m")) return
        
        viewModelScope.launch {
            try {
                val donor = repository.getDonorById(donorId) ?: return@launch
                val updatedDonor = donor.copy(
                    reportCount = donor.reportCount + 1,
                    reportReasons = donor.reportReasons + reason.trim()
                )
                repository.updateDonor(updatedDonor)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun resetPassword(identifier: String, newPass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val donor = repository.getDonorByPhoneOrEmail(identifier)
                if (donor != null) {
                    val updatedDonor = donor.copy(password = newPass)
                    repository.updateDonor(updatedDonor)
                    onSuccess()
                } else {
                    onError("User not found")
                }
            } catch (e: Exception) {
                onError("Reset failed: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        emergencyListener?.remove()
    }
}

class MainViewModelFactory(
    private val repository: DonorRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

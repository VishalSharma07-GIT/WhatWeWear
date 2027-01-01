package com.vishalsharma.whatwewear.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.GoogleAuthProvider
import com.vishalsharma.whatwewear.data.mapper.toDomain
import com.vishalsharma.whatwewear.data.repository.WardrobeRepository
import com.vishalsharma.whatwewear.data.usage.UsageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class DeleteState(
    val isWorking: Boolean = false,
    val error: String? = null,
    val done: Boolean = false
)

// The small numbers on the Profile tab
data class ProfileStats(
    val items: Int = 0,
    val daysWorn: Int = 0,
    val mostWorn: String = ""
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val wardrobeRepository: WardrobeRepository,
    private val usageRepository: UsageRepository
) : ViewModel() {

    val email: String get() = auth.currentUser?.email.orEmpty()

    val name: String
        get() {
            val user = auth.currentUser
            val fromName = user?.displayName?.trim().orEmpty()
            val fromEmail = user?.email?.substringBefore("@").orEmpty()
                .replaceFirstChar { it.uppercase() }
            return fromName.ifBlank { fromEmail }.ifBlank { "Your profile" }
        }

    // Password users confirm with their password, Google users with Google
    val usesPassword: Boolean
        get() = auth.currentUser?.providerData
            ?.any { it.providerId == EmailAuthProvider.PROVIDER_ID } == true

    val stats: StateFlow<ProfileStats> = combine(
        wardrobeRepository.observeClothing()
            .map { list -> list.map { it.toDomain() } }
            .catch { emit(emptyList()) },
        wardrobeRepository.observeWearLog()
            .catch { emit(emptyList()) }
    ) { items, logs ->
        ProfileStats(
            items = items.size,
            daysWorn = logs.size,
            mostWorn = items.filter { it.wearCount > 0 }
                .maxByOrNull { it.wearCount }?.name.orEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileStats())

    private val _deleteState = MutableStateFlow(DeleteState())
    val deleteState: StateFlow<DeleteState> = _deleteState.asStateFlow()

    fun signOut() = auth.signOut()

    fun clearDeleteError() {
        _deleteState.value = DeleteState()
    }

    fun deleteWithPassword(password: String) {
        val mail = auth.currentUser?.email
        if (mail.isNullOrBlank() || password.isBlank()) {
            _deleteState.value = DeleteState(error = "Enter your password to continue.")
            return
        }
        deleteAccount(EmailAuthProvider.getCredential(mail, password))
    }

    fun deleteWithGoogle(idToken: String) {
        deleteAccount(GoogleAuthProvider.getCredential(idToken, null))
    }

    private fun deleteAccount(credential: AuthCredential) {
        viewModelScope.launch {
            _deleteState.value = DeleteState(isWorking = true)
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not signed in")
                user.reauthenticate(credential).await()
                wardrobeRepository.deleteAllUserData()
                // The usage counters are part of the person's data too
                usageRepository.deleteUsage()
                user.delete().await()
                _deleteState.value = DeleteState(done = true)
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                _deleteState.value = DeleteState(error = "That password isn't right.")
            } catch (e: FirebaseAuthInvalidUserException) {
                _deleteState.value = DeleteState(error = "We couldn't confirm your account.")
            } catch (e: FirebaseNetworkException) {
                _deleteState.value = DeleteState(error = "No internet connection. Nothing was deleted.")
            } catch (e: Exception) {
                _deleteState.value = DeleteState(
                    error = "Couldn't delete your account. Check your connection and try again."
                )
            }
        }
    }
}
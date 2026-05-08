package com.rom.chamaup.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.rom.chamaup.data.local.entity.Chama
import com.rom.chamaup.data.local.entity.User
import com.rom.chamaup.data.repository.ChamaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class AuthViewModel(
    private val repository: ChamaRepository
) : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val _isSessionReady = MutableStateFlow(false)
    val isSessionReady: StateFlow<Boolean> = _isSessionReady

    init {
        checkSession()
    }

    private fun checkSession() {
        val firebaseUser = auth.currentUser
        viewModelScope.launch {
            try {
                if (firebaseUser != null) {
                    val email = firebaseUser.email ?: ""
                    var user = repository.getUserByEmail(email)

                    if (user == null) {
                        val snapshot = withTimeout(10000) {
                            database.getReference("users").child(firebaseUser.uid).get().await()
                        }
                        
                        if (snapshot.exists()) {
                            val role = snapshot.child("role").getValue(String::class.java) ?: "MEMBER"
                            val username = snapshot.child("username").getValue(String::class.java) ?: email.substringBefore("@")
                            val newUser = User(username = username, email = email, password = "", role = role)
                            val id = repository.insertUser(newUser)
                            user = newUser.copy(id = id.toInt())
                        } else {
                            auth.signOut()
                            user = null
                        }
                    }
                    _currentUser.value = user
                } else {
                    _currentUser.value = null
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Session check failed", e)
                _currentUser.value = null
            } finally {
                _isSessionReady.value = true
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val firebaseUser = result.user ?: throw Exception("Authentication failed: User null")

                var user = repository.getUserByEmail(email)

                if (user == null) {
                    val snapshot = withTimeout(10000) {
                        database.getReference("users").child(firebaseUser.uid).get().await()
                    }

                    val role = snapshot.child("role").getValue(String::class.java) ?: "MEMBER"
                    val username = snapshot.child("username").getValue(String::class.java) ?: email.substringBefore("@")

                    val newUser = User(
                        username = username,
                        email = email,
                        password = password,
                        role = role
                    )

                    val id = repository.insertUser(newUser)
                    user = newUser.copy(id = id.toInt())
                }

                _currentUser.value = user
                _authState.value = AuthState.Success(user!!)
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Login failed", e)
                _authState.value = AuthState.Error(e.message ?: "Login failed. Please check your connection.")
            }
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        role: String,
        chamaName: String = "",
        chamaDesc: String = ""
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("Registration failed: UID null")

                val userMap = mapOf(
                    "username" to username,
                    "email" to email,
                    "role" to role,
                    "uid" to uid
                )

                withTimeout(10000) {
                    database.getReference("users").child(uid).setValue(userMap).await()
                }

                val newUser = User(
                    username = username,
                    email = email,
                    password = password,
                    role = role
                )

                val id = repository.insertUser(newUser)
                val userWithId = newUser.copy(id = id.toInt())

                if (role == "ADMIN" && chamaName.isNotBlank()) {
                    val chama = Chama(
                        name = chamaName,
                        description = chamaDesc.ifBlank { "Group for $chamaName" },
                        adminId = userWithId.id
                    )
                    repository.insertChama(chama)
                }

                _currentUser.value = userWithId
                _authState.value = AuthState.Success(userWithId)
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Registration failed", e)
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }

    fun clearAuthState() {
        _authState.value = AuthState.Idle
    }

    fun isloggedin(): Boolean {
        return auth.currentUser != null
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModelFactory(
    private val repository: ChamaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

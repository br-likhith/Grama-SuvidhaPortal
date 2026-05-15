package com.keshava.gramasuvidha.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.keshava.gramasuvidha.domain.model.User
import com.keshava.gramasuvidha.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    init {
        viewModelScope.launch {
            try {
                repository.getCurrentUser().collect {
                    _currentUser.value = it
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // Pre-register demo admin for testing
        viewModelScope.launch {
            try {
                repository.registerUser(
                    User(
                        userId = "admin_demo",
                        name = "Admin",
                        email = "admin@grama.com",
                        password = "admin123",
                        role = com.keshava.gramasuvidha.domain.model.UserRole.VENDOR
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun register(user: User) {
        repository.registerUser(user)
    }

    suspend fun login(email: String, password: String): User? {
        val user = repository.loginUser(email, password)
        if (user != null) {
            _currentUser.value = user
        }
        return user
    }

    fun logout() {
        viewModelScope.launch {
            // Option to clear user in DB if needed
        }
    }
}

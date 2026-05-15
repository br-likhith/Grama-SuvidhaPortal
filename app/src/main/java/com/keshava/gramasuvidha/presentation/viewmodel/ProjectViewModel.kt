package com.keshava.gramasuvidha.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.keshava.gramasuvidha.domain.model.Complaint
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _projects = MutableStateFlow<Resource<List<Project>>>(Resource.Loading())
    val projects: StateFlow<Resource<List<Project>>> = _projects.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _complaints = MutableStateFlow<List<Complaint>>(emptyList())
    val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    init {
        getProjects()
        getComplaints()
    }

    fun getProjects() {
        viewModelScope.launch {
            repository.getProjects().collect { result ->
                _projects.value = result
            }
        }
    }

    private fun getComplaints() {
        viewModelScope.launch {
            repository.getAllComplaints().collect { result ->
                _complaints.value = result
            }
        }
    }

    fun searchProjects(query: String) {
        _searchQuery.value = query
        // Normally, you would debounce and then call repository.searchProjects
        // For now, filtering locally based on current projects list if available
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    private val _selectedProject = MutableStateFlow<Resource<Project>>(Resource.Loading())
    val selectedProject: StateFlow<Resource<Project>> = _selectedProject.asStateFlow()

    fun getProjectById(id: String) {
        viewModelScope.launch {
            _selectedProject.value = Resource.Loading()
            repository.getProjectById(id).collect { result ->
                _selectedProject.value = result
            }
        }
    }

    fun submitComplaint(complaint: Complaint) {
        viewModelScope.launch {
            repository.submitComplaint(complaint)
        }
    }

    fun addProject(project: Project) {
        viewModelScope.launch {
            repository.addProject(project)
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
        }
    }

    fun updateProjectProgress(projectId: String, progress: Int) {
        viewModelScope.launch {
            repository.updateProjectProgress(projectId, progress)
        }
    }

    fun deleteComplaint(complaintId: String) {
        viewModelScope.launch {
            repository.deleteComplaint(complaintId)
        }
    }

    // Saved Projects
    private val _savedProjects = MutableStateFlow<List<Project>>(emptyList())
    val savedProjects: StateFlow<List<Project>> = _savedProjects.asStateFlow()

    fun getSavedProjects() {
        viewModelScope.launch {
            repository.getSavedProjects().collect {
                _savedProjects.value = it
            }
        }
    }

    fun toggleBookmark(projectId: String, isSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(projectId, isSaved)
        }
    }

    // Notifications
    private val _notifications = MutableStateFlow<List<com.keshava.gramasuvidha.domain.model.Notification>>(emptyList())
    val notifications: StateFlow<List<com.keshava.gramasuvidha.domain.model.Notification>> = _notifications.asStateFlow()

    fun getNotifications() {
        viewModelScope.launch {
            repository.getNotifications().collect {
                _notifications.value = it
            }
        }
    }

    fun markNotificationAsRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    val unreadNotificationsCount: StateFlow<Int> = flow {
        repository.getUnreadNotificationsCount().collect { emit(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
}

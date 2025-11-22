package com.example.projetiot.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetiot.data.local.Notification
import com.example.projetiot.data.model.LatestDataResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    data class Success(val data: LatestDataResponse) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
    object Loading : DashboardUiState
}

class DashboardViewModel(private val repository: FridgeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState

    val notifications: StateFlow<List<Notification>> = repository.getAllNotifications()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val hasUnreadNotifications: StateFlow<Boolean> = repository.getUnreadNotificationCount()
        .map { count -> count > 0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )


    init {
        fetchLatestData()
    }

    fun fetchLatestData() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            try {
                _uiState.value = DashboardUiState.Success(repository.getLatestData())
            } catch (e: Exception) {
                _uiState.value = DashboardUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun markNotificationAsRead(notification: Notification) {
        viewModelScope.launch {
            repository.markNotificationAsRead(notification.id)
        }
    }

    fun checkForAlerts() {
        viewModelScope.launch {
            try {
                val latestData = repository.getLatestData()
                val temperature = latestData.sensorData?.temperature ?: 0.0
                val gas = latestData.sensorData?.gas ?: 0.0

                if (temperature > 25.0) { // Example threshold
                    repository.insertNotification(
                        Notification(
                            title = "High Temperature Alert",
                            message = "The fridge temperature is ${temperature}°C"
                        )
                    )
                }

                if (gas > 50.0) { // Example threshold
                    repository.insertNotification(
                        Notification(
                            title = "High Gas Alert",
                            message = "The gas level is at ${gas}%"
                        )
                    )
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.deleteAllNotifications()
        }
    }
}

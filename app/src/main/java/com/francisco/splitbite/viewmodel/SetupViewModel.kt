package com.francisco.splitbite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.model.PaymentStatus
import com.francisco.splitbite.model.SetupStep
import com.francisco.splitbite.model.SetupUiState
import com.francisco.splitbite.repository.SplitBiteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SetupViewModel(
    private val repository: SplitBiteRepository
) : ViewModel() {

    private val _currentStep = MutableStateFlow(SetupStep.RESTAURANT_INFO)
    private val _restaurantName = MutableStateFlow("")
    private val _occasionLabel = MutableStateFlow("")
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SetupUiState> = combine(
        _currentStep,
        _restaurantName,
        _occasionLabel,
        repository.billState,
        _errorMessage
    ) { step, restName, occasion, bill, error ->
        val participantChips = bill.participants.map { participant ->
            val isActive = participant.id == bill.activeParticipantId
            ParticipantChipUi(
                id = participant.id,
                displayName = if (isActive) "Tú" else participant.name,
                rawName = participant.name,
                initial = participant.initial,
                colorIndex = participant.colorIndex,
                amountText = "0,00 €",
                isActiveUser = isActive,
                isPaid = participant.paymentStatus == PaymentStatus.PENDING
            )
        }
        SetupUiState(
            step = step,
            restaurantName = restName,
            occasionLabel = occasion,
            participants = participantChips,
            activeParticipantId = bill.activeParticipantId.ifEmpty { null },
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SetupUiState()
    )

    // ── Paso A — Restaurante ──────────────────────────────────────────────────

    fun onRestaurantNameChanged(name: String) {
        _restaurantName.value = name
        _errorMessage.value = null
    }

    fun onOccasionLabelChanged(label: String) {
        _occasionLabel.value = label
    }

    fun onConfirmRestaurantInfo() {
        val name = _restaurantName.value.trim()
        if (name.isEmpty()) {
            _errorMessage.value = "El nombre del restaurante es obligatorio"
            return
        }
        repository.initBill(restaurantName = name, occasionLabel = _occasionLabel.value.trim())
            .onSuccess {
                _errorMessage.value = null
                _currentStep.value = SetupStep.ADD_GUESTS
            }
            .onFailure { _errorMessage.value = it.message }
    }

    // ── Paso B — Comensales ───────────────────────────────────────────────────

    fun onAddParticipant(name: String) {
        repository.addParticipant(name)
            .onSuccess { _errorMessage.value = null }
            .onFailure { _errorMessage.value = it.message }
    }

    fun onSelectSelf(participantId: String) {
        repository.selectActiveParticipant(participantId)
        _errorMessage.value = null
    }

    fun onConfirmSetup(): Boolean {
        val state = uiState.value
        return when {
            state.participants.size < 2 -> {
                _errorMessage.value = "Añade al menos 2 personas para dividir la cuenta"
                false
            }
            state.activeParticipantId == null -> {
                _errorMessage.value = "Indica cuál de los comensales eres tú"
                false
            }
            else -> {
                _errorMessage.value = null
                true
            }
        }
    }

    fun onDismissError() {
        _errorMessage.value = null
    }
}

class SetupViewModelFactory(
    private val repository: SplitBiteRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SetupViewModel::class.java)) {
            return SetupViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

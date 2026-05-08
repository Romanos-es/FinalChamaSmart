package com.rom.chamaup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rom.chamaup.data.local.entity.*
import com.rom.chamaup.data.repository.ChamaRepository
import com.rom.chamaup.data.repository.MpesaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ChamaViewModel(
    private val repository: ChamaRepository,
    private val mpesaRepository: MpesaRepository = MpesaRepository()
) : ViewModel() {

    private val _selectedChamaId = MutableStateFlow<Int?>(null)
    val selectedChamaId: StateFlow<Int?> = _selectedChamaId

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChama: StateFlow<Chama?> = _selectedChamaId.flatMapLatest { id ->
        if (id != null) {
            flow { emit(repository.getChamaById(id)) }
        } else {
            flowOf<Chama?>(null)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val members = _selectedChamaId.flatMapLatest { id ->
        if (id != null) repository.getMembersByChama(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val contributions = _selectedChamaId.flatMapLatest { id ->
        if (id != null) repository.getContributionsByChama(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val memberCount = _selectedChamaId.flatMapLatest { id ->
        if (id != null) repository.getMemberCountByChama(id) else flowOf(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val totalPaid = _selectedChamaId.flatMapLatest { id ->
        if (id != null) repository.getTotalPaidByChama(id).map { it ?: 0.0 } else flowOf(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val totalUnpaid = _selectedChamaId.flatMapLatest { id ->
        if (id != null) repository.getTotalUnpaidByChama(id).map { it ?: 0.0 } else flowOf(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val _myChamas = MutableStateFlow<List<Chama>>(emptyList())
    val myChamas: StateFlow<List<Chama>> = _myChamas

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState

    fun selectChama(chamaId: Int) {
        _selectedChamaId.value = chamaId
    }

    private var myChamasJob: kotlinx.coroutines.Job? = null
    fun fetchMyChamas(userId: Int) {
        myChamasJob?.cancel()
        myChamasJob = viewModelScope.launch {
            repository.getChamasByAdmin(userId).combine(repository.getChamasForMember(userId)) { admin, member ->
                (admin + member).distinctBy { it.id }
            }.collect {
                _myChamas.value = it
            }
        }
    }

    fun registerChama(name: String, description: String, adminId: Int) {
        viewModelScope.launch {
            val chama = Chama(name = name, description = description, adminId = adminId)
            val newId = repository.insertChama(chama).toInt()
            _selectedChamaId.value = newId
            fetchMyChamas(adminId)
        }
    }

    fun addMember(
        userId: Int,
        name: String,
        contributionAmount: Double
    ) {
        val chamaId = _selectedChamaId.value ?: return

        viewModelScope.launch {
            val member = Member(
                chamaId = chamaId,
                userId = userId,
                name = name,
                contribution = contributionAmount
            )

            val memberId = repository.insertMember(member)

            repository.insertContribution(
                Contribution(
                    chamaId = chamaId,
                    memberId = memberId.toInt(),
                    memberName = name,
                    amount = contributionAmount,
                    paid = false
                )
            )
        }
    }

    fun initiatePayment(contribution: Contribution, phoneNumber: String) {
        viewModelScope.launch {
            _paymentState.value = PaymentState.Processing
            
            val result = mpesaRepository.initiatePayment(phoneNumber, contribution.amount.toInt(), contribution.memberId.toString())
            
            if (result.isSuccess) {
                delay(2000)
                val transactionId = "CHM" + UUID.randomUUID().toString().take(8).uppercase()
                val updatedContribution = contribution.copy(
                    paid = true,
                    phoneNumber = phoneNumber,
                    transactionId = transactionId
                )
                repository.updateContribution(updatedContribution)
                _paymentState.value = PaymentState.Success(transactionId)
            } else {
                _paymentState.value = PaymentState.Error(result.exceptionOrNull()?.message ?: "Payment Failed")
            }
            
            delay(3000)
            _paymentState.value = PaymentState.Idle
        }
    }

    fun seedData(adminId: Int) {
        viewModelScope.launch {
            val existing = _myChamas.value
            if (existing.isEmpty()) {
                val chamaId = repository.insertChama(Chama(name = "Family Chama", description = "For family savings", adminId = adminId)).toInt()
                _selectedChamaId.value = chamaId
                
                val id1 = repository.insertMember(Member(chamaId = chamaId, userId = adminId, name = "John Doe", contribution = 1000.0))
                val id2 = repository.insertMember(Member(chamaId = chamaId, userId = 0, name = "Jane Smith", contribution = 1500.0))
                
                repository.insertContribution(Contribution(chamaId = chamaId, memberId = id1.toInt(), memberName = "John Doe", amount = 1000.0, paid = false))
                repository.insertContribution(Contribution(chamaId = chamaId, memberId = id2.toInt(), memberName = "Jane Smith", amount = 1500.0, paid = true, transactionId = "TX12345", phoneNumber = "0712345678"))
                
                fetchMyChamas(adminId)
            }
        }
    }
}

sealed class PaymentState {
    object Idle : PaymentState()
    object Loading : PaymentState()
    object Processing : PaymentState()
    data class Success(val transactionId: String) : PaymentState()
    data class Error(val message: String) : PaymentState()
}

class ChamaViewModelFactory(private val repository: ChamaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChamaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChamaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

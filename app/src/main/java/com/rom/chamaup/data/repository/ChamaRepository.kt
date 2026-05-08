package com.rom.chamaup.data.repository

import com.rom.chamaup.data.local.dao.*
import com.rom.chamaup.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class ChamaRepository(
    private val userDao: UserDao,
    private val memberDao: MemberDao,
    private val contributionDao: ContributionDao,
    private val loanDao: LoanDao,
    private val chamaDao: ChamaDao
) {
    // Chama operations
    suspend fun insertChama(chama: Chama) = chamaDao.insertChama(chama)
    fun getAllChamas(): Flow<List<Chama>> = chamaDao.getAllChamas()
    fun getChamasByAdmin(adminId: Int): Flow<List<Chama>> = chamaDao.getChamasByAdmin(adminId)
    suspend fun getChamaById(chamaId: Int): Chama? = chamaDao.getChamaById(chamaId)

    // User operations
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    suspend fun getUserByUsername(username: String) = userDao.getUserByUsername(username)
    suspend fun getUserByEmail(email: String) = userDao.getUserByEmail(email)
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    // Member operations
    suspend fun insertMember(member: Member) = memberDao.insertMember(member)
    fun getMembersByChama(chamaId: Int): Flow<List<Member>> = memberDao.getMembersByChama(chamaId)
    fun getMemberCountByChama(chamaId: Int): Flow<Int> = memberDao.getMemberCountByChama(chamaId)

    // Contribution operations
    suspend fun insertContribution(contribution: Contribution) = contributionDao.insertContribution(contribution)
    suspend fun updateContribution(contribution: Contribution) = contributionDao.updateContribution(contribution)
    fun getContributionsByChama(chamaId: Int): Flow<List<Contribution>> = contributionDao.getContributionsByChama(chamaId)
    fun getTotalPaidByChama(chamaId: Int): Flow<Double?> = contributionDao.getTotalPaidByChama(chamaId)
    fun getTotalUnpaidByChama(chamaId: Int): Flow<Double?> = contributionDao.getTotalUnpaidByChama(chamaId)
    fun getChamasForMember(userId: Int): Flow<List<Chama>> {
        return chamaDao.getChamasForMember(userId)
    }

    // Loan operations
    suspend fun insertLoan(loan: Loan) = loanDao.insertLoan(loan)
    suspend fun updateLoan(loan: Loan) = loanDao.updateLoan(loan)
    fun getLoansByChama(chamaId: Int): Flow<List<Loan>> = loanDao.getLoansByChama(chamaId)
}

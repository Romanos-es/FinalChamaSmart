package com.rom.chamaup.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rom.chamaup.data.local.dao.*
import com.rom.chamaup.data.local.entity.*

@Database(
    entities = [User::class, Member::class, Contribution::class, Loan::class, Chama::class],
    version = 4,
    exportSchema = false
)
abstract class ChamaDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun memberDao(): MemberDao
    abstract fun contributionDao(): ContributionDao
    abstract fun loanDao(): LoanDao
    abstract fun chamaDao(): ChamaDao

    companion object {
        @Volatile
        private var INSTANCE: ChamaDatabase? = null

        fun getDatabase(context: Context): ChamaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChamaDatabase::class.java,
                    "chama_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

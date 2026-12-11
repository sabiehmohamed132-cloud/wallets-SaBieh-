package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.DebtEntity
import com.example.data.model.MoneyTxEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.WorkRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM work_records ORDER BY date DESC, id DESC")
    fun observeWorkRecords(): Flow<List<WorkRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkRecord(record: WorkRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkRecords(records: List<WorkRecordEntity>)

    @Query("DELETE FROM work_records WHERE id = :id")
    suspend fun deleteWorkRecord(id: String)

    @Query("DELETE FROM work_records")
    suspend fun clearWorkRecords()

    @Query("SELECT * FROM money_transactions ORDER BY date DESC, id DESC")
    fun observeTransactions(): Flow<List<MoneyTxEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: MoneyTxEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<MoneyTxEntity>)

    @Query("DELETE FROM money_transactions WHERE id = :id")
    suspend fun deleteTransaction(id: String)

    @Query("DELETE FROM money_transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM reminders ORDER BY dayOfMonth ASC, name ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: String)

    @Query("DELETE FROM reminders")
    suspend fun clearReminders()

    @Query("SELECT * FROM debts ORDER BY id DESC")
    fun observeDebts(): Flow<List<DebtEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDebt(debt: DebtEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebts(debts: List<DebtEntity>)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebt(id: String)

    @Query("DELETE FROM debts")
    suspend fun clearDebts()

    @Query("SELECT * FROM notes ORDER BY pin DESC, ts DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()
}

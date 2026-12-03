package app.xent.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountCents: Long,
    val note: String,
    val epochDay: Long,
    val createdAt: Long
)

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY epochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<Expense>>

    @Insert
    suspend fun insert(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("DELETE FROM expenses")
    suspend fun clear()
}

@Database(entities = [Expense::class], version = 1, exportSchema = false)
abstract class XentDb : RoomDatabase() {
    abstract fun expenses(): ExpenseDao

    companion object {
        @Volatile
        private var instance: XentDb? = null

        fun get(context: Context): XentDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, XentDb::class.java, "xent.db"
            ).build().also { instance = it }
        }
    }
}

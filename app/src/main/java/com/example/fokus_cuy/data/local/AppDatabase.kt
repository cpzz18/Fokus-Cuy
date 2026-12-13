package com.example.fokus_cuy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fokus_cuy.data.local.dao.DistractionNoteDao
import com.example.fokus_cuy.data.local.dao.FocusSessionDao
import com.example.fokus_cuy.data.local.dao.SubtaskDao
import com.example.fokus_cuy.data.local.dao.TaskDao
import com.example.fokus_cuy.data.local.dao.UserDao
import com.example.fokus_cuy.data.local.entity.DistractionNoteEntity
import com.example.fokus_cuy.data.local.entity.FocusSessionEntity
import com.example.fokus_cuy.data.local.entity.SubtaskEntity
import com.example.fokus_cuy.data.local.entity.TaskEntity
import com.example.fokus_cuy.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        TaskEntity::class,
        SubtaskEntity::class,
        FocusSessionEntity::class,
        DistractionNoteEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun distractionNoteDao(): DistractionNoteDao
    abstract fun userDao(): UserDao

    companion object {
        private const val DATABASE_NAME = "fokus_cuy.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_users_deleted_at_last_login_at_created_at` " +
                        "ON `users` (`deleted_at`, `last_login_at`, `created_at`)"
                )
                db.execSQL("DROP INDEX IF EXISTS `index_tasks_user_id_scheduled_date_is_completed`")
                db.execSQL("DROP INDEX IF EXISTS `index_tasks_user_id_quadrant_is_completed`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tasks_user_id_deleted_at_created_at` " +
                        "ON `tasks` (`user_id`, `deleted_at`, `created_at`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tasks_user_id_scheduled_date_deleted_at_created_at` " +
                        "ON `tasks` (`user_id`, `scheduled_date`, `deleted_at`, `created_at`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tasks_user_id_quadrant_deleted_at_created_at` " +
                        "ON `tasks` (`user_id`, `quadrant`, `deleted_at`, `created_at`)"
                )
                db.execSQL("DROP INDEX IF EXISTS `index_subtasks_task_id_order_index`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_subtasks_task_id_deleted_at_order_index` " +
                        "ON `subtasks` (`task_id`, `deleted_at`, `order_index`)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .addMigrations(MIGRATION_2_3)
                    // Hanya destruktif jika migrasi dari v1 (scaffold lama).
                    // Versi 2+ wajib menyediakan Migration eksplisit agar data pengguna aman.
                    .fallbackToDestructiveMigrationFrom(dropAllTables = true, 1)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

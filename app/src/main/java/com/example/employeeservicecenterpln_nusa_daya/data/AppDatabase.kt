package com.example.employeeservicecenterpln_nusa_daya.data.local

import android.content.Context
import androidx.room.TypeConverters
import com.example.employeeservicecenterpln_nusa_daya.data.local.util.Converters
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.employeeservicecenterpln_nusa_daya.data.Technician
import com.example.employeeservicecenterpln_nusa_daya.data.TechnicianDao
import com.example.employeeservicecenterpln_nusa_daya.data.Ticket
import com.example.employeeservicecenterpln_nusa_daya.data.TicketDao
import com.example.employeeservicecenterpln_nusa_daya.data.User
import com.example.employeeservicecenterpln_nusa_daya.data.UserDao


@Database(
    entities = [User::class, Ticket::class, Technician::class],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun ticketDao(): TicketDao
    abstract fun technicianDao(): TechnicianDao

    companion object {

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "employee_service_center_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "employee_service_center.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }

        // Example migrations (sesuaikan dengan perubahan schema lama kamu)

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tickets ADD COLUMN assignedTechnicianId INTEGER")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tickets ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_tickets_status ON tickets(status)")
            }
        }

        // 🔥 FIX CRITICAL BUG
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Jika hanya penyesuaian kecil tanpa perubahan tabel
                // Tetap wajib ada agar tidak crash
            }
        }
    }
}
package com.marcadorbaralho.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.marcadorbaralho.app.data.local.dao.AuditLogDao
import com.marcadorbaralho.app.data.local.dao.GamePresetDao
import com.marcadorbaralho.app.data.local.dao.GameTemplateDao
import com.marcadorbaralho.app.data.local.dao.MatchDao
import com.marcadorbaralho.app.data.local.dao.PlayerProfileDao
import com.marcadorbaralho.app.data.local.entity.GamePresetEntity
import com.marcadorbaralho.app.data.local.entity.GameTemplateEntity
import com.marcadorbaralho.app.data.local.entity.MatchEntity
import com.marcadorbaralho.app.data.local.entity.ParticipantEntity
import com.marcadorbaralho.app.data.local.entity.PlayerProfileEntity
import com.marcadorbaralho.app.data.local.entity.ScoreAuditLogEntity
import com.marcadorbaralho.app.data.local.seed.DefaultGamesCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        GameTemplateEntity::class,
        MatchEntity::class,
        ParticipantEntity::class,
        ScoreAuditLogEntity::class,
        PlayerProfileEntity::class,
        GamePresetEntity::class
    ],
    version = 7,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameTemplateDao(): GameTemplateDao
    abstract fun matchDao(): MatchDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun gamePresetDao(): GamePresetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            lateinit var db: AppDatabase
            db = Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "marcador_baralho.db"
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(object : Callback() {
                    override fun onCreate(supportDb: SupportSQLiteDatabase) {
                        super.onCreate(supportDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            db.gameTemplateDao().insertAll(DefaultGamesCatalog.getAll())
                            db.playerProfileDao().insert(
                                PlayerProfileEntity(name = "EU", isSelf = true)
                            )
                        }
                    }
                })
                .build()
            return db
        }
    }
}

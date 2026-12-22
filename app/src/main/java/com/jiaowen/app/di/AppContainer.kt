package com.jiaowen.app.di

import android.content.Context
import androidx.room.Room
import com.jiaowen.app.BuildConfig
import com.jiaowen.app.audio.SoundEffects
import com.jiaowen.app.data.db.HistoryDatabase
import com.jiaowen.app.data.db.HistoryRepository
import com.jiaowen.app.data.settings.SettingsRepository
import com.jiaowen.app.data.settings.jiaoWenSettingsDataStore
import com.jiaowen.app.data.update.ApkInstaller
import com.jiaowen.app.data.update.ApkVerifier
import com.jiaowen.app.data.update.AppUpdater
import com.jiaowen.app.data.update.GitHubReleaseClient
import com.jiaowen.app.sensor.ShakeSensorController

/** 手写依赖容器：不引入任何 DI 框架，所有依赖在应用级单例中显式组装。 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: HistoryDatabase = Room.databaseBuilder(
        appContext,
        HistoryDatabase::class.java,
        HistoryDatabase.NAME,
    )
        .addMigrations(*HistoryDatabase.ALL_MIGRATIONS)
        .build()

    val historyRepository: HistoryRepository = HistoryRepository(database.historyDao())

    val settingsRepository: SettingsRepository = SettingsRepository(appContext.jiaoWenSettingsDataStore)

    val soundEffects: SoundEffects = SoundEffects(appContext)

    val appUpdater: AppUpdater = AppUpdater(
        context = appContext,
        client = GitHubReleaseClient(
            apiBase = BuildConfig.UPDATE_API_BASE,
            owner = BuildConfig.UPDATE_REPO_OWNER,
            repo = BuildConfig.UPDATE_REPO_NAME,
        ),
        verifier = ApkVerifier(appContext),
        installer = ApkInstaller(appContext),
    )

    fun createSensorController(
        onShake: () -> Unit,
        onMotionLevel: (Float) -> Unit,
    ): ShakeSensorController = ShakeSensorController(appContext, onShake, onMotionLevel)
}

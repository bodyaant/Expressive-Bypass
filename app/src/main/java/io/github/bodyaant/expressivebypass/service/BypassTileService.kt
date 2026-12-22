package io.github.bodyaant.expressivebypass.service

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.data.repository.SettingsRepository
import io.github.bodyaant.expressivebypass.data.repository.VipRepository

class BypassTileService : TileService() {

    enum class TileAddOutcome {
        ADDED,
        ALREADY_ADDED,
        CANCELLED,
        IN_PROGRESS,
        ERROR,
    }

    override fun onTileAdded() {
        super.onTileAdded()
        SettingsRepository(this).isQsTileAdded = true
        updateTileState()
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        SettingsRepository(this).isQsTileAdded = false
    }

    override fun onStartListening() {
        super.onStartListening()
        val settings = SettingsRepository(this)
        if (!settings.isQsTileAdded) {
            settings.isQsTileAdded = true
        }
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val settings = SettingsRepository(this)
        val newState = !settings.isBypassEnabled
        settings.isBypassEnabled = newState

        if (newState) {
            try {
                BypassForegroundService.start(this)
            } catch (e: Exception) {
                Log.e(TAG, "Error starting service from tile", e)
            }
        } else {
            try {
                BypassForegroundService.stop(this)
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping service from tile", e)
            }
        }

        updateTileState()
    }

    private fun updateTileState() {
        val tile = qsTile ?: return
        val settings = SettingsRepository(this)
        val isEnabled = settings.isBypassEnabled
        val vipCount = VipRepository(this).getVipContacts().size

        tile.state = if (isEnabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.icon = Icon.createWithResource(this, R.drawable.ic_qs_bypass)
        tile.label = getString(R.string.app_name)
        tile.subtitle = if (isEnabled) getString(R.string.tile_subtitle_active, vipCount) else getString(R.string.tile_subtitle_inactive)
        tile.updateTile()
    }

    companion object {
        private const val TAG = "BypassTileService"

        fun requestTileUpdate(context: Context) {
            try {
                requestListeningState(
                    context,
                    ComponentName(context, BypassTileService::class.java)
                )
            } catch (e: Exception) {
                Log.w(TAG, "Failed requesting tile state update", e)
            }
        }

        fun requestAddTile(context: Context, onResult: (TileAddOutcome) -> Unit) {
            val statusBarManager = context.getSystemService(StatusBarManager::class.java)
            if (statusBarManager == null) {
                onResult(TileAddOutcome.ERROR)
                return
            }
            try {
                statusBarManager.requestAddTileService(
                    ComponentName(context, BypassTileService::class.java),
                    context.getString(R.string.app_name),
                    Icon.createWithResource(context, R.drawable.ic_qs_bypass),
                    context.mainExecutor,
                ) { resultCode ->
                    onResult(mapTileAddResult(resultCode))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed requesting Quick Settings tile addition", e)
                onResult(TileAddOutcome.ERROR)
            }
        }

        internal fun mapTileAddResult(resultCode: Int): TileAddOutcome = when (resultCode) {
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> TileAddOutcome.ADDED
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> TileAddOutcome.ALREADY_ADDED
            StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED -> TileAddOutcome.CANCELLED
            StatusBarManager.TILE_ADD_REQUEST_ERROR_REQUEST_IN_PROGRESS -> TileAddOutcome.IN_PROGRESS
            else -> TileAddOutcome.ERROR
        }
    }
}

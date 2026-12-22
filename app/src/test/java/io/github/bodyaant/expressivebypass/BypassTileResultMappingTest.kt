package io.github.bodyaant.expressivebypass

import android.app.StatusBarManager
import io.github.bodyaant.expressivebypass.service.BypassTileService
import io.github.bodyaant.expressivebypass.service.BypassTileService.TileAddOutcome
import org.junit.Assert.assertEquals
import org.junit.Test

class BypassTileResultMappingTest {

    @Test
    fun mapsTileAddedResult() {
        assertEquals(
            TileAddOutcome.ADDED,
            BypassTileService.mapTileAddResult(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED),
        )
    }

    @Test
    fun mapsTileAlreadyAddedResult() {
        assertEquals(
            TileAddOutcome.ALREADY_ADDED,
            BypassTileService.mapTileAddResult(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED),
        )
    }

    @Test
    fun mapsTileNotAddedResultToCancelled() {
        assertEquals(
            TileAddOutcome.CANCELLED,
            BypassTileService.mapTileAddResult(StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED),
        )
    }

    @Test
    fun mapsRequestInProgressError() {
        assertEquals(
            TileAddOutcome.IN_PROGRESS,
            BypassTileService.mapTileAddResult(StatusBarManager.TILE_ADD_REQUEST_ERROR_REQUEST_IN_PROGRESS),
        )
    }

    @Test
    fun mapsOtherErrorsToError() {
        assertEquals(
            TileAddOutcome.ERROR,
            BypassTileService.mapTileAddResult(StatusBarManager.TILE_ADD_REQUEST_ERROR_NO_STATUS_BAR_SERVICE),
        )
        assertEquals(
            TileAddOutcome.ERROR,
            BypassTileService.mapTileAddResult(StatusBarManager.TILE_ADD_REQUEST_ERROR_APP_NOT_IN_FOREGROUND),
        )
    }
}

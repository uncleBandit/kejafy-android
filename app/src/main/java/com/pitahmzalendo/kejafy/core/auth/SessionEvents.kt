package com.pitahmzalendo.kejafy.core.auth

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

/** App-wide signals about the sign-in session. */
object SessionEvents {
    /** The server stopped recognising a session we thought was valid. */
    val expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
}

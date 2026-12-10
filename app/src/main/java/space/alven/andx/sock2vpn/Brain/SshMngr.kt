package space.alven.andx.sock2vpn.Brain

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import net.schmizz.sshj.connection.channel.direct.DirectConnection
import space.alven.andx.sock2vpn.Entity.SshLnkConf
import space.alven.andx.sock2vpn.Util.LnkState

/** Compatibility facade. New code should compose SshSession and SocksListener directly. */
class SshMngr(private val conf: SshLnkConf) {
    private val state = MutableStateFlow(LnkState.STOPPED)
    private var session: SshSession? = null
    private var job: Job? = null

    fun start(scope: CoroutineScope): SshMngr {
        if (job?.isActive == true) return this
        job = scope.launch(Dispatchers.IO) {
            try {
                state.value = LnkState.CONNECTING
                val current = SshSession(conf)
                session = current
                current.connect()
                state.value = LnkState.CONNECTED
            } catch (_: Throwable) {
                state.value = LnkState.ERROR
            }
        }
        return this
    }

    suspend fun awaitConnected(timeoutMs: Long = 30_000L) {
        withTimeout(timeoutMs) { state.first { it == LnkState.CONNECTED } }
    }

    fun openDirectConnection(host: String, port: Int): DirectConnection =
        requireNotNull(session).openDirectConnection(host, port)

    fun stop(): SshMngr {
        job?.cancel()
        session?.close()
        session = null
        state.value = LnkState.STOPPED
        return this
    }
}

package space.alven.andx.sock2vpn.Brain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import space.alven.andx.sock2vpn.Entity.SshLnkConf
import space.alven.andx.sock2vpn.Service.SshVpnService
import space.alven.andx.sock2vpn.Util.LnkState

/** Owns lifecycle order; protocol components do not start one another. */
class TunnelCoordinator(
    private val vpnService: SshVpnService,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(LnkState.STOPPED)
    val state: StateFlow<LnkState> = _state.asStateFlow()

    private var tunnelJob: Job? = null
    private var session: SshSession? = null
    private var socks: SocksListener? = null
    private var forward: VpnForward? = null

    @Synchronized
    fun start(conf: SshLnkConf) {
        if (tunnelJob?.isActive == true) return

        tunnelJob = scope.launch(Dispatchers.IO) {
            val ssh = SshSession(conf)
            val localSocks = SocksListener(conf.localPort)
            val tunForward = VpnForward()
            session = ssh
            socks = localSocks
            forward = tunForward

            try {
                _state.value = LnkState.CONNECTING
                ssh.connect()
                _state.value = LnkState.CONNECTED

                localSocks.bind()
                _state.value = LnkState.VPN_STARTING
                coroutineScope {
                    val socksJob = launch(Dispatchers.IO) {
                        localSocks.run(this@coroutineScope, ssh)
                    }
                    val tunJob = launch(Dispatchers.IO) {
                        tunForward.start(
                            vpnService = vpnService,
                            socksHost = "127.0.0.1",
                            socksPort = localSocks.port
                        )
                    }
                    _state.value = LnkState.RUNNING
                    tunJob.join()
                    localSocks.stop()
                    socksJob.cancel()
                    joinAll(socksJob)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                _state.value = LnkState.ERROR
            } finally {
                withContext(NonCancellable) {
                    localSocks.stop()
                    runCatching { tunForward.stop() }
                    ssh.close()
                }
                if (session === ssh) session = null
                if (socks === localSocks) socks = null
                if (forward === tunForward) forward = null
                if (_state.value != LnkState.ERROR) _state.value = LnkState.STOPPED
            }
        }
    }

    fun stop() {
        _state.value = LnkState.STOPPING
        tunnelJob?.cancel()
        socks?.stop()
        session?.close()
        scope.launch(Dispatchers.IO) { runCatching { forward?.stop() } }
    }

    suspend fun stopAndJoin() {
        _state.value = LnkState.STOPPING
        tunnelJob?.cancel()
        socks?.stop()
        session?.close()
        runCatching { forward?.stop() }
        tunnelJob?.join()
        tunnelJob = null
        _state.value = LnkState.STOPPED
    }
}

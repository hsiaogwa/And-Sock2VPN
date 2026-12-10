package space.alven.andx.sock2vpn.Brain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.schmizz.sshj.SSHClient
import net.schmizz.sshj.connection.channel.direct.DirectConnection
import space.alven.andx.sock2vpn.Entity.SshLnkConf

class SshSession(private val conf: SshLnkConf) {
    private val client = SSHClient()

    suspend fun connect() = withContext(Dispatchers.IO) {
        if (conf.hostKeyFingerprint.isNullOrBlank()) {
            client.loadKnownHosts()
        } else {
            client.addHostKeyVerifier(conf.hostKeyFingerprint)
        }
        client.connect(conf.host, conf.port)
        if (conf.privateKey != null) {
            val keys = if (conf.privateKeyPassphrase.isNullOrEmpty()) {
                client.loadKeys(conf.privateKey.absolutePath)
            } else {
                client.loadKeys(
                    conf.privateKey.absolutePath,
                    conf.privateKeyPassphrase
                )
            }
            client.authPublickey(conf.user, keys)
        } else {
            require(!conf.password.isNullOrEmpty()) { "SSH password or private key is required" }
            client.authPassword(conf.user, conf.password)
        }
    }

    fun openDirectConnection(host: String, port: Int): DirectConnection {
        check(client.isConnected && client.isAuthenticated) { "SSH session is not ready" }
        return client.newDirectConnection(host, port)
    }

    fun close() {
        runCatching { client.disconnect() }
        runCatching { client.close() }
    }
}

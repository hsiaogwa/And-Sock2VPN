package space.alven.andx.sock2vpn.Brain

import java.io.EOFException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.schmizz.sshj.connection.channel.direct.DirectConnection

class SocksListener(private val requestedPort: Int) {
    private var server: ServerSocket? = null
    private var acceptJob: Job? = null

    val port: Int
        get() = server?.localPort ?: error("SOCKS listener is not bound")

    fun bind() {
        check(server == null) { "SOCKS listener is already bound" }
        server = ServerSocket(requestedPort).apply { reuseAddress = true }
    }

    suspend fun run(scope: CoroutineScope, session: SshSession) = coroutineScope {
        val socketServer = server ?: error("Call bind before run")
        acceptJob = launch(Dispatchers.IO) {
            while (isActive) {
                val socket = try {
                    socketServer.accept()
                } catch (_: Exception) {
                    break
                }
                launch(Dispatchers.IO) { handle(socket, session) }
            }
        }
        acceptJob?.join()
    }

    fun stop() {
        runCatching { server?.close() }
        server = null
        acceptJob?.cancel()
        acceptJob = null
    }

    private suspend fun handle(socket: Socket, session: SshSession) = withContext(Dispatchers.IO) {
        socket.use { client ->
            val input = client.getInputStream()
            val output = client.getOutputStream()
            if (input.read() != 5) return@withContext
            val methodCount = input.readExactByte()
            repeat(methodCount) { input.readExactByte() }
            output.write(byteArrayOf(5, 0))
            output.flush()

            if (input.read() != 5 || input.read() != 1) {
                reply(output, 7)
                return@withContext
            }
            input.readExactByte()
            val targetHost = when (val addressType = input.readExactByte()) {
                1 -> InetAddress.getByAddress(input.readBytes(4)).hostAddress
                3 -> input.readBytes(input.readExactByte()).toString(Charsets.UTF_8)
                4 -> InetAddress.getByAddress(input.readBytes(16)).hostAddress
                else -> {
                    reply(output, 8)
                    return@withContext
                }
            }
            val targetPort = (input.readExactByte() shl 8) or input.readExactByte()
            val channel = try {
                session.openDirectConnection(targetHost, targetPort)
            } catch (_: Exception) {
                reply(output, 5)
                return@withContext
            }
            channel.use { direct ->
                reply(output, 0)
                output.flush()
                bridge(client, direct)
            }
        }
    }

    private suspend fun bridge(client: Socket, direct: DirectConnection) = coroutineScope {
        val fromClient = launch(Dispatchers.IO) {
            client.getInputStream().copyTo(direct.outputStream)
        }
        val fromServer = launch(Dispatchers.IO) {
            direct.inputStream.copyTo(client.getOutputStream())
        }
        joinAll(fromClient, fromServer)
    }

    private fun reply(output: java.io.OutputStream, code: Int) {
        output.write(byteArrayOf(5, code.toByte(), 0, 1, 0, 0, 0, 0, 0, 0))
    }

    private fun java.io.InputStream.readExactByte(): Int {
        val value = read()
        if (value < 0) throw EOFException()
        return value
    }

    private fun java.io.InputStream.readBytes(count: Int): ByteArray {
        val bytes = ByteArray(count)
        var offset = 0
        while (offset < count) {
            val read = read(bytes, offset, count - offset)
            if (read < 0) throw EOFException()
            offset += read
        }
        return bytes
    }
}

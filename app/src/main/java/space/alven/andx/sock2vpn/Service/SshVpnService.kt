package space.alven.andx.sock2vpn.Service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

import space.alven.andx.sock2vpn.Brain.TunnelCoordinator
import space.alven.andx.sock2vpn.Entity.SshLnkConf

class SshVpnService : VpnService() {
    companion object {
        const val ACTION_STOP = "space.alven.andx.sock2vpn.action.STOP"
        private const val CHANNEL_ID = "ssh_vpn"
        private const val NOTIFICATION_ID = 1001
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var coordinator: TunnelCoordinator
    private val binder = LocalBinder()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        coordinator = TunnelCoordinator(this, serviceScope)
    }

    fun startTunnel(conf: SshLnkConf) {
        startForeground(NOTIFICATION_ID, buildNotification("Connecting"))
        coordinator.start(conf)
    }

    fun stopTunnel() {
        coordinator.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    fun tunnelState() = coordinator.state

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopTunnel()
            stopSelfResult(startId)
            return START_NOT_STICKY
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        runBlocking {
            withContext(NonCancellable + Dispatchers.IO) {
                if (::coordinator.isInitialized) coordinator.stopAndJoin()
            }
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder = binder

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SSH VPN",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "SSH VPN tunnel status"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(status: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("Sock2Vpn")
            .setContentText(status)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

    inner class LocalBinder : android.os.Binder() {
        fun getService(): SshVpnService = this@SshVpnService
    }
}

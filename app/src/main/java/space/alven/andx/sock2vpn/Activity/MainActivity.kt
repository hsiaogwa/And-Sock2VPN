package space.alven.andx.sock2vpn.Activity

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar

import space.alven.andx.sock2vpn.R
import space.alven.andx.sock2vpn.Adapter.MainAdapter
import space.alven.andx.sock2vpn.Entity.LnkConf
import space.alven.andx.sock2vpn.Entity.SshLnkConf
import space.alven.andx.sock2vpn.Service.SshVpnService
import space.alven.andx.sock2vpn.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    // TODO SshLink 解耦合，適配 SockLink
    private lateinit var binding: ActivityMainBinding;

    private lateinit var currentConf: LnkConf;

    private var vs: SshVpnService? = null;
    private var isBound: Boolean = false;

    //
    private val serviceConnection =
        object : android.content.ServiceConnection {

            override fun onServiceConnected(
                name: android.content.ComponentName,
                service: android.os.IBinder
            ) {
                val binder = service as SshVpnService.LocalBinder
                vs = binder.getService()
                isBound = true
                pendingLink?.let {
                    vs?.startTunnel(it)
                    pendingLink = null
                }
            }

            override fun onServiceDisconnected(
                name: android.content.ComponentName
            ) {
                vs = null
                isBound = false
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(layoutInflater);
        setContentView(binding.root);
        setSupportActionBar(binding.toolbar);

        // bind view pager adapter
        binding.mainContainer.adapter = MainAdapter();
        binding.mainContainer.setCurrentItem(1, false);

        // bind floating button event
        binding.fab.setOnClickListener { view ->
            val conf = if (::currentConf.isInitialized) {
                currentConf as? SshLnkConf
            } else {
                null
            }
            if (conf != null) {
                requestVpnPermission(conf)
            } else {
                Snackbar.make(view, "No Configuration selected", Snackbar.LENGTH_LONG).show()
            }
        }

    }

    override fun onStart() {
        super.onStart();

        val intent = android.content.Intent(
            this,
            SshVpnService::class.java
        )

        bindService(
            intent,
            serviceConnection,
            BIND_AUTO_CREATE
        )
    }

    override fun onStop() {
        if (this.isBound) {
            unbindService(serviceConnection)
            this.isBound = false
        }

        this.vs = null;
        super.onStop()
    }



    private val vpnPermissionLauncher =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts
                .StartActivityForResult()
        ) {
            if (it.resultCode == RESULT_OK) {
                startPreparedTunnel()
            }
        }
    private var pendingLink: SshLnkConf? = null

    fun requestVpnPermission(conf: SshLnkConf) {
        pendingLink = conf

        val permissionIntent = VpnService.prepare(this)
        if (permissionIntent != null) {
            vpnPermissionLauncher.launch(permissionIntent)
        } else {
            startPreparedTunnel()
        }
    }

    private fun startPreparedTunnel() {
        val link = pendingLink ?: return
        if (vs != null) {
            vs?.startTunnel(link)
            pendingLink = null
            return
        }

        val intent = Intent(this, SshVpnService::class.java)
        ContextCompat.startForegroundService(this, intent)
        if (!isBound) {
            bindService(intent, serviceConnection, BIND_AUTO_CREATE)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu);
        return true;
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true;
            else -> super.onOptionsItemSelected(item);
        }
    }
}

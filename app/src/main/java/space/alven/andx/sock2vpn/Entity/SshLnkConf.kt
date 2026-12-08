package space.alven.andx.sock2vpn.Entity

import android.net.InetAddresses
import android.net.Uri
import java.io.File

/**
 * SshLnkConf
 * @param host Unsigned int, input: `a: Int; SshLnkConf(...a.toUInt()...)`
 */
class SshLnkConf(

    id: Int?, name: String?, trust: Boolean?,

    var host: UInt,

    var port: Int,

    var user: String,

    var pwd: String,

    var localPort: Int,

    var privateKey: File?,

    var privateKeyPassphrase: File?,

    ): LnkConf(id, name, trust) {};

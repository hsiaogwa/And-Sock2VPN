package space.alven.andx.sock2vpn.Entity

import android.net.InetAddresses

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

): LnkConf(id, name, trust);

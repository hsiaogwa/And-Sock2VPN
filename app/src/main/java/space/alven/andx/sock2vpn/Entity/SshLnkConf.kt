package space.alven.andx.sock2vpn.Entity

import java.io.File

data class SshLnkConf(
    override val id: Int? = null,
    override val name: String? = null,
    override val trust: Boolean? = false,
    val host: String,
    val port: Int = 22,
    val user: String,
    val password: String? = null,
    val localPort: Int = 1080,
    val privateKey: File? = null,
    val privateKeyPassphrase: String? = null,
    val hostKeyFingerprint: String? = null
) : LnkConf(id, name, trust)

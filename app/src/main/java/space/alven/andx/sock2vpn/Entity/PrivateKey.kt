package space.alven.andx.sock2vpn.Entity

/** Domain reference. The actual key bytes stay in the user-selected document. */
data class PrivateKey(
    val id: Int? = null,
    val name: String,
    val uri: String
)

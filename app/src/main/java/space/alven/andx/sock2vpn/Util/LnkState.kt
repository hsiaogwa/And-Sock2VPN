package space.alven.andx.sock2vpn.Util

enum class LnkState {
    STOPPED,
    CONNECTING,
    AUTHENTICATING,
    CONNECTED,
    VPN_STARTING,
    RUNNING,
    STOPPING,
    RECONNECTING,
    ERROR
}

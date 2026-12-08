package space.alven.andx.sock2vpn.Entity

import android.net.Uri
import java.io.File

class PrivateKey(

    var id: Int,
    var name: String,
    var strUri: String? = null,
    var uri: Uri? = null,
    var file: File? = null,
) {
    public fun forceSync() {
        // TODO
    };
}
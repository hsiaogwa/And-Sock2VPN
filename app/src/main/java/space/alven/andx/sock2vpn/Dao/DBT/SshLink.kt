package space.alven.andx.sock2vpn.Dao.DBT

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "SshLink",
    foreignKeys = [
        ForeignKey(
            entity = Link::class,
            parentColumns = ["id"],
            childColumns = ["id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PrvKey::class,
            parentColumns = ["uri"],
            childColumns = ["privateKeyUri"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("privateKeyUri")]
)
data class SshLink(
    @PrimaryKey
    val id: Int,
    val host: String,
    val port: Int = 22,
    val user: String,
    val password: String? = null,
    val localPort: Int = 0,
    val privateKeyUri: String? = null,
    val privateKeyPassphrase: String? = null,
    val hostKeyFingerprint: String? = null
)

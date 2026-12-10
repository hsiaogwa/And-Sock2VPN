package space.alven.andx.sock2vpn.Dao.DBT

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "PrvKey",
    indices = [Index(value = ["uri"], unique = true)]
)
data class PrvKey(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val uri: String,
    val date: Int,
    val del: Boolean = false
)

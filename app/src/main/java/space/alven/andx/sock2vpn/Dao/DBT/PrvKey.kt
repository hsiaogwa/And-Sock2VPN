package space.alven.andx.sock2vpn.Dao.DBT

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(
    tableName = "PrvKey"
)
data class PrvKey(

    @PrimaryKey(autoGenerate = true)
    var id: Int,

    var name: String,

    var uri: String,

    var date: Int,

    var del: Boolean = false,
)

package space.alven.andx.sock2vpn.Entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.io.File


abstract class LnkConf(

    open val id: Int?,

    open val name: String?,

    open val trust: Boolean?,
) {
}

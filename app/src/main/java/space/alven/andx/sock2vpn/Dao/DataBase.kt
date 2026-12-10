package space.alven.andx.sock2vpn.Dao

import androidx.room3.Database
import androidx.room3.RoomDatabase
import space.alven.andx.sock2vpn.Dao.DBT.Link
import space.alven.andx.sock2vpn.Dao.DBT.PrvKey
import space.alven.andx.sock2vpn.Dao.DBT.SshLink

@Database(
    entities = [Link::class, PrvKey::class, SshLink::class],
    version = 2,
    exportSchema = true
)
abstract class Database : RoomDatabase() {
    abstract fun linkDao(): LinkDao
    abstract fun privateKeyDao(): PrivateKeyDao
}

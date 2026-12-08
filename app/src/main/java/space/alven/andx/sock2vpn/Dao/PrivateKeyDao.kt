package space.alven.andx.sock2vpn.Dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import space.alven.andx.sock2vpn.Entity.PrivateKey

@Dao
interface PrivateKeyDao {

    @Query("""
        SELECT * FROM PrvKey(id, name, uri, date)
        WHERE del = 0
    """)
    suspend fun fetch(): Flow<PrivateKey?>;
}
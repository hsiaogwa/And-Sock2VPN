package space.alven.andx.sock2vpn.Dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import space.alven.andx.sock2vpn.Dao.DBT.PrvKey

@Dao
interface PrivateKeyDao {
    @Query("SELECT * FROM PrvKey WHERE del = 0 ORDER BY name")
    fun observeAll(): Flow<List<PrvKey>>

    @Query("SELECT * FROM PrvKey WHERE id = :id AND del = 0")
    fun observeKey(id: Int): Flow<PrvKey?>
}

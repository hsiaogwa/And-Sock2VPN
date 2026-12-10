package space.alven.andx.sock2vpn.Dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import space.alven.andx.sock2vpn.Dao.DBT.Link
import space.alven.andx.sock2vpn.Dao.DBT.SshLink

@Dao
interface LinkDao {

    @Query("""
        UPDATE Link
        SET name = :name
        WHERE id = :id
    """)
    suspend fun updateName(
        id: Int,
        name: String
    );

    @Query("SELECT * FROM Link WHERE id = :id")
    fun observeLink(id: Int): Flow<Link?>;

    @Query("SELECT * FROM Link WHERE del = 0")
    fun fetch(): Flow<Link?>;

    @Query("""
        SELECT * FROM SshLink WHERE id = :id
        """)
    fun observeSsh(id: Int): Flow<SshLink?>
}
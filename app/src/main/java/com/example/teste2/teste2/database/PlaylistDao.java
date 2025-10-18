package com.example.teste2.teste2.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.model.PlaylistMusicaCrossRef;
import com.example.teste2.teste2.model.PlaylistWithSongs;

/**
 * Data Access Object (DAO) para gerenciar operações no banco de dados relacionadas a playlists.
 * ✅ VERSÃO FINAL CORRIGIDA: Todas as queries foram atualizadas para usar 'playlistId'.
 */
@Dao
public interface PlaylistDao {

    // --- MÉTODOS DE ESCRITA (INSERT, DELETE) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Playlist playlist);

    @Delete
    void delete(Playlist playlist);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertPlaylistSong(PlaylistMusicaCrossRef playlistSong);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertMultiplePlaylistSongs(List<PlaylistMusicaCrossRef> crossRefs);

    @Query("DELETE FROM playlist_musica_cross_ref WHERE playlistId = :playlistId AND musicaId = :musicaId")
    int removeSongFromPlaylist(long playlistId, long musicaId);

    @Query("DELETE FROM playlist_musica_cross_ref WHERE playlistId = :playlistId")
    int removeAllSongsFromPlaylist(long playlistId);

    // --- MÉTODOS DE LEITURA (QUERY) ---

    /**
     * Retorna todas as playlists como LiveData para observação pela UI.
     */
    @Query("SELECT * FROM playlists ORDER BY name ASC")
    LiveData<List<Playlist>> getAllPlaylists();

    /**
     * Retorna todas as playlists de forma síncrona.
     */
    @Query("SELECT * FROM playlists ORDER BY name ASC")
    List<Playlist> getAllPlaylistsSync();

    /**
     * Retorna uma playlist específica pelo seu ID.
     * ✅ CORRIGIDO: A coluna 'id' foi renomeada para 'playlistId'.
     */
    @Query("SELECT * FROM playlists WHERE playlistId = :playlistId")
    Playlist getPlaylistById(long playlistId);

    /**
     * Retorna uma lista de músicas associadas a uma playlist específica usando JOIN.
     * ✅ CORRIGIDO: A coluna 'id' na tabela 'musica' também precisa ser verificada.
     *    Assumindo que em 'Musica.java' o ID chama-se 'id'.
     */
    @Query("SELECT m.* FROM musica m " +
            "INNER JOIN playlist_musica_cross_ref pmc ON m.id = pmc.musicaId " +
            "WHERE pmc.playlistId = :playlistId " +
            "ORDER BY m.title ASC")
    LiveData<List<Musica>> getSongsForPlaylist(long playlistId);

    /**
     * Retorna uma playlist com sua lista de músicas em uma consulta atômica.
     * ✅ CORRIGIDO: A coluna 'id' foi renomeada para 'playlistId'.
     */
    @Transaction
    @Query("SELECT * FROM playlists WHERE playlistId = :playlistId")
    LiveData<PlaylistWithSongs> getPlaylistWithSongs(long playlistId);

    /**
     * Deleta uma playlist pelo seu ID.
     * ✅ CORRIGIDO: A coluna 'id' foi renomeada para 'playlistId'.
     */
    @Query("DELETE FROM playlists WHERE playlistId = :playlistId")
    int deleteById(long playlistId);
}

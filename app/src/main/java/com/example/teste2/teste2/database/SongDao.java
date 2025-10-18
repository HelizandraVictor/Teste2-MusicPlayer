
        package com.example.teste2.teste2.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import com.example.teste2.teste2.model.Musica;

/**
 * DAO (Data Access Object) para a entidade Musica.
 * Define todas as operações de banco de dados para a tabela 'Musica'.
 * ✅ VERSÃO FINAL E CORRIGIDA: Nomes de tabela padronizados e responsabilidades claras.
 */
@Dao
public interface SongDao {

    /**
     * Insere uma nova música no banco de dados.
     * Substitui se já existir (baseado no ID ou conflito).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Musica musica);

    /**
     * Insere uma lista de músicas.
     * Útil para o carregamento inicial de músicas do dispositivo.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Musica> musicas);

    /**
     * Atualiza uma música existente no banco de dados.
     */
    @Update
    void update(Musica musica);

    /**
     * Deleta uma música do banco de dados.
     */
    @Delete
    void delete(Musica musica);

    /**
     * Deleta todas as músicas da tabela.
     * Útil para forçar uma recarga completa.
     */
    @Query("DELETE FROM Musica")
    void deleteAll();

    /**
     * Busca todas as músicas da tabela 'Musica' e as retorna como um LiveData.
     */
    @Query("SELECT * FROM Musica ORDER BY title ASC")
    LiveData<List<Musica>> getAllMusicas();

    /**
     * Busca uma única música pelo seu ID.
     */
    @Query("SELECT * FROM Musica WHERE id = :id")
    Musica getMusicaById(long id);

    /**
     * Busca uma lista de músicas com base em uma lista de IDs.
     * Essencial para o repositório carregar as músicas de uma playlist.
     */
    @Query("SELECT * FROM Musica WHERE id IN (:songIds)")
    List<Musica> getMusicasByIds(List<Long> songIds);

    /**
     * Busca músicas cujo título ou nome do artista corresponda à query de pesquisa.
     */
    @Query("SELECT * FROM Musica WHERE title LIKE :query OR artist LIKE :query")
    List<Musica> searchMusicas(String query);

    /**
     * Busca o ID de uma música com base no campo 'path' (caminho do arquivo).
     * Usado para verificar se uma música já existe no banco antes de inseri-la.
     */
    @Query("SELECT id FROM Musica WHERE path = :path LIMIT 1")
    Long findMusicaIdByPath(String path);

    /**
     * Retorna a contagem total de músicas no banco de dados.
     */
    @Query("SELECT COUNT(id) FROM Musica")
    int getCount();
}
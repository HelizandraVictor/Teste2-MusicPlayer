// ✅ CORRIGIDO: Convenção de nomenclatura de pacotes do Java (letras minúsculas)
package com.example.teste2.teste2.Repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

import com.example.teste2.teste2.database.AppDatabase;
import com.example.teste2.teste2.database.PlaylistDao;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.model.PlaylistMusicaCrossRef;

/**
 * Repositório para gerenciar todas as operações de dados relacionadas a Playlists.
 * ✅ VERSÃO FINAL ATUALIZADA: Substituído o obsoleto AsyncTask pelo Executor do Room.
 * Este código é mais seguro, eficiente e evita memory leaks.
 */
public class PlaylistRepository {

    private static final String TAG = "PlaylistRepository";

    private final PlaylistDao playlistDao;
    private final LiveData<List<Playlist>> allPlaylists;
    // ✅ Executor para executar todas as operações de banco de dados em uma thread de trabalho.
    private final Executor databaseExecutor;

    public PlaylistRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        playlistDao = database.playlistDao();
        allPlaylists = playlistDao.getAllPlaylists();
        databaseExecutor = AppDatabase.databaseWriteExecutor; // Usando o executor global do AppDatabase
    }

    /**
     * Retorna um LiveData com todas as playlists.
     * A UI pode observar este dado para se atualizar automaticamente.
     */
    public LiveData<List<Playlist>> getAllPlaylists() {
        return allPlaylists;
    }

    /**
     * Retorna as músicas de uma playlist específica como LiveData.
     */
    public LiveData<List<Musica>> getSongsForPlaylist(long playlistId) {
        if (playlistId <= 0) {
            Log.e(TAG, "ID de playlist inválido solicitado: " + playlistId);
            return new MutableLiveData<>(Collections.emptyList());
        }
        return playlistDao.getSongsForPlaylist(playlistId);
    }

    /**
     * Cria uma nova playlist em uma thread de background.
     * @param name O nome da nova playlist.
     */
    public void createPlaylist(String name) {
        if (name == null || name.trim().isEmpty()) {
            Log.w(TAG, "Tentativa de criar playlist com nome inválido.");
            return;
        }
        Playlist newPlaylist = new Playlist(name.trim());

        databaseExecutor.execute(() -> {
            try {
                long id = playlistDao.insert(newPlaylist);
                Log.d(TAG, "Playlist '" + newPlaylist.getName() + "' criada com ID: " + id);
            } catch (Exception e) {
                Log.e(TAG, "Erro ao criar playlist: " + e.getMessage(), e);
            }
        });
    }

    /**
     * ✅ NOVO MÉTODO ADICIONADO
     * Deleta uma playlist passando o objeto Playlist completo.
     * @param playlist O objeto Playlist a ser excluído.
     */
    public void deletePlaylist(Playlist playlist) {
        if (playlist == null) {
            Log.w(TAG, "Tentativa de deletar um objeto playlist nulo.");
            return;
        }
        databaseExecutor.execute(() -> {
            try {
                playlistDao.delete(playlist);
                Log.d(TAG, "Playlist '" + playlist.getName() + "' (ID: " + playlist.getPlaylistId() + ") deletada.");
            } catch (Exception e) {
                Log.e(TAG, "Erro ao deletar a playlist: " + playlist.getName(), e);
            }
        });
    }

    /**
     * Deleta uma playlist pelo seu ID em uma thread de background.
     * @param playlistId O ID da playlist a ser excluída.
     */
    public void deletePlaylistById(long playlistId) {
        if (playlistId <= 0) {
            Log.w(TAG, "Tentativa de deletar playlist com ID inválido: " + playlistId);
            return;
        }

        databaseExecutor.execute(() -> {
            try {
                // Primeiro, busca a playlist para poder logar o nome antes de deletar
                Playlist playlist = playlistDao.getPlaylistById(playlistId);
                if (playlist != null) {
                    playlistDao.delete(playlist);
                    Log.d(TAG, "Playlist '" + playlist.getName() + "' (ID: " + playlistId + ") deletada.");
                } else {
                    Log.w(TAG, "Tentativa de deletar playlist por ID, mas não foi encontrada: " + playlistId);
                }
            } catch (Exception e) {
                Log.e(TAG, "Erro ao deletar playlist por ID: " + playlistId, e);
            }
        });
    }

    /**
     * Adiciona múltiplas músicas a uma playlist em uma thread de background.
     * @param playlistId O ID da playlist.
     * @param songIds Lista de IDs de músicas a serem adicionadas.
     * @return LiveData que pode ser observado para saber o resultado da operação.
     */
    public LiveData<Boolean> addSongsToPlaylist(long playlistId, List<Long> songIds) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (playlistId <= 0) {
            Log.w(TAG, "Tentativa de adicionar músicas a playlist com ID inválido: " + playlistId);
            result.postValue(false);
            return result;
        }
        if (songIds == null || songIds.isEmpty()) {
            Log.w(TAG, "Tentativa de adicionar lista de músicas nula ou vazia à playlist " + playlistId);
            result.postValue(false);
            return result;
        }

        databaseExecutor.execute(() -> {
            List<PlaylistMusicaCrossRef> crossRefs = new ArrayList<>();
            for (Long songId : songIds) {
                if (songId != null && songId > 0) {
                    crossRefs.add(new PlaylistMusicaCrossRef(playlistId, songId));
                } else {
                    Log.w(TAG, "ID de música inválido ignorado: " + songId + " para playlist " + playlistId);
                }
            }

            if (crossRefs.isEmpty()) {
                Log.w(TAG, "Nenhuma música válida para adicionar à playlist " + playlistId);
                result.postValue(false);
                return;
            }

            try {
                playlistDao.insertMultiplePlaylistSongs(crossRefs);
                Log.d(TAG, crossRefs.size() + " músicas adicionadas com sucesso à playlist " + playlistId);
                result.postValue(true);
            } catch (Exception e) {
                Log.e(TAG, "Erro ao inserir músicas na playlist " + playlistId, e);
                result.postValue(false);
            }
        });

        return result;
    }

    /**
     * Remove uma música de uma playlist em uma thread de background.
     * @param playlistId O ID da playlist.
     * @param musicaId O ID da música a ser removida.
     */
    public void removeSongFromPlaylist(long playlistId, long musicaId) {
        if (playlistId <= 0 || musicaId <= 0) {
            Log.w(TAG, "IDs inválidos para remoção. Playlist: " + playlistId + ", Música: " + musicaId);
            return;
        }

        databaseExecutor.execute(() -> {
            try {
                playlistDao.removeSongFromPlaylist(playlistId, musicaId);
                Log.d(TAG, "Música " + musicaId + " removida da playlist " + playlistId);
            } catch (Exception e) {
                Log.e(TAG, "Erro ao remover música da playlist: " + e.getMessage(), e);
            }
        });
    }
}

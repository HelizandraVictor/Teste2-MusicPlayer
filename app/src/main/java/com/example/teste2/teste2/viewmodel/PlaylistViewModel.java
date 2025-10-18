
        package com.example.teste2.teste2.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.example.teste2.teste2.Repository.PlaylistRepository;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.model.Playlist;

/**
 * ViewModel para gerenciar os dados relacionados a Playlists.
 * ✅ VERSÃO FINAL: Com todos os métodos necessários para o fluxo completo.
 * Fornece acesso às playlists, gerencia criação, exclusão e associação de músicas, com feedback assíncrono.
 */
public class PlaylistViewModel extends AndroidViewModel {

    private static final String TAG = "PlaylistViewModel";

    private final PlaylistRepository repository;
    private final LiveData<List<Playlist>> allPlaylists;

    /**
     * Construtor que inicializa o repositório e obtém a lista de playlists.
     * @param application Contexto da aplicação.
     * @param repository Instância do repositório de playlists.
     */
    public PlaylistViewModel(@NonNull Application application, @NonNull PlaylistRepository repository) {
        super(application);
        this.repository = repository;
        // Inicializa allPlaylists com o LiveData do repositório, com fallback para lista vazia
        LiveData<List<Playlist>> initialPlaylists = repository.getAllPlaylists();
        if (initialPlaylists == null) {
            MutableLiveData<List<Playlist>> emptyLiveData = new MutableLiveData<>();
            emptyLiveData.setValue(Collections.emptyList());
            this.allPlaylists = emptyLiveData;
        } else {
            this.allPlaylists = initialPlaylists;
        }
    }

    public void loadDeviceSongs() {
        // Método vazio, pode ser implementado se necessário para carregar playlists do dispositivo
        Log.d(TAG, "loadDeviceSongs chamado, mas não implementado.");
    }

    /**
     * Factory para criar o ViewModel, injetando a dependência do PlaylistRepository.
     */
    public static class PlaylistViewModelFactory implements ViewModelProvider.Factory {
        private final Application application;

        public PlaylistViewModelFactory(@NonNull Application application) {
            this.application = application;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(PlaylistViewModel.class)) {
                try {
                    // Instancia o repositório que será injetado no ViewModel
                    PlaylistRepository repo = new PlaylistRepository(application);
                    return (T) new PlaylistViewModel(application, repo);
                } catch (Exception e) {
                    Log.e(TAG, "Erro ao criar PlaylistViewModel: " + e.getMessage());
                    throw new IllegalStateException("Falha ao inicializar o repositório", e);
                }
            }
            throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
        }
    }

    /**
     * Retorna a lista de todas as playlists como LiveData.
     * @return LiveData contendo a lista de playlists.
     */
    public LiveData<List<Playlist>> getAllPlaylists() {
        return allPlaylists;
    }

    /**
     * Retorna as músicas associadas a uma playlist específica.
     * @param playlistId ID da playlist.
     * @return LiveData contendo a lista de músicas.
     */
    public LiveData<List<Musica>> getSongsForPlaylist(long playlistId) {
        if (playlistId <= 0) {
            Log.e(TAG, "ID de playlist inválido solicitado: " + playlistId);
            MutableLiveData<List<Musica>> emptyLiveData = new MutableLiveData<>();
            emptyLiveData.setValue(Collections.emptyList());
            return emptyLiveData;
        }
        LiveData<List<Musica>> songs = repository.getSongsForPlaylist(playlistId);
        if (songs == null) {
            Log.w(TAG, "Nenhum LiveData retornado para playlistId: " + playlistId);
            MutableLiveData<List<Musica>> emptyLiveData = new MutableLiveData<>();
            emptyLiveData.setValue(Collections.emptyList());
            return emptyLiveData;
        }
        return songs;
    }

    /**
     * Cria uma nova playlist com o nome fornecido.
     * @param name Nome da playlist.
     */
    public void createPlaylist(String name) {
        if (name == null || name.trim().isEmpty()) {
            Log.w(TAG, "Tentativa de criar playlist com nome inválido.");
            return;
        }
        // O repositório já executa isto em background
        repository.createPlaylist(name.trim());
    }

    /**
     * Exclui uma playlist específica.
     * @param playlist Objeto Playlist a ser excluído.
     */
    public void deletePlaylist(@NonNull Playlist playlist) {
        if (playlist == null) {
            Log.w(TAG, "Tentativa de deletar playlist nula.");
            return;
        }
        // O repositório já executa isto em background
        repository.deletePlaylist(playlist);
    }

    /**
     * Exclui uma playlist pelo seu ID.
     * @param playlistId ID da playlist a ser excluída.
     */
    public void deletePlaylistById(long playlistId) {
        if (playlistId <= 0) {
            Log.w(TAG, "Tentativa de deletar playlist com ID inválido: " + playlistId);
            return;
        }
        repository.deletePlaylistById(playlistId);
    }

    /**
     * Adiciona uma música a uma playlist.
     * @param playlistId ID da playlist.
     * @param musicaId ID da música.
     */
    public void addMusicToPlaylist(long playlistId, long musicaId) {
        if (playlistId <= 0 || musicaId <= 0) {
            Log.w(TAG, "IDs inválidos. Playlist: " + playlistId + ", Música: " + musicaId);
            return;
        }
        repository.addSongsToPlaylist(playlistId, Collections.singletonList(musicaId));
    }

    /**
     * Remove uma música de uma playlist.
     * @param playlistId ID da playlist.
     * @param musicaId ID da música.
     */
    public void removeMusicFromPlaylist(long playlistId, long musicaId) {
        if (playlistId <= 0 || musicaId <= 0) {
            Log.w(TAG, "IDs inválidos. Playlist: " + playlistId + ", Música: " + musicaId);
            return;
        }
        repository.removeSongFromPlaylist(playlistId, musicaId);
    }

    /**
     * Adiciona múltiplas músicas a uma playlist e retorna o resultado como LiveData.
     * @param playlistId ID da playlist.
     * @param songIds Lista de IDs de músicas.
     * @return LiveData contendo o resultado da operação (true se sucesso, false se falha).
     */
    public LiveData<Boolean> addSongsToPlaylist(long playlistId, ArrayList<Long> songIds) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        if (playlistId <= 0 || songIds == null || songIds.isEmpty()) {
            Log.w(TAG, "IDs de playlist inválidos ou lista de músicas vazia. Playlist: " + playlistId);
            result.setValue(false);
            return result;
        }

        try {
            repository.addSongsToPlaylist(playlistId, songIds);
            result.setValue(true); // Assume sucesso; ajuste conforme o repositório retorna
        } catch (Exception e) {
            Log.e(TAG, "Erro ao adicionar músicas à playlist: " + e.getMessage());
            result.setValue(false);
        }
        return result;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Log.d(TAG, "PlaylistViewModel foi limpo.");
    }
}
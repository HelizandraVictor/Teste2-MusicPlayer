package com.example.teste2.teste2.viewmodel;

import android.app.Application;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.Repository.MusicRepository;

/**
 * ViewModel para gerenciar os dados de música para todas as activities.
 * ✅ VERSÃO FINAL E OTIMIZADA: Usa MediatorLiveData e gerencia o ciclo de vida dos recursos.
 */
public class MusicViewModel extends AndroidViewModel {

    private static final String TAG = "MusicViewModel";

    private final MusicRepository repository;
    private final LiveData<List<Musica>> allSongs; // Fonte de verdade vinda do repositório
    private final MediatorLiveData<List<Musica>> observableSongs; // Lista observável pela UI, que pode ser filtrada

    public MusicViewModel(@NonNull Application application, @NonNull MusicRepository repository) {
        super(application);
        this.repository = repository;
        this.allSongs = repository.getDeviceSongs();
        this.observableSongs = new MediatorLiveData<>();

        // Adiciona 'allSongs' como uma fonte para 'observableSongs'.
        // Quando 'allSongs' mudar, o valor de 'observableSongs' será atualizado.
        this.observableSongs.addSource(allSongs, songs -> {
            if (songs != null) {
                observableSongs.setValue(new ArrayList<>(songs));
            } else {
                observableSongs.setValue(new ArrayList<>());
                Log.w(TAG, "Fonte de dados (allSongs) retornou nulo.");
            }
        });
    }

    /**
     * Retorna a lista observável pela UI. Esta lista pode ser a completa ou uma versão filtrada.
     * @return LiveData contendo a lista de músicas a ser exibida.
     */
    public LiveData<List<Musica>> getObservableSongs() {
        return observableSongs;
    }

    /**
     * Inicia o carregamento das músicas do dispositivo.
     * A operação é delegada ao repositório, que a executa em background.
     */
    public void loadDeviceSongs() {
        Log.d(TAG, "Solicitando ao repositório para carregar as músicas do dispositivo.");
        repository.loadAllDeviceSongs();
    }

    /**
     * Filtra a lista de músicas com base em uma query de texto.
     * @param query Texto para filtrar as músicas por título ou artista.
     */
    public void searchSongs(String query) {
        List<Musica> currentSongs = allSongs.getValue(); // Sempre filtra a partir da lista completa
        if (currentSongs == null) {
            Log.w(TAG, "Nenhuma música disponível na fonte de dados para filtragem.");
            observableSongs.setValue(new ArrayList<>());
            return;
        }

        if (query == null || query.trim().isEmpty()) {
            // Se a busca estiver vazia, restaura a lista completa.
            observableSongs.setValue(new ArrayList<>(currentSongs));
        } else {
            String lowerCaseQuery = query.toLowerCase(Locale.getDefault()).trim();
            List<Musica> result;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                // Versão mais eficiente para Android N e superior usando Streams
                result = currentSongs.stream()
                        .filter(song -> (song.getTitle() != null && song.getTitle().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) ||
                                (song.getArtist() != null && song.getArtist().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)))
                        .collect(Collectors.toList());
            } else {
                // Fallback para versões mais antigas
                result = new ArrayList<>();
                for (Musica song : currentSongs) {
                    if ((song.getTitle() != null && song.getTitle().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) ||
                            (song.getArtist() != null && song.getArtist().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery))) {
                        result.add(song);
                    }
                }
            }
            observableSongs.setValue(result);
        }
    }

    /**
     * ✅ MÉTODO CRUCIAL PARA LIMPEZA DE RECURSOS.
     * Este método é chamado automaticamente pelo framework quando o ViewModel não é mais necessário.
     */
    @Override
    protected void onCleared() {
        super.onCleared();
        // Garante que o ExecutorService no repositório seja desligado para evitar memory leaks.
        if (repository != null) {
            repository.cleanup();
        }
        Log.d(TAG, "MusicViewModel foi limpo (onCleared) e recursos do repositório foram libertados.");
    }

    /**
     * Factory para criar o MusicViewModel com suas dependências (Application e MusicRepository).
     * Esta é a forma correta de instanciar ViewModels que precisam de parâmetros no construtor.
     */
    public static class MusicViewModelFactory implements ViewModelProvider.Factory {
        private final Application application;

        public MusicViewModelFactory(@NonNull Application application) {
            this.application = application;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            if (modelClass.isAssignableFrom(MusicViewModel.class)) {
                // A Factory é responsável por criar as dependências do ViewModel
                MusicRepository repository = new MusicRepository(application);
                // Retorna a nova instância do MusicViewModel
                return (T) new MusicViewModel(application, repository);
            }
            throw new IllegalArgumentException("Classe de ViewModel desconhecida: " + modelClass.getName());
        }
    }
}

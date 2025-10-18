
package com.example.teste2.teste2.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import android.app.Application;

import com.example.teste2.teste2.Repository.MusicRepository;

/**
 * Factory para criar instâncias de MusicViewModel, fornecendo as dependências necessárias.
 */
public class MusicViewModelFactory extends ViewModelProvider.AndroidViewModelFactory {

    private final Application application;

    public MusicViewModelFactory(@NonNull Application application) {
        super(application);
        this.application = application;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MusicViewModel.class)) {
            // Cria uma nova instância do MusicRepository com o Application
            MusicRepository repository = new MusicRepository(application);
            // Retorna uma nova instância do MusicViewModel com as dependências
            return (T) new MusicViewModel(application, repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}

package com.example.teste2.teste2.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.teste2.R;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.viewmodel.PlaylistViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Um DialogFragment para criar uma nova playlist.
 * ✅ VERSÃO FINAL OTIMIZADA: Usa ViewModel, verifica nomes duplicados e segue as melhores práticas de Fragments.
 */
public class CreatePlaylistDialogFragment extends DialogFragment {

    private PlaylistViewModel playlistViewModel;
    private EditText editName;
    private List<Playlist> existingPlaylists;
    private OnPlaylistCreatedListener listener;

    /**
     * ✅ MELHORIA: Método estático para criar instâncias do Fragment.
     * Esta é a forma recomendada para instanciar Fragments.
     */
    public static CreatePlaylistDialogFragment newInstance() {
        return new CreatePlaylistDialogFragment();
    }

    // Interface para notificar a activity que a playlist foi criada.
    public interface OnPlaylistCreatedListener {
        void onPlaylistCreated();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Garante que a Activity hospedeira implementa a interface de callback
        if (context instanceof OnPlaylistCreatedListener) {
            listener = (OnPlaylistCreatedListener) context;
        } else {
            // Se a MainActivity não implementar, o listener será nulo, mas o app não irá falhar.
            // Poderíamos lançar uma exceção aqui, mas para este caso, é opcional.
            // throw new RuntimeException(context.toString() + " must implement OnPlaylistCreatedListener");
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // ✅ CORREÇÃO: Atrela o ViewModel à Activity para que a instância seja partilhada.
        // Isto é crucial para que o Dialog e a Activity usem os mesmos dados.
        playlistViewModel = new ViewModelProvider(requireActivity()).get(PlaylistViewModel.class);

        // Cria o construtor do diálogo usando o estilo customizado para cantos arredondados.
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireActivity(), R.style.MaterialAlertDialog_Rounded);
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        // Infla o layout customizado para o diálogo.
        View view = inflater.inflate(R.layout.dialog_create_playlist, null);
        builder.setView(view);

        // Pega as referências dos componentes e define os listeners.
        editName = view.findViewById(R.id.edit_playlist_name);
        view.findViewById(R.id.btn_cancel).setOnClickListener(v -> dismiss()); // Fecha o pop-up
        view.findViewById(R.id.btn_create).setOnClickListener(v -> createPlaylist());

        // Cria o diálogo.
        Dialog dialog = builder.create();

        // Garante que o fundo seja transparente para que os cantos arredondados do layout sejam visíveis.
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Observa a lista de playlists existentes para evitar nomes duplicados.
        // Usa 'this' como LifecycleOwner, que é seguro dentro de onCreateDialog.
        playlistViewModel.getAllPlaylists().observe(this, playlists -> {
            this.existingPlaylists = playlists;
        });

        return dialog;
    }

    /**
     * Valida o nome, verifica duplicidade e inicia o processo de salvar a playlist através do ViewModel.
     */
    private void createPlaylist() {
        String name = editName.getText().toString().trim();

        // 1. Validação de campo vazio.
        if (name.isEmpty()) {
            editName.setError("Nome da playlist é obrigatório!");
            return;
        }

        // 2. Verificação de nome duplicado (ignorando maiúsculas/minúsculas).
        if (existingPlaylists != null) {
            for (Playlist playlist : existingPlaylists) {
                // Usando o getId() que você corrigiu anteriormente, embora getName() seja suficiente aqui.
                if (playlist.getName().equalsIgnoreCase(name)) {
                    editName.setError("Uma playlist com este nome já existe!");
                    // ✅ MELHORIA: Adiciona um Toast para feedback mais claro.
                    Toast.makeText(getContext(), "Uma playlist com este nome já existe!", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }

        // 3. Se todas as validações passarem, chama o ViewModel para criar a playlist.
        playlistViewModel.createPlaylist(name);

        // 4. Notifica o listener e fecha o diálogo com uma mensagem de sucesso.
        Toast.makeText(getContext(), "Playlist '" + name + "' criada com sucesso!", Toast.LENGTH_SHORT).show();
        if (listener != null) {
            listener.onPlaylistCreated();
        }
        dismiss(); // Fecha o pop-up
    }

    @Override
    public void onDetach() {
        super.onDetach();
        // Limpa a referência ao listener para evitar memory leaks.
        listener = null;
    }
}

package com.example.teste2.teste2.view;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teste2.R;
import com.example.teste2.teste2.adapter.SelectMusicAdapter;
import com.example.teste2.teste2.viewmodel.MusicViewModel;
import com.example.teste2.teste2.viewmodel.PlaylistViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List; // Import necessário para List

/**
 * Activity para adicionar músicas à playlist ativa.
 * ✅ VERSÃO FINAL CORRIGIDA: Erros de chamada de método resolvidos.
 */
public class SelectMusicActivity extends AppCompatActivity {

    public static final String EXTRA_PLAYLIST_ID = "ADD_TO_PLAYLIST_ID";
    public static final String EXTRA_PLAYLIST_NAME = "ADD_TO_PLAYLIST_NAME";

    private static final String TAG = "SelectMusicActivity";

    private PlaylistViewModel playlistViewModel;
    private MusicViewModel musicViewModel;
    private SelectMusicAdapter adapter;
    private long playlistId;
    private String playlistName;
    private ProgressBar progressBar;
    private TextView textNoSongs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_music);

        // Pega os dados da playlist ativa passados pelo Intent
        playlistId = getIntent().getLongExtra(EXTRA_PLAYLIST_ID, -1);
        playlistName = getIntent().getStringExtra(EXTRA_PLAYLIST_NAME);

        // Validação mínima
        if (playlistId == -1 || playlistName == null) {
            Log.e(TAG, "Playlist ID inválido ou nome nulo: playlistId=" + playlistId);
            playlistName = "Playlist Desconhecida"; // Fallback
            if (playlistId == -1) {
                Toast.makeText(this, "Erro: ID da playlist inválido.", Toast.LENGTH_LONG).show();
                finish(); // Fecha a activity se o ID for inválido
                return;
            }
        }

        // Configura a Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar_select_music);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Adicionar a: " + playlistName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Botão de voltar
        }

        // Inicializa os ViewModels
        PlaylistViewModel.PlaylistViewModelFactory pFactory = new PlaylistViewModel.PlaylistViewModelFactory(getApplication());
        playlistViewModel = new ViewModelProvider(this, pFactory).get(PlaylistViewModel.class);

        MusicViewModel.MusicViewModelFactory mFactory = new MusicViewModel.MusicViewModelFactory(getApplication());
        musicViewModel = new ViewModelProvider(this, mFactory).get(MusicViewModel.class);

        // Configura o RecyclerView e o Adapter
        RecyclerView recyclerView = findViewById(R.id.recyclerview_select_music);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SelectMusicAdapter();
        recyclerView.setAdapter(adapter);

        // Inicializa os novos elementos do layout
        progressBar = findViewById(R.id.progress_bar_loading);
        textNoSongs = findViewById(R.id.text_no_songs);

        // Configura o FAB
        FloatingActionButton fab = findViewById(R.id.fab_confirm_selection);
        fab.setOnClickListener(v -> handleConfirmSelection());

        // Observa as músicas do MusicViewModel
        if (musicViewModel != null) {
            // ✅ CORRIGIDO: O método correto é getObservableSongs(), não getAllSongs().
            musicViewModel.getObservableSongs().observe(this, musicas -> {
                progressBar.setVisibility(View.GONE); // Esconde o ProgressBar após carregar

                if (musicas != null && !musicas.isEmpty()) {
                    adapter.setSongs(musicas);
                    textNoSongs.setVisibility(View.GONE);
                } else {
                    Log.w(TAG, "Nenhuma música disponível para seleção.");
                    adapter.setSongs(new ArrayList<>());
                    textNoSongs.setVisibility(View.VISIBLE);
                }
            });

            // Mostra o ProgressBar e carrega as músicas
            progressBar.setVisibility(View.VISIBLE);
            musicViewModel.loadDeviceSongs(); // Inicia o carregamento
        } else {
            Log.e(TAG, "MusicViewModel nulo.");
            Toast.makeText(this, "Erro ao carregar dados.", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleConfirmSelection() {
        // ✅ CORRIGIDO: Declarar explicitamente o tipo da lista para ajudar o compilador.
        ArrayList<Long> selectedIds = (adapter != null) ? adapter.getSelectedSongIds() : new ArrayList<>();

        if (selectedIds.isEmpty()) {
            Toast.makeText(this, "Nenhuma música selecionada.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Adicionar Músicas")
                .setMessage("Deseja adicionar " + selectedIds.size() + " música(s) à playlist '" + playlistName + "'?")
                .setPositiveButton("Sim", (dialog, which) -> addSongsToPlaylist(selectedIds))
                .setNegativeButton("Não", null)
                .show();
    }

    private void addSongsToPlaylist(ArrayList<Long> songIds) {
        if (playlistViewModel != null) {
            // Como o LiveData retornado é one-shot, não precisamos de um observador permanente.
            playlistViewModel.addSongsToPlaylist(playlistId, songIds)
                    .observe(this, success -> {
                        if (success != null && success) {
                            Toast.makeText(this, "Músicas adicionadas com sucesso à '" + playlistName + "'!", Toast.LENGTH_SHORT).show();
                            finish(); // Fecha a activity após sucesso
                        } else {
                            Toast.makeText(this, "Erro ao adicionar músicas à '" + playlistName + "'.", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Log.e(TAG, "PlaylistViewModel nulo ao tentar adicionar músicas.");
            Toast.makeText(this, "Erro interno ao adicionar músicas.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Ação padrão para o botão "voltar" na toolbar
        return true;
    }
}

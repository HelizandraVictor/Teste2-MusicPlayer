// ✅ CORREÇÃO: Pacote
package com.example.teste2.teste2.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.TransitionManager;

import com.example.teste2.R;
// ✅ CORREÇÃO: Importações
import com.example.teste2.teste2.adapter.MusicaAdapter;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.service.MusicService;
import com.example.teste2.teste2.service.MusicServiceHolder;
import com.example.teste2.teste2.viewmodel.PlaylistViewModel;

import java.util.List;

/**
 * Activity para exibir os detalhes (as músicas) de uma playlist específica.
 * ✅ VERSÃO FINAL: Pacotes corrigidos, lógica do adapter e IDs de Intent corrigidos.
 */
public class PlaylistDetailsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView emptyView;
    private ProgressBar progressBar;
    private ViewGroup rootLayout;

    private PlaylistViewModel playlistViewModel;
    private MusicaAdapter musicaAdapter;
    private long playlistId = -1;
    private String playlistName;

    private static final String TAG = "PlaylistDetailsActivity";

    // Constantes para os Extras do Intent
    public static final String EXTRA_PLAYLIST_ID = "PLAYLIST_ID";
    public static final String EXTRA_PLAYLIST_NAME = "PLAYLIST_NAME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist_details);

        if (getIntent().getExtras() != null) {
            this.playlistId = getIntent().getLongExtra(EXTRA_PLAYLIST_ID, -1);
            this.playlistName = getIntent().getStringExtra(EXTRA_PLAYLIST_NAME);
        }

        if (playlistId == -1) {
            Toast.makeText(this, "Erro: ID da playlist inválido.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        configurarToolbar();
        inicializarViewsEAdapter();
        inicializarViewModel();
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar_playlist_details);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(playlistName != null ? playlistName : "Detalhes da Playlist");
        }
    }

    private void inicializarViewsEAdapter() {
        recyclerView = findViewById(R.id.recycler_view_playlist_songs);
        emptyView = findViewById(R.id.text_empty_view_details);
        progressBar = findViewById(R.id.progress_bar_details);
        rootLayout = findViewById(R.id.playlist_details_root); // Certifique-se que o ID existe no XML

        // ✅ CORREÇÃO: Usa o construtor vazio do MusicaAdapter
        musicaAdapter = new MusicaAdapter();
        // ✅ CORREÇÃO: Define os listeners manualmente
        musicaAdapter.setOnMusicClickListener(this::onMusicItemClick);
        musicaAdapter.setOnMusicOptionsListener(this::onMusicItemOptionsClicked);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(musicaAdapter);
    }

    private void inicializarViewModel() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        PlaylistViewModel.PlaylistViewModelFactory factory = new PlaylistViewModel.PlaylistViewModelFactory(getApplication());
        playlistViewModel = new ViewModelProvider(this, factory).get(PlaylistViewModel.class);

        playlistViewModel.getSongsForPlaylist(playlistId).observe(this, musicas -> {
            if(rootLayout != null) {
                TransitionManager.beginDelayedTransition(rootLayout);
            }

            progressBar.setVisibility(View.GONE);

            if (musicas != null && !musicas.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                musicaAdapter.submitList(musicas); // O ListAdapter usa submitList
            } else {
                recyclerView.setVisibility(View.GONE);
                emptyView.setText("Esta playlist está vazia.\nAdicione músicas no menu.");
                emptyView.setVisibility(View.VISIBLE);
            }
        });
    }

    // --- MÉTODOS DOS LISTENERS DO ADAPTER ---

    private void onMusicItemClick(Musica musica, int position) {
        MusicService service = MusicServiceHolder.getInstance();
        if (service != null) {
            List<Musica> currentPlaylist = musicaAdapter.getCurrentList();
            if (currentPlaylist != null && !currentPlaylist.isEmpty()) {
                // A posição do ListAdapter (getItem(position)) deve estar correta
                int actualPosition = currentPlaylist.indexOf(musica);
                if (actualPosition == -1) actualPosition = position; // Fallback

                service.setPlaylist(currentPlaylist, actualPosition);
                Toast.makeText(this, "Tocando: " + musica.getTitle(), Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
        } else {
            Toast.makeText(this, "Erro: Serviço de música não encontrado.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "MusicServiceHolder retornou null. O serviço não está vinculado?");
        }
    }

    private void onMusicItemOptionsClicked(View view, Musica musica) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.menu_song_item_details, popup.getMenu());

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_remove_from_playlist) {
                confirmRemoveSong(musica);
                return true;
            }
            return false;
        });
        popup.show();
    }

    // --- LÓGICA DO MENU E DIÁLOGOS ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_playlist_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_add_songs_to_playlist) {
            Intent intent = new Intent(this, SelectMusicActivity.class);
            // ✅ CORREÇÃO: Usa as constantes corretas
            intent.putExtra(SelectMusicActivity.EXTRA_PLAYLIST_ID, playlistId);
            intent.putExtra(SelectMusicActivity.EXTRA_PLAYLIST_NAME, playlistName);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete_playlist) {
            mostrarDialogoDeConfirmacao();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void confirmRemoveSong(Musica musica) {
        new AlertDialog.Builder(this)
                .setTitle("Remover Música")
                .setMessage("Tem certeza que deseja remover '" + musica.getTitle() + "' desta playlist?")
                .setPositiveButton("Remover", (dialog, which) -> {
                    playlistViewModel.removeMusicFromPlaylist(playlistId, musica.getId());
                    Toast.makeText(this, "Música removida", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoDeConfirmacao() {
        new AlertDialog.Builder(this)
                .setTitle("Apagar Playlist")
                .setMessage("Tem certeza de que deseja apagar a playlist '" + playlistName + "' permanentemente?")
                .setPositiveButton("Apagar", (dialog, which) -> {
                    playlistViewModel.deletePlaylistById(playlistId);
                    Toast.makeText(this, "Playlist '" + playlistName + "' apagada.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .setIcon(R.drawable.ic_delete_alert)
                .show();
    }
}
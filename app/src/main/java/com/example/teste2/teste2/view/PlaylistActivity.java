// ✅ CORREÇÃO: Pacote
package com.example.teste2.teste2.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.teste2.R;
// ✅ CORREÇÃO: Importações
import com.example.teste2.teste2.adapter.PlaylistAdapter;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.viewmodel.PlaylistViewModel;

/**
 * Activity que exibe a lista de playlists do usuário.
 * ✅ VERSÃO FINAL: Pacotes corrigidos, lógica de clique e menu corrigidos.
 */
public class PlaylistActivity extends AppCompatActivity implements
        PlaylistAdapter.OnPlaylistActionsListener,
        CreatePlaylistDialogFragment.OnPlaylistCreatedListener {

    private static final String TAG = "PlaylistActivity";

    private PlaylistViewModel playlistViewModel;
    private RecyclerView recyclerView;
    private PlaylistAdapter adapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist_list);

        configurarToolbar();
        inicializarViews();

        PlaylistViewModel.PlaylistViewModelFactory factory = new PlaylistViewModel.PlaylistViewModelFactory(getApplication());
        playlistViewModel = new ViewModelProvider(this, factory).get(PlaylistViewModel.class);

        observarPlaylists();
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar_playlist_list);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Minhas Playlists");
        }
    }

    private void inicializarViews() {
        recyclerView = findViewById(R.id.recycler_view_playlists);
        emptyView = findViewById(R.id.text_empty_view_playlists);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 'this' funciona porque a Activity implementa OnPlaylistActionsListener
        adapter = new PlaylistAdapter(this);
        recyclerView.setAdapter(adapter);
    }

    private void observarPlaylists() {
        playlistViewModel.getAllPlaylists().observe(this, playlists -> {
            if (playlists == null || playlists.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                emptyView.setText("Nenhuma playlist criada ainda. Adicione uma nova!");
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                adapter.setPlaylists(playlists);
            }
        });
    }

    private void mostrarDialogoCriarPlaylist() {
        CreatePlaylistDialogFragment.newInstance().show(getSupportFragmentManager(), "CreatePlaylistDialog");
    }

    // --- MÉTODOS DA INTERFACE OnPlaylistActionsListener ---

    @Override
    public void onPlaylistClick(Playlist playlist) {
        if (playlist != null) {
            // ✅ CORREÇÃO: Usa getId() do modelo Playlist
            long playlistId = playlist.getPlaylistId();
            String playlistName = playlist.getName();

            Toast.makeText(this, "Abrindo: " + playlistName, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, PlaylistDetailsActivity.class);
            // ✅ CORREÇÃO: Usa as constantes corretas para passar os dados
            intent.putExtra(PlaylistDetailsActivity.EXTRA_PLAYLIST_ID, playlistId);
            intent.putExtra(PlaylistDetailsActivity.EXTRA_PLAYLIST_NAME, playlistName);
            startActivity(intent);
        }
    }

    @Override
    public void onDeletePlaylist(Playlist playlist) {
        if (playlistViewModel != null && playlist != null) {
            Log.d(TAG, "Pedido para apagar a playlist: " + playlist.getName());
            playlistViewModel.deletePlaylist(playlist); // O delete(playlist) é mais seguro
            Toast.makeText(this, "Playlist '" + playlist.getName() + "' apagada.", Toast.LENGTH_SHORT).show();
        } else {
            Log.e(TAG, "ViewModel ou Playlist nulos ao tentar deletar.");
            Toast.makeText(this, "Erro ao apagar playlist.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- LÓGICA DO MENU DA TOOLBAR ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_playlist_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_create_playlist) { // ✅ CORREÇÃO: ID do menu
            mostrarDialogoCriarPlaylist();
            return true;
        }
        // A opção 'action_add_songs_to_playlist' foi removida da toolbar

        return super.onOptionsItemSelected(item);
    }

    /**
     * Este método não é mais necessário, pois a lógica de "Adicionar Músicas"
     * foi movida para o menu de cada item (PlaylistAdapter).
     */
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem addSongsItem = menu.findItem(R.id.action_add_songs_to_playlist);
        if (addSongsItem != null) {
            // Esconde o botão da toolbar, pois ele agora está no item
            addSongsItem.setVisible(false);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    /**
     * Chamado pelo DialogFragment quando uma playlist é criada.
     */
    @Override
    public void onPlaylistCreated() {
        Log.d(TAG, "Callback 'onPlaylistCreated' recebido.");
        Toast.makeText(this, "Playlist criada!", Toast.LENGTH_SHORT).show();
    }
}
package com.example.teste2.teste2.view;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup; // TRANSIÇÃO: Nova importação
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.TransitionManager; // TRANSIÇÃO: Nova importação

import com.example.teste2.R;
import com.example.teste2.teste2.adapter.MusicaAdapter;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.service.MusicService;
import com.example.teste2.teste2.service.MusicServiceHolder;
import com.example.teste2.teste2.viewmodel.MusicViewModel;

import java.util.List;

/**
 * Activity que atua como uma tela de BUSCA.
 * Exibe as músicas e permite filtrá-las.
 * ✅ VERSÃO FINAL 3.0: Com transições suaves (TransitionManager).
 */
public class MusicListActivity extends AppCompatActivity {

    private static final String TAG = "MusicListActivity";

    private MusicViewModel musicViewModel;
    private MusicaAdapter musicAdapter;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;
    private SearchView searchView;
    private ViewGroup rootLayout; // TRANSIÇÃO: Referência ao layout raiz

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_list);

        inicializarViewsEAdapter();
        inicializarViewModel();
        configurarBarraDePesquisa();
    }

    private void inicializarViewModel() {
        MusicViewModel.MusicViewModelFactory factory = new MusicViewModel.MusicViewModelFactory(getApplication());
        musicViewModel = new ViewModelProvider(this, factory).get(MusicViewModel.class);

        observarMusicas();
        musicViewModel.loadDeviceSongs();
    }

    private void inicializarViewsEAdapter() {
        Toolbar toolbar = findViewById(R.id.toolbar_music_list);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Buscar Músicas");
        }

        recyclerView = findViewById(R.id.recycler_view_songs);
        progressBar = findViewById(R.id.progress_bar);
        emptyView = findViewById(R.id.text_empty_view);
        searchView = findViewById(R.id.search_view);
        // TRANSIÇÃO: Pega a referência do layout raiz a partir do ID no XML
        rootLayout = findViewById(R.id.music_list_root); // IMPORTANTE: Adicione este ID ao seu XML

        musicAdapter = new MusicaAdapter();
        musicAdapter.setOnMusicClickListener(this::onMusicItemClick);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(musicAdapter);

        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
    }

    private void configurarBarraDePesquisa() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                musicViewModel.searchSongs(newText != null ? newText.trim() : "");
                return true;
            }
        });
    }

    private void observarMusicas() {
        musicViewModel.getObservableSongs().observe(this, musicas -> {
            Log.d(TAG, "LiveData atualizado. Músicas recebidas: " + (musicas != null ? musicas.size() : 0));

            // TRANSIÇÃO: Inicia a animação antes de qualquer mudança de visibilidade
            TransitionManager.beginDelayedTransition(rootLayout);

            progressBar.setVisibility(View.GONE);
            musicAdapter.submitList(musicas);

            if (musicas == null || musicas.isEmpty()) {
                String currentQuery = searchView.getQuery().toString();
                if (currentQuery.isEmpty()) {
                    mostrarMensagemDeStatus("Nenhuma música no dispositivo.");
                } else {
                    mostrarMensagemDeStatus("Nenhum resultado para '" + currentQuery + "'");
                }
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
            }
        });
    }

    private void onMusicItemClick(Musica musica, int position) {
        MusicService service = MusicServiceHolder.getInstance();
        if (service != null) {
            List<Musica> currentList = musicAdapter.getCurrentList();
            if (!currentList.isEmpty()) {
                service.setPlaylist(currentList, position);
                finish();
            } else {
                Toast.makeText(this, "Lista de músicas vazia.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Erro: serviço de música não encontrado.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "MusicServiceHolder retornou null. O serviço não está vinculado?");
        }
    }

    private void mostrarMensagemDeStatus(String mensagem) {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        emptyView.setText(mensagem);
        emptyView.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

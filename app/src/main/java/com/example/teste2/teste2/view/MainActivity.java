package com.example.teste2.teste2.view;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.acrcloud.rec.ACRCloudClient;
import com.acrcloud.rec.ACRCloudConfig;
import com.acrcloud.rec.ACRCloudResult;
import com.acrcloud.rec.IACRCloudListener;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.TransitionManager;

import com.bumptech.glide.Glide;
import com.example.teste2.R;
import com.example.teste2.teste2.Contrato.PlayerContrato;
import com.example.teste2.teste2.Presenter.PlayerPresenter;
import com.example.teste2.teste2.adapter.MusicaAdapter;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.service.MusicService;
import com.example.teste2.teste2.viewmodel.MusicViewModel;
import com.example.teste2.teste2.viewmodel.PlaylistViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Locale;

/**
 * Activity principal que é a TELA DE INÍCIO.
 * ✅ VERSÃO FINAL OTIMIZADA: Implementa o listener para o diálogo de criação de playlist.
 */
// ✅ 1. IMPLEMENTAR A INTERFACE: A MainActivity agora "ouve" os eventos do CreatePlaylistDialogFragment.
public class MainActivity extends AppCompatActivity implements PlayerContrato.View, CreatePlaylistDialogFragment.OnPlaylistCreatedListener, IACRCloudListener {

    private static final String TAG = "MainActivity";

    // --- Views da UI ---
    private TextView textSongTitle, textArtist, textStartTime, textEndTime;
    private SeekBar seekBar;
    private ImageButton btnPlayPause, btnNext, btnPrev, btnShuffle, btnRepeat, btnGoToSearch;
    private ImageView imageAlbum;
    private RecyclerView recyclerSongs;
    private MusicaAdapter musicaAdapter;
    private ViewGroup rootLayout;
    private ACRCloudClient mClient;
    private ACRCloudConfig mConfig;

    private boolean isRecognizing = false; // Controla se já está a ouvir
    private AlertDialog listeningDialog;

    // --- Lógica e Componentes Android ---
    private ObjectAnimator rotatingAnimator;
    private PlayerContrato.Presenter presenter;
    private MusicService musicService;
    private boolean isServiceBound = false;
    private PlaylistViewModel playlistViewModel;
    private MusicViewModel musicViewModel;

    // --- Lançador de Permissão ---
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    musicViewModel.loadDeviceSongs();
                } else {
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(this, getRequiredPermission())) {
                        showPermissionDeniedDialog();
                    } else {
                        Toast.makeText(this, "Permissão negada. Não é possível carregar músicas.", Toast.LENGTH_LONG).show();
                    }
                }
            });

    // --- Conexão do Serviço de Música ---
    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d(TAG, "MusicService Conectado.");
            MusicService.MusicServiceBinder binder = (MusicService.MusicServiceBinder) service;
            musicService = binder.getService();
            isServiceBound = true;

            // ✅ Instanciação direta e limpa do PlayerPresenter.
            presenter = new PlayerPresenter(MainActivity.this, musicService);

            presenter.start();
            handleIntent(getIntent());
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.w(TAG, "MusicService Desconectado inesperadamente.");
            isServiceBound = false;
            if (presenter != null) {
                presenter.destroy();
            }
            presenter = null;
            musicService = null;
        }
    };

    // --- Ciclo de Vida da Activity ---
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inicializarViews();
        configurarToolbar();
        setupRecyclerView();
        configurarAnimacaoCapa();
        inicializarViewModels();
        configurarListeners();

        checkPermissionsAndLoadMusic();
        startAndBindService();

        this.mConfig = new ACRCloudConfig();
        this.mConfig.host = "identify-eu-west-1.acrcloud.com"; // Coloque o Host que você copiou
        this.mConfig.accessKey = "31d940b7d80ef62fdd59eb3756c73708"; // Coloque a Key
        this.mConfig.accessSecret = "WWrD5ngL8sl0aqLbasylNBG0fwm15q8rnUgI83oI"; // Coloque o Secret

        // Define o 'this' (a Activity) como o listener para receber os resultados
        this.mConfig.acrcloudListener = this;

        this.mClient = new ACRCloudClient();
        boolean initSuccess = this.mClient.initWithConfig(mConfig);
        if (!initSuccess) {
            Toast.makeText(this, "Erro ao inicializar serviço de reconhecimento", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (rotatingAnimator != null && rotatingAnimator.isRunning()) {
            rotatingAnimator.cancel();
        }
        if (presenter != null) {
            presenter.destroy();
        }
        if (isServiceBound) {
            unbindService(serviceConnection);
            isServiceBound = false;
        }
        if (mClient != null) {
            mClient.release();
            mClient = null;
        }
        if (listeningDialog != null && listeningDialog.isShowing()) {
            listeningDialog.dismiss();
        }
        Log.d(TAG, "MainActivity destruída e recursos libertados.");
    }

    // --- Implementação do Contrato (View) ---

    @Override
    public void displayTrack(@NonNull Musica musica) {
        textSongTitle.setText(musica.getTitle());
        textArtist.setText(musica.getArtist());
        long duration = musica.getDuration() != null ? musica.getDuration() : 0L;
        textEndTime.setText(formatarTempo(duration));
        seekBar.setMax((int) duration);

        Uri albumArtUri = musica.getAlbumArtUri();

        Glide.with(this)
                .load(albumArtUri)
                .placeholder(R.drawable.ic_music_note)
                .error(R.drawable.ic_music_note)
                .circleCrop()
                .into(imageAlbum);
    }

    @Override
    public void updateProgress(int currentPosition, int duration) {
        seekBar.setMax(duration);
        seekBar.setProgress(currentPosition);
        textStartTime.setText(formatarTempo(currentPosition));
    }

    private final ActivityResultLauncher<String> requestAudioPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startRecognition(); // Se a permissão for dada, começa a ouvir
                } else {
                    Toast.makeText(this, "Permissão de microfone negada.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public void updatePlaybackState(boolean isPlaying) {
        btnPlayPause.setImageResource(isPlaying ? R.drawable.ic_pause_circle : R.drawable.baseline_play_circle_24);

        if (isPlaying) {
            if (rotatingAnimator.isPaused()) {
                rotatingAnimator.resume();
            } else if (!rotatingAnimator.isStarted()) {
                rotatingAnimator.start();
            }
        } else {
            if (rotatingAnimator.isRunning()) {
                rotatingAnimator.pause();
            }
        }
    }

    @Override
    public void onResult(ACRCloudResult sdkResult) {
        if (this.mClient != null) {
            this.mClient.stopRecordToRecognize(); // Para de gravar
        }
        isRecognizing = false;

        // Esconde o diálogo "A ouvir..."
        if (listeningDialog != null && listeningDialog.isShowing()) {
            listeningDialog.dismiss();
        }

        // 1. Pega a String JSON de dentro do objeto do SDK
        String jsonString = sdkResult.getResult();

        if (jsonString == null || jsonString.isEmpty()) {
            Log.e(TAG, "Resultado do ACRCloud é nulo ou vazio.");
            Toast.makeText(this, "Erro: Resultado nulo.", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Resultado JSON: " + jsonString);

        // 2. --- Início da sua lógica 'parseResult' ---
        try {
            JSONObject json = new JSONObject(jsonString);
            JSONObject status = json.getJSONObject("status");
            int code = status.getInt("code");

            if (code == 0) { // Código 0 significa sucesso
                JSONObject metadata = json.getJSONObject("metadata");
                if (metadata.has("music")) {
                    JSONArray music = metadata.getJSONArray("music");
                    if (music.length() > 0) {
                        JSONObject track = music.getJSONObject(0); // Pega o primeiro resultado

                        String title = track.getString("title");

                        String artist = "Artista Desconhecido";
                        if (track.has("artists")) {
                            JSONArray artists = track.getJSONArray("artists");
                            if (artists.length() > 0) {
                                artist = artists.getJSONObject(0).getString("name");
                            }
                        }

                        // ✅ Adicionado: Extrair o nome do álbum
                        String album = "Álbum Desconhecido";
                        if (track.has("album")) {
                            album = track.getJSONObject("album").getString("name");
                        }

                        // 3. Chama o diálogo de sucesso (em vez de 'listener.onResult')
                        showSuccessDialog(title, artist, album);
                        return; // Sucesso, termina o método aqui
                    }
                }
            }

            // Se o código não for 0, ou se não houver 'music', ou se 'music' estiver vazio
            Toast.makeText(this, "Não foi possível identificar a música.", Toast.LENGTH_SHORT).show();

        } catch (JSONException e) {
            Log.e(TAG, "Erro ao processar o JSON: " + e.getMessage());
            Toast.makeText(this, "Erro ao processar a resposta.", Toast.LENGTH_SHORT).show();
        }
        // --- Fim da sua lógica 'parseResult' ---
    }

    @Override
    public void updateShuffleState(boolean isEnabled) {
        btnShuffle.setAlpha(isEnabled ? 1.0f : 0.5f);
    }

    @Override
    public void updateRepeatState(int repeatMode) {
        switch (repeatMode) {
            case MusicService.REPEAT_MODE_ALL:
                ImageViewCompat.setImageTintList(btnRepeat, ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.white)));
                btnRepeat.setAlpha(1.0f);
                break;
            case MusicService.REPEAT_MODE_ONE:
                ImageViewCompat.setImageTintList(btnRepeat, ColorStateList.valueOf(ContextCompat.getColor(this, R.color.teal_200))); // Usa uma cor de destaque
                btnRepeat.setAlpha(1.0f);
                break;
            default: // REPEAT_MODE_OFF
                ImageViewCompat.setImageTintList(btnRepeat, ColorStateList.valueOf(ContextCompat.getColor(this, android.R.color.white)));
                btnRepeat.setAlpha(0.5f);
                break;
        }
    }

    @Override
    public void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // --- Configuração Inicial ---

    private void inicializarViews() {
        rootLayout = findViewById(R.id.main_root_layout);
        textSongTitle = findViewById(R.id.textSongTitle);
        textArtist = findViewById(R.id.textArtist);
        textStartTime = findViewById(R.id.textStartTime);
        textEndTime = findViewById(R.id.textEndTime);
        seekBar = findViewById(R.id.seekBar);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);
        btnShuffle = findViewById(R.id.btnShuffle);
        btnRepeat = findViewById(R.id.btnRepeat);
        imageAlbum = findViewById(R.id.imageAlbum);
        btnGoToSearch = findViewById(R.id.button_back_to_list);
        textSongTitle.setSelected(true);
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setTitle("");
        }
    }

    private void inicializarViewModels() {
        MusicViewModel.MusicViewModelFactory musicFactory = new MusicViewModel.MusicViewModelFactory(getApplication());
        musicViewModel = new ViewModelProvider(this, musicFactory).get(MusicViewModel.class);

        PlaylistViewModel.PlaylistViewModelFactory playlistFactory = new PlaylistViewModel.PlaylistViewModelFactory(getApplication());
        playlistViewModel = new ViewModelProvider(this, playlistFactory).get(PlaylistViewModel.class);

        musicViewModel.getObservableSongs().observe(this, musicas -> {
            Log.d(TAG, "Lista de músicas observada foi atualizada. Músicas: " + (musicas != null ? musicas.size() : "null"));
            TransitionManager.beginDelayedTransition(rootLayout);
            if (musicaAdapter != null) {
                musicaAdapter.submitList(musicas);
            }
        });
    }

    private void setupRecyclerView() {
        recyclerSongs = findViewById(R.id.recyclerSongs);
        musicaAdapter = new MusicaAdapter();
        musicaAdapter.setOnMusicClickListener(this::onMusicItemClick);
        recyclerSongs.setLayoutManager(new LinearLayoutManager(this));
        recyclerSongs.setAdapter(musicaAdapter);
    }

    private void configurarAnimacaoCapa() {
        rotatingAnimator = ObjectAnimator.ofFloat(imageAlbum, "rotation", 0f, 360f);
        rotatingAnimator.setDuration(20000);
        rotatingAnimator.setInterpolator(new LinearInterpolator());
        rotatingAnimator.setRepeatCount(ObjectAnimator.INFINITE);
    }

    private void configurarListeners() {
        btnPlayPause.setOnClickListener(v -> { if (presenter != null) presenter.onPlayPauseClicked(); });
        btnNext.setOnClickListener(v -> { if (presenter != null) presenter.onNextClicked(); });
        btnPrev.setOnClickListener(v -> { if (presenter != null) presenter.onPrevClicked(); });
        btnShuffle.setOnClickListener(v -> { if (presenter != null) presenter.onShuffleClicked(); });
        btnRepeat.setOnClickListener(v -> { if (presenter != null) presenter.onRepeatClicked(); });
        btnGoToSearch.setOnClickListener(v -> startActivity(new Intent(this, MusicListActivity.class)));

        FloatingActionButton fabRecognize = findViewById(R.id.fab_recognize_music);
        fabRecognize.setOnClickListener(v -> {
            checkAudioPermissionAndRecognize();
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    textStartTime.setText(formatarTempo(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if (presenter != null) presenter.onSeekBarStarted();
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (presenter != null) presenter.onSeekBarReleased(seekBar.getProgress());
            }
        });
    }

    private void checkAudioPermissionAndRecognize() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startRecognition(); // Se já tem permissão, começa
        } else {
            requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO); // Se não, pede
        }
    }

    private void startRecognition() {
        if (isRecognizing) {
            return; // Já está a ouvir
        }

        if (mClient == null) {
            Toast.makeText(this, "Erro: Cliente não inicializado.", Toast.LENGTH_SHORT).show();
            return;
        }

        isRecognizing = true;

        // Mostra o pop-up "A ouvir..."
        if (listeningDialog == null) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("A Reconhecer...")
                    .setMessage("A ouvir a música ambiente. Por favor, aguarde.")
                    .setNegativeButton("Cancelar", (dialog, which) -> {
                        stopRecognition(); // Permite ao utilizador cancelar
                    });
            listeningDialog = builder.create();
            listeningDialog.setCancelable(false);
        }
        listeningDialog.show();

        // Inicia o reconhecimento
        mClient.startRecognize();
    }


    public void onError(String error) {
        isRecognizing = false;
        if (listeningDialog != null && listeningDialog.isShowing()) {
            listeningDialog.dismiss();
        }
        Log.e(TAG, "Erro do ACRCloud: " + error);
        Toast.makeText(this, "Erro no reconhecimento: " + error, Toast.LENGTH_SHORT).show();
    }

    /**
     * Mostra um diálogo de sucesso com os detalhes da música.
     */
    private void showSuccessDialog(String title, String artist, String album) {
        new AlertDialog.Builder(this)
                .setTitle("Música Encontrada!")
                .setMessage("Título: " + title + "\nArtista: " + artist + "\nÁlbum: " + album)
                .setPositiveButton("OK", null)
                // Opcional: Adicionar um botão "Tocar na App"
                .setNegativeButton("Procurar na minha biblioteca", (dialog, which) -> {
                    // Inicia a MusicListActivity com a música pré-pesquisada
                    Intent intent = new Intent(this, MusicListActivity.class);
                    intent.putExtra("QUERY_DE_BUSCA", title + " " + artist);
                    startActivity(intent);
                })
                .show();
    }

    private void stopRecognition() {
        if (mClient != null) {
            mClient.stopRecordToRecognize();
        }
        isRecognizing = false;
        if (listeningDialog != null && listeningDialog.isShowing()) {
            listeningDialog.dismiss();
        }
    }

    // --- Lógica de Negócio e Interação ---

    // Dentro de MainActivity.java

    /**
     * ✅ CORRIGIDO: Chamado quando o usuário clica num item da lista (RecyclerView).
     */
    // Dentro de MainActivity.java

    /**
     * ✅ CORRIGIDO: Chamado quando o usuário clica num item da lista (RecyclerView).
     * Agora, ele passa TODOS os parâmetros que o Presenter exige.
     */
    private void onMusicItemClick(Musica musica, int position) {

        // 1. Verifica se o Presenter existe
        if (presenter != null) {

            // 2. Pega a lista de músicas atual do adapter
            List<Musica> currentList = musicaAdapter.getCurrentList();

            if (currentList != null && !currentList.isEmpty()) {

                // 3. ✅ A CHAMADA CORRETA:
                // Passa a lista, a música clicada, e a posição.
                // Esta chamada agora corresponde à interface PlayerContrato.Presenter
                presenter.onTrackSelected(currentList, musica, position);

            }
        } else {
            // Fallback (se o presenter for nulo, o que não deve acontecer)
            Log.e(TAG, "onMusicItemClick: Presenter é nulo!");
        }
    }

    private void startAndBindService() {
        Intent serviceIntent = new Intent(this, MusicService.class);
        ContextCompat.startForegroundService(this, serviceIntent);
        bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void checkPermissionsAndLoadMusic() {
        String permission = getRequiredPermission();
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Permissão de áudio já concedida. A carregar músicas.");
            if (musicViewModel != null) musicViewModel.loadDeviceSongs();
        } else {
            Log.d(TAG, "A solicitar permissão de áudio.");
            requestPermissionLauncher.launch(permission);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (isServiceBound && musicService != null && intent != null && intent.hasExtra("POSICAO_MUSICA")) {
            int position = intent.getIntExtra("POSICAO_MUSICA", -1);
            List<Musica> currentList = musicaAdapter.getCurrentList();
            if (position != -1 && currentList != null && position < currentList.size()) {
                musicService.setPlaylist(currentList, position);
            }
        }
    }

    // --- Menu e Diálogos ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_create_playlist) {
            abrirDialogoCriarPlaylist();
            return true;
        } else if (id == R.id.action_details) {
            mostrarDetalhesMusicaAtual();
            return true;
        } else if (id == R.id.action_view_playlists) {
            startActivity(new Intent(this, PlaylistActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void abrirDialogoCriarPlaylist() {
        // ✅ 3. CHAMADA CORRETA: Usa o método estático 'newInstance' para criar o diálogo.
        CreatePlaylistDialogFragment.newInstance().show(getSupportFragmentManager(), "CreatePlaylistDialog");
    }

    private void mostrarDetalhesMusicaAtual() {
        if (isServiceBound && musicService != null && musicService.getCurrentMusica() != null) {
            Musica musicaAtual = musicService.getCurrentMusica();
            String details = "Título: " + musicaAtual.getTitle() +
                    "\nArtista: " + musicaAtual.getArtist() +
                    "\nÁlbum: " + musicaAtual.getAlbum() +
                    "\nDuração: " + formatarTempo(musicaAtual.getDuration());
            new AlertDialog.Builder(this)
                    .setTitle("Detalhes da Música")
                    .setMessage(details)
                    .setPositiveButton("OK", null)
                    .show();
        } else {
            showMessage("Nenhuma música está a tocar.");
        }
    }



    private void showPermissionDeniedDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permissão Necessária")
                .setMessage("A permissão de acesso aos ficheiros de áudio é necessária para o aplicativo funcionar. Por favor, habilite-a nas configurações.")
                .setPositiveButton("Abrir Configurações", (dialog, which) -> {
                    Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // --- Métodos Utilitários ---

    private String getRequiredPermission() {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                ? Manifest.permission.READ_MEDIA_AUDIO : Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private String formatarTempo(long milissegundos) {
        if (milissegundos < 0) return "00:00";
        long totalSegundos = milissegundos / 1000;
        long minutos = totalSegundos / 60;
        long segundos = totalSegundos % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutos, segundos);
    }

    // ✅ 2. IMPLEMENTAR O MÉTODO DO LISTENER
    @Override
    public void onPlaylistCreated() {
        // Este método é chamado pelo DialogFragment quando uma playlist é criada com sucesso.
        // O LiveData já atualiza a lista de playlists automaticamente, mas podemos usar
        // este callback para ações futuras ou para logging.
        Log.d(TAG, "Callback 'onPlaylistCreated' recebido. Uma nova playlist foi adicionada.");
    }

    @Override
    public void onVolumeChanged(double v) {

    }
}

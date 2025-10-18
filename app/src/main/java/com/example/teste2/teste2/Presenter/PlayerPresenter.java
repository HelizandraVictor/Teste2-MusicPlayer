// ✅ Pacote .teste2.teste2
package com.example.teste2.teste2.Presenter;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

// ✅ Importações .teste2.teste2
import com.example.teste2.teste2.Contrato.PlayerContrato;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.service.MusicService;

import java.util.List; // ✅ Importar List

/**
 * Presenter para a lógica do Player.
 * ✅ VERSÃO CORRIGIDA: Implementa o verdadeiro fluxo MVP e corrige o crash.
 */
public class PlayerPresenter implements PlayerContrato.Presenter {

    private static final String TAG = "PlayerPresenter";
    private static final long UPDATE_INTERVAL_MS = 1000; // 1 segundo

    private PlayerContrato.View view;
    private MusicService musicService;
    private Handler handler;
    private Runnable updateProgressRunnable;

    // --- ✅✅✅ A CORREÇÃO ESTÁ AQUI ✅✅✅ ---
    // A variável 'lastMusica' que causou o crash foi declarada
    private Musica lastMusicaDisplayed;
    // ---

    private boolean isSeeking = false;

    public PlayerPresenter(PlayerContrato.View view, MusicService musicService) {
        this.view = view;
        this.musicService = musicService;
        this.handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void start() {
        if (view == null || musicService == null) {
            return;
        }

        // Sincroniza o estado inicial
        this.lastMusicaDisplayed = musicService.getCurrentMusica();
        if (this.lastMusicaDisplayed != null) {
            view.displayTrack(this.lastMusicaDisplayed);
            view.updateProgress(musicService.getCurrentPosition(), musicService.getDuration());
        }

        view.updatePlaybackState(musicService.isPlaying());
        view.updateShuffleState(musicService.isShuffleOn());
        view.updateRepeatState(musicService.getRepeatMode());

        startUpdateTask();
    }

    private void startUpdateTask() {
        if (updateProgressRunnable == null) {
            updateProgressRunnable = new Runnable() {
                @Override
                public void run() {
                    if (view != null && musicService != null && !isSeeking) {
                        try {
                            updateUi(); // Chama o método principal de atualização
                        } catch (Exception e) {
                            Log.e(TAG, "Erro no loop de atualização da UI", e);
                        }
                    }
                    if (handler != null) {
                        handler.postDelayed(this, UPDATE_INTERVAL_MS);
                    }
                }
            };
        }
        handler.removeCallbacks(updateProgressRunnable);
        handler.post(updateProgressRunnable);
    }

    private void stopUpdateTask() {
        if (handler != null && updateProgressRunnable != null) {
            handler.removeCallbacks(updateProgressRunnable);
        }
    }

    /**
     * O loop principal de atualização da UI, chamado a cada segundo.
     */
    private void updateUi() {
        if (view == null || musicService == null) return;

        Musica currentMusica = musicService.getCurrentMusica();

        // 1. Verifica se a música mudou (ex: 'Next' ou 'onCompletion')
        if (currentMusica != null && !currentMusica.equals(lastMusicaDisplayed)) {
            view.displayTrack(currentMusica);
            this.lastMusicaDisplayed = currentMusica;
        }

        // 2. Atualiza a seekbar e o tempo (mesmo que a música não mude)
        if (currentMusica != null) {
            view.updateProgress(musicService.getCurrentPosition(), musicService.getDuration());
        }

        // 3. Atualiza o botão play/pause (esta é a fonte da verdade)
        view.updatePlaybackState(musicService.isPlaying());
    }


    // --- Implementação dos Métodos de Interação ---

    @Override
    public void onPlayPauseClicked() {
        if (musicService != null) {
            musicService.togglePlayPause();
            // Força uma atualização imediata da UI
            forceUpdateUi();
        }
    }

    @Override
    public void onNextClicked() {
        if (musicService != null) {
            musicService.playNext();
            // Força uma atualização imediata da UI
            forceUpdateUi();
        }
    }

    @Override
    public void onPrevClicked() { // Nome do seu método
        if (musicService != null) {
            musicService.playPrevious();
            // Força uma atualização imediata da UI
            forceUpdateUi();
        }
    }

    @Override
    public void onShuffleClicked() {
        if (musicService != null && view != null) {
            boolean isEnabled = musicService.toggleShuffle();
            view.updateShuffleState(isEnabled);
        }
    }

    @Override
    public void onRepeatClicked() {
        if (musicService != null && view != null) {
            musicService.toggleRepeat();
            view.updateRepeatState(musicService.getRepeatMode());
        }
    }

    // --- ✅ MÉTODO NOVO (IMPLEMENTADO DA INTERFACE) ---
    // Este é o método que estava a cinzento!
    public void onTrackSelected(List<Musica> playlist, Musica musica, int position) {
        if (musicService != null && view != null) {

            // 1. Encontra a posição correta (segurança extra)
            int actualPosition = playlist.indexOf(musica);
            if (actualPosition == -1) actualPosition = position; // Usa a posição como fallback

            // 2. Diz ao serviço para tocar
            musicService.setPlaylist(playlist, actualPosition);

            // 3. Atualiza a UI imediatamente
            view.displayTrack(musica);
            view.updatePlaybackState(true); // Mostra "Pause" (otimismo)

            // 4. Atualiza o estado interno
            this.lastMusicaDisplayed = musica;

            // 5. Força o runnable a sincronizar a seekbar
            forceUpdateUi();
        }
    }

    // --- Controlo da SeekBar ---

    @Override
    public void onSeekBarStarted() {
        isSeeking = true;
    }

    @Override
    public void onSeekBarReleased(int progress) {
        if (musicService != null) {
            musicService.seekTo(progress);
        }
        isSeeking = false;
        forceUpdateUi(); // Sincroniza imediatamente
    }

    /**
     * Força o runnable 'updateUi' a correr imediatamente.
     */
    private void forceUpdateUi() {
        if (handler != null && updateProgressRunnable != null) {
            handler.removeCallbacks(updateProgressRunnable);
            // Corre imediatamente, e depois o loop normal continua
            handler.post(updateProgressRunnable);
        }
    }

    // --- Limpeza ---
    @Override
    public void destroy() {
        stopUpdateTask();
        handler = null;
        view = null;
        musicService = null;
        updateProgressRunnable = null;
    }
}
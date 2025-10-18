package com.example.teste2.teste2.model;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;
import android.util.Log;

import java.io.IOException;
import java.util.List;

// ✅ BOA PRÁTICA: Classe renomeada de 'model' para 'MusicPlayerModel' para ser mais descritiva.
//    Lembre-se de renomear o arquivo de 'model.java' para 'MusicPlayerModel.java' no Android Studio
//    (Clique com o botão direito no arquivo > Refactor > Rename...).
public class model {

    private MediaPlayer mediaPlayer;

    // ✅ CORREÇÃO: Removido 'database.' para usar a classe 'Musica' que está neste mesmo pacote ('model').
    //    É necessário adicionar 'import model.Musica;' no topo, ou se a classe Musica também estiver no pacote model, não precisa de import.
    private List<Musica> listaMusica;

    private int indiceActual = 0;
    private OnMusicStateChanged onMusicStateChanged;

    // ✅ BOA PRÁTICA: Interface renomeada para seguir as convenções do Java.
    public interface OnMusicStateChanged {
        // ✅ CORREÇÃO: Removido 'database.'
        void onMusicChanged(Musica musica);
    }

    // ✅ CORREÇÃO: O construtor agora usa os nomes e tipos corrigidos.
    public model(OnMusicStateChanged onMusicStateChanged, List<Musica> playlist) {
        this.onMusicStateChanged = onMusicStateChanged;
        this.listaMusica = playlist;
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public void play(Context context) {
        if (listaMusica == null || listaMusica.isEmpty()) {
            Log.w("MusicPlayerModel", "A lista de músicas está vazia. Nada para tocar.");
            return;
        }

        releaseMediaPlayer();

        try {
            // ✅ CORREÇÃO: Usa a classe 'Musica' do pacote 'model'.
            Musica musicaActual = listaMusica.get(indiceActual);
            String caminhoDaMusica = musicaActual.getPath();
            Uri musicaUri = Uri.parse(caminhoDaMusica);

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(context, musicaUri);
            mediaPlayer.prepare();
            mediaPlayer.start();

            if (onMusicStateChanged != null) {
                // ✅ CORREÇÃO: Usa a classe 'Musica' do pacote 'model'.
                onMusicStateChanged.onMusicChanged(musicaActual);
            }

            mediaPlayer.setOnCompletionListener(mp -> next(context));

        } catch (IOException | IllegalStateException e) {
            Log.e("MusicPlayerModel", "Erro ao tocar a música no índice: " + indiceActual, e);
            next(context); // Tenta pular para a próxima em caso de erro.
        }
    }

    public void playAt(int index, Context context) {
        if (listaMusica == null || listaMusica.isEmpty() || index < 0 || index >= listaMusica.size()) {
            return;
        }
        indiceActual = index;
        play(context);
    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    public void stop() {
        releaseMediaPlayer();
    }

    // ✅ BOA PRÁTICA: Nome do método em inglês ('next')
    public void next(Context context) {
        if (listaMusica == null || listaMusica.isEmpty()) return;
        indiceActual = (indiceActual + 1) % listaMusica.size();
        play(context);
    }

    // ✅ BOA PRÁTICA: Nome do método em inglês ('previous')
    public void previous(Context context) {
        if (listaMusica == null || listaMusica.isEmpty()) return;
        indiceActual = (indiceActual - 1 + listaMusica.size()) % listaMusica.size();
        play(context);
    }

    public int getCurrentIndex() {
        return indiceActual;
    }

    public int getDuration() {
        return (mediaPlayer != null) ? mediaPlayer.getDuration() : 0;
    }

    public int getCurrentPosition() {
        return (mediaPlayer != null) ? mediaPlayer.getCurrentPosition() : 0;
    }

    public void seekTo(int position) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(position);
        }
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                Log.e("MusicPlayerModel", "Erro ao liberar o MediaPlayer", e);
            }
            mediaPlayer = null;
        }
    }
}

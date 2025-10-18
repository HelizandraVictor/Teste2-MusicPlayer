// ✅ CORREÇÃO: Pacote está com .teste2.teste2
package com.example.teste2.teste2.service;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context; // Importado
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media.MediaBrowserServiceCompat;
import androidx.media.session.MediaButtonReceiver;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.teste2.R;

// ✅ CORREÇÃO: Importações com .teste2.teste2
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.view.MainActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MusicService extends MediaBrowserServiceCompat implements MediaPlayer.OnCompletionListener, MediaPlayer.OnPreparedListener {

    private static final String TAG = "MusicService";
    private static final String NOTIFICATION_CHANNEL_ID = "music_channel_id";
    private static final int NOTIFICATION_ID = 1;

    public static final int REPEAT_MODE_OFF = 0;
    public static final int REPEAT_MODE_ONE = 1;
    public static final int REPEAT_MODE_ALL = 2;

    private final IBinder binder = new MusicServiceBinder();
    private MediaPlayer mediaPlayer;
    private MediaSessionCompat mediaSession;

    private List<Musica> originalPlaylist = new ArrayList<>();
    private List<Musica> shuffledPlaylist = new ArrayList<>();
    private int currentTrackIndex = -1;
    private boolean isShuffleOn = false;
    private int repeatMode = REPEAT_MODE_OFF;
    private boolean isPrepared = false;

    public class MusicServiceBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        MusicServiceHolder.setInstance(this);
        createNotificationChannel();

        mediaSession = new MediaSessionCompat(this, TAG);
        mediaSession.setCallback(new MediaSessionCallback());
        mediaSession.setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS | MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS);
        setSessionToken(mediaSession.getSessionToken());
        mediaSession.setActive(true);

        mediaPlayer = new MediaPlayer();
        mediaPlayer.setOnCompletionListener(this);
        mediaPlayer.setOnPreparedListener(this);

        // --- ✅ CORREÇÃO DO ANR ---
        // Precisamos chamar startForeground() IMEDIATAMENTE.
        // Criamos uma notificação "inicial" ou "vazia" aqui.
        Notification notification = buildInitialNotification();
        startForeground(NOTIFICATION_ID, notification);
        // --- Fim da Correção ---
    }

    // --- ✅ NOVO MÉTODO AUXILIAR PARA CORRIGIR O ANR ---
    /**
     * Cria uma notificação inicial "Vazia" para o serviço de primeiro plano.
     * Isto é obrigatório para evitar o ANR (App Not Responding).
     */
    private Notification buildInitialNotification() {
        // Ação para abrir a app
        Intent openAppIntent = new Intent(this, MainActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, openAppIntent, flags);

        return new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                .setContentTitle("Serviço de música em execução")
                .setContentText("Abra a app para controlar a música")
                .setSmallIcon(R.drawable.ic_music_note)
                .setContentIntent(contentIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }


    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        if (SERVICE_INTERFACE.equals(intent.getAction())) {
            return super.onBind(intent);
        }
        return binder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MediaButtonReceiver.handleIntent(mediaSession, intent);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        MusicServiceHolder.setInstance(null);
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (mediaSession != null) {
            mediaSession.setActive(false);
            mediaSession.release();
        }
        Log.d(TAG, "MusicService destruído.");
    }

    // --- Métodos de Controle do Player ---

    public void setPlaylist(@NonNull List<Musica> playlist, int startPosition) {
        this.originalPlaylist = new ArrayList<>(playlist);
        this.shuffledPlaylist = new ArrayList<>(playlist);
        Collections.shuffle(this.shuffledPlaylist);

        if (startPosition >= 0 && startPosition < this.originalPlaylist.size()) {
            this.currentTrackIndex = startPosition;
            prepareAndPlay();
        } else {
            Log.w(TAG, "Posição inicial inválida: " + startPosition);
            this.currentTrackIndex = -1;
        }
    }

    public void togglePlayPause() {
        if (isPlaying()) {
            pauseSong();
        } else {
            playSong();
        }
    }

    public void playSong() {
        if (mediaPlayer != null && isPrepared && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            updatePlaybackState();
        } else if (getCurrentMusica() != null) {
            prepareAndPlay();
        }
    }

    public void pauseSong() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            updatePlaybackState();
        }
    }

    public void playNext() {
        List<Musica> currentList = isShuffleOn ? shuffledPlaylist : originalPlaylist;
        if (currentList == null || currentList.isEmpty()) return;

        currentTrackIndex = (currentTrackIndex + 1) % currentList.size();
        prepareAndPlay();
    }

    public void playPrevious() {
        if (mediaPlayer != null && mediaPlayer.getCurrentPosition() > 3000) {
            seekTo(0);
        } else {
            List<Musica> currentList = isShuffleOn ? shuffledPlaylist : originalPlaylist;
            if (currentList == null || currentList.isEmpty()) return;

            currentTrackIndex--;
            if (currentTrackIndex < 0) {
                currentTrackIndex = currentList.size() - 1;
            }
            prepareAndPlay();
        }
    }

    public boolean toggleShuffle() {
        isShuffleOn = !isShuffleOn;
        if (currentTrackIndex != -1) {
            Musica currentSong = originalPlaylist.get(currentTrackIndex); // Sempre usa o índice original como referência
            if (isShuffleOn) {
                Collections.shuffle(shuffledPlaylist);
                currentTrackIndex = shuffledPlaylist.indexOf(currentSong);
            } else {
                // Ao desligar, o índice já é o da lista original
            }
        }
        return isShuffleOn;
    }

    public void toggleRepeat() {
        repeatMode = (repeatMode + 1) % 3;
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.setLooping(repeatMode == REPEAT_MODE_ONE);
        }
    }

    public void seekTo(int position) {
        if (mediaPlayer != null && isPrepared) {
            mediaPlayer.seekTo(position);
            updatePlaybackState();
        }
    }

    // --- Lógica Interna de Preparação ---

    private void prepareAndPlay() {
        Musica songToPlay = getCurrentMusica();
        if (songToPlay == null || songToPlay.getPath() == null) {
            Log.e(TAG, "Música inválida ou caminho nulo. Não é possível tocar.");
            updatePlaybackState(); // Atualiza para 'stopped'
            stopForeground(true); // Remove notificação
            return;
        }

        try {
            isPrepared = false;
            mediaPlayer.reset();
            mediaPlayer.setDataSource(songToPlay.getPath());
            mediaPlayer.setLooping(repeatMode == REPEAT_MODE_ONE); // Define o loop
            mediaPlayer.prepareAsync();
            updatePlaybackState(); // Define o estado para "buffering"
            updateMetadata(songToPlay);
        } catch (IOException | IllegalStateException e) {
            Log.e(TAG, "Erro ao preparar o MediaPlayer: ", e);
            playNext();
        }
    }

    // --- Callbacks do MediaPlayer ---

    @Override
    public void onPrepared(MediaPlayer mp) {
        isPrepared = true;
        mp.start();
        updatePlaybackState();
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        // REPEAT_MODE_ONE é tratado por mediaPlayer.setLooping(true)
        if (repeatMode == REPEAT_MODE_ALL) {
            playNext();
        } else if (repeatMode == REPEAT_MODE_OFF) {
            List<Musica> currentList = isShuffleOn ? shuffledPlaylist : originalPlaylist;
            if (currentTrackIndex < currentList.size() - 1) {
                playNext();
            } else {
                pauseSong();
                seekTo(0);
            }
        }
    }

    // --- Getters para a UI ---

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public int getCurrentPosition() {
        return (mediaPlayer != null && isPrepared) ? mediaPlayer.getCurrentPosition() : 0;
    }

    public int getDuration() {
        return (mediaPlayer != null && isPrepared) ? mediaPlayer.getDuration() : 0;
    }

    public Musica getCurrentMusica() {
        List<Musica> currentList = isShuffleOn ? shuffledPlaylist : originalPlaylist;
        if (currentList != null && currentTrackIndex >= 0 && currentTrackIndex < currentList.size()) {
            return currentList.get(currentTrackIndex);
        }
        return null;
    }

    public boolean isShuffleOn() { return isShuffleOn; }
    public int getRepeatMode() { return repeatMode; }

    // --- Notificação e MediaSession ---

    @SuppressLint("ForegroundServiceType")
    private void updatePlaybackState() {
        int state = isPlaying() ? PlaybackStateCompat.STATE_PLAYING : PlaybackStateCompat.STATE_PAUSED;
        long position = getCurrentPosition();

        if (mediaSession == null) return; // Segurança

        PlaybackStateCompat.Builder stateBuilder = new PlaybackStateCompat.Builder()
                .setActions(
                        PlaybackStateCompat.ACTION_PLAY | PlaybackStateCompat.ACTION_PLAY_PAUSE |
                                PlaybackStateCompat.ACTION_PAUSE | PlaybackStateCompat.ACTION_SKIP_TO_NEXT |
                                PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS | PlaybackStateCompat.ACTION_SEEK_TO |
                                PlaybackStateCompat.ACTION_STOP
                )
                .setState(state, position, 1.0f);
        mediaSession.setPlaybackState(stateBuilder.build());

        // Atualiza a notificação
        Notification notification = buildNotification();
        if (notification != null) {
            // Atualiza a notificação (ou inicia o foreground se for a primeira vez)
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.notify(NOTIFICATION_ID, notification);
            }
        } else {
            // Se não houver música (ex: parou), remove a notificação
            stopForeground(true);
        }
    }

    private void updateMetadata(Musica song) {
        if (song == null) return;

        Bitmap defaultAlbumArt = BitmapFactory.decodeResource(getResources(), R.drawable.ic_music_note);
        buildMetadata(song, defaultAlbumArt); // Constrói com imagem padrão

        Uri albumArtUri = song.getAlbumArtUri();
        Glide.with(this)
                .asBitmap()
                .load(albumArtUri)
                .error(defaultAlbumArt)
                .into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        buildMetadata(song, resource);
                        updatePlaybackState(); // Atualiza a notificação com a nova imagem
                    }
                });
    }

    private void buildMetadata(Musica song, Bitmap albumArt) {
        MediaMetadataCompat.Builder metadataBuilder = new MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, song.getTitle())
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song.getArtist())
                .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, song.getAlbum())
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, song.getDuration())
                .putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, albumArt);
        mediaSession.setMetadata(metadataBuilder.build());
    }


    private Notification buildNotification() {
        if (mediaSession == null || mediaSession.getController() == null) return buildInitialNotification();

        MediaMetadataCompat metadata = mediaSession.getController().getMetadata();
        if (metadata == null) return buildInitialNotification(); // Retorna a notificação inicial se não houver metadados

        boolean isPlaying = isPlaying();

        NotificationCompat.Action playPauseAction = isPlaying
                ? new NotificationCompat.Action(R.drawable.ic_pause_circle, "Pause", MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PAUSE))
                : new NotificationCompat.Action(R.drawable.baseline_play_circle_24, "Play", MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PLAY));

        Intent openAppIntent = new Intent(this, MainActivity.class);
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, openAppIntent, flags);

        PendingIntent stopIntent = MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_STOP);

        Bitmap largeIcon = metadata.getBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART);
        if (largeIcon == null) {
            largeIcon = BitmapFactory.decodeResource(getResources(), R.drawable.default_album_art);
        }

        return new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
                .setContentTitle(metadata.getString(MediaMetadataCompat.METADATA_KEY_TITLE))
                .setContentText(metadata.getString(MediaMetadataCompat.METADATA_KEY_ARTIST))
                .setSubText(metadata.getString(MediaMetadataCompat.METADATA_KEY_ALBUM))
                .setSmallIcon(R.drawable.ic_music_note)
                .setLargeIcon(largeIcon)
                .setContentIntent(contentIntent)
                .setDeleteIntent(stopIntent)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .addAction(new NotificationCompat.Action(R.drawable.ic_skip_previous, "Previous", MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS)))
                .addAction(playPauseAction)
                .addAction(new NotificationCompat.Action(R.drawable.ic_skip_next, "Next", MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_SKIP_TO_NEXT)))
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setMediaSession(mediaSession.getSessionToken())
                        .setShowActionsInCompactView(0, 1, 2)
                )
                .setOnlyAlertOnce(true) // Evita que a notificação vibre/toque a cada atualização
                .setOngoing(isPlaying)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    NOTIFICATION_CHANNEL_ID, "Music Player Channel", NotificationManager.IMPORTANCE_LOW
            );
            serviceChannel.setDescription("Canal para a notificação do player de música");
            serviceChannel.setSound(null, null);
            serviceChannel.setVibrationPattern(null);
            getSystemService(NotificationManager.class).createNotificationChannel(serviceChannel);
        }
    }

    // --- Callbacks do MediaSession ---
    private class MediaSessionCallback extends MediaSessionCompat.Callback {
        @Override public void onPlay() { playSong(); }
        @Override public void onPause() { pauseSong(); }
        @Override public void onSkipToNext() { playNext(); }
        @Override public void onSkipToPrevious() { playPrevious(); }
        @Override public void onSeekTo(long pos) { seekTo((int) pos); }
        @Override public void onStop() {
            pauseSong();
            stopForeground(true);
            stopSelf();
        }
    }

    // --- Métodos Obrigatórios do MediaBrowserServiceCompat ---
    @Nullable @Override public BrowserRoot onGetRoot(@NonNull String clientPackageName, int clientUid, @Nullable Bundle rootHints) { return new BrowserRoot("media_root_id", null); }
    @Override public void onLoadChildren(@NonNull String parentId, @NonNull Result<List<MediaBrowserCompat.MediaItem>> result) { result.sendResult(null); }
}
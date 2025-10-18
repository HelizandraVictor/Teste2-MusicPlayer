package com.example.teste2.teste2.Repository;

import android.app.Application;
import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.teste2.teste2.model.Musica;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repositório para gerenciar a busca de músicas do dispositivo.
 * Isola a fonte de dados (MediaStore) do resto do aplicativo.
 * ✅ VERSÃO FINAL E OTIMIZADA: Usa Executor para evitar ANRs e busca o 'albumId' para as capas.
 */
public class MusicRepository {

    private static final String TAG = "MusicRepository";

    private final Application application;
    private final MutableLiveData<List<Musica>> deviceSongs = new MutableLiveData<>();
    // ✅ Chave para evitar o ANR: cria uma thread dedicada para operações pesadas.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    // ✅ Handler para postar resultados de volta para a Main Thread (UI Thread) de forma segura.
    private final Handler handler = new Handler(Looper.getMainLooper());

    public MusicRepository(Application application) {
        this.application = application;
    }

    /**
     * Retorna o LiveData que a UI (ViewModel/Activity) observa para receber a lista de músicas.
     */
    public LiveData<List<Musica>> getDeviceSongs() {
        return deviceSongs;
    }

    /**
     * Inicia a busca por músicas em uma thread de background para não travar a UI.
     * Esta é a única função pública que a ViewModel deve chamar para carregar as músicas.
     */
    public void loadAllDeviceSongs() {
        // A tarefa pesada (fetchSongsFromMediaStore) é executada na thread do executor.
        executor.execute(() -> {
            List<Musica> songList = fetchSongsFromMediaStore();
            // Quando a tarefa termina, o resultado é postado de volta para a UI thread.
            handler.post(() -> deviceSongs.setValue(songList));
        });
    }

    /**
     * O método principal que consulta o MediaStore do Android para encontrar os arquivos de áudio.
     * Este método é privado e só é chamado pela thread de trabalho.
     */
    private List<Musica> fetchSongsFromMediaStore() {
        List<Musica> songList = new ArrayList<>();
        ContentResolver contentResolver = application.getContentResolver();

        // Para Android 10 (Q) e superior, a URI preferida é esta
        Uri musicUri = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);

        // ✅ PROJECTION ATUALIZADA: Inclui todas as colunas necessárias.
        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.ALBUM_ID, // <<< A coluna para a capa do álbum
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA, // Path do arquivo
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.YEAR,
                MediaStore.Audio.Media.TRACK
        };

        // Filtro para pegar apenas arquivos de música (e não toques, alarmes, etc.)
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";

        // Ordena as músicas por título em ordem alfabética, ignorando maiúsculas/minúsculas.
        String sortOrder = MediaStore.Audio.Media.TITLE_KEY + " ASC";

        // Usar try-with-resources para garantir que o Cursor é fechado automaticamente.
        try (Cursor cursor = contentResolver.query(musicUri, projection, selection, null, sortOrder)) {
            // Verifica se o cursor é válido e se contém pelo menos uma linha.
            if (cursor != null && cursor.moveToFirst()) {
                // Pega os "índices" das colunas antes do loop para otimizar o desempenho.
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
                int albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID);
                int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);
                int yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR);
                int trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK);

                do {
                    // Extrai os dados do cursor para cada música
                    long id = cursor.getLong(idColumn);
                    String title = cursor.getString(titleColumn);
                    String artist = cursor.getString(artistColumn);
                    String album = cursor.getString(albumColumn);
                    long albumId = cursor.getLong(albumIdColumn);
                    long duration = cursor.getLong(durationColumn);
                    String path = cursor.getString(pathColumn);
                    long dateAdded = cursor.getLong(dateAddedColumn);
                    int year = cursor.getInt(yearColumn);
                    int trackNumber = cursor.getInt(trackColumn);

                    // Tratamento para artistas desconhecidos para uma UI mais limpa.
                    if (artist == null || artist.isEmpty() || artist.equals("<unknown>")) {
                        artist = "Artista Desconhecido";
                    }

                    // Cria um novo objeto Musica com todos os dados
                    Musica musica = new Musica(
                            title,
                            artist,
                            album,
                            albumId, // ✅ Passa o ID do álbum para o construtor
                            duration,
                            path,
                            dateAdded,
                            year,
                            trackNumber
                    );
                    // Importante: Definir o ID que vem do MediaStore, pois ele não está no construtor.
                    musica.id = id;

                    songList.add(musica);

                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            // Logar qualquer exceção que possa ocorrer durante a consulta ao MediaStore.
            Log.e(TAG, "Erro ao buscar músicas do MediaStore", e);
        }

        Log.i(TAG, "Busca finalizada. Músicas encontradas: " + songList.size());
        return songList;
    }

    /**
     * ✅ BOA PRÁTICA: Método para limpar os recursos quando o repositório não for mais necessário.
     * Pode ser chamado no onCleared() da ViewModel que detém este repositório.
     */
    public void cleanup() {
        if (!executor.isShutdown()) {
            executor.shutdown();
            Log.d(TAG, "ExecutorService foi desligado.");
        }
    }
}

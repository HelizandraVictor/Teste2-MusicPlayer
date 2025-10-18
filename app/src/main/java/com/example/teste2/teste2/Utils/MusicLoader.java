package com.example.teste2.teste2.Utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.example.teste2.teste2.model.Musica;

/**
 * Classe utilitária responsável por carregar metadados de músicas do MediaStore do Android.
 * ✅ VERSÃO FINAL: Otimizada, segura e com o construtor de Musica corrigido.
 */
public class MusicLoader {

    private static final String TAG = "MusicLoader";

    private static List<Musica> cacheMusicas = null;

    /**
     * Carrega as músicas do dispositivo, usando um cache para performance.
     * @param context Contexto da aplicação.
     * @return Uma lista de objetos Musica.
     */
    public static synchronized List<Musica> carregarMusicas(Context context) {
        if (cacheMusicas != null) {
            Log.d(TAG, "Retornando " + cacheMusicas.size() + " músicas do cache.");
            return new ArrayList<>(cacheMusicas);
        }

        List<Musica> listaMusicas = new ArrayList<>();
        ContentResolver contentResolver = context.getContentResolver();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

        // ✅ 1. PROJEÇÃO CORRIGIDA: Adicionado MediaStore.Audio.Media.ALBUM_ID para buscar o ID da capa do álbum.
        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.ALBUM_ID, // ID do álbum para a capa
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA, // O caminho (path) do arquivo
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.YEAR,
                MediaStore.Audio.Media.TRACK // Número da faixa
        };

        // Filtra músicas com pelo menos 1 minuto de duração para evitar toques e outros sons curtos.
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0 AND " + MediaStore.Audio.Media.DURATION + " >= 60000";
        String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";

        // Usando try-with-resources para garantir que o Cursor seja fechado automaticamente.
        try (Cursor cursor = contentResolver.query(uri, projection, selection, null, sortOrder)) {
            if (cursor != null && cursor.moveToFirst()) {
                // Pega os índices das colunas uma vez, para performance.
                int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
                int albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID); // Índice da coluna do ID do álbum
                int durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);
                int yearColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR);
                int trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK);

                do {
                    String path = cursor.getString(pathColumn);
                    // Validação essencial: se o ficheiro não existe, a música é inútil.
                    if (path == null || !new File(path).exists()) {
                        continue;
                    }

                    // Extração dos dados do cursor
                    long id = cursor.getLong(idColumn);
                    String title = cursor.getString(titleColumn);
                    String artist = cursor.getString(artistColumn);
                    String album = cursor.getString(albumColumn);
                    long albumId = cursor.getLong(albumIdColumn); // ✅ 2. Extrai o ID do álbum.
                    Long duration = cursor.getLong(durationColumn);
                    Long dateAdded = cursor.getLong(dateAddedColumn);
                    int year = cursor.getInt(yearColumn);
                    int trackNumberRaw = cursor.getInt(trackColumn);

                    // Tratamento dos dados para evitar valores nulos ou inválidos.
                    String finalTitle = (title == null || title.trim().isEmpty()) ? "Título Desconhecido" : title.trim();
                    String finalArtist = (artist == null || artist.trim().isEmpty() || artist.equals("<unknown>")) ? "Artista Desconhecido" : artist.trim();
                    String finalAlbum = (album == null || album.trim().isEmpty()) ? "Álbum Desconhecido" : album.trim();
                    Integer finalYear = (year > 0) ? year : 0;
                    Integer finalTrackNumber = (trackNumberRaw > 0) ? trackNumberRaw % 1000 : 0; // Converte 1001 para 1, 2004 para 4

                    // ✅✅✅ 3. ERRO CORRIGIDO AQUI ✅✅✅
                    // O construtor agora é chamado com todos os 9 parâmetros, na ordem correta, incluindo o 'albumId'.
                    Musica musica = new Musica(
                            finalTitle,
                            finalArtist,
                            finalAlbum,
                            albumId, // O parâmetro em falta foi adicionado.
                            duration,
                            path,
                            dateAdded,
                            finalYear,
                            finalTrackNumber
                    );

                    musica.setId(id);
                    listaMusicas.add(musica);

                } while (cursor.moveToNext());
            } else {
                Log.w(TAG, "Cursor nulo ou vazio. Nenhuma música encontrada ou permissão negada.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar músicas do MediaStore.", e);
        }

        cacheMusicas = new ArrayList<>(listaMusicas);
        Log.d(TAG, "Total de músicas carregadas: " + listaMusicas.size());
        return listaMusicas;
    }

    /**
     * Limpa o cache de músicas, forçando um recarregamento na próxima chamada de carregarMusicas().
     */
    public static synchronized void limparCache() {
        cacheMusicas = null;
        Log.d(TAG, "Cache de músicas foi limpo.");
    }
}

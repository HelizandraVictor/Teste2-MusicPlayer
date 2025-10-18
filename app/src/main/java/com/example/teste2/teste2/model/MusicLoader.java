package com.example.teste2.teste2.model;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsável por carregar as músicas do armazenamento do dispositivo.
 * ✅ VERSÃO FINAL E CORRIGIDA: Coleta o ALBUM_ID e usa o construtor correto de Musica.
 */
public class MusicLoader {
    private static final String TAG = "MusicLoader";

    private static List<Musica> cacheMusicas = null;

    /**
     * Carrega todas as músicas do dispositivo, utilizando um cache para eficiência.
     * @param context Contexto da aplicação.
     * @return Lista de objetos Musica encontrados.
     */
    public static synchronized List<Musica> carregarMusicas(Context context) {
        if (cacheMusicas != null && !cacheMusicas.isEmpty()) {
            Log.d(TAG, "Retornando " + cacheMusicas.size() + " músicas do cache.");
            return new ArrayList<>(cacheMusicas);
        }

        List<Musica> musicas = new ArrayList<>();
        Cursor cursor = null;

        try {
            ContentResolver contentResolver = context.getContentResolver();
            Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

            // ✅ 1. PROJEÇÃO CORRIGIDA: Adicionado MediaStore.Audio.Media.ALBUM_ID
            String[] projection = {
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.ALBUM_ID, // ID do álbum para a capa
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.DATA, // O caminho do arquivo
                    MediaStore.Audio.Media.DATE_ADDED,
                    MediaStore.Audio.Media.YEAR,
                    MediaStore.Audio.Media.TRACK, // Número da faixa
            };

            String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0 AND " + MediaStore.Audio.Media.DURATION + " >= 60000"; // Pelo menos 1 minuto
            String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";

            cursor = contentResolver.query(uri, projection, selection, null, sortOrder);

            if (cursor == null) {
                Log.e(TAG, "A consulta ao MediaStore retornou um cursor nulo.");
                return musicas;
            }

            if (!cursor.moveToFirst()) {
                Log.w(TAG, "Nenhuma música encontrada no dispositivo.");
                return musicas;
            }

            Log.d(TAG, "Encontradas " + cursor.getCount() + " músicas no dispositivo.");

            // Índices das colunas
            int idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            int titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
            int artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
            int albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
            int albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID); // Índice da coluna do ID do álbum
            int durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
            int dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
            int dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);
            int yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR);
            int trackCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK);

            do {
                // Extração dos dados do cursor
                long id = cursor.getLong(idCol);
                String titulo = cursor.getString(titleCol);
                String artista = cursor.getString(artistCol);
                String album = cursor.getString(albumCol);
                long albumId = cursor.getLong(albumIdCol); // ✅ 2. Extrai o ID do álbum
                long duracao = cursor.getLong(durationCol);
                String caminho = cursor.getString(dataCol);
                long dataAdicao = cursor.getLong(dateAddedCol);
                int ano = cursor.getInt(yearCol);
                int numeroFaixaCursor = cursor.getInt(trackCol); // ex: 1001, 2004

                // Tratamento dos dados
                if (caminho == null || !new File(caminho).exists()) {
                    Log.w(TAG, "Arquivo não encontrado, pulando: " + caminho);
                    continue;
                }

                String finalTitulo = (titulo == null || titulo.trim().isEmpty()) ? "Título Desconhecido" : titulo.trim();
                String finalArtista = (artista == null || artista.trim().isEmpty() || artista.equals("<unknown>")) ? "Artista Desconhecido" : artista.trim();
                String finalAlbum = (album == null || album.trim().isEmpty()) ? "Álbum Desconhecido" : album.trim();
                Integer finalAno = (ano > 0) ? ano : 0;
                Integer numeroFaixa = (numeroFaixaCursor > 0) ? numeroFaixaCursor % 1000 : 0; // Converte 1001 para 1

                // ✅✅✅ 3. ERRO CORRIGIDO AQUI ✅✅✅
                // O construtor agora é chamado com todos os 9 parâmetros, na ordem correta.
                Musica musica = new Musica(finalTitulo, finalArtista, finalAlbum, albumId, duracao, caminho, dataAdicao, finalAno, numeroFaixa);

                musica.setId(id); // O ID do Room pode ser diferente do ID do MediaStore
                musicas.add(musica);

            } while (cursor.moveToNext());

            Log.d(TAG, "Carregamento concluído com sucesso. Total de músicas: " + musicas.size());
            cacheMusicas = new ArrayList<>(musicas);

        } catch (Exception e) {
            Log.e(TAG, "Ocorreu um erro inesperado ao carregar as músicas.", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return musicas;
    }

    /**
     * Limpa o cache de músicas. Chame este método se precisar forçar um recarregamento.
     */
    public static synchronized void limparCache() {
        cacheMusicas = null;
        Log.d(TAG, "Cache de músicas foi limpo.");
    }
}

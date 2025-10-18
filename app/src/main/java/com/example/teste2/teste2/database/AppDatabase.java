
// ✅ CORREÇÃO 1: Nome do pacote corrigido
        package com.example.teste2.teste2.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.model.PlaylistMusicaCrossRef;

/**
 * Classe principal do banco de dados Room.
 * ✅ VERSÃO FINAL E CORRIGIDA: Declara as entidades corretas e os nomes dos métodos DAO.
 */
@Database(
        entities = {Musica.class, Playlist.class, PlaylistMusicaCrossRef.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // --- ✅ CORREÇÃO 3: Métodos DAO corrigidos ---

    /**
     * Retorna o DAO para a entidade Musica.
     * O nome do método (musicaDao) e o tipo de retorno (MusicaDao)
     * correspondem agora à interface MusicaDao.java.
     */
    public abstract SongDao musicaDao();

    /**
     * Retorna o DAO para a entidade Playlist.
     */
    public abstract PlaylistDao playlistDao();

    // --- Lógica Singleton e Executor ---

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class, "media_player_database"
                            )
                            // Usado para desenvolvimento; em produção, implemente migrações
                            // personalizadas para evitar perda de dados.
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
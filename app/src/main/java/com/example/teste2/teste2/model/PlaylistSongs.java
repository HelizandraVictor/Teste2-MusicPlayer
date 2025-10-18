package com.example.teste2.teste2.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Esta classe representa a tabela de ligação (junção) N-para-N
 * entre Playlists e Músicas.
 * Cada linha nesta tabela significa "esta música pertence a esta playlist".
 * A exclusão cascata (`onDelete = ForeignKey.CASCADE`) garante que as relações
 * sejam removidas automaticamente se a playlist ou música associada for deletada.
 */
@Entity(
        tableName = "playlist_songs",
        primaryKeys = {"playlistId", "songId"},
        indices = {
                @Index(value = {"playlistId"}),
                @Index(value = {"songId"})
        },
        foreignKeys = {
                @ForeignKey(
                        entity = Playlist.class,
                        parentColumns = "id",
                        childColumns = "playlistId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Musica.class,
                        parentColumns = "id",
                        childColumns = "songId",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class PlaylistSongs {

    /** Armazena o ID da Playlist (chave estrangeira). */
    public long playlistId;

    /** Armazena o ID da Música (chave estrangeira). */
    public long songId;

    /**
     * Construtor para criar a ligação entre uma música e uma playlist.
     * @param playlistId O ID da playlist (deve ser válido e existente).
     * @param songId O ID da música (deve ser válido e existente).
     * @throws IllegalArgumentException se os IDs forem negativos.
     */
    public PlaylistSongs(long playlistId, long songId) {
        if (playlistId < 0 || songId < 0) {
            throw new IllegalArgumentException("IDs não podem ser negativos: playlistId=" + playlistId + ", songId=" + songId);
        }
        this.playlistId = playlistId;
        this.songId = songId;
    }

    // --- GETTERS E SETTERS ---

    /**
     * Retorna o ID da playlist associada.
     * @return O ID da playlist.
     */
    public long getPlaylistId() {
        return playlistId;
    }

    /**
     * Define o ID da playlist associada.
     * @param playlistId O novo ID da playlist.
     * @throws IllegalArgumentException se o ID for negativo.
     */
    public void setPlaylistId(long playlistId) {
        if (playlistId < 0) {
            throw new IllegalArgumentException("ID da playlist não pode ser negativo: " + playlistId);
        }
        this.playlistId = playlistId;
    }

    /**
     * Retorna o ID da música associada.
     * @return O ID da música.
     */
    public long getSongId() {
        return songId;
    }

    /**
     * Define o ID da música associada.
     * @param songId O novo ID da música.
     * @throws IllegalArgumentException se o ID for negativo.
     */
    public void setSongId(long songId) {
        if (songId < 0) {
            throw new IllegalArgumentException("ID da música não pode ser negativo: " + songId);
        }
        this.songId = songId;
    }

    // --- OVERRIDES ---

    @Override
    public String toString() {
        return "PlaylistSongs{playlistId=" + playlistId + ", songId=" + songId + "}";
    }
}
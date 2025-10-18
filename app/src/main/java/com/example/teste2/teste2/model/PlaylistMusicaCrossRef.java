package com.example.teste2.teste2.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

import java.util.Objects;

/**
 * Representa a tabela de associação Muitos-para-Muitos entre Playlist e Musica.
 * ✅ VERSÃO FINAL CORRIGIDA: Chave estrangeira aponta para 'playlistId' em vez de 'id'.
 */
@Entity(
        tableName = "playlist_musica_cross_ref",
        primaryKeys = {"playlistId", "musicaId"},
        foreignKeys = {
                @ForeignKey(
                        entity = Playlist.class,
                        // ✅ CORRIGIDO: O campo na classe Playlist chama-se 'playlistId'.
                        parentColumns = "playlistId",
                        childColumns = "playlistId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Musica.class,
                        // Assumindo que a classe Musica também usa 'musicaId' como chave primária.
                        // Se usar 'id', mantenha "id" aqui.
                        parentColumns = "id",
                        childColumns = "musicaId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"playlistId"}),
                @Index(value = {"musicaId"})
        }
)
public class PlaylistMusicaCrossRef {

    public long playlistId;
    public long musicaId;

    public PlaylistMusicaCrossRef(long playlistId, long musicaId) {
        this.playlistId = playlistId;
        this.musicaId = musicaId;
    }

    // Getters e Setters
    public long getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(long playlistId) {
        this.playlistId = playlistId;
    }

    public long getMusicaId() {
        return musicaId;
    }

    public void setMusicaId(long musicaId) {
        this.musicaId = musicaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlaylistMusicaCrossRef that = (PlaylistMusicaCrossRef) o;
        return playlistId == that.playlistId && musicaId == that.musicaId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(playlistId, musicaId);
    }
}

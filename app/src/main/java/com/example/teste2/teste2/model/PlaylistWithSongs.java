package com.example.teste2.teste2.model;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;
import java.util.List;

/**
 * Classe de relação que representa uma Playlist com sua lista de Músicas.
 * Usada pelo Room para buscar ambos os objetos em uma única consulta atômica.
 * ✅ VERSÃO FINAL E CORRIGIDA.
 */
public class PlaylistWithSongs {

    // A anotação @Embedded inclui todos os campos da entidade Playlist aqui.
    @Embedded
    public Playlist playlist;

    // A anotação @Relation define a relação Muitos-para-Muitos.
    @Relation(
            // ✅ CORRIGIDO: A coluna de ID na entidade Playlist agora se chama 'playlistId'.
            parentColumn = "playlistId",
            entity = Musica.class,
            entityColumn = "id", // Assumindo que a chave primária de 'Musica' se chama 'id'.
            associateBy = @Junction(
                    value = PlaylistMusicaCrossRef.class,
                    parentColumn = "playlistId",
                    entityColumn = "musicaId"
            )
    )
    public List<Musica> songs;

    // --- Getters e Setters (opcionais, mas boa prática) ---

    public Playlist getPlaylist() {
        return playlist;
    }

    public void setPlaylist(Playlist playlist) {
        this.playlist = playlist;
    }

    public List<Musica> getSongs() {
        return songs;
    }

    public void setSongs(List<Musica> songs) {
        this.songs = songs;
    }
}

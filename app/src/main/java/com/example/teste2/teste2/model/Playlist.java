package com.example.teste2.teste2.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entidade que representa uma playlist na tabela 'playlists' do banco de dados Room.
 * Implementa Serializable para poder ser passada entre Activities.
 * ✅ VERSÃO FINAL: Simplificada, robusta e com construtores e getters corrigidos.
 */
@Entity(tableName = "playlists")
public class Playlist implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long playlistId; // Renomeado de 'id' para 'playlistId' para maior clareza

    @NonNull
    private String name;

    private String description; // Pode ser nulo

    private long createdAt;

    private long updatedAt;

    private int songCount;

    private boolean isFavorite;

    /**
     * Construtor principal usado pelo Room e pelo código.
     * Define todos os campos necessários para criar uma instância válida.
     */
    public Playlist(@NonNull String name) {
        this.name = name.trim();
        this.description = null; // Inicializa como null, pode ser definido depois
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
        this.songCount = 0; // Inicializa com zero, atualizado ao adicionar músicas
        this.isFavorite = false; // Padrão como não favorito
    }

    /**
     * Construtor de conveniência para criar uma NOVA playlist com apenas um nome.
     * Anotado com @Ignore para que o Room não tente usá-lo para ler do banco.
     */
    @Ignore
    public Playlist(int i, @NonNull String name, boolean b, int i1) {
        this(name); // Chama o construtor principal
    }

    /**
     * Construtor vazio necessário para algumas operações (como deletar pelo objeto).
     * O Room irá ignorá-lo para leitura/escrita.
     */
    @Ignore
    public Playlist() {
        this.name = ""; // Valor padrão para evitar null
        this.description = null;
        this.createdAt = 0L;
        this.updatedAt = 0L;
        this.songCount = 0;
        this.isFavorite = false;
    }

    // --- GETTERS E SETTERS ---

    public long getPlaylistId() {
        return playlistId;
    }

    public void setPlaylistId(long playlistId) {
        this.playlistId = playlistId;
    }

    @NonNull
    public String getName() {
        return name != null ? name : "";
    }

    public void setName(@NonNull String name) {
        this.name = name != null ? name.trim() : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getSongCount() {
        return songCount;
    }

    public void setSongCount(int songCount) {
        this.songCount = songCount;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }



    // --- OVERRIDES ---

    @Override
    public String toString() {
        return "Playlist{" +
                "id=" + playlistId +
                ", name='" + name + '\'' +
                ", songCount=" + songCount +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Playlist playlist = (Playlist) o;
        // Se ambos os objetos já foram salvos no banco, compara pelo ID.
        if (playlistId != 0 && playlist.playlistId != 0) {
            return playlistId == playlist.playlistId;
        }
        // Se forem objetos novos, compara pelo nome e data de criação.
        return createdAt == playlist.createdAt && name.equals(playlist.name);
    }

    @Override
    public int hashCode() {
        // Usa o ID para o hash se ele existir, senão usa uma combinação de nome e data.
        return Objects.hash(playlistId != 0 ? playlistId : name, playlistId != 0 ? 0 : createdAt);
    }

    // ✅ CORREÇÃO: O método 'getId()' que estava vazio e era redundante foi removido.
}

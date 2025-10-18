package com.example.teste2.teste2.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;

/**
 * Entidade que representa uma música no banco de dados Room.
 * Implementa Serializable para facilitar a passagem entre atividades.
 * ✅ VERSÃO FINAL E CORRIGIDA: Compatibilidade com a classe Musica corrigida.
 */
@Entity(tableName = "songs")
public class Song implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;
    private String artist;
    private String album;
    private long duration; // Duração em milissegundos
    private String path;
    private long dateAdded;

    // Construtor padrão para o Room
    public Song() {
        this.dateAdded = System.currentTimeMillis();
    }

    // Construtor completo usado internamente ou em testes
    @Ignore
    public Song(String title, String artist, String album, long duration, String path) {
        this.title = title != null ? title.trim() : "Título Desconhecido";
        this.artist = artist != null ? artist.trim() : "Artista Desconhecido";
        this.album = album != null ? album.trim() : "Álbum Desconhecido";
        this.duration = duration > 0 ? duration : 0L;
        this.path = path != null ? path.trim() : "";
        this.dateAdded = System.currentTimeMillis();
    }

    // --- Getters e Setters ---

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title != null ? title.trim() : this.title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist != null ? artist.trim() : this.artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album != null ? album.trim() : this.album; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration > 0 ? duration : this.duration; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path != null ? path.trim() : this.path; }

    public long getDateAdded() { return dateAdded; }
    public void setDateAdded(long dateAdded) { this.dateAdded = dateAdded > 0 ? dateAdded : this.dateAdded; }

    /**
     * Retorna a duração formatada no padrão "minutos:segundos".
     */
    @Ignore
    public String getDurationFormatted() {
        if (duration <= 0) {
            return "0:00";
        }
        long totalSeconds = duration / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    /**
     * Verifica se a música tem os campos essenciais (título e caminho).
     */
    @Ignore
    public boolean isValid() {
        return title != null && !title.trim().isEmpty() &&
                path != null && !path.trim().isEmpty();
    }

    /**
     * Converte esta instância de Song para um objeto Musica (para compatibilidade).
     */
    @Ignore
    public Musica toMusica() {
        // ✅✅✅ ERRO CORRIGIDO AQUI ✅✅✅
        // Chamando o construtor de Musica com os 9 parâmetros esperados.
        // Como Song não tem 'albumId', 'year' e 'trackNumber', passamos valores padrão.
        Musica musica = new Musica(
                getTitle(),
                getArtist(),
                getAlbum(),
                0L, // albumId
                getDuration(),
                getPath(),
                getDateAdded(),
                0, // year
                0  // trackNumber
        );
        musica.setId(getId());
        return musica;
    }

    /**
     * Converte um objeto Musica para um objeto Song.
     */
    @Ignore
    public static Song fromMusica(Musica musica) {
        if (musica == null) {
            return new Song("Inválido", "Inválido", "Inválido", 0, "");
        }
        // ✅ CORRIGIDO: Usando o construtor correto de Song
        Song song = new Song(
                musica.getTitle(),
                musica.getArtist(),
                musica.getAlbum(),
                musica.getDuration() != null ? musica.getDuration() : 0L,
                musica.getPath()
        );
        // Também transferimos o ID e a data, se existirem.
        song.setId(musica.getId());
        if (musica.getDateAdded() != null) {
            song.setDateAdded(musica.getDateAdded());
        }
        return song;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%s)", title, artist, getDurationFormatted());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        // Compara por ID se ambos forem maiores que zero, senão compara pelo caminho do arquivo.
        if (id > 0 && song.id > 0) {
            return id == song.id;
        }
        return Objects.equals(path, song.path);
    }

    @Override
    public int hashCode() {
        // Usa o path para gerar o hashCode, pois é mais consistente antes de salvar no banco.
        return Objects.hash(path);
    }
}

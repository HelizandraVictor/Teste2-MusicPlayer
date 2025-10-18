package com.example.teste2.teste2.model;

import android.content.ContentUris;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entidade que representa uma música no banco de dados Room e no aplicativo.
 * ✅ VERSÃO FINAL CORRIGIDA: Adicionado construtor vazio para o Room.
 */
@Entity(tableName = "musica")
public class Musica implements Serializable {

    @PrimaryKey(autoGenerate = false)
    public long id;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @NonNull
    @ColumnInfo(name = "artist")
    private String artist;

    @ColumnInfo(name = "album")
    private String album;

    @ColumnInfo(name = "album_id")
    private Long albumId;

    @ColumnInfo(name = "duration")
    private Long duration;

    @NonNull
    @ColumnInfo(name = "path", index = true)
    private String path;

    @ColumnInfo(name = "date_added")
    private Long dateAdded;

    @ColumnInfo(name = "year")
    private Integer year;

    @ColumnInfo(name = "track_number")
    private Integer trackNumber;

    // --- CONSTRUTORES ---

    /**
     * ✅ CORRIGIDO: Construtor público e vazio que o Room precisa para instanciar a entidade.
     * O Room usará este construtor para criar o objeto e depois preencherá os campos.
     */
    public Musica() {
        // Inicializações são para segurança, o Room irá sobrescrevê-las.
        this.title = "";
        this.artist = "";
        this.album = "";
        this.albumId = 0L;
        this.duration = 0L;
        this.path = "";
        this.dateAdded = 0L;
        this.year = 0;
        this.trackNumber = 0;
    }

    /**
     * Construtor de conveniência para criar NOVAS músicas no seu código.
     * Marcado com @Ignore para que o Room não tente usá-lo.
     */
    @Ignore
    public Musica(@NonNull String title, @NonNull String artist, String album, Long albumId, Long duration,
                  @NonNull String path, Long dateAdded, Integer year, Integer trackNumber) {
        this.title = title.trim();
        this.artist = artist.trim();
        this.album = album != null ? album.trim() : "";
        this.albumId = albumId != null ? albumId : 0L;
        this.duration = duration != null ? duration : 0L;
        this.path = path.trim();
        this.dateAdded = dateAdded != null ? dateAdded : System.currentTimeMillis();
        this.year = year != null ? year : 0;
        this.trackNumber = trackNumber != null ? trackNumber : 0;
    }

    // --- GETTERS E SETTERS ---

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(@NonNull String title) { this.title = title != null ? title.trim() : ""; }

    @NonNull
    public String getArtist() { return artist != null ? artist : ""; }
    public void setArtist(@NonNull String artist) { this.artist = artist != null ? artist.trim() : ""; }

    public String getAlbum() { return album != null ? album : ""; }
    public void setAlbum(String album) { this.album = album != null ? album.trim() : ""; }

    public Long getAlbumId() { return albumId != null ? albumId : 0L; }
    public void setAlbumId(Long albumId) { this.albumId = albumId != null ? albumId : 0L; }

    public Long getDuration() { return duration != null ? duration : 0L; }
    public void setDuration(Long duration) { this.duration = duration != null ? duration : 0L; }

    @NonNull
    public String getPath() { return path != null ? path : ""; }
    public void setPath(@NonNull String path) { this.path = path != null ? path.trim() : ""; }

    public Long getDateAdded() { return dateAdded != null ? dateAdded : 0L; }
    public void setDateAdded(Long dateAdded) { this.dateAdded = dateAdded != null ? dateAdded : 0L; }

    public Integer getYear() { return year != null ? year : 0; }
    public void setYear(Integer year) { this.year = year != null ? year : 0; }

    public Integer getTrackNumber() { return trackNumber != null ? trackNumber : 0; }
    public void setTrackNumber(Integer trackNumber) { this.trackNumber = trackNumber != null ? trackNumber : 0; }

    @Ignore
    public Uri getAlbumArtUri() {
        if (albumId == null || albumId <= 0) {
            return null;
        }
        try {
            Uri sArtworkUri = Uri.parse("content://media/external/audio/albumart");
            return ContentUris.withAppendedId(sArtworkUri, albumId);
        } catch (Exception e) {
            return null;
        }
    }

    // --- MÉTODOS EQUALS, HASHCODE, TOSTRING ---
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Musica musica = (Musica) o;
        if (id > 0 && musica.id > 0) {
            return id == musica.id;
        }
        return path.equals(musica.path);
    }

    @Override
    public int hashCode() { return Objects.hash(path); }

    @NonNull
    @Override
    public String toString() {
        return "Musica{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", artist='" + artist + '\'' +
                ", albumId=" + albumId +
                '}';
    }
}

package com.example.teste2.teste2.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entidade que representa uma música na tabela 'songs' do banco de dados Room.
 * Usada para armazenar metadados de músicas no aplicativo.
 */
@Entity(tableName = "songs")
public class SongEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "title")
    @NonNull
    private String title = "";

    @ColumnInfo(name = "artist")
    @NonNull
    private String artist = "";

    @ColumnInfo(name = "album")
    @NonNull
    private String album = "";

    @ColumnInfo(name = "path")
    @NonNull
    private String path = "";

    @ColumnInfo(name = "duration")
    private Long duration; // Alterado para Long para consistência com migrações

    @ColumnInfo(name = "album_art")
    private String albumArt;

    @ColumnInfo(name = "track_number")
    private Integer trackNumber; // Alterado para Integer para consistência

    @ColumnInfo(name = "file_size")
    private Long fileSize; // Alterado para Long para consistência

    @ColumnInfo(name = "date_added")
    private Long dateAdded; // Alterado para Long para consistência

    @ColumnInfo(name = "play_count")
    private int playCount = 0;

    @ColumnInfo(name = "is_favorite")
    private boolean isFavorite = false;

    // Construtores
    public SongEntity() {
        // Construtor vazio para o Room
    }

    public SongEntity(@NonNull String title, @NonNull String artist, @NonNull String album,
                      @NonNull String path, Long duration, String albumArt) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.path = path;
        this.duration = duration != null ? duration : 0L;
        this.albumArt = albumArt;
        this.dateAdded = System.currentTimeMillis();
        this.trackNumber = 0;
        this.fileSize = 0L;
        this.playCount = 0;
        this.isFavorite = false;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    @NonNull
    public String getArtist() {
        return artist;
    }

    public void setArtist(@NonNull String artist) {
        this.artist = artist;
    }

    @NonNull
    public String getAlbum() {
        return album;
    }

    public void setAlbum(@NonNull String album) {
        this.album = album;
    }

    @NonNull
    public String getPath() {
        return path;
    }

    public void setPath(@NonNull String path) {
        this.path = path;
    }

    public Long getDuration() {
        return duration != null ? duration : 0L;
    }

    public void setDuration(Long duration) {
        this.duration = duration != null ? duration : 0L;
    }

    public String getAlbumArt() {
        return albumArt;
    }

    public void setAlbumArt(String albumArt) {
        this.albumArt = albumArt;
    }

    public Integer getTrackNumber() {
        return trackNumber != null ? trackNumber : 0;
    }

    public void setTrackNumber(Integer trackNumber) {
        this.trackNumber = trackNumber != null ? trackNumber : 0;
    }

    public Long getFileSize() {
        return fileSize != null ? fileSize : 0L;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize != null ? fileSize : 0L;
    }

    public Long getDateAdded() {
        return dateAdded != null ? dateAdded : 0L;
    }

    public void setDateAdded(Long dateAdded) {
        this.dateAdded = dateAdded != null ? dateAdded : System.currentTimeMillis();
    }

    public int getPlayCount() {
        return playCount;
    }

    public void setPlayCount(int playCount) {
        this.playCount = Math.max(0, playCount); // Garante que não seja negativo
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        this.isFavorite = favorite;
    }
}
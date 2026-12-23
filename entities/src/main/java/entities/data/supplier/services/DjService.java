package entities.data.supplier.services;

import entities.data.users.Supplier;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="dj_services")
@PrimaryKeyJoinColumn(name="service_id")
public class DjService extends ServiceType{
    private static final long serialVersionUID = 1L;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="dj_playlist",
            joinColumns = @JoinColumn(name="service_id")
    )
    private Set<String> songs = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name="dj_genres",
            joinColumns = @JoinColumn(name="service_id")
    )
    private Set<String> genres = new HashSet<>();

    //ctors
    public DjService() {
    }

    public DjService(String name, Set<String> songs, Set<String> genres,
                     Supplier supplier) {
        super(ServiceCategory.DJ, name,supplier);
        this.songs = songs;
        this.genres = genres;
    }

    //getters/setters
    public Set<String> getSongs() {
        return songs;
    }

    public void setSongs(Set<String> songs) {
        this.songs = songs;
    }

    public Set<String> getGenres() {
        return genres;
    }

    public void setGenres(Set<String> genres) {
        this.genres = genres;
    }

    //funcs
    public void addSong(String song) {
        this.songs.add(song);
    }

    public void removeSong(String song) {
        this.songs.remove(song);
    }

    public void addGenre(String genre) {
        this.genres.add(genre);
    }

    public void removeGenre(String genre) {
        this.genres.remove(genre);
    }
}

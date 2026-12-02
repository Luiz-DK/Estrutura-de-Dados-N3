package playlist.dlist;

/** Dado armazenado em cada nó da lista. */
public class Track {
    private final int id;
    private final String title;
    private final String artist;
    private final int seconds;

    public Track(int id, String title, String artist, int seconds) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.seconds = seconds;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getSeconds() { return seconds; }
}

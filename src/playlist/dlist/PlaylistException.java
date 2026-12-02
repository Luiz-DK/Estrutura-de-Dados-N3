package playlist.dlist;

/** Erro de regra de negócio, tratado pela interface (nunca derruba o programa). */
public class PlaylistException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PlaylistException(String message) { super(message); }
}

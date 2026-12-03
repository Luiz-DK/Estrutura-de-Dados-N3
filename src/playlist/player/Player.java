package playlist.player;

import playlist.dlist.DoublyLinkedList;
import playlist.dlist.Node;
import playlist.dlist.PlaylistException;
import playlist.dlist.Track;

import java.util.List;

/** Lógica da aplicação: reprodutor de mídia sobre a lista duplamente encadeada. */
public class Player {
    private final DoublyLinkedList list = new DoublyLinkedList();
    private Node current;
    private boolean loop;
    private int nextId = 1;

    public int count() { return list.size(); }
    public boolean isEmpty() { return list.isEmpty(); }
    public boolean isLoop() { return loop; }
    public void toggleLoop() { loop = !loop; }
    public List<Track> forward() { return list.forward(); }
    public List<Track> backward() { return list.backward(); }

    public static String format(int sec) {
        return String.format("%02d:%02d", sec / 60, sec % 60);
    }

    /** Adiciona uma faixa na cabeça ou na cauda, validando a entrada. */
    public int add(String title, String artist, int seconds, boolean atHead) {
        if (title == null || title.trim().isEmpty())
            throw new PlaylistException("O título não pode ser vazio.");
        if (artist == null || artist.trim().isEmpty())
            throw new PlaylistException("O artista não pode ser vazio.");
        if (seconds <= 0)
            throw new PlaylistException("A duração deve ser maior que zero.");
        Track t = new Track(nextId, title.trim(), artist.trim(), seconds);
        Node n = atHead ? list.insertHead(t) : list.insertTail(t);
        if (current == null) current = n;
        nextId++;
        return t.getId();
    }

    /** Exclui uma faixa; se for a atual, o cursor passa ao próximo (ou ao anterior, se era a cauda). */
    public void delete(int id) {
        if (list.isEmpty()) throw new PlaylistException("A playlist está vazia.");
        Node n = list.find(id);
        if (n == null) throw new PlaylistException("Faixa não encontrada.");
        if (n == current) {
            // Deve ser feito antes do unlink, que zera prev/next do nó. Fica null se a lista esvaziar.
            current = (n.getNext() != null) ? n.getNext() : n.getPrev();
        }
        list.unlink(n);
    }

    // O cursor referencia o nó, não a posição: reordenar não o invalida.
    public void moveUp(int id) { list.moveUp(id); }
    public void moveDown(int id) { list.moveDown(id); }

    public Track current() {
        if (current == null) throw new PlaylistException("A playlist está vazia.");
        return current.getData();
    }

    /** ID da faixa atual, ou 0 se a playlist estiver vazia (IDs reais começam em 1). */
    public int currentId() { return current == null ? 0 : current.getData().getId(); }

    /** Avança usando next; com loop, volta à cabeça no fim. */
    public Track next() {
        if (current == null) throw new PlaylistException("A playlist está vazia.");
        if (current.getNext() != null) {
            current = current.getNext();
        } else if (loop) {
            current = list.getHead();
        } else {
            throw new PlaylistException("Fim da playlist (ative o loop para recomeçar).");
        }
        return current.getData();
    }

    /** Retrocede usando prev; com loop, vai para a cauda no início. */
    public Track previous() {
        if (current == null) throw new PlaylistException("A playlist está vazia.");
        if (current.getPrev() != null) {
            current = current.getPrev();
        } else if (loop) {
            current = list.getTail();
        } else {
            throw new PlaylistException("Já está na primeira faixa (ative o loop para ir à última).");
        }
        return current.getData();
    }

    /** Posiciona o cursor numa faixa pelo ID. */
    public Track select(int id) {
        if (list.isEmpty()) throw new PlaylistException("A playlist está vazia.");
        Node n = list.find(id);
        if (n == null) throw new PlaylistException("Faixa não encontrada.");
        current = n;
        return n.getData();
    }
}

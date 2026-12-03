package playlist.dlist;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista Duplamente Encadeada implementada manualmente, com nós e referências
 * explícitas (sem java.util.LinkedList como motor da estrutura).
 * As coleções do Java só aparecem nos métodos de exibição.
 */
public class DoublyLinkedList {
    private Node head;
    private Node tail;
    private int size;

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public Node getHead() { return head; }
    public Node getTail() { return tail; }

    /** Inserção na cabeça em O(1). */
    public Node insertHead(Track t) {
        Node n = new Node(t);
        n.next = head;
        if (head != null) {
            head.prev = n;
        } else {
            tail = n;
        }
        head = n;
        size++;
        return n;
    }

    /** Inserção na cauda em O(1). */
    public Node insertTail(Track t) {
        Node n = new Node(t);
        n.prev = tail;
        if (tail != null) {
            tail.next = n;
        } else {
            head = n;
        }
        tail = n;
        size++;
        return n;
    }

    /** Busca linear por ID em O(n); devolve null se não achar. */
    public Node find(int id) {
        for (Node n = head; n != null; n = n.next) {
            if (n.getData().getId() == id) return n;
        }
        return null;
    }

    /**
     * Remove um nó arbitrário já conhecido, ajustando prev/next dos vizinhos
     * e head/tail quando o nó está nas pontas. O(1).
     */
    public void unlink(Node n) {
        if (n.prev != null) {
            n.prev.next = n.next;
        } else {
            head = n.next;
        }
        if (n.next != null) {
            n.next.prev = n.prev;
        } else {
            tail = n.prev;
        }
        n.prev = null;
        n.next = null;
        size--;
    }

    /** Localiza por ID (O(n)) e remove o nó (O(1)). */
    public void remove(int id) {
        if (isEmpty()) throw new PlaylistException("A playlist está vazia.");
        Node n = find(id);
        if (n == null) throw new PlaylistException("Faixa não encontrada.");
        unlink(n);
    }

    /**
     * Troca dois nós vizinhos religando apenas ponteiros (os dados não são copiados).
     * Pré-condição: a.next == b.
     */
    private void swapAdjacent(Node a, Node b) {
        Node pa = a.prev;
        Node nb = b.next;
        b.prev = pa;
        if (pa != null) pa.next = b; else head = b;
        b.next = a;
        a.prev = b;
        a.next = nb;
        if (nb != null) nb.prev = a; else tail = a;
    }

    /** Sobe a faixa uma posição (em direção à cabeça). */
    public void moveUp(int id) {
        Node n = find(id);
        if (n == null) throw new PlaylistException("Faixa não encontrada.");
        if (n.prev == null) throw new PlaylistException("A faixa já é a primeira da playlist.");
        swapAdjacent(n.prev, n);
    }

    /** Desce a faixa uma posição (em direção à cauda). */
    public void moveDown(int id) {
        Node n = find(id);
        if (n == null) throw new PlaylistException("Faixa não encontrada.");
        if (n.next == null) throw new PlaylistException("A faixa já é a última da playlist.");
        swapAdjacent(n, n.next);
    }

    /** Percurso da cabeça à cauda (usa next). */
    public List<Track> forward() {
        List<Track> out = new ArrayList<>();
        for (Node n = head; n != null; n = n.next) out.add(n.getData());
        return out;
    }

    /** Percurso da cauda à cabeça (usa prev). */
    public List<Track> backward() {
        List<Track> out = new ArrayList<>();
        for (Node n = tail; n != null; n = n.prev) out.add(n.getData());
        return out;
    }
}

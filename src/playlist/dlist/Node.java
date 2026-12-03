package playlist.dlist;

/**
 * Nó da lista duplamente encadeada: dado + referências para anterior e próximo.
 * As referências são package-private de propósito: só a {@link DoublyLinkedList}
 * pode religar nós; o restante do código apenas as lê pelos getters.
 */
public class Node {
    private final Track data;
    Node prev;
    Node next;

    Node(Track data) { this.data = data; }

    public Track getData() { return data; }
    public Node getPrev() { return prev; }
    public Node getNext() { return next; }
}

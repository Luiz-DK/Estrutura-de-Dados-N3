package playlist.test;

import playlist.dlist.DoublyLinkedList;
import playlist.dlist.PlaylistException;
import playlist.dlist.Track;
import playlist.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Testes simples sem dependências externas. Execute: java -cp out playlist.test.Tests */
public class Tests {
    static int passed = 0;

    static void check(boolean cond, String name) {
        if (!cond) throw new AssertionError("FALHOU: " + name);
        passed++;
    }

    static List<Integer> ids(List<Track> ts) {
        List<Integer> out = new ArrayList<>();
        for (Track t : ts) out.add(t.getId());
        return out;
    }

    static Track tr(int id) { return new Track(id, "t", "a", 10); }

    static DoublyLinkedList build(int n) {
        DoublyLinkedList l = new DoublyLinkedList();
        for (int i = 1; i <= n; i++) l.insertTail(tr(i));
        return l;
    }

    static boolean throwsPl(Runnable r) {
        try { r.run(); return false; } catch (PlaylistException e) { return true; }
    }

    public static void main(String[] args) {
        // lista vazia
        DoublyLinkedList e = new DoublyLinkedList();
        check(throwsPl(() -> e.remove(1)), "remove em vazia");
        check(e.forward().isEmpty() && e.backward().isEmpty(), "percursos vazios");

        // inserção + bidirecional
        DoublyLinkedList l = build(3);
        l.insertHead(tr(0));
        check(ids(l.forward()).equals(Arrays.asList(0, 1, 2, 3)), "forward");
        check(ids(l.backward()).equals(Arrays.asList(3, 2, 1, 0)), "backward");

        // remoção de cabeça, meio e cauda
        for (int id = 1; id <= 3; id++) {
            DoublyLinkedList m = build(3);
            m.remove(id);
            List<Integer> f = ids(m.forward());
            List<Integer> b = ids(m.backward());
            for (int i = 0; i < f.size(); i++)
                check(f.get(i).equals(b.get(b.size() - 1 - i)), "consistência após remover " + id);
            check(m.size() == 2, "tamanho após remover " + id);
        }
        DoublyLinkedList one = build(1);
        one.remove(1);
        check(one.isEmpty() && one.getHead() == null && one.getTail() == null, "esvaziar");
        check(throwsPl(() -> build(2).remove(9)), "ID inexistente");

        // mover
        DoublyLinkedList mv = build(4);
        mv.moveUp(3);
        check(ids(mv.forward()).equals(Arrays.asList(1, 3, 2, 4)), "moveUp");
        mv.moveDown(3);
        mv.moveDown(3);
        check(ids(mv.forward()).equals(Arrays.asList(1, 2, 4, 3)), "moveDown");
        check(ids(mv.backward()).equals(Arrays.asList(3, 4, 2, 1)), "backward após mover");
        check(mv.getTail().getData().getId() == 3, "tail após mover");
        check(throwsPl(() -> mv.moveUp(1)), "moveUp na cabeça");
        check(throwsPl(() -> mv.moveDown(3)), "moveDown na cauda");

        // player: navegação e loop
        Player p = new Player();
        check(throwsPl(p::next), "next vazio");
        p.add("A", "x", 10, false);
        p.add("B", "x", 10, false);
        check(p.next().getTitle().equals("B"), "next -> B");
        check(throwsPl(p::next), "fim sem loop");
        p.toggleLoop();
        check(p.next().getTitle().equals("A"), "loop -> A");
        check(p.previous().getTitle().equals("B"), "loop reverso -> B");

        // player: excluir atual
        Player q = new Player();
        q.add("A", "x", 10, false);
        q.add("B", "x", 10, false);
        q.delete(1);
        check(q.current().getTitle().equals("B"), "cursor após excluir atual");
        q.delete(2);
        check(throwsPl(q::current), "vazia: current");
        check(throwsPl(() -> q.delete(5)), "delete em vazia");

        // validação
        Player v = new Player();
        check(throwsPl(() -> v.add("", "x", 10, false)), "título vazio");
        check(throwsPl(() -> v.add("a", " ", 10, false)), "artista vazio");
        check(throwsPl(() -> v.add("a", "b", 0, false)), "duração 0");

        System.out.println("OK: " + passed + " verificações passaram.");
    }
}

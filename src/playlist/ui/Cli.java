package playlist.ui;

import playlist.dlist.PlaylistException;
import playlist.dlist.Track;
import playlist.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Interface de usuário em terminal (CLI com menu numérico). */
public class Cli {
    private final Player player;
    private final Scanner in = new Scanner(System.in);

    public Cli(Player player) { this.player = player; }

    /** Lê uma linha; devolve null em EOF (evita loop infinito e exceção). */
    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    /** Lê um inteiro validado; lança PlaylistException se não for número. */
    private Integer readInt(String prompt) {
        String txt = readLine(prompt);
        if (txt == null) return null;
        try {
            return Integer.parseInt(txt);
        } catch (NumberFormatException e) {
            throw new PlaylistException("\"" + txt + "\" não é um número inteiro válido.");
        }
    }

    private void menu() {
        System.out.println("\n===== REPRODUTOR DE MÍDIA (Lista Duplamente Encadeada) =====");
        System.out.println("Faixas: " + player.count() + " | Loop: " + (player.isLoop() ? "ON" : "OFF"));
        if (!player.isEmpty()) {
            Track t = player.current();
            System.out.println("♪ Atual: " + describe(t));
        }
        System.out.println("1) Adicionar faixa no fim      2) Adicionar faixa no início");
        System.out.println("3) Próxima >>                  4) Anterior <<");
        System.out.println("5) Tocar faixa por ID          6) Excluir faixa");
        System.out.println("7) Subir faixa                 8) Descer faixa");
        System.out.println("9) Exibir playlist (-> e <-)   10) Ligar/desligar loop");
        System.out.println("0) Sair");
    }

    private String describe(Track t) {
        return "#" + t.getId() + " " + t.getTitle() + " — " + t.getArtist()
                + " [" + Player.format(t.getSeconds()) + "]";
    }

    private String chain(List<Track> tracks, int cur) {
        List<String> parts = new ArrayList<>();
        for (Track t : tracks) {
            parts.add((t.getId() == cur ? "▶" : "") + "[#" + t.getId() + " " + t.getTitle() + "]");
        }
        return "nil ⇄ " + String.join(" ⇄ ", parts) + " ⇄ nil";
    }

    private void show() {
        if (player.isEmpty()) {
            System.out.println("(playlist vazia)");
            return;
        }
        int cur = player.currentId();
        System.out.println("Início → fim: " + chain(player.forward(), cur));
        System.out.println("Fim → início: " + chain(player.backward(), cur));
        System.out.println();
        int i = 1;
        for (Track t : player.forward()) {
            System.out.println((t.getId() == cur ? "▶ " : "  ") + i++ + ". " + describe(t));
        }
    }

    /** Executa o ciclo do menu. */
    public void run() {
        while (true) {
            menu();
            String op = readLine("Escolha: ");
            if (op == null) {
                System.out.println("\nEntrada encerrada. Saindo.");
                return;
            }
            try {
                if (!handle(op)) return;
            } catch (PlaylistException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
    }

    /** Trata uma opção; devolve false para encerrar o programa. */
    private boolean handle(String op) {
        switch (op) {
            case "1": return add(false);
            case "2": return add(true);
            case "3": System.out.println("♪ Tocando: " + describe(player.next())); return true;
            case "4": System.out.println("♪ Tocando: " + describe(player.previous())); return true;
            case "5": {
                Integer id = readInt("ID da faixa: ");
                if (id == null) return false;
                System.out.println("♪ Tocando: " + describe(player.select(id)));
                return true;
            }
            case "6": {
                Integer id = readInt("ID da faixa a excluir: ");
                if (id == null) return false;
                player.delete(id);
                System.out.println("OK: faixa excluída.");
                show();
                return true;
            }
            case "7": {
                Integer id = readInt("ID da faixa a subir: ");
                if (id == null) return false;
                player.moveUp(id);
                System.out.println("OK: faixa movida para cima.");
                show();
                return true;
            }
            case "8": {
                Integer id = readInt("ID da faixa a descer: ");
                if (id == null) return false;
                player.moveDown(id);
                System.out.println("OK: faixa movida para baixo.");
                show();
                return true;
            }
            case "9": show(); return true;
            case "10":
                player.toggleLoop();
                System.out.println("OK: loop " + (player.isLoop() ? "ligado." : "desligado."));
                return true;
            case "0": System.out.println("Até logo!"); return false;
            default: System.out.println("ERRO: opção inválida."); return true;
        }
    }

    private boolean add(boolean atHead) {
        String title = readLine("Título: ");
        if (title == null) return false;
        String artist = readLine("Artista: ");
        if (artist == null) return false;
        Integer sec = readInt("Duração (segundos): ");
        if (sec == null) return false;
        int id = player.add(title, artist, sec, atHead);
        System.out.println("OK: faixa #" + id + " adicionada.");
        return true;
    }
}

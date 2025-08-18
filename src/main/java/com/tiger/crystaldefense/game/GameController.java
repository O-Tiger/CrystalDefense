package com.tiger.crystaldefense.game;

import org.bukkit.entity.Player;
import java.util.List;

public class GameController {
    private GameMode mode;
    private String arena;
    private List<Player> players;

    public GameController(String arena, GameMode mode, List<Player> players) {
        this.arena = arena;
        this.mode = mode;
        this.players = players;
    }

    public boolean start() {
        if (mode == GameMode.SOLO && players.size() > 1) {
            for (Player p : players) {
                p.sendMessage("§cO modo Solo só pode ser iniciado com 1 jogador.");
            }
            return false;
        }
        // Lógica para iniciar as waves e spawns dependendo do modo
        return true;
    }
}

package br.ecq.Economy.listeners;

import br.ecq.Economy.EcqEconomyPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    private final EcqEconomyPlugin plugin;

    public JoinListener(EcqEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getAccountManager().hasAccount(event.getPlayer())) {
            plugin.getAccountManager().createAccount(event.getPlayer());
        }
    }
}
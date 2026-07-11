package br.ecq.Economy.commands;

import br.ecq.Economy.EcqEconomyPlugin;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PayCommand implements CommandExecutor {

    private final EcqEconomyPlugin plugin;

    public PayCommand(EcqEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Apenas jogadores podem usar este comando.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("ecqeconomy.pay")) {
            player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(plugin.getConfigManager().color("&cUso: /pay <jogador> <valor>"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            player.sendMessage(plugin.getConfigManager().getMessage("player-not-found"));
            return true;
        }

        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(plugin.getConfigManager().getMessage("pay-self"));
            return true;
        }

        double amount = parseAmount(args[1]);
        if (amount <= 0) {
            player.sendMessage(plugin.getConfigManager().getMessage("invalid-amount"));
            return true;
        }

        if (amount < plugin.getConfigManager().getMinPayAmount()) {
            player.sendMessage(plugin.getConfigManager().getMessage("amount-too-low")
                    .replace("{amount}", plugin.getVaultEconomy().format(plugin.getConfigManager().getMinPayAmount())));
            return true;
        }

        if (amount > plugin.getConfigManager().getMaxPayAmount()) {
            player.sendMessage(plugin.getConfigManager().getMessage("amount-too-high")
                    .replace("{amount}", plugin.getVaultEconomy().format(plugin.getConfigManager().getMaxPayAmount())));
            return true;
        }

        if (!plugin.getAccountManager().has(player, amount)) {
            player.sendMessage(plugin.getConfigManager().getMessage("insufficient-funds")
                    .replace("{amount}", plugin.getVaultEconomy().format(plugin.getAccountManager().getBalance(player))));
            return true;
        }

        plugin.getAccountManager().withdraw(player, amount);
        plugin.getAccountManager().deposit(target, amount);

        String formatted = plugin.getVaultEconomy().format(amount);
        String targetName = target.getName() != null ? target.getName() : args[0];

        player.sendMessage(plugin.getConfigManager().getMessage("pay-sent")
                .replace("{amount}", formatted)
                .replace("{player}", targetName));

        if (target.isOnline()) {
            target.getPlayer().sendMessage(plugin.getConfigManager().getMessage("pay-received")
                    .replace("{amount}", formatted)
                    .replace("{player}", player.getName()));
        }

        return true;
    }

    private double parseAmount(String input) {
        try {
            return plugin.getAccountManager().round(Double.parseDouble(input.replace(",", ".")));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
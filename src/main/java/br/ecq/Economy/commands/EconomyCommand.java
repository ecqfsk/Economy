package br.ecq.Economy.commands;

import br.ecq.Economy.EcqEconomyPlugin;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class EconomyCommand implements CommandExecutor, TabCompleter {

    private final EcqEconomyPlugin plugin;

    public EconomyCommand(EcqEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return handleBalance(sender, null);
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "bal":
            case "balance":
            case "saldo":
                return handleBalance(sender, args.length > 1 ? args[1] : null);
            case "pay":
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Apenas jogadores podem usar /money pay.");
                    return true;
                }
                return new PayCommand(plugin).onCommand(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
            case "give":
                return handleGive(sender, args);
            case "take":
                return handleTake(sender, args);
            case "set":
                return handleSet(sender, args);
            case "top":
                return handleTop(sender, args);
            case "reload":
                return handleReload(sender);
            default:
                return handleBalance(sender, args[0]);
        }
    }

    private boolean handleBalance(CommandSender sender, String targetName) {
        if (targetName == null) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Uso: /money <jogador>");
                return true;
            }
            Player player = (Player) sender;
            if (!player.hasPermission("ecqeconomy.use")) {
                player.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
                return true;
            }
            ensureAccount(player);
            player.sendMessage(plugin.getConfigManager().getMessage("balance-self")
                    .replace("{amount}", plugin.getVaultEconomy().format(plugin.getAccountManager().getBalance(player))));
            return true;
        }

        if (!sender.hasPermission("ecqeconomy.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(plugin.getConfigManager().getMessage("player-not-found"));
            return true;
        }

        ensureAccount(target);
        String name = target.getName() != null ? target.getName() : targetName;
        sender.sendMessage(plugin.getConfigManager().getMessage("balance-other")
                .replace("{player}", name)
                .replace("{amount}", plugin.getVaultEconomy().format(plugin.getAccountManager().getBalance(target))));
        return true;
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ecqeconomy.give")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(plugin.getConfigManager().color("&cUso: /money give <jogador> <valor>"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        double amount = parseAmount(args[2]);
        if (amount <= 0) {
            sender.sendMessage(plugin.getConfigManager().getMessage("invalid-amount"));
            return true;
        }

        ensureAccount(target);
        plugin.getAccountManager().deposit(target, amount);

        String name = target.getName() != null ? target.getName() : args[1];
        sender.sendMessage(plugin.getConfigManager().getMessage("give-success")
                .replace("{player}", name)
                .replace("{amount}", plugin.getVaultEconomy().format(amount)));
        return true;
    }

    private boolean handleTake(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ecqeconomy.take")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(plugin.getConfigManager().color("&cUso: /money take <jogador> <valor>"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        double amount = parseAmount(args[2]);
        if (amount <= 0) {
            sender.sendMessage(plugin.getConfigManager().getMessage("invalid-amount"));
            return true;
        }

        ensureAccount(target);
        if (!plugin.getAccountManager().withdraw(target, amount)) {
            sender.sendMessage(plugin.getConfigManager().getMessage("insufficient-funds")
                    .replace("{amount}", plugin.getVaultEconomy().format(plugin.getAccountManager().getBalance(target))));
            return true;
        }

        String name = target.getName() != null ? target.getName() : args[1];
        sender.sendMessage(plugin.getConfigManager().getMessage("take-success")
                .replace("{player}", name)
                .replace("{amount}", plugin.getVaultEconomy().format(amount)));
        return true;
    }

    private boolean handleSet(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ecqeconomy.set")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(plugin.getConfigManager().color("&cUso: /money set <jogador> <valor>"));
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        double amount = parseAmount(args[2]);
        if (amount < 0) {
            sender.sendMessage(plugin.getConfigManager().getMessage("invalid-amount"));
            return true;
        }

        ensureAccount(target);
        plugin.getAccountManager().setBalance(target, amount);

        String name = target.getName() != null ? target.getName() : args[1];
        sender.sendMessage(plugin.getConfigManager().getMessage("set-success")
                .replace("{player}", name)
                .replace("{amount}", plugin.getVaultEconomy().format(amount)));
        return true;
    }

    private boolean handleTop(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ecqeconomy.top")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }

        int limit = 10;
        if (args.length > 1) {
            try {
                limit = Math.min(50, Math.max(1, Integer.parseInt(args[1])));
            } catch (NumberFormatException ignored) {
                sender.sendMessage(plugin.getConfigManager().getMessage("invalid-amount"));
                return true;
            }
        }

        List<Map.Entry<UUID, Double>> top = plugin.getAccountManager().getTopBalances(limit);
        if (top.isEmpty()) {
            sender.sendMessage(plugin.getConfigManager().getMessage("top-empty"));
            return true;
        }

        sender.sendMessage(plugin.getConfigManager().getMessage("top-header"));
        int position = 1;
        for (Map.Entry<UUID, Double> entry : top) {
            OfflinePlayer offline = Bukkit.getOfflinePlayer(entry.getKey());
            String name = offline.getName() != null ? offline.getName() : entry.getKey().toString();
            sender.sendMessage(plugin.getConfigManager().getMessage("top-entry")
                    .replace("{position}", String.valueOf(position++))
                    .replace("{player}", name)
                    .replace("{amount}", plugin.getVaultEconomy().format(entry.getValue())));
        }
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("ecqeconomy.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission"));
            return true;
        }
        plugin.reload();
        sender.sendMessage(plugin.getConfigManager().color("&aConfig recarregada!"));
        return true;
    }

    private void ensureAccount(OfflinePlayer player) {
        if (!plugin.getAccountManager().hasAccount(player)) {
            plugin.getAccountManager().createAccount(player);
        }
    }

    private double parseAmount(String input) {
        try {
            return plugin.getAccountManager().round(Double.parseDouble(input.replace(",", ".")));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(Arrays.asList("balance", "top"));
            if (sender.hasPermission("ecqeconomy.pay")) {
                subs.add("pay");
            }
            if (sender.hasPermission("ecqeconomy.give")) {
                subs.add("give");
            }
            if (sender.hasPermission("ecqeconomy.take")) {
                subs.add("take");
            }
            if (sender.hasPermission("ecqeconomy.set")) {
                subs.add("set");
            }
            if (sender.hasPermission("ecqeconomy.admin")) {
                subs.add("reload");
            }
            return filter(subs, args[0]);
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("give") || sub.equals("take") || sub.equals("set") || sub.equals("pay") || sub.equals("balance")) {
                return filter(Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .collect(Collectors.toList()), args[1]);
            }
        }

        return new ArrayList<>();
    }

    private List<String> filter(List<String> options, String input) {
        String lower = input.toLowerCase();
        return options.stream()
                .filter(option -> option.toLowerCase().startsWith(lower))
                .collect(Collectors.toList());
    }
}
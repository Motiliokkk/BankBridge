package com.bankbridge;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatListener implements Listener {

    private static final Map<UUID, Double> pendingBalanceChecks = new HashMap<>();
    private static final Pattern BALANCE_PATTERN = Pattern.compile("\\b(\\d+(?:\\.\\d+)?)\\b");

    public static void expectBalance(Player player, double amount) {
        pendingBalanceChecks.put(player.getUniqueId(), amount);
        player.getServer().getScheduler().runTaskLater(
                player.getServer().getPluginManager().getPlugin("BankBridge"),
                () -> pendingBalanceChecks.remove(player.getUniqueId()),
                200L
        );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChat(AsyncPlayerChatEvent event) {
        Player p = event.getPlayer();
        UUID uuid = p.getUniqueId();
        if (!pendingBalanceChecks.containsKey(uuid)) return;

        String message = event.getMessage();
        // Ищем первое число в сообщении (баланс)
        Matcher m = BALANCE_PATTERN.matcher(message);
        if (m.find()) {
            double balance = Double.parseDouble(m.group(1));
            double amount = pendingBalanceChecks.remove(uuid);
            if (balance >= amount) {
                // Снимаем с банка через консоль
                p.getServer().dispatchCommand(p.getServer().getConsoleSender(),
                        "money remove \"" + p.getName() + "\" " + (int) amount);
                // Добавляем в кошелёк через Vault
                BankBridge.getEconomy().depositPlayer(p, amount);
                p.sendMessage("§aTransferred " + amount + " from bank account to wallet.");
            } else {
                p.sendMessage("§cInsufficient funds in bank account! Your balance: " + balance);
            }
        }
    }
}
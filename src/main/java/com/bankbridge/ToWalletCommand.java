package com.bankbridge;

import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class ToWalletCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this.");
            return true;
        }
        if (args.length != 1) {
            p.sendMessage(ChatColor.RED + "Usage: /towallet <amount>");
            return true;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[0]);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            p.sendMessage(ChatColor.RED + "Invalid amount.");
            return true;
        }

        // Регистрируем ожидание ответа
        BalanceInterceptor.expectBalance(p, amount);

        // Отправляем команду /money от имени игрока
        boolean wasOp = p.isOp();
        p.setOp(true);
        p.performCommand("money");
        p.setOp(wasOp);

        p.sendMessage(ChatColor.YELLOW + "Checking bank balance...");
        return true;
    }
}
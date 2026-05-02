package com.bankbridge;

import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class ToBankCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage(ChatColor.RED + "Only players can use.");
            return true;
        }
        if (args.length != 1) {
            p.sendMessage(ChatColor.RED + "Usage: /tobank <amount>");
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

        // Проверяем кошелёк
        if (BankBridge.getEconomy().getBalance(p) < amount) {
            p.sendMessage(ChatColor.RED + "Not enough money in wallet!");
            return true;
        }

        // Снимаем с кошелька
        BankBridge.getEconomy().withdrawPlayer(p, amount);

        // Выполняем команду пополнения банка от имени игрока с OP
        boolean wasOp = p.isOp();
        p.setOp(true);
        p.performCommand("money add " + (int) amount);
        p.setOp(wasOp);

        p.sendMessage(ChatColor.GREEN + "Transferred " + amount + " from wallet to bank.");
        return true;
    }
}
package com.bankbridge;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BalanceInterceptor extends PacketAdapter {

    private static final Map<UUID, Double> pending = new HashMap<>();
    private static final Pattern BALANCE_PATTERN = Pattern.compile("\\b(\\d+(?:\\.\\d+)?)\\b");

    public BalanceInterceptor(Plugin plugin) {
        super(plugin, PacketType.Play.Server.SYSTEM_CHAT);
    }

    public static void expectBalance(Player player, double amount) {
        pending.put(player.getUniqueId(), amount);
        // Удаляем запись через 10 секунд (200 тиков)
        player.getServer().getScheduler().runTaskLater(
                BankBridge.getInstance(),
                () -> pending.remove(player.getUniqueId()),
                200L
        );
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        Player p = event.getPlayer();
        UUID uuid = p.getUniqueId();
        if (!pending.containsKey(uuid)) return;

        WrappedChatComponent component = event.getPacket().getChatComponents().read(0);
        if (component == null) return;

        // Пытаемся получить текст из JSON (более надёжно)
        String json = component.getJson();
        if (json == null || json.isEmpty()) return;

        // Упрощённая очистка JSON для извлечения числа
        String plainText = json.replaceAll("\\{\"text\":\"(.*?)\"}", "$1");
        Matcher m = BALANCE_PATTERN.matcher(plainText);
        if (m.find()) {
            double balance = Double.parseDouble(m.group(1));
            double amount = pending.remove(uuid);
            if (balance >= amount) {
                // Снятие с банка
                boolean wasOp = p.isOp();
                p.setOp(true);
                p.performCommand("money remove " + (int) amount);
                p.setOp(wasOp);
                // Зачисление в кошелёк
                BankBridge.getEconomy().depositPlayer(p, amount);
                p.sendMessage("§aTransferred " + amount + " from bank account to wallet.");
            } else {
                p.sendMessage("§cInsufficient funds in bank account! Your balance: " + balance);
            }
        }
    }
}
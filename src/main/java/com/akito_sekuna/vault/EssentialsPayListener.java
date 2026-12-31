package com.akito_sekuna.vault;

import com.akito_sekuna.core.api.IEconomyAPI;
import net.essentialsx.api.v2.events.PreTransactionEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Makes EssentialsX /pay follow the whole-number rule. Essentials never sends the paid amount
 * through Vault, it rewrites both balances, so the amount has to be checked before it starts.
 * Only registered when EssentialsX has this event (2.22.0+).
 */
public class EssentialsPayListener implements Listener {

    private final Main plugin;

    public EssentialsPayListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPay(PreTransactionEvent event) {
        BigDecimal amount = event.getAmount();
        if (amount.compareTo(BigDecimal.ONE) < 0) {
            event.setCancelled(true);
            IEconomyAPI economy = plugin.getCoreAPI().getEconomy();
            event.getRequester().getSender().sendMessage(
                    Component.text("The minimum payment is " + economy.format(1) + ".", NamedTextColor.RED));
            return;
        }
        event.setAmount(amount.setScale(0, RoundingMode.HALF_UP));
    }
}

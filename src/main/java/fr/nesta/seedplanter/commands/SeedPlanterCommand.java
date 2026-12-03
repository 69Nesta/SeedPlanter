package fr.nesta.seedplanter.commands;

import fr.nesta.seedplanter.SeedPlanterItem;
import fr.nesta.seedplanter.SeedPlanterPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;

public final class SeedPlanterCommand implements TabExecutor {

    private final SeedPlanterPlugin plugin;

    public SeedPlanterCommand(SeedPlanterPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("seedplanter.reload")) {
                sender.sendMessage(plugin.message("no-permission"));
                return true;
            }
            plugin.reloadSettings();
            sender.sendMessage(plugin.message("reloaded"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.message("players-only"));
            return true;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!plugin.getAllowedItems().contains(item.getType())) {
            player.sendMessage(plugin.message("wrong-item"));
            return true;
        }

        ItemStack updated = item.clone();
        if (SeedPlanterItem.isSeedPlanter(plugin, updated)) {
            SeedPlanterItem.remove(plugin, updated);
            player.sendMessage(plugin.message("removed"));
        } else {
            SeedPlanterItem.apply(plugin, updated);
            player.sendMessage(plugin.message("added"));
        }
        player.getInventory().setItemInMainHand(updated);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("seedplanter.reload") && "reload".startsWith(args[0].toLowerCase())) {
            return List.of("reload");
        }
        return Collections.emptyList();
    }
}

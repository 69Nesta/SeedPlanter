package fr.nesta.seedplanter;

import fr.nesta.seedplanter.commands.SeedPlanterCommand;
import fr.nesta.seedplanter.listeners.PlanterListener;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class SeedPlanterPlugin extends JavaPlugin {

    private NamespacedKey itemKey;
    private Set<Material> allowedItems = Collections.emptySet();

    @Override
    public void onEnable() {
        itemKey = new NamespacedKey(this, "seedplanter");

        saveDefaultConfig();
        reloadSettings();

        SeedPlanterCommand command = new SeedPlanterCommand(this);
        PluginCommand pluginCommand = getCommand("seedplanter");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        getServer().getPluginManager().registerEvents(new PlanterListener(this), this);
    }

    /** Reloads config.yml from disk and rebuilds cached settings. */
    public void reloadSettings() {
        reloadConfig();

        Set<Material> items = EnumSet.noneOf(Material.class);
        for (String name : getConfig().getStringList("SeedPlanter.items")) {
            Material material = Material.matchMaterial(name);
            if (material == null || !material.isItem()) {
                getLogger().warning("Unknown item in config 'SeedPlanter.items': " + name);
                continue;
            }
            items.add(material);
        }
        allowedItems = Collections.unmodifiableSet(items);
        getLogger().info("SeedPlanter can be applied to: " + allowedItems);
    }

    /** Key stored in an item's PersistentDataContainer to mark it as a SeedPlanter. */
    public NamespacedKey getItemKey() {
        return itemKey;
    }

    public Set<Material> getAllowedItems() {
        return allowedItems;
    }

    public int getRadius() {
        return Math.max(0, Math.min(getConfig().getInt("SeedPlanter.radius", 1), 5));
    }

    public boolean isCreativeFree() {
        return getConfig().getBoolean("SeedPlanter.creative-free", true);
    }

    public boolean isGlintEnabled() {
        return getConfig().getBoolean("SeedPlanter.glint", true);
    }

    public String getSound() {
        return getConfig().getString("SeedPlanter.sound", "");
    }

    public String getLore() {
        return color(getConfig().getString("SeedPlanter.lore", "&7SeedPlanter I"));
    }

    /** Returns a colourised message from the config with %prefix% substituted. */
    public String message(String key) {
        FileConfiguration config = getConfig();
        String raw = config.getString("SeedPlanter.messages." + key, key);
        return color(raw.replace("%prefix%", config.getString("prefix", "")));
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}

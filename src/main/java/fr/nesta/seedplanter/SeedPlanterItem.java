package fr.nesta.seedplanter;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Marks items as SeedPlanters using a PersistentDataContainer tag.
 * <p>
 * This replaces the old reflection-based custom enchantment, which stopped
 * working once Minecraft moved enchantments to a data-driven registry (1.20.3+).
 */
public final class SeedPlanterItem {

    private static final Method GLINT_OVERRIDE = findGlintOverride();

    private SeedPlanterItem() {
    }

    public static boolean isSeedPlanter(SeedPlanterPlugin plugin, ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(plugin.getItemKey(), PersistentDataType.BYTE);
    }

    public static void apply(SeedPlanterPlugin plugin, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        meta.getPersistentDataContainer().set(plugin.getItemKey(), PersistentDataType.BYTE, (byte) 1);

        List<String> lore = new ArrayList<>();
        lore.add(plugin.getLore());
        if (meta.hasLore()) lore.addAll(meta.getLore());
        meta.setLore(lore);

        if (plugin.isGlintEnabled()) setGlint(meta, Boolean.TRUE);
        item.setItemMeta(meta);
    }

    public static void remove(SeedPlanterPlugin plugin, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        meta.getPersistentDataContainer().remove(plugin.getItemKey());

        if (meta.hasLore()) {
            List<String> lore = new ArrayList<>(meta.getLore());
            lore.remove(plugin.getLore());
            meta.setLore(lore.isEmpty() ? null : lore);
        }

        setGlint(meta, null);
        item.setItemMeta(meta);
    }

    /** ItemMeta#setEnchantmentGlintOverride only exists on 1.20.5+, so call it reflectively. */
    private static void setGlint(ItemMeta meta, Boolean value) {
        if (GLINT_OVERRIDE == null) return;
        try {
            GLINT_OVERRIDE.invoke(meta, value);
        } catch (ReflectiveOperationException ignored) {
            // Cosmetic only.
        }
    }

    private static Method findGlintOverride() {
        try {
            return ItemMeta.class.getMethod("setEnchantmentGlintOverride", Boolean.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}

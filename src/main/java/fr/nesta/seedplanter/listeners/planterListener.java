package fr.nesta.seedplanter.listeners;

import fr.nesta.seedplanter.SeedPlanterItem;
import fr.nesta.seedplanter.SeedPlanterPlugin;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.Map;

public final class PlanterListener implements Listener {

    private static final Map<Material, Material> CROPS = new EnumMap<>(Material.class);

    static {
        CROPS.put(Material.WHEAT_SEEDS, Material.WHEAT);
        CROPS.put(Material.BEETROOT_SEEDS, Material.BEETROOTS);
        CROPS.put(Material.CARROT, Material.CARROTS);
        CROPS.put(Material.POTATO, Material.POTATOES);
    }

    private final SeedPlanterPlugin plugin;

    public PlanterListener(SeedPlanterPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        if (!SeedPlanterItem.isSeedPlanter(plugin, player.getInventory().getItemInMainHand())) return;

        Block clicked = event.getClickedBlock();
        if (clicked == null || !isFreeFarmland(clicked)) return;

        ItemStack seeds = player.getInventory().getItem(0);
        if (seeds == null || !CROPS.containsKey(seeds.getType())) return;
        Material crop = CROPS.get(seeds.getType());

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (seeds.getAmount() <= 0) break;
                Block soil = clicked.getRelative(dx, 0, dz);
                if (!isFreeFarmland(soil)) continue;

                soil.getRelative(BlockFace.UP).setType(crop);
                seeds.setAmount(seeds.getAmount() - 1);
            }
        }
        player.getInventory().setItem(0, seeds.getAmount() > 0 ? seeds : null);
    }

    private static boolean isFreeFarmland(Block block) {
        return block.getType() == Material.FARMLAND && block.getRelative(BlockFace.UP).getType().isAir();
    }
}

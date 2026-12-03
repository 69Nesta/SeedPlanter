package fr.nesta.seedplanter.listeners;

import fr.nesta.seedplanter.SeedPlanterItem;
import fr.nesta.seedplanter.SeedPlanterPlugin;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class PlanterListener implements Listener {

    /** Seed item -> crop block it places and the soil it needs. */
    private static final Map<Material, Crop> CROPS = new EnumMap<>(Material.class);

    static {
        CROPS.put(Material.WHEAT_SEEDS, new Crop(Material.WHEAT, Material.FARMLAND));
        CROPS.put(Material.BEETROOT_SEEDS, new Crop(Material.BEETROOTS, Material.FARMLAND));
        CROPS.put(Material.CARROT, new Crop(Material.CARROTS, Material.FARMLAND));
        CROPS.put(Material.POTATO, new Crop(Material.POTATOES, Material.FARMLAND));
        CROPS.put(Material.MELON_SEEDS, new Crop(Material.MELON_STEM, Material.FARMLAND));
        CROPS.put(Material.PUMPKIN_SEEDS, new Crop(Material.PUMPKIN_STEM, Material.FARMLAND));
        CROPS.put(Material.TORCHFLOWER_SEEDS, new Crop(Material.TORCHFLOWER_CROP, Material.FARMLAND));
        CROPS.put(Material.PITCHER_POD, new Crop(Material.PITCHER_CROP, Material.FARMLAND));
        CROPS.put(Material.NETHER_WART, new Crop(Material.NETHER_WART, Material.SOUL_SAND));
    }

    private final SeedPlanterPlugin plugin;

    public PlanterListener(SeedPlanterPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return; // the event fires once per hand
        if (event.useInteractedBlock() == Event.Result.DENY) return;

        Player player = event.getPlayer();
        if (!player.hasPermission("seedplanter.use")) return;
        if (!SeedPlanterItem.isSeedPlanter(plugin, player.getInventory().getItemInMainHand())) return;

        Block clicked = event.getClickedBlock();
        if (clicked == null || !isFreeSoil(clicked)) return;

        SeedSource source = findSeeds(player.getInventory(), clicked.getType());
        if (source == null) return;

        Crop crop = CROPS.get(source.stack.getType());
        boolean free = plugin.isCreativeFree() && player.getGameMode() == GameMode.CREATIVE;
        int planted = 0;

        for (Block soil : area(clicked, plugin.getRadius())) {
            if (!free && source.stack.getAmount() <= 0) break;
            if (soil.getType() != crop.soil || !isFreeSoil(soil)) continue;

            if (plant(player, soil, crop.block, source)) {
                planted++;
                if (!free) source.stack.setAmount(source.stack.getAmount() - 1);
            }
        }

        if (planted == 0) return;

        event.setCancelled(true); // we handled it; don't let vanilla plant a second seed
        if (!free) {
            player.getInventory().setItem(source.slot, source.stack.getAmount() > 0 ? source.stack : null);
        }

        String sound = plugin.getSound();
        if (sound != null && !sound.isEmpty()) {
            clicked.getWorld().playSound(clicked.getLocation().add(0.5, 1, 0.5), sound, SoundCategory.BLOCKS, 1f, 1f);
        }
    }

    /**
     * Places a crop and fires a {@link BlockPlaceEvent} so protection plugins
     * (WorldGuard, GriefPrevention, Towny, ...) can veto it.
     */
    private boolean plant(Player player, Block soil, Material cropBlock, SeedSource source) {
        Block target = soil.getRelative(BlockFace.UP);
        BlockState previous = target.getState();

        target.setType(cropBlock, true);

        BlockPlaceEvent placeEvent = new BlockPlaceEvent(
                target, previous, soil, source.stack.clone(), player, true, source.hand);
        plugin.getServer().getPluginManager().callEvent(placeEvent);

        if (placeEvent.isCancelled() || !placeEvent.canBuild()) {
            previous.update(true, false);
            return false;
        }
        return true;
    }

    private static boolean isFreeSoil(Block soil) {
        boolean validSoil = soil.getType() == Material.FARMLAND || soil.getType() == Material.SOUL_SAND;
        return validSoil && soil.getRelative(BlockFace.UP).getType().isAir();
    }

    /** Off-hand first, then the main inventory (hotbar first). */
    private static SeedSource findSeeds(PlayerInventory inventory, Material soil) {
        ItemStack offHand = inventory.getItemInOffHand();
        if (isSeedFor(offHand, soil)) {
            return new SeedSource(offHand.clone(), 40, EquipmentSlot.OFF_HAND);
        }

        ItemStack[] contents = inventory.getStorageContents();
        for (int slot = 0; slot < contents.length; slot++) {
            if (isSeedFor(contents[slot], soil)) {
                return new SeedSource(contents[slot].clone(), slot, EquipmentSlot.HAND);
            }
        }
        return null;
    }

    private static boolean isSeedFor(ItemStack item, Material soil) {
        if (item == null || item.getAmount() <= 0) return false;
        Crop crop = CROPS.get(item.getType());
        return crop != null && crop.soil == soil;
    }

    /** Blocks in a square around the centre, centre first. */
    private static List<Block> area(Block center, int radius) {
        List<Block> blocks = new ArrayList<>();
        blocks.add(center);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0) continue;
                blocks.add(center.getRelative(dx, 0, dz));
            }
        }
        return blocks;
    }

    private record Crop(Material block, Material soil) {
    }

    private static final class SeedSource {
        final ItemStack stack;
        final int slot;
        final EquipmentSlot hand;

        SeedSource(ItemStack stack, int slot, EquipmentSlot hand) {
            this.stack = stack;
            this.slot = slot;
            this.hand = hand;
        }
    }
}

package com.carloplayz.archersoffhand;

import com.carloplayz.archersoffhand.config.ArchersOffhandConfig;
import com.carloplayz.archersoffhand.config.ConfigManager;
import com.carloplayz.archersoffhand.utils.ConfigUtils;
import com.carloplayz.archersoffhand.utils.InventoryUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ConfigHandler {
    
    public static boolean shouldProtectShieldTotem(ArchersOffhandConfig cfg, ItemStack offhandStack) {
        return !cfg.allowReplaceShieldTotem && InventoryUtils.isShieldOrTotem(offhandStack);
    }
    
    public static String getExpectedAmmoName(ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        return ConfigUtils.getExpectedAmmoName(ammoType);
    }
    
    public static int findAmmoSlotForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        return ConfigUtils.findAmmoSlotForCrossbow(player, ammoType);
    }
    
    // Find all ammo slots for crossbow in serial mode
    public static java.util.List<Integer> findAllAmmoSlotsForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        return ConfigUtils.findAllAmmoSlotsForCrossbow(player, ammoType);
    }
    
    // Find ammo slot for crossbow in shuffle mode
    public static int findRandomAmmoSlotForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        return ConfigUtils.findRandomAmmoSlotForCrossbow(player, ammoType);
    }
    
    // Find ammo slot for crossbow in serial mode based on provided list and index
    public static int findSerialAmmoSlotForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType, java.util.List<Integer> availableSlots, int currentIndex) {
        return ConfigUtils.findSerialAmmoSlotForCrossbow(player, ammoType, availableSlots, currentIndex);
    }
    
    private static boolean isShieldOrTotem(ItemStack stack) {
        return InventoryUtils.isShieldOrTotem(stack);
    }
}
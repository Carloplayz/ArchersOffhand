package com.carloplayz.archersoffhand.utils;

import com.carloplayz.archersoffhand.config.ArchersOffhandConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Utility class for configuration-related operations.
 * Optimized with performance considerations.
 */
public class ConfigUtils {
    
    /**
     * Check if shield or totem protection should be applied
     */
    public static boolean shouldProtectShieldTotem(ArchersOffhandConfig cfg, ItemStack offhandStack) {
        return !cfg.allowReplaceShieldTotem && InventoryUtils.isShieldOrTotem(offhandStack);
    }
    
    /**
     * Get expected ammo name based on ammo type
     */
    public static String getExpectedAmmoName(ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        switch (ammoType) {
            case ROCKETS:
                return "rockets";
            case ARROWS:
                return "arrows";
            case AUTO:
            default:
                return "rockets or arrows";
        }
    }
    
    /**
     * Find ammo slot for crossbow based on ammo type
     */
    public static int findAmmoSlotForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        switch (ammoType) {
            case ROCKETS:
                // ONLY look for explosive rockets (with firework stars), no fallback to plain rockets
                return ItemFinderUtils.findRocketSlotWithExplosions(player);
            case ARROWS:
                // Look for any arrow
                return ItemFinderUtils.findAnyArrowSlot(player);
            case AUTO:
            default:
                // Try explosive rockets first, then arrows as fallback (no plain rockets)
                int autoRocket = ItemFinderUtils.findRocketSlotWithExplosions(player);
                if (autoRocket != -1) {
                    return autoRocket;
                } else {
                    return ItemFinderUtils.findAnyArrowSlot(player);
                }
        }
    }
    
    /**
     * Find all ammo slots for crossbow in serial mode
     */
    public static List<Integer> findAllAmmoSlotsForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        switch (ammoType) {
            case ROCKETS:
                // ONLY look for explosive rockets (with firework stars), no plain rockets
                return ItemFinderUtils.findAllExplosiveRocketSlots(player);
            case ARROWS:
                // Look for any special arrow (tipped, spectral), never plain arrows
                return ItemFinderUtils.findAllSpecialArrowSlots(player);
            case AUTO:
            default:
                // Return either explosive rockets (if available) or special arrows as fallback, matching regular AUTO behavior
                List<Integer> explosiveRockets = ItemFinderUtils.findAllExplosiveRocketSlots(player);
                if (!explosiveRockets.isEmpty()) {
                    return explosiveRockets;  // Return rockets if available
                } else {
                    return ItemFinderUtils.findAllSpecialArrowSlots(player); // Return arrows as fallback
                }
        }
    }
    
    /**
     * Find ammo slot for crossbow in shuffle mode
     */
    public static int findRandomAmmoSlotForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType) {
        switch (ammoType) {
            case ROCKETS:
                // ONLY look for explosive rockets (with firework stars), no fallback to plain rockets
                return ItemFinderUtils.findRandomExplosiveRocketSlot(player);
            case ARROWS:
                // Look for any special arrow (tipped, spectral), never plain arrows
                return ItemFinderUtils.findRandomSpecialArrowSlot(player);
            case AUTO:
            default:
                // Try explosive rockets first, then special arrows as fallback (never plain arrows)
                int autoRocket = ItemFinderUtils.findRandomExplosiveRocketSlot(player);
                if (autoRocket != -1) {
                    return autoRocket;
                } else {
                    return ItemFinderUtils.findRandomSpecialArrowSlot(player);
                }
        }
    }
    
    /**
     * Find ammo slot for crossbow in serial mode based on provided list and index
     */
    public static int findSerialAmmoSlotForCrossbow(PlayerEntity player, ArchersOffhandConfig.CrossbowAmmoType ammoType, List<Integer> availableSlots, int currentIndex) {
        if (availableSlots.isEmpty()) {
            return -1;
        }
        
        switch (ammoType) {
            case ROCKETS:
                // ONLY use available slots that contain explosive rockets
                return ItemFinderUtils.findSerialExplosiveRocketSlot(player, availableSlots, currentIndex);
            case ARROWS:
                // ONLY use available slots that contain special arrows (tipped, spectral)
                return ItemFinderUtils.findSerialSpecialArrowSlot(player, availableSlots, currentIndex);
            case AUTO:
            default:
                // For AUTO mode in serial, we return the indexed slot from the combined list
                // that was created in findAllAmmoSlotsForCrossbow, prioritizing rockets first
                int slotIndex = currentIndex % availableSlots.size();
                return availableSlots.get(slotIndex);
        }
    }
}
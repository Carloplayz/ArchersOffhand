package com.carloplayz.archersoffhand;

import java.util.List;
import java.util.Random;
import java.util.ArrayList;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FireworkExplosionComponent;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import com.carloplayz.archersoffhand.config.ConfigManager;

/**
 * @deprecated Use com.carloplayz.archersoffhand.utils.ItemFinderUtils instead.
 * This class is maintained for backward compatibility only.
 */
@Deprecated

public class ItemFinder {

    // Find only special arrows (spectral, tipped) - never move plain arrows to offhand
    public static int findAnyArrowSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAnyArrowSlot(player);
    }
    
    // Find all special arrow slots for shuffle mode
    public static List<Integer> findAllArrowSlots(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAllSpecialArrowSlots(player);
    }
    
    // Find a random arrow slot for shuffle mode
    public static int findRandomArrowSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findRandomSpecialArrowSlot(player);
    }
    
    // Find next arrow slot for serial mode based on provided list and index
    public static int findSerialArrowSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findSerialSpecialArrowSlot(player, availableSlots, currentIndex);
    }
    
    // Simplified rocket finding - just find any rocket
    public static int findAnyRocketSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAnyRocketSlot(player);
    }
    
    // Find all rocket slots for shuffle mode
    public static List<Integer> findAllRocketSlots(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAllRocketSlots(player);
    }
    
    // Find a random rocket slot for shuffle mode
    public static int findRandomRocketSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findRandomRocketSlot(player);
    }
    
    // Find next rocket slot for serial mode based on provided list and index
    public static int findSerialRocketSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findSerialRocketSlot(player, availableSlots, currentIndex);
    }
    
    public static int findNonPlainArrowSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAnyArrowSlot(player);
    }

    // Find all explosive rockets for shuffle mode
    public static List<Integer> findAllExplosiveRocketSlots(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAllExplosiveRocketSlots(player);
    }
    
    // Find a random explosive rocket slot for shuffle mode
    public static int findRandomExplosiveRocketSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findRandomExplosiveRocketSlot(player);
    }
    
    // Find next explosive rocket slot for serial mode based on provided list and index
    public static int findSerialExplosiveRocketSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findSerialExplosiveRocketSlot(player, availableSlots, currentIndex);
    }

    public static int findRocketSlotWithExplosions(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findRocketSlotWithExplosions(player);
    }

    public static int findItemSlot(PlayerEntity player, Item item) {
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                return i;
            }
        }
        return -1;
    }
    
    // Keep the priority method for crossbow compatibility if needed
    public static int findArrowSlotByPriority(PlayerEntity player, List<com.carloplayz.archersoffhand.config.ArrowPreference> arrowPriority) {
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        // Iterate through each priority level
        for (com.carloplayz.archersoffhand.config.ArrowPreference priority : arrowPriority) {
            // Look for this specific arrow type in inventory
            for (int i = startIndex; i < endIndex; i++) {
                ItemStack stack = inv.getStack(i);
                if (!stack.isEmpty() && stack.getItem() instanceof ArrowItem) {
                    String itemId = Registries.ITEM.getId(stack.getItem()).toString();
                    
                    // Check if this matches the priority item
                    if (itemId.equals(priority.itemId)) {
                        return i;
                    }
                }
            }
        }
        
        // If no priority arrow found, look for any arrow
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof ArrowItem) {
                return i;
            }
        }
        
        return -1;
    }
    
    // Find random special arrow slot for shuffle mode (for bows - only special arrows)
    public static int findRandomSpecialArrowSlot(PlayerEntity player) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findRandomSpecialArrowSlot(player);
    }
    
    // Find next special arrow slot for serial mode based on provided list and index
    public static int findSerialSpecialArrowSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        return com.carloplayz.archersoffhand.utils.ItemFinderUtils.findSerialSpecialArrowSlot(player, availableSlots, currentIndex);
    }
}
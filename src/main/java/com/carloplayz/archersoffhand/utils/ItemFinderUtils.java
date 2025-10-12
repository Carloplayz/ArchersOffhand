package com.carloplayz.archersoffhand.utils;

import com.carloplayz.archersoffhand.config.ConfigManager;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utility class for finding specific items in player inventory.
 * Includes performance optimizations with caching for frequently accessed data.
 */
public class ItemFinderUtils {

    // Cache for inventory scans to reduce repeated computation
    private static final ConcurrentHashMap<String, List<Integer>> scanCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL = 100; // 100ms TTL for cache entries
    private static final ConcurrentHashMap<String, Long> cacheTimestamps = new ConcurrentHashMap<>();
    
    // Static random instance to avoid creating new instances
    private static final Random random = new Random();

    /**
     * Generate a cache key for the current inventory state
     */
    private static String generateCacheKey(PlayerEntity player, String searchType) {
        // Use player entity ID and inventory modification counter if available
        // Since Minecraft doesn't expose inventory change counter directly,
        // we use a time-based approach to refresh the cache
        return player.getId() + "_" + searchType;
    }

    /**
     * Check if cache is still valid based on TTL
     */
    private static boolean isCacheValid(String key) {
        Long timestamp = cacheTimestamps.get(key);
        if (timestamp == null) {
            return false;
        }
        return (System.currentTimeMillis() - timestamp) < CACHE_TTL;
    }

    /**
     * Find all special arrow slots (spectral, tipped) - never plain arrows
     */
    public static List<Integer> findAllSpecialArrowSlots(PlayerEntity player) {
        if (player == null || player.getInventory() == null) {
            return new ArrayList<>(); // Return empty list if player or inventory is null
        }
        
        String cacheKey = generateCacheKey(player, "special_arrows");
        
        // Check cache first only if caching is enabled in config
        if (ConfigManager.CONFIG != null && ConfigManager.CONFIG.enableInventoryCache && isCacheValid(cacheKey)) {
            List<Integer> cachedResult = scanCache.get(cacheKey);
            if (cachedResult != null) {
                return new ArrayList<>(cachedResult); // Return a copy to prevent modification
            }
        }
        
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        List<Integer> arrowSlots = new ArrayList<>();
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        // Only look for special arrows (spectral, tipped) - never plain arrows
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack != null && !stack.isEmpty() && stack.getItem() instanceof ArrowItem) {
                String itemId = Registries.ITEM.getId(stack.getItem()).toString();
                if (itemId != null && (itemId.contains("spectral") || itemId.contains("tipped"))) {
                    arrowSlots.add(i); // Add special arrow slot
                }
            }
        }
        
        // Update cache only if caching is enabled
        if (ConfigManager.CONFIG != null && ConfigManager.CONFIG.enableInventoryCache) {
            scanCache.put(cacheKey, new ArrayList<>(arrowSlots));
            cacheTimestamps.put(cacheKey, System.currentTimeMillis());
        }
        
        return arrowSlots; // Return all special arrow slots
    }
    
    /**
     * Find a random special arrow slot for shuffle mode
     */
    public static int findRandomSpecialArrowSlot(PlayerEntity player) {
        List<Integer> arrowSlots = findAllSpecialArrowSlots(player); // This will use cache
        if (arrowSlots.isEmpty()) {
            return -1; // No arrows found
        }
        int randomIndex = random.nextInt(arrowSlots.size());
        return arrowSlots.get(randomIndex);
    }
    
    /**
     * Find next special arrow slot for serial mode based on provided list and index
     */
    public static int findSerialSpecialArrowSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        if (player == null || player.getInventory() == null || availableSlots == null || availableSlots.isEmpty()) {
            return -1; // No arrows found or invalid parameters
        }
        
        // Use modulo to cycle through the available slots
        int startingIndex = currentIndex % availableSlots.size();
        int currentIndexToCheck = startingIndex;
        
        // Check the starting position first
        int slot = availableSlots.get(currentIndexToCheck);
        ItemStack stack = player.getInventory().getStack(slot);
        if (stack != null && !stack.isEmpty() && stack.getItem() instanceof net.minecraft.item.ArrowItem) {
            String itemId = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString();
            if (itemId != null && (itemId.contains("spectral") || itemId.contains("tipped"))) {
                return slot;
            }
        }
        
        // If the current slot doesn't have a valid special arrow, scan forward to find the next valid one
        int originalIndex = currentIndexToCheck;
        do {
            currentIndexToCheck = (currentIndexToCheck + 1) % availableSlots.size();
            slot = availableSlots.get(currentIndexToCheck);
            stack = player.getInventory().getStack(slot);
            if (stack != null && !stack.isEmpty() && stack.getItem() instanceof net.minecraft.item.ArrowItem) {
                String itemId = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString();
                if (itemId != null && (itemId.contains("spectral") || itemId.contains("tipped"))) {
                    return slot;
                }
            }
        } while (currentIndexToCheck != originalIndex); // Loop until we've checked all slots or found a match
        
        // If no valid special arrow slot found in the list, return -1
        return -1;
    }
    
    /**
     * Find all explosive rocket slots for shuffle/serial modes
     */
    public static List<Integer> findAllExplosiveRocketSlots(PlayerEntity player) {
        if (player == null || player.getInventory() == null) {
            return new ArrayList<>(); // Return empty list if player or inventory is null
        }
        
        String cacheKey = generateCacheKey(player, "explosive_rockets");
        
        // Check cache first only if caching is enabled in config
        if (ConfigManager.CONFIG != null && ConfigManager.CONFIG.enableInventoryCache && isCacheValid(cacheKey)) {
            List<Integer> cachedResult = scanCache.get(cacheKey);
            if (cachedResult != null) {
                return new ArrayList<>(cachedResult); // Return a copy to prevent modification
            }
        }
        
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        List<Integer> explosiveRocketSlots = new ArrayList<>();
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack != null && !stack.isEmpty() && stack.isOf(Items.FIREWORK_ROCKET)) {
                FireworksComponent fw = stack.get(DataComponentTypes.FIREWORKS);
                if (fw != null) {
                    // Check if the rocket has explosion data (firework stars)
                    var explosionList = fw.explosions();
                    if (explosionList != null && !explosionList.isEmpty()) {
                        explosiveRocketSlots.add(i); // Found a rocket with explosion data
                    }
                }
            }
        }
        
        // Update cache only if caching is enabled
        if (ConfigManager.CONFIG != null && ConfigManager.CONFIG.enableInventoryCache) {
            scanCache.put(cacheKey, new ArrayList<>(explosiveRocketSlots));
            cacheTimestamps.put(cacheKey, System.currentTimeMillis());
        }
        
        return explosiveRocketSlots;
    }
    
    /**
     * Find a random explosive rocket slot for shuffle mode
     */
    public static int findRandomExplosiveRocketSlot(PlayerEntity player) {
        List<Integer> explosiveRocketSlots = findAllExplosiveRocketSlots(player); // This will use cache
        if (explosiveRocketSlots.isEmpty()) {
            return -1; // No explosive rockets found
        }
        int randomIndex = random.nextInt(explosiveRocketSlots.size());
        return explosiveRocketSlots.get(randomIndex);
    }
    
    /**
     * Find next explosive rocket slot for serial mode based on provided list and index
     */
    public static int findSerialExplosiveRocketSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        if (availableSlots.isEmpty()) {
            return -1; // No explosive rockets found
        }
        
        // Use modulo to cycle through the available slots
        int startingIndex = currentIndex % availableSlots.size();
        int currentIndexToCheck = startingIndex;
        
        // Check the starting position first
        int slot = availableSlots.get(currentIndexToCheck);
        ItemStack stack = player.getInventory().getStack(slot);
        if (!stack.isEmpty() && stack.isOf(net.minecraft.item.Items.FIREWORK_ROCKET)) {
            var fw = stack.get(net.minecraft.component.DataComponentTypes.FIREWORKS);
            if (fw != null) {
                var explosionList = fw.explosions();
                if (!explosionList.isEmpty()) {
                    return slot;
                }
            }
        }
        
        // If the current slot doesn't have a valid explosive rocket, scan forward to find the next valid one
        int originalIndex = currentIndexToCheck;
        do {
            currentIndexToCheck = (currentIndexToCheck + 1) % availableSlots.size();
            slot = availableSlots.get(currentIndexToCheck);
            stack = player.getInventory().getStack(slot);
            if (!stack.isEmpty() && stack.isOf(net.minecraft.item.Items.FIREWORK_ROCKET)) {
                var fw = stack.get(net.minecraft.component.DataComponentTypes.FIREWORKS);
                if (fw != null) {
                    var explosionList = fw.explosions();
                    if (!explosionList.isEmpty()) {
                        return slot;
                    }
                }
            }
        } while (currentIndexToCheck != originalIndex); // Loop until we've checked all slots or found a match
        
        // If no valid explosive rocket slot found in the list, return -1
        return -1;
    }

    /**
     * Find rocket slot with explosions (for crossbow rockets)
     */
    public static int findRocketSlotWithExplosions(PlayerEntity player) {
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.FIREWORK_ROCKET)) {
                FireworksComponent fw = stack.get(DataComponentTypes.FIREWORKS);
                if (fw != null) {
                    // Check if the rocket has explosion data (firework stars)
                    var explosionList = fw.explosions();
                    if (!explosionList.isEmpty()) {
                        return i; // Found a rocket with explosion data
                    }
                }
            }
        }
        return -1;
    }
    
    /**
     * Find any arrow slot - not for special arrows, just any arrow
     */
    public static int findAnyArrowSlot(PlayerEntity player) {
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        // Only look for special arrows (spectral, tipped) - never plain arrows
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof ArrowItem) {
                String itemId = Registries.ITEM.getId(stack.getItem()).toString();
                if (itemId.contains("spectral") || itemId.contains("tipped")) {
                    return i; // Found a special arrow
                }
            }
        }
        
        // No special arrows found
        return -1;
    }
    
    /**
     * Find any rocket slot
     */
    public static int findAnyRocketSlot(PlayerEntity player) {
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.FIREWORK_ROCKET)) {
                return i;
            }
        }
        
        return -1;
    }
    
    /**
     * Find all rocket slots
     */
    public static List<Integer> findAllRocketSlots(PlayerEntity player) {
        if (player == null || player.getInventory() == null) {
            return new ArrayList<>(); // Return empty list if player or inventory is null
        }
        
        String cacheKey = generateCacheKey(player, "all_rockets");
        
        // Check cache first only if caching is enabled in config
        if (ConfigManager.CONFIG != null && ConfigManager.CONFIG.enableInventoryCache && isCacheValid(cacheKey)) {
            List<Integer> cachedResult = scanCache.get(cacheKey);
            if (cachedResult != null) {
                return new ArrayList<>(cachedResult); // Return a copy to prevent modification
            }
        }
        
        var inv = player.getInventory();
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        List<Integer> rocketSlots = new ArrayList<>();
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        // Always end at 36 (main inventory + hotbar if enabled)
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack != null && !stack.isEmpty() && stack.isOf(Items.FIREWORK_ROCKET)) {
                rocketSlots.add(i);
            }
        }
        
        // Update cache only if caching is enabled
        if (ConfigManager.CONFIG != null && ConfigManager.CONFIG.enableInventoryCache) {
            scanCache.put(cacheKey, new ArrayList<>(rocketSlots));
            cacheTimestamps.put(cacheKey, System.currentTimeMillis());
        }
        
        return rocketSlots;
    }
    
    /**
     * Find a random rocket slot for shuffle mode
     */
    public static int findRandomRocketSlot(PlayerEntity player) {
        List<Integer> rocketSlots = findAllRocketSlots(player); // This will use cache
        if (rocketSlots.isEmpty()) {
            return -1; // No rockets found
        }
        int randomIndex = random.nextInt(rocketSlots.size());
        return rocketSlots.get(randomIndex);
    }
    
    /**
     * Find next rocket slot for serial mode based on provided list and index
     */
    public static int findSerialRocketSlot(PlayerEntity player, List<Integer> availableSlots, int currentIndex) {
        if (availableSlots.isEmpty()) {
            return -1; // No rockets found
        }
        
        // Use modulo to cycle through the available slots
        int startingIndex = currentIndex % availableSlots.size();
        int currentIndexToCheck = startingIndex;
        
        // Check the starting position first
        int slot = availableSlots.get(currentIndexToCheck);
        ItemStack stack = player.getInventory().getStack(slot);
        if (!stack.isEmpty() && stack.isOf(net.minecraft.item.Items.FIREWORK_ROCKET)) {
            return slot;
        }
        
        // If the current slot doesn't have a valid rocket, scan forward to find the next valid one
        int originalIndex = currentIndexToCheck;
        do {
            currentIndexToCheck = (currentIndexToCheck + 1) % availableSlots.size();
            slot = availableSlots.get(currentIndexToCheck);
            stack = player.getInventory().getStack(slot);
            if (!stack.isEmpty() && stack.isOf(net.minecraft.item.Items.FIREWORK_ROCKET)) {
                return slot;
            }
        } while (currentIndexToCheck != originalIndex); // Loop until we've checked all slots or found a match
        
        // If no valid rocket slot found in the list, return -1
        return -1;
    }
    
    /**
     * Clear the cache - useful when inventory changes significantly
     */
    public static void clearCache() {
        scanCache.clear();
        cacheTimestamps.clear();
    }
    
    /**
     * Clear cache for a specific player
     */
    public static void clearCacheForPlayer(PlayerEntity player) {
        String baseKey = player.getId() + "_";
        scanCache.entrySet().removeIf(entry -> entry.getKey().startsWith(baseKey));
        cacheTimestamps.entrySet().removeIf(entry -> entry.getKey().startsWith(baseKey));
    }
}
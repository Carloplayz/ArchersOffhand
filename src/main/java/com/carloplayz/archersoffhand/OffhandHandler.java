package com.carloplayz.archersoffhand;

import com.carloplayz.archersoffhand.config.ArchersOffhandConfig;
import com.carloplayz.archersoffhand.config.ConfigManager;
import com.carloplayz.archersoffhand.utils.ConfigUtils;
import com.carloplayz.archersoffhand.utils.InventoryUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;

import java.util.List;

public class OffhandHandler {
    private static boolean hasBowOrCrossbow = false;
    private static boolean healthRestoredRecently = false; // Flag to prevent immediate reactivation after health-based restoration
    private static int inventoryMovementDelayCounter = 0; // Counter for inventory movement operations
    private static int inventoryScanDelayCounter = 0;     // Counter for inventory scanning operations  
    private static int hotbarScanDelayCounter = 0;        // Counter for hotbar scanning operations
    private static int offhandScanDelayCounter = 0;       // Counter for offhand scanning operations
    private static int originalItemSlot = -1; // Track original item slot directly in this class instead of using InventoryManager
    
    // Variables for tracking offhand stack size in shuffle mode
    private static int previousOffhandCount = 0;
    private static boolean offhandSetForShuffle = false; // Track if we've set the initial offhand in shuffle mode
    private static int shuffleOriginalOffhandSlot = -1; // Track the original offhand slot for restoration in shuffle mode
    
    // Serial handler instance
    private static final SerialHandler serialHandler = new SerialHandler();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                tick(client);
            } catch (Throwable t) {
                ArchersOffhand.LOGGER.error("[System] Unexpected error in OffhandHandler tick - Please report this issue", t);
            }
        });
    }
    
    // Static method to allow SerialHandler to access the original item slot
    protected static int getOriginalItemSlotStatic() {
        return originalItemSlot;
    }

    // Static method to set the original item slot from InventoryUtils
    public static void setOriginalItemSlot(int slot) {
        originalItemSlot = slot;
    }

    // Static method to allow SerialHandler to access the original item slot
    protected static void moveArrowsToOffhandNoUpdate(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg) {
        moveArrowsToOffhandInternal(client, player, cfg, false); // Call with updateOriginalSlot = false
    }

    // Static method to allow SerialHandler to access the original item slot
    protected static void moveAmmoToOffhandForCrossbowNoUpdate(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg) {
        moveAmmoToOffhandForCrossbowInternal(client, player, cfg, false); // Call with updateOriginalSlot = false
    }

    private static void tick(MinecraftClient client) {
        if (client == null || !client.isOnThread()) return;
        
        PlayerEntity player = client.player;
        if (player == null || player.getWorld() == null) return;

        ArchersOffhandConfig cfg = ConfigManager.CONFIG;
        if (cfg == null || !cfg.enabled || !cfg.globalToggleEnabled) return; // Respect global toggle

        // Increment all delay counters
        inventoryMovementDelayCounter++;
        inventoryScanDelayCounter++;
        hotbarScanDelayCounter++;
        offhandScanDelayCounter++;

        ItemStack mainHandStack = player.getMainHandStack();
        if (mainHandStack.isEmpty()) {
            // Player is not holding any item in main hand, so check if we need to restore
            if (hasBowOrCrossbow) {
                if (cfg.debugLogging) {
                    InventoryUtils.sendDebugMessage(client, "[Weapon Switch] No longer holding weapon, restoring original items");
                }
                hasBowOrCrossbow = false;
                offhandSetForShuffle = false; // Reset shuffle tracking
                shuffleOriginalOffhandSlot = -1; // Reset shuffle original offhand slot tracking
                serialHandler.resetSerialTracking(); // Reset serial tracking
                // Check movement delay for restoration
                if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) {
                    restoreOriginalItems(client, player, cfg);
                    inventoryMovementDelayCounter = 0; // Reset counter after movement
                }
            }
            return;
        }

        boolean isHoldingBow = mainHandStack.getItem() instanceof BowItem;
        boolean isHoldingCrossbow = mainHandStack.getItem() instanceof CrossbowItem;

        // Check if we should resume normal operation after health-based restoration
        if (healthRestoredRecently && player.getHealth() > (float)cfg.lowHealthThreshold) {
            if (cfg.debugLogging) {
                InventoryUtils.sendDebugMessage(client, "[Health] Health recovered above threshold (" + player.getHealth() + " > " + (float)cfg.lowHealthThreshold + "), re-enabling ammo management");
            }
            healthRestoredRecently = false; // Reset the flag when health recovers
        }

        // Check for health-based restoration
        if (cfg.restoreOffhandOnLowHealth && hasBowOrCrossbow && !healthRestoredRecently && player.getHealth() <= (float)cfg.lowHealthThreshold) {
            if (cfg.debugLogging) {
                InventoryUtils.sendDebugMessage(client, "[Health] Health dropped below threshold (" + player.getHealth() + "/20), restoring original offhand");
            }
            // Check movement delay for restoration
            if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) {
                restoreOriginalItems(client, player, cfg);
                inventoryMovementDelayCounter = 0; // Reset counter after movement
            }
            hasBowOrCrossbow = false; // Reset the tracking since items are restored
            offhandSetForShuffle = false; // Reset shuffle tracking
            shuffleOriginalOffhandSlot = -1; // Reset shuffle original offhand slot tracking
            serialHandler.resetSerialTracking(); // Reset serial tracking
            healthRestoredRecently = true; // Set flag to prevent immediate reactivation
            return; // Return early to avoid re-activating after restoration
        }

        // Only proceed with normal operations if health-based restoration hasn't happened recently
        if (!healthRestoredRecently) {
            if (isHoldingBow || (isHoldingCrossbow && cfg.allowCrossbowSwitching)) {
                // If not already tracking bow/crossbow, start tracking and move ammo
                if (!hasBowOrCrossbow) {
                    hasBowOrCrossbow = true;
                    offhandSetForShuffle = false; // Reset shuffle tracking when first starting
                    shuffleOriginalOffhandSlot = -1; // Reset shuffle original offhand slot tracking
                    serialHandler.resetSerialTracking(); // Reset serial tracking when first starting
                    
                    if (cfg.debugLogging) {
                        InventoryUtils.sendDebugMessage(client, "[" + (isHoldingCrossbow ? "Crossbow" : "Bow") + "] Started tracking, moving ammo to offhand");
                    }
                    if (isHoldingCrossbow) {
                        // Check inventory movement delay before moving ammo
                        if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) {
                            moveAmmoToOffhandForCrossbow(client, player, cfg);
                            inventoryMovementDelayCounter = 0; // Reset the counter after the operation
                        }
                        
                        // If in shuffle mode, note the initial stack count and the original offhand slot
                        if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SHUFFLE) {
                            // Capture the original slot where the offhand item was placed
                            shuffleOriginalOffhandSlot = originalItemSlot;
                            ItemStack currentOffhand = player.getOffHandStack();
                            if (!currentOffhand.isEmpty()) {
                                previousOffhandCount = currentOffhand.getCount();
                                offhandSetForShuffle = true;
                            }
                        }
                        // If in serial mode, note the initial stack count and the original offhand slot
                        else if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SERIAL) {
                            serialHandler.initializeSerialTracking(client, player, cfg, true, true);
                        }
                    } else {
                        // Check inventory movement delay before moving arrows
                        if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) {
                            moveArrowsToOffhand(client, player, cfg);
                            inventoryMovementDelayCounter = 0; // Reset the counter after the operation
                        }
                        
                        // If in shuffle mode, note the initial stack count and the original offhand slot
                        if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SHUFFLE) {
                            // Capture the original slot where the offhand item was placed
                            shuffleOriginalOffhandSlot = originalItemSlot;
                            ItemStack currentOffhand = player.getOffHandStack();
                            if (!currentOffhand.isEmpty()) {
                                previousOffhandCount = currentOffhand.getCount();
                                offhandSetForShuffle = true;
                            }
                        }
                        // If in serial mode, note the initial stack count and the original offhand slot
                        else if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SERIAL) {
                            serialHandler.initializeSerialTracking(client, player, cfg, false, true);
                        }
                    }
                } else {
                    // Check if we're in shuffle mode and should reshuffle due to ammo consumption - this involves movement
                    if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SHUFFLE && offhandSetForShuffle) {
                        ItemStack currentOffhand = player.getOffHandStack();
                        if (!currentOffhand.isEmpty()) {
                            int currentCount = currentOffhand.getCount();
                            // If the stack count has decreased, reshuffle - this is a movement operation
                            if (currentCount < previousOffhandCount) {
                                if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) { // Check movement delay
                                    if (cfg.debugLogging) {
                                        InventoryUtils.sendDebugMessage(client, "[Shuffle] Ammo count decreased (" + previousOffhandCount + " -> " + currentCount + "), reshuffling ammo");
                                    }
                                    // Perform reshuffle without updating the original item slot
                                    if (isHoldingCrossbow) {
                                        moveAmmoToOffhandForCrossbowNoUpdate(client, player, cfg);
                                    } else {
                                        moveArrowsToOffhandNoUpdate(client, player, cfg);
                                    }
                                    // Update the count to the new stack count
                                    previousOffhandCount = player.getOffHandStack().getCount();
                                    inventoryMovementDelayCounter = 0; // Reset counter after movement
                                }
                            } else if (currentCount > previousOffhandCount) {
                                // If the count increased, it might be due to player restocking, so update our tracking
                                previousOffhandCount = currentCount;
                            }
                        } else {
                            // If the offhand is now empty, reset the shuffle tracking
                            offhandSetForShuffle = false;
                        }
                    }
                    // Check if we're in serial mode and should re-serial due to ammo consumption - this involves movement
                    else if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SERIAL && serialHandler.isTrackingSerial()) {
                        // Check if ammo consumption should happen, then perform if delay allows
                        if (serialHandler.shouldHandleAmmoConsumption(client, player, cfg, isHoldingCrossbow)) {
                            // Serial switching also involves movement, so check the movement delay
                            if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) {
                                serialHandler.performAmmoConsumption(client, player, cfg, isHoldingCrossbow);
                                inventoryMovementDelayCounter = 0; // Reset counter after movement
                            }
                        }
                    }
                }
            } else {
                // If was holding bow/crossbow but not anymore, restore original items
                if (hasBowOrCrossbow) {
                    if (cfg.debugLogging) {
                        InventoryUtils.sendDebugMessage(client, "[Weapon Switch] No longer holding bow/crossbow, restoring original items");
                    }
                    hasBowOrCrossbow = false;
                    offhandSetForShuffle = false; // Reset shuffle tracking
                    shuffleOriginalOffhandSlot = -1; // Reset shuffle original offhand slot tracking
                    serialHandler.resetSerialTracking(); // Reset serial tracking
                    // Check movement delay for restoration
                    if (inventoryMovementDelayCounter >= cfg.inventoryMovementDelayTicks) {
                        restoreOriginalItems(client, player, cfg);
                        inventoryMovementDelayCounter = 0; // Reset counter after movement
                    }
                }
            }
        } else if (cfg.debugLogging && (isHoldingBow || isHoldingCrossbow)) {
            // Log when we're skipping ammo management due to recent health restoration
            InventoryUtils.sendDebugMessage(client, "[" + (isHoldingCrossbow ? "Crossbow" : "Bow") + "] Holding weapon but health-based cooldown active, skipping ammo management");
        }
        
        // Check for low ammo alerts after all operations
        checkLowAmmoAlerts(client, player, cfg);
    }

    private static void moveArrowsToOffhand(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg) {
        moveArrowsToOffhandInternal(client, player, cfg, true); // Call with updateOriginalSlot = true
    }
    

    
    private static void moveArrowsToOffhandInternal(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg, boolean updateOriginalSlot) {
        if (player == null || client == null || client.interactionManager == null) {
            ArchersOffhand.LOGGER.warn("[Bow] Invalid client/player state, skipping arrow movement");
            return;
        }
        
        ItemStack currentOffhand = player.getOffHandStack();
        
        // Check shield/totem protection
        if (!currentOffhand.isEmpty() && ConfigUtils.shouldProtectShieldTotem(cfg, currentOffhand)) {
            if (cfg.debugLogging) {
                try {
                    InventoryUtils.sendDebugMessage(client, "[Bow] Shield/Totem protection: not replacing " + currentOffhand.getItem().getName().getString() + " in offhand");
                } catch (Exception e) {
                    // Safety fallback if getName() fails
                    InventoryUtils.sendDebugMessage(client, "[Bow] Shield/Totem protection: not replacing protected item in offhand");
                }
            }
            return; // Don't move anything if shield/totem protection is active
        }

        int arrowSlot = -1;
        
        try {
            // Use appropriate method based on ammo mode
            switch (cfg.ammoMode) {
                case SHUFFLE:
                    // Find random special arrow (tipped or spectral) for bow in shuffle mode
                    arrowSlot = com.carloplayz.archersoffhand.utils.ItemFinderUtils.findRandomSpecialArrowSlot(player);
                    break;
                case SERIAL:
                    // For serial mode, select next arrow in sequence from the tracked list
                    List<Integer> currentSerialList = serialHandler.getSerialAmmoList();
                    int currentIdx = serialHandler.getCurrentSerialIndex();
                    
                    arrowSlot = com.carloplayz.archersoffhand.utils.ItemFinderUtils.findSerialSpecialArrowSlot(player, currentSerialList, currentIdx);
                    
                    // If we couldn't find ammo from the stored list (maybe inventory changed), refresh the list and try again
                    if (arrowSlot == -1 && cfg.enableAmmoPrioritization) { // Only refresh if prioritization is enabled
                        List<Integer> refreshedList = com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAllSpecialArrowSlots(player); // Refresh the list with current available arrows
                        serialHandler.setSerialAmmoList(refreshedList); // Update serial handler with refreshed list
                        if (!refreshedList.isEmpty()) {
                            // Try again with the refreshed list
                            arrowSlot = com.carloplayz.archersoffhand.utils.ItemFinderUtils.findSerialSpecialArrowSlot(player, refreshedList, currentIdx);
                        }
                    }
                    
                    if (arrowSlot != -1) {
                        // Always increment the serial index when we find and move an item, regardless of updateOriginalSlot
                        int newIndex = currentIdx + 1;
                        // If we've gone past the end of the list, loop back to the beginning
                        if (!currentSerialList.isEmpty() && newIndex >= currentSerialList.size()) {
                            newIndex = 0;
                        }
                        serialHandler.setCurrentSerialIndex(newIndex);
                    }
                    break;
                case REGULAR:
                default:
                    // Only use special arrows (tipped or spectral) for bows, never plain arrows
                    arrowSlot = com.carloplayz.archersoffhand.utils.ItemFinderUtils.findAnyArrowSlot(player);
                    break;
            }
        } catch (Exception e) {
            ArchersOffhand.LOGGER.error("[Bow] Error during arrow slot finding: " + e.getMessage(), e);
            return; // Exit if there's an error finding slots
        }
        
        if (arrowSlot != -1) {
            boolean success = false;
            if (updateOriginalSlot) {
                success = InventoryUtils.moveItemToOffhand(client, player, arrowSlot);
            } else {
                success = InventoryUtils.moveItemToOffhandNoUpdate(client, player, arrowSlot);
            }
            
            if (success) {
                // Play sound cue if enabled
                playSwitchSound(client, "arrow");
                
                if (cfg.debugLogging) {
                    // Show detailed message with the specific arrow type found
                    try {
                        ItemStack arrowStack = player.getInventory().getStack(arrowSlot);
                        String arrowName = arrowStack.isEmpty() ? "Unknown Arrow" : arrowStack.getItem().getName().getString();
                        String modeName = cfg.ammoMode.toString().toLowerCase();
                        String updateType = updateOriginalSlot ? "" : " (no slot update)";
                        InventoryUtils.sendDebugMessage(client, "[Bow - " + modeName + updateType + "] Moved " + arrowName + " to offhand, original item to slot " + arrowSlot);
                    } catch (Exception e) {
                        String modeName = cfg.ammoMode.toString().toLowerCase();
                        String updateType = updateOriginalSlot ? "" : " (no slot update)";
                        InventoryUtils.sendDebugMessage(client, "[Bow - " + modeName + updateType + "] Moved arrow to offhand, original item to slot " + arrowSlot);
                    }
                }
            }
        } else {
            if (cfg.debugLogging) {
                InventoryUtils.sendDebugMessage(client, "[Bow] No arrows found in inventory");
            }
        }
    }

    private static void moveAmmoToOffhandForCrossbow(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg) {
        moveAmmoToOffhandForCrossbowInternal(client, player, cfg, true); // Call with updateOriginalSlot = true
    }


    
    private static void moveAmmoToOffhandForCrossbowInternal(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg, boolean updateOriginalSlot) {
        if (player == null || client == null || client.interactionManager == null) {
            ArchersOffhand.LOGGER.warn("[Crossbow] Invalid client/player state, skipping ammo movement");
            return;
        }
        
        ItemStack currentOffhand = player.getOffHandStack();
        
        // Check shield/totem protection
        if (!currentOffhand.isEmpty() && ConfigUtils.shouldProtectShieldTotem(cfg, currentOffhand)) {
            if (cfg.debugLogging) {
                try {
                    InventoryUtils.sendDebugMessage(client, "[Crossbow] Shield/Totem protection: not replacing " + currentOffhand.getItem().getName().getString() + " in offhand");
                } catch (Exception e) {
                    // Safety fallback if getName() fails
                    InventoryUtils.sendDebugMessage(client, "[Crossbow] Shield/Totem protection: not replacing protected item in offhand");
                }
            }
            return; // Don't move anything if shield/totem protection is active
        }

        int ammoSlot = -1;
        
        try {
            // Use appropriate method based on ammo mode
            switch (cfg.ammoMode) {
                case SHUFFLE:
                    ammoSlot = ConfigUtils.findRandomAmmoSlotForCrossbow(player, cfg.crossbowAmmoType);
                    break;
                case SERIAL:
                    // For serial mode, select next ammo in sequence from the tracked list
                    List<Integer> currentSerialList = serialHandler.getSerialAmmoList();
                    int currentIdx = serialHandler.getCurrentSerialIndex();
                    
                    ammoSlot = ConfigUtils.findSerialAmmoSlotForCrossbow(player, cfg.crossbowAmmoType, currentSerialList, currentIdx);
                    
                    // If we couldn't find ammo from the stored list (maybe inventory changed), refresh the list and try again
                    if (ammoSlot == -1 && cfg.enableAmmoPrioritization) { // Only refresh if prioritization is enabled
                        List<Integer> refreshedList = ConfigUtils.findAllAmmoSlotsForCrossbow(player, cfg.crossbowAmmoType); // Refresh the list with current available ammo
                        serialHandler.setSerialAmmoList(refreshedList); // Update serial handler with refreshed list
                        if (!refreshedList.isEmpty()) {
                            // Try again with the refreshed list
                            ammoSlot = ConfigUtils.findSerialAmmoSlotForCrossbow(player, cfg.crossbowAmmoType, refreshedList, currentIdx);
                        }
                    }
                    
                    if (ammoSlot != -1) {
                        // Always increment the serial index when we find and move an item, regardless of updateOriginalSlot
                        int newIndex = currentIdx + 1;
                        // If we've gone past the end of the list, loop back to the beginning
                        if (!currentSerialList.isEmpty() && newIndex >= currentSerialList.size()) {
                            newIndex = 0;
                        }
                        serialHandler.setCurrentSerialIndex(newIndex);
                    }
                    break;
                case REGULAR:
                default:
                    // For crossbows: 
                    // - ROCKETS mode: ONLY use explosive rockets (with firework stars), no plain rockets
                    // - ARROWS mode: ONLY use special arrows (tipped/spectral), never plain arrows
                    // - AUTO mode: explosive rockets first, then special arrows as fallback (never plain ammo)
                    ammoSlot = ConfigUtils.findAmmoSlotForCrossbow(player, cfg.crossbowAmmoType);
                    break;
            }
        } catch (Exception e) {
            ArchersOffhand.LOGGER.error("[Crossbow] Error during ammo slot finding: " + e.getMessage(), e);
            return; // Exit if there's an error finding slots
        }
        
        if (ammoSlot != -1) {
            // Determine what type of ammo we're moving for messaging
            String ammoType = "unknown";
            try {
                String itemTranslationKey = player.getInventory().getStack(ammoSlot).getItem().getTranslationKey();
                ammoType = itemTranslationKey != null && itemTranslationKey.contains("firework_rocket") ? "rockets" : "arrows";
            } catch (Exception e) {
                ammoType = "ammo"; // Fallback
            }
            
            boolean success = false;
            if (updateOriginalSlot) {
                success = InventoryUtils.moveItemToOffhand(client, player, ammoSlot);
            } else {
                success = InventoryUtils.moveItemToOffhandNoUpdate(client, player, ammoSlot);
            }
            
            if (success) {
                // Play sound cue if enabled
                playSwitchSound(client, "rocket"); // Using rocket sound type for crossbow ammo
                
                if (cfg.debugLogging) {
                    String modeName = cfg.ammoMode.toString().toLowerCase();
                    String updateType = updateOriginalSlot ? "" : " (no slot update)";
                    InventoryUtils.sendDebugMessage(client, "[Crossbow - " + modeName + updateType + "] Moved " + ammoType + " to offhand, original item to slot " + ammoSlot);
                }
            }
        } else {
            if (cfg.debugLogging) {
                InventoryUtils.sendDebugMessage(client, "[Crossbow] No rockets or arrows found in inventory");
            }
        }
    }

    private static void restoreOriginalItems(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg) {
        if (client == null || player == null) {
            ArchersOffhand.LOGGER.warn("[Restoration] Invalid client/player state, skipping restoration");
            return;
        }
        
        try {
            if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SHUFFLE && shuffleOriginalOffhandSlot != -1) {
                // In shuffle mode, use the specifically tracked original offhand slot
                // We need to manually restore from the specific slot
                boolean success = InventoryUtils.restoreOriginalItem(client, player, shuffleOriginalOffhandSlot);
                
                if (success && cfg.debugLogging) {
                    InventoryUtils.sendDebugMessage(client, "[Restoration - Shuffle] Restored original offhand item from slot " + shuffleOriginalOffhandSlot);
                }
            } else if (cfg.ammoMode == ArchersOffhandConfig.AmmoSwitchMode.SERIAL && serialHandler.getSerialOriginalOffhandSlot() != -1) {
                // In serial mode, use the specifically tracked original offhand slot
                // We need to manually restore from the specific slot
                boolean success = InventoryUtils.restoreOriginalItem(client, player, serialHandler.getSerialOriginalOffhandSlot());
                
                if (success && cfg.debugLogging) {
                    InventoryUtils.sendDebugMessage(client, "[Restoration - Serial] Restored original offhand item from slot " + serialHandler.getSerialOriginalOffhandSlot());
                }
            } else {
                // For regular mode, use the existing restoration method
                // Capture the original slot before restoration happens
                int originalSlot = originalItemSlot;
                
                if (originalSlot != -1) {
                    boolean success = InventoryUtils.restoreOriginalItem(client, player, originalSlot);
                    if (success && cfg.debugLogging) {
                        InventoryUtils.sendDebugMessage(client, "[Restoration] Restored original offhand item and ammo back to inventory slot " + originalSlot);
                    }
                } else if (cfg.debugLogging) {
                    InventoryUtils.sendDebugMessage(client, "[Restoration] Restored original offhand item (no previous item to restore)");
                }
            }
        } catch (Exception e) {
            ArchersOffhand.LOGGER.error("[Restoration] Error during item restoration: " + e.getMessage(), e);
        }
    }
    
    /**
     * Play a sound effect for ammo switching events
     */
    private static void playSwitchSound(MinecraftClient client, String soundType) {
        ArchersOffhandConfig cfg = ConfigManager.CONFIG;
        if (cfg == null || !cfg.enableSoundCues) return;
        
        if (client.player != null) {
            // Play a generic switching sound - can be customized based on soundType
            client.player.playSound(
                net.minecraft.sound.SoundEvents.BLOCK_LEVER_CLICK, // Using a simple, common sound
                0.5F, // volume
                soundType.equals("arrow") ? 1.0F : 1.2F // pitch - slightly different for arrows vs rockets
            );
        }
    }
    
    /**
     * Check for low ammo and send alerts if thresholds are met
     */
    private static void checkLowAmmoAlerts(MinecraftClient client, PlayerEntity player, ArchersOffhandConfig cfg) {
        if (client.player == null || cfg == null || !cfg.enableLowAmmoWarnings) return;
        
        // Count arrows and rockets in inventory
        int arrowCount = countArrows(player);
        int rocketCount = countRockets(player);
        
        // Check if below thresholds and send alerts
        if (arrowCount <= cfg.lowArrowThreshold && cfg.lowArrowThreshold > 0) {
            InventoryUtils.sendDebugMessage(client, "[Alert] Low on arrows: " + arrowCount + " remaining!");
        }
        
        if (rocketCount <= cfg.lowRocketThreshold && cfg.lowRocketThreshold > 0) {
            InventoryUtils.sendDebugMessage(client, "[Alert] Low on rockets: " + rocketCount + " remaining!");
        }
    }
    
    /**
     * Count all special arrows in player's inventory
     */
    private static int countArrows(PlayerEntity player) {
        if (player == null || player.getInventory() == null) return 0;
        
        var inv = player.getInventory();
        int count = 0;
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof net.minecraft.item.ArrowItem) {
                String itemId = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString();
                if (itemId.contains("spectral") || itemId.contains("tipped")) {
                    count += stack.getCount();
                }
            }
        }
        return count;
    }
    
    /**
     * Count all rockets in player's inventory
     */
    private static int countRockets(PlayerEntity player) {
        if (player == null || player.getInventory() == null) return 0;
        
        var inv = player.getInventory();
        int count = 0;
        boolean shouldScanHotbar = ConfigManager.CONFIG != null ? ConfigManager.CONFIG.scanHotbar : false;
        
        // If scanning hotbar, start from slot 0, otherwise start from slot 9 (skip hotbar)
        int startIndex = shouldScanHotbar ? 0 : 9;
        int endIndex = 36; // Total inventory slots to scan (hotbar + main inventory)
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(net.minecraft.item.Items.FIREWORK_ROCKET)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}
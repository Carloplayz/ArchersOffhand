package com.carloplayz.archersoffhand.utils;

import com.carloplayz.archersoffhand.OffhandHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;

/**
 * Utility class for inventory and item operations.
 * Optimized for performance with efficient slot management.
 */
public class InventoryUtils {

    /**
     * Move an item from a source slot to the offhand.
     * 
     * @param client The Minecraft client
     * @param player The player
     * @param sourceSlot The source slot index
     * @return True if successful, false otherwise
     */
    public static boolean moveItemToOffhand(MinecraftClient client, PlayerEntity player, int sourceSlot) {
        return moveItemToOffhandInternal(client, player, sourceSlot, true);
    }
    
    /**
     * Move an item to offhand without updating the tracking slot (for shuffle/serial modes).
     * 
     * @param client The Minecraft client
     * @param player The player
     * @param sourceSlot The source slot index
     * @return True if successful, false otherwise
     */
    public static boolean moveItemToOffhandNoUpdate(MinecraftClient client, PlayerEntity player, int sourceSlot) {
        return moveItemToOffhandInternal(client, player, sourceSlot, false);
    }
    
    /**
     * Internal method to move item to offhand with option to update original slot.
     */
    private static boolean moveItemToOffhandInternal(MinecraftClient client, PlayerEntity player, int sourceSlot, boolean updateOriginalSlot) {
        if (client.interactionManager == null) return false;

        // Convert inventory slot index to container slot index
        // Inventory slots: 0-8=hotbar, 9-35=main inventory
        // Container slots: 36-44=hotbar, 9-35=main inventory, 45=offhand
        int containerSlot = getContainerSlotFromInventoryIndex(sourceSlot);
        
        // First, pick up the item from inventory
        client.interactionManager.clickSlot(
            player.currentScreenHandler.syncId,
            containerSlot,
            0,
            SlotActionType.PICKUP,
            player
        );
        
        // Then place it in offhand (slot 45 in player container)
        client.interactionManager.clickSlot(
            player.currentScreenHandler.syncId,
            45, // offhand slot in container
            0,
            SlotActionType.PICKUP,
            player
        );
        
        // At this point, if there was an original offhand item, it's now on the cursor
        // Place it back in the source slot (now empty)
        if (!player.currentScreenHandler.getCursorStack().isEmpty()) {
            client.interactionManager.clickSlot(
                player.currentScreenHandler.syncId,
                containerSlot,
                0,
                SlotActionType.PICKUP,
                player
            );
        }
        
        if (updateOriginalSlot) {
            // Store the original inventory index in OffhandHandler
            OffhandHandler.setOriginalItemSlot(sourceSlot);
        }
        return true;
    }
    
    /**
     * Convert inventory index to container slot number.
     * In PlayerInventory: 0-8 = hotbar, 9-35 = main inventory
     * In Container: 36-44 = hotbar (corresponds to inventory 0-8), 9-35 = main inventory (same), 45 = offhand
     */
    public static int getContainerSlotFromInventoryIndex(int inventoryIndex) {
        if (inventoryIndex >= 0 && inventoryIndex <= 8) {
            // Hotbar slots: inventory index 0-8 maps to container slots 36-44
            return 36 + inventoryIndex;
        } else if (inventoryIndex >= 9 && inventoryIndex <= 35) {
            // Main inventory slots: same in both systems (9-35)
            return inventoryIndex;
        } else {
            // This shouldn't happen for normal inventory scanning
            return inventoryIndex;
        }
    }

    /**
     * Restore the original item to the offhand.
     */
    public static boolean restoreOriginalItem(MinecraftClient client, PlayerEntity player, int originalSlot) {
        if (client.interactionManager == null || originalSlot == -1) return false;

        // Pick up the current offhand item (should be ammo)
        client.interactionManager.clickSlot(
            player.currentScreenHandler.syncId,
            45, // offhand slot
            0,
            SlotActionType.PICKUP,
            player
        );
        
        // Convert the stored inventory index to container slot
        int containerSlot = getContainerSlotFromInventoryIndex(originalSlot);
        
        // Place it back in the original slot (where original item should be)
        client.interactionManager.clickSlot(
            player.currentScreenHandler.syncId,
            containerSlot,
            0,
            SlotActionType.PICKUP,
            player
        );
        
        // Now the original item should be on cursor, place it back in offhand
        if (!player.currentScreenHandler.getCursorStack().isEmpty()) {
            client.interactionManager.clickSlot(
                player.currentScreenHandler.syncId,
                45, // offhand slot
                0,
                SlotActionType.PICKUP,
                player
            );
        }
        
        // Clear any remaining cursor stack to be safe
        if (!player.currentScreenHandler.getCursorStack().isEmpty()) {
            client.interactionManager.clickSlot(
                player.currentScreenHandler.syncId,
                -999, // Outside inventory
                0,
                SlotActionType.PICKUP,
                player
            );
        }
        
        return true;
    }

    /**
     * Send a debug message to the player's chat.
     */
    public static void sendDebugMessage(MinecraftClient client, String message) {
        if (client.player == null) return;
        
        var formattedMessage = net.minecraft.text.Text.literal("[Archer's Offhand] " + message)
            .formatted(Formatting.GRAY);
        client.player.sendMessage(formattedMessage, false); // false = not action bar
    }
    
    /**
     * Check if an item stack is a shield or totem.
     */
    public static boolean isShieldOrTotem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        
        return stack.isOf(net.minecraft.item.Items.SHIELD) || 
               stack.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING);
    }
}
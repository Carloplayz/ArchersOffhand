package com.carloplayz.archersoffhand;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;

/**
 * @deprecated Use com.carloplayz.archersoffhand.utils.InventoryUtils instead.
 * This class is maintained for backward compatibility only.
 */
@Deprecated
public class InventoryManager {
    private int originalItemSlot = -1;

    public boolean moveItemToOffhand(MinecraftClient client, PlayerEntity player, int sourceSlot) {
        boolean result = com.carloplayz.archersoffhand.utils.InventoryUtils.moveItemToOffhand(client, player, sourceSlot);
        if (result) {
            originalItemSlot = sourceSlot; // Store the original inventory index for backward compatibility
        }
        return result;
    }
    
    // Move item to offhand without updating the originalItemSlot (for shuffle mode)
    public boolean moveItemToOffhandNoUpdate(MinecraftClient client, PlayerEntity player, int sourceSlot) {
        return com.carloplayz.archersoffhand.utils.InventoryUtils.moveItemToOffhandNoUpdate(client, player, sourceSlot);
    }
    
    // Convert inventory index to container slot number
    // In PlayerInventory: 0-8 = hotbar, 9-35 = main inventory
    // In Container: 36-44 = hotbar (corresponds to inventory 0-8), 9-35 = main inventory (same), 45 = offhand
    private int getContainerSlotFromInventoryIndex(int inventoryIndex) {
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

    public boolean restoreOriginalItem(MinecraftClient client, PlayerEntity player) {
        if (originalItemSlot == -1) return false;
        boolean result = com.carloplayz.archersoffhand.utils.InventoryUtils.restoreOriginalItem(client, player, originalItemSlot);
        if (result) {
            originalItemSlot = -1; // Reset tracking
        }
        return result;
    }

    public int getOriginalItemSlot() {
        return originalItemSlot;
    }

    public void setOriginalItemSlot(int slot) {
        this.originalItemSlot = slot;
    }
    
    // Restore from a specific slot (for shuffle mode)
    public boolean restoreFromSpecificSlot(MinecraftClient client, PlayerEntity player, int slot) {
        return com.carloplayz.archersoffhand.utils.InventoryUtils.restoreOriginalItem(client, player, slot);
    }
}
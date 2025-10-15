package com.carloplayz.archersoffhand;

import com.carloplayz.archersoffhand.config.ArchersOffhandConfig;
import com.carloplayz.archersoffhand.config.ConfigManager;
import com.carloplayz.archersoffhand.config.ArchersOffhandConfig.CrossbowAmmoType;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KeyBindingManager {
    private static KeyBinding toggleCrossbowAmmo;
    private static KeyBinding toggleAmmoMode;
    private static KeyBinding openConfigMenu;
    private static KeyBinding toggleGlobalMod;

    public static void initialize() {
        // Keybind to toggle between arrows/rockets/auto for crossbows
        toggleCrossbowAmmo = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.archersoffhand.toggle_crossbow_ammo",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.archersoffhand"
        ));

        // Keybind to toggle between ammo modes (REGULAR, SHUFFLE, SERIAL)
        toggleAmmoMode = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.archersoffhand.toggle_ammo_mode",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.archersoffhand"
        ));

        // Keybind to open config menu
        openConfigMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.archersoffhand.open_config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.archersoffhand"
        ));
        
        // Keybind to toggle the entire mod on/off
        toggleGlobalMod = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.archersoffhand.toggle_global",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.archersoffhand"
        ));
    }

    public static void onClientTick(MinecraftClient client) {
        while (toggleCrossbowAmmo.wasPressed()) {
            toggleCrossbowAmmoType(client);
        }

        while (toggleAmmoMode.wasPressed()) {
            toggleAmmoMode(client);
        }

        while (openConfigMenu.wasPressed()) {
            openConfigMenu(client);
        }
        
        while (toggleGlobalMod.wasPressed()) {
            toggleGlobalMod(client);
        }
    }

    private static void toggleCrossbowAmmoType(MinecraftClient client) {
        if (client == null || client.player == null) return;

        ArchersOffhandConfig config = ConfigManager.CONFIG;
        if (config == null) {
            ArchersOffhand.LOGGER.warn("[KeyBindingManager] Config is null when toggling crossbow ammo type");
            return;
        }

        // Cycle through ammo types: ARROWS -> ROCKETS -> AUTO -> ARROWS...
        CrossbowAmmoType current = config.crossbowAmmoType;
        CrossbowAmmoType next = getNextCrossbowAmmoType(current);
        
        config.crossbowAmmoType = next;
        ConfigManager.save();

        // Send colorful action bar message to player
        String ammoTypeName = getAmmoTypeName(next);
        Text message = Text.translatable("message.archersoffhand.crossbow_ammo_set", ammoTypeName).formatted(net.minecraft.util.Formatting.AQUA);
        client.player.sendMessage(message, true);
    }

    private static void toggleAmmoMode(MinecraftClient client) {
        if (client == null || client.player == null) return;

        ArchersOffhandConfig config = ConfigManager.CONFIG;
        if (config == null) {
            ArchersOffhand.LOGGER.warn("[KeyBindingManager] Config is null when toggling ammo mode");
            return;
        }

        // Cycle through ammo modes: REGULAR -> SHUFFLE -> SERIAL -> REGULAR...
        ArchersOffhandConfig.AmmoSwitchMode current = config.ammoMode;
        ArchersOffhandConfig.AmmoSwitchMode next = getNextAmmoMode(current);
        
        config.ammoMode = next;
        ConfigManager.save();

        // Send colorful action bar message to player
        String modeName = getAmmoModeName(next);
        Text message = Text.translatable("message.archersoffhand.ammo_mode_set", modeName).formatted(net.minecraft.util.Formatting.GOLD);
        client.player.sendMessage(message, true);
    }
    
    /**
     * Get the next crossbow ammo type in the cycle
     */
    private static CrossbowAmmoType getNextCrossbowAmmoType(CrossbowAmmoType current) {
        switch (current) {
            case ARROWS:
                return CrossbowAmmoType.ROCKETS;
            case ROCKETS:
                return CrossbowAmmoType.AUTO;
            case AUTO:
            default:
                return CrossbowAmmoType.ARROWS;
        }
    }
    
    /**
     * Get the next ammo mode in the cycle
     */
    private static ArchersOffhandConfig.AmmoSwitchMode getNextAmmoMode(ArchersOffhandConfig.AmmoSwitchMode current) {
        switch (current) {
            case REGULAR:
                return ArchersOffhandConfig.AmmoSwitchMode.SHUFFLE;
            case SHUFFLE:
                return ArchersOffhandConfig.AmmoSwitchMode.SERIAL;
            case SERIAL:
            default:
                return ArchersOffhandConfig.AmmoSwitchMode.REGULAR;
        }
    }

    private static void openConfigMenu(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) return;

        // Open the config menu
        client.execute(() -> {
            client.setScreen(com.carloplayz.archersoffhand.config.ArchersOffhandConfigScreen.create(client.currentScreen));
        });
    }

    private static String getAmmoTypeName(CrossbowAmmoType type) {
        switch (type) {
            case ARROWS:
                return "Arrows";
            case ROCKETS:
                return "Rockets";
            case AUTO:
                return "Auto (Rockets→Arrows)";
            default:
                return type.toString();
        }
    }

    private static String getAmmoModeName(ArchersOffhandConfig.AmmoSwitchMode mode) {
        switch (mode) {
            case REGULAR:
                return "Regular";
            case SHUFFLE:
                return "Shuffle";
            case SERIAL:
                return "Serial";
            default:
                return mode.toString();
        }
    }
    
    private static void toggleGlobalMod(MinecraftClient client) {
        if (client.player == null) return;

        ArchersOffhandConfig config = ConfigManager.CONFIG;
        if (config == null) return;

        // Toggle the global mod status
        config.globalToggleEnabled = !config.globalToggleEnabled;
        ConfigManager.save();

        // Send colorful action bar message to player
        String status = config.globalToggleEnabled ? "ENABLED" : "DISABLED";
        Text message = Text.translatable("message.archersoffhand.global_toggle", status)
            .formatted(net.minecraft.util.Formatting.GREEN);
        client.player.sendMessage(message, true);
    }
}
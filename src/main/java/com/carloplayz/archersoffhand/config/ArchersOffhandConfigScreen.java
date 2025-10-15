package com.carloplayz.archersoffhand.config;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/**
 * YACL config screen builder. Create and open this from the mod menu or a keybind.
 */
public class ArchersOffhandConfigScreen {
    public static Screen create(Screen parent) {
        // Create the option list
        Option<Boolean> enabledOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Enabled"))
                .description(OptionDescription.of(Text.literal("Whether the mod is active")))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.enabled,
                    val -> ConfigManager.CONFIG.enabled = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();



        Option<Double> lowHealthThresholdOption = Option.createBuilder(Double.class)
                .name(Text.literal("Low health threshold"))
                .description(OptionDescription.of(Text.literal("Health threshold below which original offhand is restored")))
                .binding(
                    6.0, // default value
                    () -> ConfigManager.CONFIG.lowHealthThreshold,
                    val -> ConfigManager.CONFIG.lowHealthThreshold = val
                )
                .controller(opt -> DoubleSliderControllerBuilder.create(opt).range(0.0, 20.0).step(0.5))
                .build();

        Option<Boolean> restoreOnLowHealthOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Restore offhand on low health"))
                .description(OptionDescription.of(Text.literal("Restore original offhand item when health drops below threshold")))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.restoreOffhandOnLowHealth,
                    val -> ConfigManager.CONFIG.restoreOffhandOnLowHealth = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Boolean> allowReplaceShieldTotemOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Allow replace shield/totem"))
                .description(OptionDescription.of(Text.literal("Allow replacing shields or totems in offhand")))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.allowReplaceShieldTotem,
                    val -> ConfigManager.CONFIG.allowReplaceShieldTotem = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<ArchersOffhandConfig.OperationMode> operationModeOption = Option.createBuilder(ArchersOffhandConfig.OperationMode.class)
                .name(Text.literal("Operation Mode"))
                .description(OptionDescription.of(Text.literal("The operation mode for the mod")))
                .binding(
                    ArchersOffhandConfig.OperationMode.NORMAL, // default value
                    () -> ConfigManager.CONFIG.operationMode,
                    val -> ConfigManager.CONFIG.operationMode = val
                )
                .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ArchersOffhandConfig.OperationMode.class))
                .build();

        // Advanced options
        Option<Boolean> debugLoggingOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Debug logging"))
                .description(OptionDescription.of(Text.literal("Enable detailed logging for debugging")))
                .binding(
                    false, // default value
                    () -> ConfigManager.CONFIG.debugLogging,
                    val -> ConfigManager.CONFIG.debugLogging = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Boolean> scanHotbarOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Scan Hotbar"))
                .description(OptionDescription.of(
                    Text.literal("Whether to include hotbar slots when searching for arrows/rockets"),
                    Text.literal("When disabled (default), only searches main inventory (slots 9-35)")
                ))
                .binding(
                    false, // default: do not scan hotbar
                    () -> ConfigManager.CONFIG.scanHotbar,
                    val -> ConfigManager.CONFIG.scanHotbar = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        // Create categories
        Option<ArchersOffhandConfig.CrossbowAmmoType> crossbowAmmoTypeOption = Option.createBuilder(ArchersOffhandConfig.CrossbowAmmoType.class)
                .name(Text.literal("Crossbow Ammo Type"))
                .description(OptionDescription.of(
                    Text.literal("Type of ammo to use with crossbow"),
                    Text.literal("ARROWS: Use arrows, ROCKETS: Use firework rockets, AUTO: Use rockets first, arrows as fallback")
                ))
                .binding(
                    ArchersOffhandConfig.CrossbowAmmoType.AUTO, // default
                    () -> ConfigManager.CONFIG.crossbowAmmoType,
                    val -> ConfigManager.CONFIG.crossbowAmmoType = val
                )
                .controller(opt -> EnumControllerBuilder.create(opt).enumClass(ArchersOffhandConfig.CrossbowAmmoType.class))
                .build();

        // Advanced delay options
        Option<Integer> inventoryMovementDelayOption = Option.createBuilder(Integer.class)
                .name(Text.literal("Inventory Movement Delay (ticks)"))
                .description(OptionDescription.of(
                    Text.literal("Delay in ticks between inventory movement operations"),
                    Text.literal("Lower values = faster item movement (0-1 for singleplayer, higher for performance)")
                ))
                .binding(
                    1, // default value
                    () -> ConfigManager.CONFIG.inventoryMovementDelayTicks,
                    val -> ConfigManager.CONFIG.inventoryMovementDelayTicks = val
                )
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 20).step(1))
                .build();

        Option<Integer> inventoryScanDelayOption = Option.createBuilder(Integer.class)
                .name(Text.literal("Inventory Scan Delay (ticks)"))
                .description(OptionDescription.of(
                    Text.literal("Delay in ticks between full inventory scanning operations"),
                    Text.literal("Higher values = better performance, lower values = more responsive scanning")
                ))
                .binding(
                    5, // default value
                    () -> ConfigManager.CONFIG.inventoryScanDelayTicks,
                    val -> ConfigManager.CONFIG.inventoryScanDelayTicks = val
                )
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 40).step(1))
                .build();

        Option<Integer> hotbarScanDelayOption = Option.createBuilder(Integer.class)
                .name(Text.literal("Hotbar Scan Delay (ticks)"))
                .description(OptionDescription.of(
                    Text.literal("Delay in ticks between hotbar scanning operations"),
                    Text.literal("Higher values = better performance, lower values = more responsive scanning")
                ))
                .binding(
                    10, // default value
                    () -> ConfigManager.CONFIG.hotbarScanDelayTicks,
                    val -> ConfigManager.CONFIG.hotbarScanDelayTicks = val
                )
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 40).step(1))
                .build();

        Option<Integer> offhandScanDelayOption = Option.createBuilder(Integer.class)
                .name(Text.literal("Offhand Scan Delay (ticks)"))
                .description(OptionDescription.of(
                    Text.literal("Delay in ticks between offhand scanning operations"),
                    Text.literal("Higher values = better performance, lower values = more responsive scanning")
                ))
                .binding(
                    3, // default value
                    () -> ConfigManager.CONFIG.offhandScanDelayTicks,
                    val -> ConfigManager.CONFIG.offhandScanDelayTicks = val
                )
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 40).step(1))
                .build();

        Option<Boolean> enableSoundCuesOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Enable Sound Cues"))
                .description(OptionDescription.of(
                    Text.literal("Enable audio feedback when ammo switches occur")
                ))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.enableSoundCues,
                    val -> ConfigManager.CONFIG.enableSoundCues = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Integer> lowArrowThresholdOption = Option.createBuilder(Integer.class)
                .name(Text.literal("Low Arrow Threshold"))
                .description(OptionDescription.of(
                    Text.literal("Number of arrows remaining when to show low ammo alert"),
                    Text.literal("Alert triggers when arrow count drops to this number or below")
                ))
                .binding(
                    5, // default value
                    () -> ConfigManager.CONFIG.lowArrowThreshold,
                    val -> ConfigManager.CONFIG.lowArrowThreshold = val
                )
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 50).step(1))
                .build();

        Option<Integer> lowRocketThresholdOption = Option.createBuilder(Integer.class)
                .name(Text.literal("Low Rocket Threshold"))
                .description(OptionDescription.of(
                    Text.literal("Number of rockets remaining when to show low ammo alert"),
                    Text.literal("Alert triggers when rocket count drops to this number or below")
                ))
                .binding(
                    3, // default value
                    () -> ConfigManager.CONFIG.lowRocketThreshold,
                    val -> ConfigManager.CONFIG.lowRocketThreshold = val
                )
                .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(1, 50).step(1))
                .build();

        Option<Boolean> enableLowAmmoWarningsOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Enable Low Ammo Warnings"))
                .description(OptionDescription.of(
                    Text.literal("Enable alerts when arrow/rocket count drops below configured thresholds")
                ))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.enableLowAmmoWarnings,
                    val -> ConfigManager.CONFIG.enableLowAmmoWarnings = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        // Additional options
        Option<Boolean> enableInventoryCacheOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Enable Inventory Cache"))
                .description(OptionDescription.of(Text.literal("Enable inventory caching for better performance")))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.enableInventoryCache,
                    val -> ConfigManager.CONFIG.enableInventoryCache = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Boolean> allowCrossbowSwitchingOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Allow Crossbow Switching"))
                .description(OptionDescription.of(Text.literal("Allow switching between different crossbow ammunition types")))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.allowCrossbowSwitching,
                    val -> ConfigManager.CONFIG.allowCrossbowSwitching = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Boolean> enableAmmoPrioritizationOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Enable Ammo Prioritization"))
                .description(OptionDescription.of(Text.literal("Enable prioritization of ammo types based on configuration")))
                .binding(
                    true, // default value
                    () -> ConfigManager.CONFIG.enableAmmoPrioritization,
                    val -> ConfigManager.CONFIG.enableAmmoPrioritization = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Boolean> enableQuickSwitchOption = Option.createBuilder(Boolean.class)
                .name(Text.literal("Enable Quick Switch"))
                .description(OptionDescription.of(Text.literal("Enable quick switching when ammo runs low")))
                .binding(
                    false, // default value
                    () -> ConfigManager.CONFIG.enableQuickSwitch,
                    val -> ConfigManager.CONFIG.enableQuickSwitch = val
                )
                .controller(BooleanControllerBuilder::create)
                .build();

        ConfigCategory generalCategory = ConfigCategory.createBuilder()
                .name(Text.literal("General"))
                .option(enabledOption)
                .option(lowHealthThresholdOption)
                .option(restoreOnLowHealthOption)
                .option(allowReplaceShieldTotemOption)
                .option(operationModeOption)
                .option(crossbowAmmoTypeOption)
                .option(enableInventoryCacheOption)
                .option(allowCrossbowSwitchingOption)
                .option(enableAmmoPrioritizationOption)
                .option(enableQuickSwitchOption)
                .build();

        ConfigCategory advancedCategory = ConfigCategory.createBuilder()
                .name(Text.literal("Advanced"))
                .option(debugLoggingOption)
                .option(scanHotbarOption)
                .option(inventoryMovementDelayOption)
                .option(inventoryScanDelayOption)
                .option(hotbarScanDelayOption)
                .option(offhandScanDelayOption)
                .option(enableSoundCuesOption)
                .option(enableLowAmmoWarningsOption)
                .option(lowArrowThresholdOption)
                .option(lowRocketThresholdOption)
                .build();

        // Create the GUI
        YetAnotherConfigLib yacl = YetAnotherConfigLib.createBuilder()
                .title(Text.literal("Archer's Offhand Settings"))
                .category(generalCategory)
                .category(advancedCategory)
                .save(ConfigManager::save)
                .build();

        return yacl.generateScreen(parent);
    }
    
    private static String formatRocketPreferences(List<ArchersOffhandConfig.RocketPreference> rocketPrefs) {
        StringBuilder rockets = new StringBuilder();
        for (ArchersOffhandConfig.RocketPreference r : rocketPrefs) {
            if (rockets.length() > 0) rockets.append("\n");
            rockets.append(r.flight).append("|").append(r.explosive);
        }
        return rockets.toString();
    }
    
    private static String getArrowDisplayName(String itemId) {
        // Handle specific tipped arrows with NBT data
        if (itemId.startsWith("minecraft:tipped_arrow{Potion:")) {
            // Extract potion type from NBT
            int start = itemId.indexOf("\"");
            int end = itemId.indexOf("\"", start + 1);
            if (start != -1 && end != -1) {
                String potionId = itemId.substring(start + 1, end);
                String potionName = potionId.replace("minecraft:", "").replace("_", " ");
                return "Tipped Arrow of " + Character.toUpperCase(potionName.charAt(0)) + potionName.substring(1);
            }
            return "Tipped Arrow"; // Fallback
        }
        
        // Simple mapping - in a real implementation you'd want a more robust system
        switch (itemId) {
            case "minecraft:arrow":
                return "Arrow";
            case "minecraft:spectral_arrow":
                return "Spectral Arrow";
            case "minecraft:tipped_arrow":
                return "Tipped Arrow";
            default:
                // Attempt to create a display name from the item ID
                String name = itemId.replace("minecraft:", "").replace("_", " ");
                return Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
    }
    
    private static String getArrowCategory(String itemId) {
        if (itemId.contains("spectral")) {
            return "Special";
        } else if (itemId.contains("tipped_arrow{Potion:")) {
            // Extract potion type to have a more specific category
            int start = itemId.indexOf("\"");
            int end = itemId.indexOf("\"", start + 1);
            if (start != -1 && end != -1) {
                String potionId = itemId.substring(start + 1, end);
                return "Tipped (" + Character.toUpperCase(potionId.charAt(0)) + potionId.substring(1) + ")";
            }
            return "Tipped";
        } else if (itemId.contains("tipped")) {
            return "Tipped";
        } else if (itemId.contains("arrow")) {
            return "Basic";
        } else {
            return "Other";
        }
    }
    
    /**
     * Helper method to create boolean options with consistent formatting
     */
    private static Option<Boolean> createBooleanOption(
        String name,
        String description,
        boolean defaultValue,
        java.util.function.Supplier<Boolean> getter,
        java.util.function.Consumer<Boolean> setter
    ) {
        return Option.createBuilder(Boolean.class)
                .name(Text.literal(name))
                .description(OptionDescription.of(Text.literal(description)))
                .binding(
                    defaultValue,
                    getter,
                    setter
                )
                .controller(BooleanControllerBuilder::create)
                .build();
    }
}
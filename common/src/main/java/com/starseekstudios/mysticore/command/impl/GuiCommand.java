package com.starseekstudios.mysticore.command.impl;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starseekstudios.mysticore.command.SimpleCommand;
import com.starseekstudios.mysticore.gui.Gui;
import com.starseekstudios.mysticore.gui.Icons;
import com.starseekstudios.mysticore.gui.widgets.FrameMultiplexerWidget;
import com.starseekstudios.mysticore.gui.widgets.FrameWidget;
import com.starseekstudios.mysticore.gui.widgets.ItemWidget;
import com.starseekstudios.mysticore.item.UsableItemManager.UsableItem;
import com.starseekstudios.mysticore.platform.Services;
import com.starseekstudios.mysticore.platform.services.Billboard;
import com.starseekstudios.mysticore.platform.services.CollisionRule;
import com.starseekstudios.mysticore.platform.services.GameMode;
import com.starseekstudios.mysticore.platform.services.Visibility;
import com.starseekstudios.mysticore.platform.services.item.ItemDataType;
import com.starseekstudios.mysticore.platform.services.item.data.AttributeModifierData;
import com.starseekstudios.mysticore.platform.services.item.data.AttributeOperation;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlot;
import com.starseekstudios.mysticore.platform.services.item.data.EquipmentSlotGroup;
import com.starseekstudios.mysticore.platform.services.item.data.PotionData;
import com.starseekstudios.mysticore.platform.util.*;
import com.starseekstudios.mysticore.text.Color;
import com.starseekstudios.mysticore.text.TextUtil;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

import org.joml.Vector2i;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class GuiCommand implements SimpleCommand {

    private static final Key TABS_KEY = Key.key("mysticore", "tabs");
    private static final Key ENTITIES_TAB = Key.key("mysticore", "entities");
    private static final Key PLAYER_TAB = Key.key("mysticore", "player");
    private static final Key WORLD_TAB = Key.key("mysticore", "world");
    private static final Key ITEMS_TAB = Key.key("mysticore", "items");
    private static final Key TEAMS_TAB = Key.key("mysticore", "teams");

    private static ItemStackWrapper makeButton(Key itemId, String label) {
        ItemStackWrapper item = ItemStackWrapper.create(itemId);
        item.setDisplayName(TextUtil.formatText(label));
        return item;
    }

    private static ItemWidget createTabButton(Key tabKey, String label, int dyeColor) {
        ItemStackWrapper item = ItemStackWrapper.create(Key.key("leather_horse_armor"));
        item.set(ItemDataType.DYED_COLOR, new Color(dyeColor));
        item.setDisplayName(TextUtil.formatText(label));
        return new ItemWidget(item)
                .setClickAction(ctx -> {
                    if (ctx.getInventoryHandler() instanceof Gui.GuiHandler handler) {
                        handler.getLabeledWidget(FrameMultiplexerWidget.class, TABS_KEY)
                                .ifPresent(mux -> {
                                    if (mux.changeFrame(tabKey)) {
                                        handler.reloadInventory();
                                    }
                                });
                    }
                });
    }

    private static String getPlayerNameString(PlayerWrapper player) {
        return player.getNameString();
    }

    private static void buildEntitiesTab(FrameWidget frame) {
        frame.fillBackground(0);

        // Spawn Armor Stand
        frame.putWidget(
                1,
                new Vector2i(1, 0),
                new ItemWidget(makeButton(Key.key("armor_stand"), "Spawn Armor Stand"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            ArmorStandWrapper stand = ArmorStandWrapper.spawn(loc);
                            stand.setArms(true);
                            stand.setSmall(true);
                            stand.setHeadPose(30, 45, 0);
                            stand.setCustomName(Component.text("Test Stand", NamedTextColor.GREEN));
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Spawned armor stand!"));
                        }));

        // Text Display
        frame.putWidget(
                1,
                new Vector2i(3, 0),
                new ItemWidget(makeButton(Key.key("oak_sign"), "Text Display"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation().add(0, 2, 0);
                            TextDisplayWrapper display = TextDisplayWrapper.spawn(loc);
                            display.setText(
                                    Component.text("Hello ", TextColor.color(0x55FF55))
                                            .append(
                                                    Component.text(
                                                            "World!", TextColor.color(0xFF5555))));
                            display.setBillboard(Billboard.CENTER);
                            display.setShadowed(true);
                            display.setBackgroundColor(0x80000000);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Spawned text display!"));
                        }));

        // Block Display
        frame.putWidget(
                1,
                new Vector2i(5, 0),
                new ItemWidget(makeButton(Key.key("diamond_block"), "Block Display"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation().add(0, 2, 0);
                            BlockDisplayWrapper display =
                                    BlockDisplayWrapper.spawn(loc, Key.key("diamond_block"));
                            display.setBillboard(Billboard.CENTER);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Spawned block display!"));
                        }));

        // Item Display
        frame.putWidget(
                1,
                new Vector2i(7, 0),
                new ItemWidget(makeButton(Key.key("golden_apple"), "Item Display"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation().add(0, 2, 0);
                            ItemStackWrapper apple =
                                    ItemStackWrapper.create(Key.key("enchanted_golden_apple"));
                            ItemDisplayWrapper display = ItemDisplayWrapper.spawn(loc, apple);
                            display.setBillboard(Billboard.CENTER);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Spawned item display!"));
                        }));

        // Mannequin
        frame.putWidget(
                1,
                new Vector2i(1, 2),
                new ItemWidget(makeButton(Key.key("player_head"), "Mannequin"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            MannequinWrapper mannequin = MannequinWrapper.spawn(loc);
                            mannequin.setProfile(player.getUUID(), getPlayerNameString(player));
                            mannequin.setImmovable(true);
                            mannequin.setSkinParts(true, true, true, true, true, true, true);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Spawned mannequin!"));
                        }));

        // Drop Item
        frame.putWidget(
                1,
                new Vector2i(3, 2),
                new ItemWidget(makeButton(Key.key("golden_carrot"), "Drop Item"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            ItemStackWrapper carrots =
                                    ItemStackWrapper.create(Key.key("golden_carrot"), 5);
                            ItemEntityWrapper.spawn(loc, carrots);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Dropped 5 golden carrots!"));
                        }));

        // Spawn Zombie
        frame.putWidget(
                1,
                new Vector2i(5, 2),
                new ItemWidget(makeButton(Key.key("zombie_head"), "Spawn Zombie"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            EntityWrapper zombie =
                                    Services.ENTITY.spawnEntity(loc, Key.key("minecraft:zombie"));
                            zombie.setCustomName(Component.text("Test Zombie", NamedTextColor.RED));
                            player.toAudience().sendMessage(TextUtil.formatText("Spawned zombie!"));
                        }));

        // Nearby Entities
        frame.putWidget(
                1,
                new Vector2i(7, 2),
                new ItemWidget(makeButton(Key.key("spyglass"), "Nearby Entities"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            Collection<EntityWrapper> nearby =
                                    Services.ENTITY.getNearbyEntities(loc, 10);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Nearby entities (" + nearby.size() + "):"));
                            Map<Key, Long> typeCounts =
                                    nearby.stream()
                                            .collect(
                                                    Collectors.groupingBy(
                                                            EntityWrapper::getEntityType,
                                                            Collectors.counting()));
                            typeCounts.forEach((type, count) ->
                                    player.toAudience()
                                            .sendMessage(
                                                    Component.text(
                                                            "  " + type.value() + " x" + count,
                                                            NamedTextColor.GRAY)));
                        }));
    }

    private static void buildPlayerTab(FrameWidget frame) {
        frame.fillBackground(0);

        // Give Armor
        frame.putWidget(
                1,
                new Vector2i(1, 0),
                new ItemWidget(makeButton(Key.key("diamond_helmet"), "Give Armor"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.setEquipment(
                                    EquipmentSlot.HEAD,
                                    ItemStackWrapper.create(Key.key("diamond_helmet")));
                            player.setEquipment(
                                    EquipmentSlot.CHEST,
                                    ItemStackWrapper.create(Key.key("diamond_chestplate")));
                            player.setEquipment(
                                    EquipmentSlot.LEGS,
                                    ItemStackWrapper.create(Key.key("diamond_leggings")));
                            player.setEquipment(
                                    EquipmentSlot.FEET,
                                    ItemStackWrapper.create(Key.key("diamond_boots")));
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Equipped diamond armor!"));
                        }));

        // Give Weapons
        frame.putWidget(
                1,
                new Vector2i(3, 0),
                new ItemWidget(makeButton(Key.key("diamond_sword"), "Give Weapons"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.setEquipment(
                                    EquipmentSlot.MAINHAND,
                                    ItemStackWrapper.create(Key.key("diamond_sword")));
                            player.setEquipment(
                                    EquipmentSlot.OFFHAND,
                                    ItemStackWrapper.create(Key.key("shield")));
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Equipped weapons!"));
                        }));

        // Speed II
        frame.putWidget(
                1,
                new Vector2i(5, 0),
                new ItemWidget(makeButton(Key.key("potion"), "Speed II"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.addEffect(Key.key("minecraft:speed"), 200, 1, true, true);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Applied Speed II for 10 seconds!"));
                        }));

        // Night Vision
        frame.putWidget(
                1,
                new Vector2i(7, 0),
                new ItemWidget(makeButton(Key.key("fermented_spider_eye"), "Night Vision"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.addEffect(Key.key("minecraft:night_vision"), 600, 0, true, true);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Applied Night Vision for 30 seconds!"));
                        }));

        // Clear Effects
        frame.putWidget(
                1,
                new Vector2i(1, 2),
                new ItemWidget(makeButton(Key.key("milk_bucket"), "Clear Effects"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.clearEffects();
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Cleared all effects!"));
                        }));

        // Full Heal
        frame.putWidget(
                1,
                new Vector2i(3, 2),
                new ItemWidget(makeButton(Key.key("golden_apple"), "Full Heal"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.heal(player.getMaxHealth());
                            player.toAudience().sendMessage(TextUtil.formatText("Fully healed!"));
                        }));

        // Damage (2 hearts)
        frame.putWidget(
                1,
                new Vector2i(5, 2),
                new ItemWidget(makeButton(Key.key("wither_rose"), "Damage (2 hearts)"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.damage(4.0);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Took 2 hearts of damage!"));
                        }));

        // Toggle Invisible
        frame.putWidget(
                1,
                new Vector2i(7, 2),
                new ItemWidget(makeButton(Key.key("glass"), "Toggle Invisible"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            boolean wasInvisible = player.isInvisible();
                            player.setInvisible(!wasInvisible);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Invisibility: "
                                                            + (!wasInvisible ? "ON" : "OFF")));
                        }));

        // Cycle Game Mode
        frame.putWidget(
                1,
                new Vector2i(1, 4),
                new ItemWidget(makeButton(Key.key("command_block"), "Cycle Game Mode"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            GameMode current = player.getGameMode();
                            GameMode next =
                                    switch (current) {
                                        case SURVIVAL -> GameMode.CREATIVE;
                                        case CREATIVE -> GameMode.ADVENTURE;
                                        case ADVENTURE -> GameMode.SPECTATOR;
                                        case SPECTATOR -> GameMode.SURVIVAL;
                                    };
                            player.setGameMode(next);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Game mode: " + next.name()));
                        }));

        // Set Respawn Here
        frame.putWidget(
                1,
                new Vector2i(3, 4),
                new ItemWidget(makeButton(Key.key("red_bed"), "Set Respawn Here"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.setRespawnLocation(player.getLocation());
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Respawn point set to your location!"));
                        }));

        // Teleport to Respawn
        frame.putWidget(
                1,
                new Vector2i(5, 4),
                new ItemWidget(makeButton(Key.key("compass"), "Go to Respawn"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.getRespawnLocation()
                                    .ifPresentOrElse(
                                            loc -> {
                                                player.teleport(loc);
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText(
                                                                        "Teleported to respawn!"));
                                            },
                                            () ->
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "No respawn point set!")));
                        }));

        // Spectator Target (nearest entity)
        frame.putWidget(
                1,
                new Vector2i(7, 4),
                new ItemWidget(makeButton(Key.key("ender_eye"), "Spectate Nearest"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            if (player.getGameMode() != GameMode.SPECTATOR) {
                                player.setGameMode(GameMode.SPECTATOR);
                            }
                            Collection<EntityWrapper> nearby =
                                    Services.ENTITY.getNearbyEntities(player.getLocation(), 20);
                            nearby.stream()
                                    .filter(e -> !e.getUUID().equals(player.getUUID()))
                                    .findFirst()
                                    .ifPresentOrElse(
                                            target -> {
                                                player.setSpectatorTarget(target);
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText(
                                                                        "Now spectating: "
                                                                                + target.getEntityType()
                                                                                        .value()));
                                            },
                                            () ->
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "No nearby entities found!")));
                        }));
    }

    private static void buildWorldTab(FrameWidget frame) {
        frame.fillBackground(0);

        // Set Block (Stone)
        frame.putWidget(
                1,
                new Vector2i(1, 0),
                new ItemWidget(makeButton(Key.key("grass_block"), "Set Block (Stone)"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            LocationWrapper feetBlock =
                                    new LocationWrapper(
                                            loc.worldKey(),
                                            loc.getBlockX(),
                                            loc.getBlockY(),
                                            loc.getBlockZ());
                            feetBlock.setBlockType(Key.key("minecraft:stone"));
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText("Set block at feet to stone!"));
                        }));

        // Set Block (TNT)
        frame.putWidget(
                1,
                new Vector2i(3, 0),
                new ItemWidget(makeButton(Key.key("tnt"), "Set Block (TNT)"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            LocationWrapper feetBlock =
                                    new LocationWrapper(
                                            loc.worldKey(),
                                            loc.getBlockX(),
                                            loc.getBlockY(),
                                            loc.getBlockZ());
                            feetBlock.setBlockType(Key.key("minecraft:tnt"), false);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Set block at feet to TNT (no physics)!"));
                        }));

        // World Info
        frame.putWidget(
                1,
                new Vector2i(5, 0),
                new ItemWidget(makeButton(Key.key("compass"), "World Info"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.getLocation()
                                    .getWorld()
                                    .ifPresent(world -> {
                                        LocationWrapper spawn = world.getSpawnLocation();
                                        player.toAudience()
                                                .sendMessage(TextUtil.formatText("World Info:"));
                                        player.toAudience()
                                                .sendMessage(
                                                        Component.text(
                                                                "  Name: " + world.getName(),
                                                                NamedTextColor.GRAY));
                                        player.toAudience()
                                                .sendMessage(
                                                        Component.text(
                                                                "  Key: " + world.getKey(),
                                                                NamedTextColor.GRAY));
                                        player.toAudience()
                                                .sendMessage(
                                                        Component.text(
                                                                "  Y range: "
                                                                        + world.getMinY()
                                                                        + " to "
                                                                        + world.getMaxY(),
                                                                NamedTextColor.GRAY));
                                        player.toAudience()
                                                .sendMessage(
                                                        Component.text(
                                                                "  Spawn: "
                                                                        + spawn.getBlockX()
                                                                        + ", "
                                                                        + spawn.getBlockY()
                                                                        + ", "
                                                                        + spawn.getBlockZ(),
                                                                NamedTextColor.GRAY));
                                    });
                        }));

        // Delayed Message
        frame.putWidget(
                1,
                new Vector2i(7, 0),
                new ItemWidget(makeButton(Key.key("clock"), "Delayed Message"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText("Sending message in 3 seconds..."));
                            Services.SCHEDULER.runLater(
                                    () ->
                                            player.toAudience()
                                                    .sendMessage(
                                                            TextUtil.formatText(
                                                                    "Hello from the scheduler!")),
                                    60);
                        }));

        // Repeating Message
        frame.putWidget(
                1,
                new Vector2i(1, 2),
                new ItemWidget(makeButton(Key.key("redstone"), "Repeating Msg"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            AtomicInteger count = new AtomicInteger(0);
                            ScheduledTask[] taskHolder = new ScheduledTask[1];
                            taskHolder[0] =
                                    Services.SCHEDULER.runRepeating(
                                            () -> {
                                                int current = count.incrementAndGet();
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText(
                                                                        "Repeating message #"
                                                                                + current));
                                                if (current >= 5) {
                                                    taskHolder[0].cancel();
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "Repeating task cancelled after 5 messages."));
                                                }
                                            },
                                            20,
                                            20);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText(
                                                    "Started repeating task (every 1 second, 5 times)..."));
                        }));

        // Teleport to Spawn
        frame.putWidget(
                1,
                new Vector2i(3, 2),
                new ItemWidget(makeButton(Key.key("ender_eye"), "Teleport to Spawn"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            player.getLocation()
                                    .getWorld()
                                    .ifPresent(world -> {
                                        LocationWrapper spawn = world.getSpawnLocation();
                                        player.teleport(spawn);
                                        player.toAudience()
                                                .sendMessage(
                                                        TextUtil.formatText(
                                                                "Teleported to spawn!"));
                                    });
                        }));

        // Block Under Me
        frame.putWidget(
                1,
                new Vector2i(5, 2),
                new ItemWidget(makeButton(Key.key("map"), "Block Under Me"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            LocationWrapper loc = player.getLocation();
                            LocationWrapper underFeet =
                                    new LocationWrapper(
                                            loc.worldKey(),
                                            loc.getBlockX(),
                                            loc.getBlockY() - 1,
                                            loc.getBlockZ());
                            Key blockType = underFeet.getBlockType();
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText("Block under you: " + blockType));
                        }));
    }

    private static void buildItemsTab(FrameWidget frame) {
        frame.fillBackground(0);

        // Custom Sword
        frame.putWidget(
                1,
                new Vector2i(1, 0),
                new ItemWidget(makeButton(Key.key("diamond_sword"), "Custom Sword"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            ItemStackWrapper sword =
                                    ItemStackWrapper.create(Key.key("diamond_sword"));
                            sword.setDisplayName(
                                    Component.text("Starseeker Blade", TextColor.color(0x55FFFF))
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            sword.setLore(
                                    Component.text(
                                                    "A blade forged in starlight",
                                                    NamedTextColor.GRAY)
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false),
                                    Component.text(
                                                    "Cuts through dimensions",
                                                    NamedTextColor.DARK_PURPLE)
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            sword.setGlowing(true);
                            player.giveItemStack(sword);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Received custom sword!"));
                        }));

        // Custom Potion
        frame.putWidget(
                1,
                new Vector2i(3, 0),
                new ItemWidget(makeButton(Key.key("potion"), "Custom Potion"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            ItemStackWrapper potion = ItemStackWrapper.create(Key.key("potion"));
                            PotionData potionData =
                                    new PotionData(
                                            null,
                                            0xFF44B9AD,
                                            List.of(
                                                    new PotionData.PotionEffectData(
                                                            Key.key("minecraft:speed"),
                                                            600,
                                                            1,
                                                            false,
                                                            true,
                                                            true),
                                                    new PotionData.PotionEffectData(
                                                            Key.key("minecraft:strength"),
                                                            600,
                                                            0,
                                                            false,
                                                            true,
                                                            true)));
                            potion.set(ItemDataType.POTION_CONTENTS, potionData);
                            potion.setDisplayName(
                                    Component.text("Mystic Brew", TextColor.color(0x44B9AD))
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            player.giveItemStack(potion);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Received custom potion!"));
                        }));

        // Dyed Armor
        frame.putWidget(
                1,
                new Vector2i(5, 0),
                new ItemWidget(makeButton(Key.key("leather_chestplate"), "Dyed Armor"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            ItemStackWrapper chestplate =
                                    ItemStackWrapper.create(Key.key("leather_chestplate"));
                            chestplate.set(ItemDataType.DYED_COLOR, new Color(0xFF44B9AD));
                            chestplate.setDisplayName(
                                    Component.text("Mystic Chestplate", TextColor.color(0x44B9AD))
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            player.giveItemStack(chestplate);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Received dyed chestplate!"));
                        }));

        // Player Skull
        frame.putWidget(
                1,
                new Vector2i(7, 0),
                new ItemWidget(makeButton(Key.key("player_head"), "Player Skull"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            ItemStackWrapper skull =
                                    ItemStackWrapper.create(Key.key("player_head"));
                            skull.setPlayerProfile(player);
                            skull.setDisplayName(
                                    Component.text(
                                                    getPlayerNameString(player) + "'s Head",
                                                    NamedTextColor.GOLD)
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            player.giveItemStack(skull);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Received your skull!"));
                        }));

        // Attributed Sword
        frame.putWidget(
                1,
                new Vector2i(1, 2),
                new ItemWidget(makeButton(Key.key("iron_sword"), "Attributed Sword"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            ItemStackWrapper sword = ItemStackWrapper.create(Key.key("iron_sword"));
                            sword.setDisplayName(
                                    Component.text("Heavy Hitter", TextColor.color(0xFFAA00))
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            sword.set(
                                    ItemDataType.ATTRIBUTE_MODIFIERS,
                                    List.of(
                                            new AttributeModifierData(
                                                    Key.key("mysticore", "extra_attack_damage"),
                                                    Key.key("minecraft:attack_damage"),
                                                    10.0,
                                                    AttributeOperation.ADD_VALUE,
                                                    EquipmentSlotGroup.MAINHAND)));
                            player.giveItemStack(sword);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Received attributed sword!"));
                        }));

        // Unbreakable Helmet
        frame.putWidget(
                1,
                new Vector2i(3, 2),
                new ItemWidget(makeButton(Key.key("netherite_helmet"), "Unbreakable Helm"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            ItemStackWrapper helmet =
                                    ItemStackWrapper.create(Key.key("netherite_helmet"));
                            helmet.set(ItemDataType.UNBREAKABLE, true);
                            helmet.setDisplayName(
                                    Component.text("Eternal Helm", TextColor.color(0xAA00AA))
                                            .decoration(
                                                    net.kyori.adventure.text.format.TextDecoration
                                                            .ITALIC,
                                                    false));
                            player.giveItemStack(helmet);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText("Received unbreakable helmet!"));
                        }));
    }

    private static void buildTeamsTab(FrameWidget frame) {
        frame.fillBackground(0);

        // Join Red Team
        frame.putWidget(
                1,
                new Vector2i(1, 0),
                new ItemWidget(makeButton(Key.key("red_wool"), "Join Red Team"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getOrCreate("red")
                                    .setDisplayName(Component.text("Red Team"))
                                    .setColor(NamedTextColor.RED)
                                    .setPrefix(Component.text("[RED] ", NamedTextColor.RED))
                                    .setAllowFriendlyFire(false)
                                    .setNameTagVisibility(Visibility.ALWAYS)
                                    .setCollisionRule(CollisionRule.PUSH_OTHER_TEAMS)
                                    .addPlayer(player);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Joined Red Team!"));
                        }));

        // Join Blue Team
        frame.putWidget(
                1,
                new Vector2i(3, 0),
                new ItemWidget(makeButton(Key.key("blue_wool"), "Join Blue Team"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getOrCreate("blue")
                                    .setDisplayName(Component.text("Blue Team"))
                                    .setColor(NamedTextColor.BLUE)
                                    .setPrefix(Component.text("[BLUE] ", NamedTextColor.BLUE))
                                    .setAllowFriendlyFire(false)
                                    .setNameTagVisibility(Visibility.ALWAYS)
                                    .setCollisionRule(CollisionRule.PUSH_OTHER_TEAMS)
                                    .addPlayer(player);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Joined Blue Team!"));
                        }));

        // Join Green Team
        frame.putWidget(
                1,
                new Vector2i(5, 0),
                new ItemWidget(makeButton(Key.key("green_wool"), "Join Green Team"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getOrCreate("green")
                                    .setDisplayName(Component.text("Green Team"))
                                    .setColor(NamedTextColor.GREEN)
                                    .setPrefix(Component.text("[GREEN] ", NamedTextColor.GREEN))
                                    .setAllowFriendlyFire(false)
                                    .setNameTagVisibility(Visibility.ALWAYS)
                                    .setCollisionRule(CollisionRule.PUSH_OTHER_TEAMS)
                                    .addPlayer(player);
                            player.toAudience()
                                    .sendMessage(TextUtil.formatText("Joined Green Team!"));
                        }));

        // Leave Team
        frame.putWidget(
                1,
                new Vector2i(7, 0),
                new ItemWidget(makeButton(Key.key("barrier"), "Leave Team"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getPlayerTeam(player.getNameString())
                                    .ifPresentOrElse(
                                            team -> {
                                                team.removePlayer(player);
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText(
                                                                        "Left team: "
                                                                                + team.getName()));
                                            },
                                            () ->
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "You are not on a team!")));
                        }));

        // My Team Info
        frame.putWidget(
                1,
                new Vector2i(1, 2),
                new ItemWidget(makeButton(Key.key("book"), "My Team Info"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getPlayerTeam(player.getNameString())
                                    .ifPresentOrElse(
                                            team -> {
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText("Team Info:"));
                                                player.toAudience()
                                                        .sendMessage(
                                                                Component.text(
                                                                        "  Name: " + team.getName(),
                                                                        NamedTextColor.GRAY));
                                                player.toAudience()
                                                        .sendMessage(
                                                                Component.text(
                                                                        "  Color: "
                                                                                + team.getColor()
                                                                                        .toString(),
                                                                        team.getColor()));
                                                player.toAudience()
                                                        .sendMessage(
                                                                Component.text(
                                                                        "  Members: "
                                                                                + team.getSize(),
                                                                        NamedTextColor.GRAY));
                                                player.toAudience()
                                                        .sendMessage(
                                                                Component.text(
                                                                        "  Friendly fire: "
                                                                                + team
                                                                                        .isAllowFriendlyFire(),
                                                                        NamedTextColor.GRAY));
                                                player.toAudience()
                                                        .sendMessage(
                                                                Component.text(
                                                                        "  Visibility: "
                                                                                + team
                                                                                        .getNameTagVisibility(),
                                                                        NamedTextColor.GRAY));
                                                player.toAudience()
                                                        .sendMessage(
                                                                Component.text(
                                                                        "  Collision: "
                                                                                + team
                                                                                        .getCollisionRule(),
                                                                        NamedTextColor.GRAY));
                                            },
                                            () ->
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "You are not on a team!")));
                        }));

        // Toggle Friendly Fire
        frame.putWidget(
                1,
                new Vector2i(3, 2),
                new ItemWidget(makeButton(Key.key("iron_sword"), "Toggle Friendly Fire"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getPlayerTeam(player.getNameString())
                                    .ifPresentOrElse(
                                            team -> {
                                                boolean newValue = !team.isAllowFriendlyFire();
                                                team.setAllowFriendlyFire(newValue);
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText(
                                                                        "Friendly fire: "
                                                                                + (newValue
                                                                                        ? "ON"
                                                                                        : "OFF")));
                                            },
                                            () ->
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "You are not on a team!")));
                        }));

        // Toggle See Invisibles
        frame.putWidget(
                1,
                new Vector2i(5, 2),
                new ItemWidget(makeButton(Key.key("spectral_arrow"), "Toggle See Invis"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            TeamWrapper.getPlayerTeam(player.getNameString())
                                    .ifPresentOrElse(
                                            team -> {
                                                boolean newValue = !team.canSeeFriendlyInvisibles();
                                                team.setCanSeeFriendlyInvisibles(newValue);
                                                player.toAudience()
                                                        .sendMessage(
                                                                TextUtil.formatText(
                                                                        "See friendly invisibles: "
                                                                                + (newValue
                                                                                        ? "ON"
                                                                                        : "OFF")));
                                            },
                                            () ->
                                                    player.toAudience()
                                                            .sendMessage(
                                                                    TextUtil.formatText(
                                                                            "You are not on a team!")));
                        }));

        // Delete All Teams
        frame.putWidget(
                1,
                new Vector2i(7, 2),
                new ItemWidget(makeButton(Key.key("tnt"), "Delete All Teams"))
                        .setClickAction(ctx -> {
                            PlayerWrapper player = ctx.player();
                            player.closeGui();
                            Collection<TeamWrapper> teams = TeamWrapper.getAll();
                            int count = teams.size();
                            teams.forEach(TeamWrapper::unregister);
                            player.toAudience()
                                    .sendMessage(
                                            TextUtil.formatText("Deleted " + count + " team(s)!"));
                        }));
    }

    private static Gui createTestGui() {
        Gui gui = new Gui(Component.text("MystiCore Test GUI"), 6);

        // Layer 0: background
        gui.fillBackground(0);

        // Layer 1: FrameMultiplexerWidget for tab content
        FrameMultiplexerWidget tabs = new FrameMultiplexerWidget(new Vector2i(9, 5));
        tabs.setLabel(TABS_KEY);

        buildEntitiesTab(tabs.getOrCreateFrame(ENTITIES_TAB));
        buildPlayerTab(tabs.getOrCreateFrame(PLAYER_TAB));
        buildWorldTab(tabs.getOrCreateFrame(WORLD_TAB));
        buildItemsTab(tabs.getOrCreateFrame(ITEMS_TAB));
        buildTeamsTab(tabs.getOrCreateFrame(TEAMS_TAB));

        gui.putWidget(1, new Vector2i(0, 1), tabs);

        // Layer 2: tab bar (row 0)
        gui.putWidget(2, new Vector2i(0, 0), createTabButton(ENTITIES_TAB, "Entities", 0xFF55FF));
        gui.putWidget(2, new Vector2i(1, 0), createTabButton(PLAYER_TAB, "Player", 0xFF5555));
        gui.putWidget(2, new Vector2i(2, 0), createTabButton(WORLD_TAB, "World", 0xFFFFFF));
        gui.putWidget(2, new Vector2i(3, 0), createTabButton(ITEMS_TAB, "Items", 0xFFAA00));
        gui.putWidget(2, new Vector2i(4, 0), createTabButton(TEAMS_TAB, "Teams", 0x55FF55));

        // Exit button
        gui.putWidget(
                2,
                new Vector2i(Gui.INVENTORY_WIDTH - 1, 0),
                new ItemWidget(Icons.exitButton(Component.text("Exit")))
                        .setClickAction(clickContext -> clickContext.player().closeGui()));

        return gui;
    }

    public <S> LiteralArgumentBuilder<S> create() {
        UsableItem usableItem =
                Gui.createShortcutItem(
                        Key.key("mysticore", "test_gui"),
                        () -> {
                            ItemStackWrapper shortcutItem =
                                    ItemStackWrapper.create(Key.key("nether_star"));
                            shortcutItem.setDisplayName(TextUtil.formatText("MystiCore Test GUI"));
                            shortcutItem.setGlowing(true);
                            return shortcutItem;
                        },
                        GuiCommand::createTestGui);

        return LiteralArgumentBuilder.<S>literal("mystigui")
                .requires(Services.PLAYER::isCommandFromPlayer)
                .executes(ctx -> {
                    var player = PlayerWrapper.fromCommandSource(ctx.getSource());
                    player.giveItemStack(usableItem.getItem());
                    player.toAudience()
                            .sendMessage(
                                    TextUtil.formatText(
                                            "Received Test GUI item! Right-click to open."));
                    return Command.SINGLE_SUCCESS;
                });
    }

    @Override
    public String description() {
        return "Opens the MystiCore feature test GUI.";
    }
}

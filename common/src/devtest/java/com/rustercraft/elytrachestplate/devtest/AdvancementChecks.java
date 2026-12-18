package com.rustercraft.elytrachestplate.devtest;

import com.mojang.authlib.GameProfile;
import com.rustercraft.elytrachestplate.ElytraChestplate;
import com.rustercraft.elytrachestplate.registry.ModItems;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static com.rustercraft.elytrachestplate.devtest.DevTest.check;

/**
 * DEVELOPMENT ONLY. Tests for the advancement tab (data/elytrachestplate/advancement/), with or without Advanced Netherite.
 * Uses a pretend server player and a REAL smithing table screen (SmithingMenu), like a player would.
 */
public final class AdvancementChecks {
    private static final List<String> VANILLA = List.of("leather", "iron", "golden", "diamond", "netherite");
    private static final List<String> ADVANCED = List.of("netherite_iron", "netherite_gold", "netherite_emerald", "netherite_diamond");

    private AdvancementChecks() {
    }

    private static boolean advancedNetherite() {
        return DevTest.advancedNetheriteInstalled();
    }

    /** All advancements load; the Advanced Netherite ones only when it is installed; the right final version is picked. */
    public static void advancementsLoad(GameTestHelper helper) {
        for (String id : List.of("root", "sky_fusion_core", "fusion_template", "master_of_the_skies")) {
            check(advancement(helper, id) != null, "missing advancement " + id);
        }
        VANILLA.forEach(tier -> check(advancement(helper, "fuse_" + tier) != null, "missing fuse_" + tier));
        ADVANCED.forEach(tier -> check((advancement(helper, "fuse_" + tier) != null) == advancedNetherite(),
                "fuse_" + tier + " loaded: " + (advancement(helper, "fuse_" + tier) != null) + ", Advanced Netherite: " + advancedNetherite()));

        AdvancementHolder master = advancement(helper, "master_of_the_skies");
        int expected = advancedNetherite() ? 9 : 5;
        check(master.value().criteria().size() == expected, "final advancement needs " + master.value().criteria().size() + ", expected " + expected);
        String parent = advancedNetherite() ? "fuse_netherite_diamond" : "fuse_netherite";
        AdvancementNode parentNode = helper.getLevel().getServer().getAdvancements().tree().get(master).parent();
        check(parentNode != null && parentNode.holder().equals(advancement(helper, parent)),
                "final advancement's parent is " + (parentNode == null ? null : parentNode.holder().id()));
        ElytraChestplate.LOGGER.info("[TEST] Advanced Netherite: {}, final advancement needs {} fusions", advancedNetherite(), expected);
        helper.succeed();
    }

    /** Taking a fused chestplate out of the smithing table grants its advancement and ticks its box on the final one. */
    public static void fusingGrantsAdvancement(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack taken = takeSmithingResult(helper, player, new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()),
                    new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(ModItems.SKY_FUSION_CORE.get()));
            check(taken.is(ModItems.IRON_ELYTRA_CHESTPLATE.get()), "smithing result was " + taken);
            check(done(player, "fuse_iron"), "fuse_iron not granted after fusing");
            check(!done(player, "fuse_golden"), "fuse_golden granted by an iron fusion");
            AdvancementProgress master = progress(player, "master_of_the_skies");
            check(master.getCriterion("fuse_iron").isDone(), "fuse_iron box not ticked on the final advancement");
            check(!master.isDone(), "final advancement granted after one fusion");

            // A normal click (not shift) counts too.
            ItemStack golden = takeSmithingResult(helper, player, new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()),
                    new ItemStack(Items.GOLDEN_CHESTPLATE), new ItemStack(ModItems.SKY_FUSION_CORE.get()), false);
            check(golden.is(ModItems.GOLDEN_ELYTRA_CHESTPLATE.get()), "smithing result was " + golden);
            check(done(player, "fuse_golden"), "fuse_golden not granted after a normal click");
        });
        helper.succeed();
    }

    /** The netherite upgrade of the diamond elytra chestplate also counts as making the netherite one. */
    public static void netheriteUpgradeGrantsAdvancement(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack taken = takeSmithingResult(helper, player, new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                    new ItemStack(ModItems.DIAMOND_ELYTRA_CHESTPLATE.get()), new ItemStack(Items.NETHERITE_INGOT));
            check(taken.is(ModItems.NETHERITE_ELYTRA_CHESTPLATE.get()), "smithing result was " + taken);
            check(done(player, "fuse_netherite"), "fuse_netherite not granted by the netherite upgrade");
        });
        helper.succeed();
    }

    /** Re-trimming an elytra chestplate you already have is not "making" one. */
    public static void trimmingDoesNotGrantAdvancement(GameTestHelper helper) {
        withPlayer(helper, player -> {
            ItemStack taken = takeSmithingResult(helper, player, new ItemStack(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE),
                    new ItemStack(ModItems.IRON_ELYTRA_CHESTPLATE.get()), new ItemStack(Items.REDSTONE));
            check(taken.is(ModItems.IRON_ELYTRA_CHESTPLATE.get()) && taken.has(DataComponents.TRIM), "trim result was " + taken);
            check(!done(player, "fuse_iron"), "fuse_iron granted by trimming");
        });
        helper.succeed();
    }

    /** Getting the core / template in the inventory grants those two; just HAVING a chestplate (from /give) doesn't count as making it. */
    public static void ingredientsGrantedByInventory(GameTestHelper helper) {
        withPlayer(helper, player -> {
            player.getInventory().add(new ItemStack(ModItems.SKY_FUSION_CORE.get()));
            player.getInventory().add(new ItemStack(ModItems.IRON_ELYTRA_CHESTPLATE.get()));
            player.inventoryMenu.broadcastChanges(); // what the game does every tick: this fires inventory_changed
            check(done(player, "sky_fusion_core"), "sky_fusion_core not granted");
            check(!done(player, "fusion_template"), "fusion_template granted without the template");
            check(!done(player, "fuse_iron"), "fuse_iron granted just for having the chestplate");
            player.getInventory().add(new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()));
            player.inventoryMenu.broadcastChanges();
            check(done(player, "fusion_template"), "fusion_template not granted");
        });
        helper.succeed();
    }

    /** With Advanced Netherite: fusing one of its chestplates grants that tier's advancement. */
    public static void advancedNetheriteFusionGrantsAdvancement(GameTestHelper helper) {
        if (!advancedNetherite()) {
            helper.succeed();
            return;
        }
        withPlayer(helper, player -> {
            Item gold = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("advancednetherite", "netherite_gold_chestplate"));
            ItemStack taken = takeSmithingResult(helper, player, new ItemStack(ModItems.ELYTRA_FUSION_SMITHING_TEMPLATE.get()),
                    new ItemStack(gold), new ItemStack(ModItems.SKY_FUSION_CORE.get()));
            check(BuiltInRegistries.ITEM.getKey(taken.getItem()).equals(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, "netherite_gold_elytra_chestplate")),
                    "smithing result was " + taken);
            check(done(player, "fuse_netherite_gold"), "fuse_netherite_gold not granted");
            check(progress(player, "master_of_the_skies").getCriterion("fuse_netherite_gold").isDone(), "box not ticked on the final advancement");
        });
        helper.succeed();
    }

    /**
     * Granting every fuse_ advancement (like /advancement grant does) grants Master of the Skies, which gives
     * 1 Totem of Undying and 500 XP. With Advanced Netherite, the 5 vanilla ones alone are not enough.
     */
    public static void masterGrantsReward(GameTestHelper helper) {
        withPlayer(helper, player -> {
            int xpBefore = player.totalExperience;
            VANILLA.forEach(tier -> grant(helper, player, "fuse_" + tier));
            if (advancedNetherite()) {
                check(!done(player, "master_of_the_skies"), "final advancement granted with only the 5 vanilla fusions");
                ADVANCED.forEach(tier -> grant(helper, player, "fuse_" + tier));
            }
            check(done(player, "master_of_the_skies"), "final advancement not granted after all fusions");
            int totems = 0;
            for (ItemStack stack : player.getInventory()) {
                if (stack.is(Items.TOTEM_OF_UNDYING)) {
                    totems += stack.getCount();
                }
            }
            check(totems == 1, "expected 1 totem, got " + totems);
            check(player.totalExperience - xpBefore == 500, "expected 500 XP, got " + (player.totalExperience - xpBefore));
        });
        helper.succeed();
    }

    // ---- helpers ----

    private static AdvancementHolder advancement(GameTestHelper helper, String id) {
        return helper.getLevel().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, id));
    }

    private static AdvancementProgress progress(ServerPlayer player, String id) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath(ElytraChestplate.MODID, id));
        check(advancement != null, "missing advancement " + id);
        return player.getAdvancements().getOrStartProgress(advancement);
    }

    private static boolean done(ServerPlayer player, String id) {
        return progress(player, id).isDone();
    }

    /** Same as /advancement grant @s only elytrachestplate:id */
    private static void grant(GameTestHelper helper, ServerPlayer player, String id) {
        AdvancementHolder advancement = advancement(helper, id);
        for (String criterion : new ArrayList<>(advancement.value().criteria().keySet())) {
            player.getAdvancements().award(advancement, criterion);
        }
    }

    /**
     * A fresh pretend player with its own advancements, so tests don't affect each other.
     * Why not the ready-made ones: vanilla's helper.makeMockServerPlayerInLevel() crashes with Forge/NeoForge (no network
     * channel), and their FakePlayer never gets advancements. So: a normal server player whose network messages go nowhere.
     * initInventoryMenu() is what the game does when a real player joins: it makes inventory_changed work.
     */
    private static void withPlayer(GameTestHelper helper, Consumer<ServerPlayer> test) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "advancement-test");
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), profile, ClientInformation.createDefault());
        player.connection = new ServerGamePacketListenerImpl(helper.getLevel().getServer(), new Connection(PacketFlow.CLIENTBOUND), player,
                CommonListenerCookie.createInitial(profile, false)) {
            @Override
            public void send(Packet<?> packet) {
            }

            @Override
            public void send(Packet<?> packet, ChannelFutureListener listener) { // listener may be null
            }
        };
        player.initInventoryMenu();
        try {
            test.accept(player);
        } finally {
            player.containerMenu = player.inventoryMenu;
            player.getAdvancements().clearTriggers();
        }
    }

    /** Opens a smithing table, puts the 3 items in, and shift-clicks the result out. Returns what was in the result slot. */
    private static ItemStack takeSmithingResult(GameTestHelper helper, ServerPlayer player, ItemStack template, ItemStack base, ItemStack addition) {
        return takeSmithingResult(helper, player, template, base, addition, true);
    }

    /** Same, with a normal click (the result goes on the mouse cursor) when shiftClick is false. */
    private static ItemStack takeSmithingResult(GameTestHelper helper, ServerPlayer player, ItemStack template, ItemStack base, ItemStack addition,
                                                boolean shiftClick) {
        SmithingMenu menu = new SmithingMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
        player.containerMenu = menu;
        menu.getSlot(SmithingMenu.TEMPLATE_SLOT).set(template);
        menu.getSlot(SmithingMenu.BASE_SLOT).set(base);
        menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(addition);
        ItemStack result = menu.getSlot(SmithingMenu.RESULT_SLOT).getItem().copy();
        check(!result.isEmpty(), "smithing table shows no result for " + base);
        check(menu.getSlot(SmithingMenu.RESULT_SLOT).mayPickup(player), "result can't be picked up");
        // menu.clicked is what the game runs when the player clicks a slot.
        menu.clicked(SmithingMenu.RESULT_SLOT, 0, shiftClick ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP, player);
        check(menu.getSlot(SmithingMenu.BASE_SLOT).getItem().isEmpty(), "the click didn't take the result (base still there)");
        menu.setCarried(ItemStack.EMPTY);
        player.containerMenu = player.inventoryMenu;
        return result;
    }
}

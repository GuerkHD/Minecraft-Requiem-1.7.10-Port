package net.guerkhd.minecraftrequiem.gametest;

import net.guerkhd.minecraftrequiem.compat.TinkersCompat;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import tconstruct.library.crafting.ToolBuilder;
import tconstruct.tools.TinkerTools;

import java.util.Random;

import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.check;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.hold;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.player;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.report;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.setFood;

/**
 * Hungry, the ability of Tinkers' tools with Guerk parts. Three Guerk parts or more always work. Same names as in the
 * 1.19.2 version.
 */
public class HungryTests
{
    static final int GUERK = MinecraftRequiemCommonConfig.TINKERS_MATERIAL_ID;
    static final int IRON = 2;

    static ItemStack tool(int headMaterial, Item head, Item rod, Item accessory, Item extra)
    {
        return ToolBuilder.instance.buildTool(new ItemStack(head, 1, headMaterial), new ItemStack(rod, 1, GUERK),
                accessory == null ? null : new ItemStack(accessory, 1, GUERK), extra == null ? null : new ItemStack(extra, 1, GUERK), "test");
    }

    static ItemStack pickaxe() { return tool(GUERK, TinkerTools.pickaxeHead, TinkerTools.toolRod, TinkerTools.binding, null); }
    static ItemStack mattock() { return tool(GUERK, TinkerTools.hatchetHead, TinkerTools.toolRod, TinkerTools.shovelHead, null); }

    static FakePlayer miner(GameTestHelper helper, String name)
    {
        FakePlayer p = player(helper, name);
        p.theItemInWorldManager.setGameType(WorldSettings.GameType.SURVIVAL);
        p.setPositionAndRotation(helper.x(2.5), helper.y(4.2), helper.z(2.5), 0, 90); // looks down on the block, the area tools check
        return p;
    }

    /** Mines the block at 2/3/2 with a copy of the tool, starting at 5 food. Returns the food gained. */
    static int harvest(GameTestHelper helper, FakePlayer p, ItemStack tool)
    {
        hold(p, tool.copy());
        setFood(p, 5);
        p.theItemInWorldManager.tryHarvestBlock(helper.x(2), helper.y(3), helper.z(2));
        return p.getFoodStats().getFoodLevel() - 5;
    }

    static String mine(GameTestHelper helper, FakePlayer p, ItemStack tool, Block block, int meta, int expected)
    {
        helper.setBlock(2, 2, 2, Blocks.farmland, 7);
        helper.setBlock(2, 3, 2, block, meta);
        int food = harvest(helper, p, tool);
        String name = tool.getItem().getClass().getSimpleName() + " " + Block.blockRegistry.getNameForObject(block) + ":" + meta;
        report(Thread.currentThread().getStackTrace()[2].getMethodName(), name + " gave " + food + " food");
        return food == expected ? "" : name + " gave " + food + " instead of " + expected + " food. ";
    }

    // Ores for pickaxes, logs, gourds, clay and ripe crops for the mattock (axe and shovel in one).
    @GameTest
    public static void hungry_eats_food_blocks(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_eats");
        String wrong = mine(helper, p, pickaxe(), Blocks.iron_ore, 0, 1)
                + mine(helper, p, pickaxe(), Blocks.coal_ore, 0, 1)
                + mine(helper, p, pickaxe(), Blocks.lapis_ore, 0, 1)
                + mine(helper, p, mattock(), Blocks.log, 0, 1)
                + mine(helper, p, mattock(), Blocks.log2, 0, 1)
                + mine(helper, p, mattock(), Blocks.melon_block, 0, 1)
                + mine(helper, p, mattock(), Blocks.pumpkin, 0, 1)
                + mine(helper, p, mattock(), Blocks.clay, 0, 1)
                + mine(helper, p, mattock(), Blocks.wheat, 7, 1);
        check(wrong.isEmpty(), wrong);
        helper.succeed();
    }

    // Nothing from blocks that aren't food, that the tool isn't made for or that don't drop.
    @GameTest
    public static void hungry_ignores_other_blocks(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_ignores");
        String wrong = mine(helper, p, pickaxe(), Blocks.stone, 0, 0)
                + mine(helper, p, pickaxe(), Blocks.diamond_ore, 0, 0) // tier too low
                + mine(helper, p, pickaxe(), Blocks.log, 0, 0)
                + mine(helper, p, pickaxe(), Blocks.clay, 0, 0)
                + mine(helper, p, mattock(), Blocks.planks, 0, 0)
                + mine(helper, p, mattock(), Blocks.gravel, 0, 0)
                + mine(helper, p, mattock(), Blocks.monster_egg, 0, 0) // silverfish stone is clay by material
                + mine(helper, p, mattock(), Blocks.wheat, 3, 0)
                + mine(helper, p, mattock(), Blocks.iron_ore, 0, 0)
                + mine(helper, p, new ItemStack(Items.iron_pickaxe), Blocks.iron_ore, 0, 0);
        check(wrong.isEmpty(), wrong);
        helper.succeed();
    }

    // Lit redstone ore is redstone ore. With an iron head, because Guerk is too weak for it, two Guerk parts remain (2/3).
    @GameTest
    public static void hungry_eats_lit_redstone_ore(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_redstone");
        ItemStack pickaxe = tool(IRON, TinkerTools.pickaxeHead, TinkerTools.toolRod, TinkerTools.binding, null);
        int food = 0;
        for(int i = 0; i < 30; i++)
        {
            helper.setBlock(2, 3, 2, Blocks.lit_redstone_ore, 0);
            food += harvest(helper, p, pickaxe);
        }
        report("hungry_eats_lit_redstone_ore", "food from 30 blocks: " + food);
        check(food > 0, "nothing from 30 blocks");
        helper.succeed();
    }

    static int area(GameTestHelper helper, FakePlayer p, ItemStack tool, Block block, int meta)
    {
        for(int x = 1; x <= 3; x++) for(int z = 1; z <= 3; z++)
        {
            helper.setBlock(x, 2, z, block == Blocks.wheat ? Blocks.farmland : Blocks.stone, 0);
            helper.setBlock(x, 3, z, block, meta);
        }
        int food = harvest(helper, p, tool);
        report("hungry_area_tools_eat_every_block", tool.getItem().getClass().getSimpleName() + " 3x3 gave " + food + " food");
        return food;
    }

    // Area tools roll for every block they break.
    @GameTest
    public static void hungry_area_tools_eat_every_block(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_area");
        int hammer = area(helper, p, tool(GUERK, TinkerTools.hammerHead, TinkerTools.toughRod, TinkerTools.largePlate, TinkerTools.largePlate), Blocks.iron_ore, 0);
        int excavator = area(helper, p, tool(GUERK, TinkerTools.excavatorHead, TinkerTools.toughRod, TinkerTools.largePlate, TinkerTools.toughBinding), Blocks.clay, 0);
        int scythe = area(helper, p, tool(GUERK, TinkerTools.scytheBlade, TinkerTools.toughRod, TinkerTools.toughBinding, TinkerTools.toughRod), Blocks.wheat, 7);
        check(hammer == 9 && excavator == 9 && scythe == 9, "hammer " + hammer + ", excavator " + excavator + ", scythe " + scythe + " instead of 9 each");
        helper.succeed();
    }

    // The lumber axe eats every log of a tree. It chops the tree over the next ticks.
    @GameTest
    public static void hungry_tree_axes_eat_every_log(GameTestHelper helper)
    {
        for(int x = 1; x <= 3; x++) for(int z = 1; z <= 3; z++) for(int y = 6; y <= 7; y++) helper.setBlock(x, y, z, Blocks.leaves, 0);
        for(int y = 3; y <= 6; y++) helper.setBlock(2, y, 2, Blocks.log, 0);
        FakePlayer p = miner(helper, "hungry_tree");
        p.setPositionAndRotation(helper.x(2.5), helper.y(3.0), helper.z(0.5), 0, 20);
        harvest(helper, p, tool(GUERK, TinkerTools.broadAxeHead, TinkerTools.toughRod, TinkerTools.largePlate, TinkerTools.toughBinding));
        helper.runAfterDelay(20, () ->
        {
            int food = p.getFoodStats().getFoodLevel() - 5;
            report("hungry_tree_axes_eat_every_log", "tree of 4 logs gave " + food + " food");
            check(food == 4, food + " instead of 4 food");
            helper.succeed();
        });
    }

    // Every Guerk part is a chance of 1/3.
    @GameTest
    public static void hungry_chance_per_part(GameTestHelper helper)
    {
        ItemStack one = tool(IRON, TinkerTools.hatchetHead, TinkerTools.toolRod, null, null);
        ItemStack two = tool(GUERK, TinkerTools.hatchetHead, TinkerTools.toolRod, null, null);
        Random random = new Random(1);
        int[] hits = new int[3];
        for(int i = 0; i < 3000; i++)
        {
            if(TinkersCompat.hungry(random, one)) hits[0]++;
            if(TinkersCompat.hungry(random, two)) hits[1]++;
            if(TinkersCompat.hungry(random, pickaxe())) hits[2]++;
        }
        report("hungry_chance_per_part", "of 3000 rolls with 1, 2 and 3 parts: " + hits[0] + ", " + hits[1] + ", " + hits[2]);
        check(Math.abs(hits[0] - 1000) < 100 && Math.abs(hits[1] - 2000) < 100 && hits[2] == 3000, "wrong chance: " + hits[0] + ", " + hits[1] + ", " + hits[2]);
        helper.succeed();
    }

    // Hungry gives Food Leech on melee hits.
    @GameTest
    public static void hungry_leeches_on_hit(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "hungry_leech");
        hold(p, pickaxe());
        setFood(p, 5);
        EntityPig pig = helper.spawn(new EntityPig(helper.getLevel()), 2.5, 1, 2.5);
        MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(pig, DamageSource.causePlayerDamage(p), 1f));
        int food = p.getFoodStats().getFoodLevel() - 5;
        report("hungry_leeches_on_hit", "one hit gave " + food + " food");
        check(food == 1, food + " instead of 1 food");
        helper.succeed();
    }
}

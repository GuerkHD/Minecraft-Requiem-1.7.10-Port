package net.guerkhd.minecraftrequiem.gametest;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.compat.tconstruct.HungryModifier;
import net.guerkhd.minecraftrequiem.compat.tconstruct.TinkersCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerTools;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.check;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.player;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.report;

/**
 * Hungry, the ability of Tinkers' tools with Guerk parts. Three Guerk parts or more always work.
 */
@GameTestHolder(MinecraftRequiem.MOD_ID)
@PrefixGameTestTemplate(false)
public class HungryTests
{
    static final MaterialVariant GUERK = material(MinecraftRequiem.MOD_ID, "guerk");
    static final MaterialVariant IRON = material("tconstruct", "iron");

    static MaterialVariant material(String mod, String name) { return MaterialVariant.of((MaterialVariantId) new MaterialId(mod, name)); }

    /** A tool with this many Guerk parts, the other parts are iron. */
    static ItemStack tool(IModifiable item, int parts, int guerkParts)
    {
        List<MaterialVariant> materials = new ArrayList<>();
        for(int i = 0; i < parts; i++) materials.add(i < guerkParts ? GUERK : IRON);
        return ToolBuildHandler.buildItemFromMaterials(item, new MaterialNBT(materials));
    }

    static ItemStack pickaxe() { return tool(TinkerTools.pickaxe.get(), 3, 3); }
    static ItemStack handAxe() { return tool(TinkerTools.handAxe.get(), 3, 3); }
    static ItemStack mattock() { return tool(TinkerTools.mattock.get(), 3, 3); }
    static ItemStack kama() { return tool(TinkerTools.kama.get(), 3, 3); }

    static final BlockState RIPE_WHEAT = ((CropBlock) Blocks.WHEAT).getStateForAge(7);
    static final BlockState YOUNG_WHEAT = ((CropBlock) Blocks.WHEAT).getStateForAge(3);

    static FakePlayer miner(GameTestHelper helper, String name)
    {
        FakePlayer p = player(helper, name);
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        return p;
    }

    /** Mines the block at 2/3/2 with the tool, starting at 5 food. Returns the food gained. */
    static int harvest(GameTestHelper helper, FakePlayer p, ItemStack tool)
    {
        p.setItemInHand(InteractionHand.MAIN_HAND, tool);
        p.getFoodData().setFoodLevel(5);
        p.gameMode.destroyBlock(helper.absolutePos(new BlockPos(2, 3, 2)));
        return p.getFoodData().getFoodLevel() - 5;
    }

    static String mine(GameTestHelper helper, FakePlayer p, ItemStack tool, Block block, int expected) { return mine(helper, p, tool, block.defaultBlockState(), expected); }

    static String mine(GameTestHelper helper, FakePlayer p, ItemStack tool, BlockState block, int expected)
    {
        String name = tool.getItem() + " " + block;
        helper.setBlock(2, 2, 2, Blocks.FARMLAND);
        helper.setBlock(2, 3, 2, block);
        int food = harvest(helper, p, tool);
        report(expected > 0 ? "hungry_eats_food_blocks" : "hungry_ignores_other_blocks", name + " gave " + food + " food");
        return food == expected ? "" : name + " gave " + food + " instead of " + expected + " food. ";
    }

    // Ores for pickaxes, logs and gourds for axes, clay for shovels, ripe crops for the kama.
    @GameTest(template = "empty")
    public static void hungry_eats_food_blocks(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_eats");
        String wrong = mine(helper, p, pickaxe(), Blocks.IRON_ORE, 1)
                + mine(helper, p, pickaxe(), Blocks.DEEPSLATE_COPPER_ORE, 1)
                + mine(helper, p, handAxe(), Blocks.OAK_LOG, 1)
                + mine(helper, p, handAxe(), Blocks.CRIMSON_STEM, 1)
                + mine(helper, p, handAxe(), Blocks.MELON, 1)
                + mine(helper, p, handAxe(), Blocks.PUMPKIN, 1)
                + mine(helper, p, mattock(), Blocks.CLAY, 1)
                + mine(helper, p, kama(), RIPE_WHEAT, 1);
        check(helper, wrong.isEmpty(), wrong);
        helper.succeed();
    }

    // Nothing from blocks that aren't food, that the tool isn't made for or that don't drop.
    @GameTest(template = "empty")
    public static void hungry_ignores_other_blocks(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_ignores");
        String wrong = mine(helper, p, pickaxe(), Blocks.STONE, 0)
                + mine(helper, p, pickaxe(), Blocks.DIAMOND_ORE, 0) // tier too low
                + mine(helper, p, pickaxe(), Blocks.OAK_LOG, 0)
                + mine(helper, p, pickaxe(), Blocks.CLAY, 0)
                + mine(helper, p, pickaxe(), Blocks.INFESTED_STONE, 0) // clay by material, like the honey block
                + mine(helper, p, pickaxe(), RIPE_WHEAT, 0)
                + mine(helper, p, handAxe(), Blocks.OAK_PLANKS, 0)
                + mine(helper, p, handAxe(), Blocks.IRON_ORE, 0)
                + mine(helper, p, mattock(), Blocks.GRAVEL, 0)
                + mine(helper, p, mattock(), Blocks.HONEY_BLOCK, 0)
                + mine(helper, p, kama(), YOUNG_WHEAT, 0)
                + mine(helper, p, new ItemStack(Items.IRON_PICKAXE), Blocks.IRON_ORE, 0);
        check(helper, wrong.isEmpty(), wrong);
        helper.succeed();
    }

    // Lit redstone ore is redstone ore. With a head of iron, because Guerk is too weak for it, two Guerk parts remain (2/3).
    @GameTest(template = "empty")
    public static void hungry_eats_lit_redstone_ore(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_redstone");
        ItemStack pickaxe = ToolBuildHandler.buildItemFromMaterials(TinkerTools.pickaxe.get(), new MaterialNBT(List.of(IRON, GUERK, GUERK)));
        int food = 0;
        for(int i = 0; i < 30; i++)
        {
            helper.setBlock(2, 3, 2, Blocks.REDSTONE_ORE.defaultBlockState().setValue(net.minecraft.world.level.block.RedStoneOreBlock.LIT, true));
            food += harvest(helper, p, pickaxe);
        }
        report("hungry_eats_lit_redstone_ore", "food from 30 blocks: " + food);
        check(helper, food > 0, "nothing from 30 blocks");
        helper.succeed();
    }

    // Area tools roll for every block they break.
    @GameTest(template = "empty")
    public static void hungry_area_tools_eat_every_block(GameTestHelper helper)
    {
        for(int x = 1; x <= 3; x++) for(int y = 2; y <= 4; y++) for(int z = 1; z <= 3; z++) helper.setBlock(x, y, z, Blocks.IRON_ORE);
        int food = harvest(helper, miner(helper, "hungry_area"), tool(TinkerTools.sledgeHammer.get(), 4, 4));
        int left = 0;
        for(int x = 1; x <= 3; x++) for(int y = 2; y <= 4; y++) for(int z = 1; z <= 3; z++) if(helper.getBlockState(new BlockPos(x, y, z)).is(Blocks.IRON_ORE)) left++;
        report("hungry_area_tools_eat_every_block", "sledge hammer mined " + (27 - left) + " blocks and gave " + food + " food");
        check(helper, left == 18 && food == 9, food + " food for " + (27 - left) + " blocks instead of 9 for 9");
        helper.succeed();
    }

    // The broad axe eats every log of a tree.
    @GameTest(template = "empty")
    public static void hungry_tree_axes_eat_every_log(GameTestHelper helper)
    {
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false).setValue(LeavesBlock.DISTANCE, 1);
        for(int x = 1; x <= 3; x++) for(int z = 1; z <= 3; z++) for(int y = 6; y <= 7; y++) helper.setBlock(x, y, z, leaves);
        for(int y = 3; y <= 6; y++) helper.setBlock(2, y, 2, Blocks.OAK_LOG);
        FakePlayer p = miner(helper, "hungry_tree");
        harvest(helper, p, tool(TinkerTools.broadAxe.get(), 4, 4));
        int food = p.getFoodData().getFoodLevel() - 5;
        report("hungry_tree_axes_eat_every_log", "tree of 4 logs gave " + food + " food");
        check(helper, food == 4, food + " instead of 4 food");
        helper.succeed();
    }

    // Right click harvest of the kama: only ripe crops.
    @GameTest(template = "empty")
    public static void hungry_eats_right_click_harvest(GameTestHelper helper)
    {
        FakePlayer p = miner(helper, "hungry_harvest");
        int[] food = new int[2];
        for(int i = 0; i < 2; i++)
        {
            helper.setBlock(2, 2, 2, Blocks.FARMLAND);
            helper.setBlock(2, 3, 2, i == 0 ? RIPE_WHEAT : YOUNG_WHEAT);
            BlockPos pos = helper.absolutePos(new BlockPos(2, 3, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, kama());
            p.getFoodData().setFoodLevel(5);
            p.gameMode.useItemOn(p, helper.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            food[i] = p.getFoodData().getFoodLevel() - 5;
        }
        report("hungry_eats_right_click_harvest", "ripe wheat gave " + food[0] + " food, young wheat " + food[1]);
        check(helper, food[0] == 1 && food[1] == 0, "ripe wheat gave " + food[0] + " food, young wheat " + food[1]);
        helper.succeed();
    }

    // Every Guerk part is one level of Hungry, every level a chance of 1/3.
    @GameTest(template = "empty")
    public static void hungry_chance_per_part(GameTestHelper helper) throws ReflectiveOperationException
    {
        Method roll = HungryModifier.class.getDeclaredMethod("roll", ModifierEntry.class, RandomSource.class);
        roll.setAccessible(true);
        RandomSource random = RandomSource.create(1);
        int[] hits = new int[3];
        for(int parts = 1; parts <= 3; parts++)
        {
            int level = ToolStack.from(tool(TinkerTools.pickaxe.get(), 3, parts)).getModifierLevel(TinkersCompat.HUNGRY.getId());
            check(helper, level == parts, "Hungry " + level + " with " + parts + " Guerk parts");
            for(int i = 0; i < 3000; i++) if((boolean) roll.invoke(null, new ModifierEntry(TinkersCompat.HUNGRY.get(), level), random)) hits[parts - 1]++;
        }
        report("hungry_chance_per_part", "of 3000 rolls with 1, 2 and 3 parts: " + hits[0] + ", " + hits[1] + ", " + hits[2]);
        check(helper, Math.abs(hits[0] - 1000) < 100 && Math.abs(hits[1] - 2000) < 100 && hits[2] == 3000, "wrong chance: " + hits[0] + ", " + hits[1] + ", " + hits[2]);
        helper.succeed();
    }

    // Hungry gives Food Leech on melee hits.
    @GameTest(template = "empty")
    public static void hungry_leeches_on_hit(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "hungry_leech");
        ItemStack pickaxe = pickaxe();
        p.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        p.getFoodData().setFoodLevel(5);
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(2.5, 2, 2.5));
        boolean hit = ToolAttackUtil.attackEntity(pickaxe, p, pig);
        int food = p.getFoodData().getFoodLevel() - 5;
        report("hungry_leeches_on_hit", "one hit gave " + food + " food, pig at " + pig.getHealth() + " health");
        check(helper, hit && food == 1, food + " instead of 1 food");
        helper.succeed();
    }
}

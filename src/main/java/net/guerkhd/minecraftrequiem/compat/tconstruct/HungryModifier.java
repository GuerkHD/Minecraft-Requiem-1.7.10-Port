package net.guerkhd.minecraftrequiem.compat.tconstruct;

import net.guerkhd.minecraftrequiem.event.ModEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.common.Tags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.special.PlantHarvestModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class HungryModifier extends Modifier implements MeleeHitModifierHook, BlockBreakModifierHook, PlantHarvestModifierHook
{
    @Override
    protected void registerHooks(Builder hookBuilder)
    {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.BLOCK_BREAK, ModifierHooks.PLANT_HARVEST);
    }

    /** Every Guerk part is one level, every level a 1/3 chance: from level 3 on it always works. */
    private static boolean roll(ModifierEntry modifier, RandomSource random)
    {
        return random.nextInt(3) < modifier.getLevel();
    }

    /**
     * What Hungry tools eat. By tag, material and block class, so blocks of other mods made the same way count too.
     * Which tool eats what follows from where it is effective. Clay only for the shovel: the infested stones are clay as well.
     */
    private static boolean isFood(BlockState state)
    {
        Material material = state.getMaterial();
        return state.is(Tags.Blocks.ORES) || state.is(BlockTags.LOGS) || material == Material.VEGETABLE
                || material == Material.CLAY && state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
    }

    private static void nibble(Player player)
    {
        player.getFoodData().setFoodLevel(Math.min(20, player.getFoodData().getFoodLevel() + 1));
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt)
    {
        LivingEntity target = context.getLivingTarget();
        LivingEntity attacker = context.getAttacker();
        if(target != null && roll(modifier, attacker.getRandom())) ModEvents.foodLeech(attacker, target, 1);
    }

    /** Every mined block on its own, also the ones area tools break around it. */
    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context)
    {
        Player player = context.getPlayer();
        if(player != null && context.isEffective() && context.canHarvest() && isFood(context.getState()) && roll(modifier, player.getRandom()))
        {
            nibble(player);
        }
    }

    /** Right-click harvest of the kama and scythe: they only harvest what is ripe. */
    @Override
    public void afterHarvest(IToolStackView tool, ModifierEntry modifier, UseOnContext context, ServerLevel world, BlockState state, BlockPos pos)
    {
        Player player = context.getPlayer();
        if(player != null && isFood(state) && roll(modifier, player.getRandom())) nibble(player);
    }
}

package net.guerkhd.gastrolithicguerk.gametest;

import net.guerkhd.gastrolithicguerk.item.ModItems;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import static net.guerkhd.gastrolithicguerk.gametest.BugReproTests.check;
import static net.guerkhd.gastrolithicguerk.gametest.BugReproTests.hold;
import static net.guerkhd.gastrolithicguerk.gametest.BugReproTests.player;
import static net.guerkhd.gastrolithicguerk.gametest.BugReproTests.report;
import static net.guerkhd.gastrolithicguerk.gametest.BugReproTests.setFood;

/**
 * Behaviour that came with the fixes. Same names as in the 1.19.2 version.
 */
public class FixTests
{
    // Food Leech only works in melee: not with thorns, explosions or magic.
    @GameTest
    public static void food_leech_only_melee(GameTestHelper helper)
    {
        FakePlayer user = player(helper, "guerk_leech");
        hold(user, new ItemStack(ModItems.GUERK_SWORD));
        EntityPig pig = helper.spawn(new EntityPig(helper.getLevel()), 2.5, 1, 2.5);
        StringBuilder gained = new StringBuilder();
        boolean ok = true;
        for(DamageSource source : new DamageSource[] {DamageSource.causePlayerDamage(user), DamageSource.causeThornsDamage(user),
                new EntityDamageSource("explosion.player", user).setExplosion(), DamageSource.causeIndirectMagicDamage(user, user)})
        {
            setFood(user, 10);
            MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(pig, source, 1f));
            int food = user.getFoodStats().getFoodLevel() - 10;
            gained.append(source.damageType).append(' ').append(food).append("  ");
            ok &= food == (source.damageType.equals("player") ? ModItems.GUERK_FOOD_LEECH : 0);
        }
        report("food_leech_only_melee", "food gained: " + gained);
        check(ok, "Food Leech outside melee: " + gained);
        helper.succeed();
    }
}

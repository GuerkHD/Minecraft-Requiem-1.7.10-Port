package net.guerkhd.minecraftrequiem.gametest;

import com.mojang.authlib.GameProfile;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.EntitySheerHeartAttack;
import net.guerkhd.minecraftrequiem.entity.EntityStand;
import net.guerkhd.minecraftrequiem.event.ModEvents;
import net.guerkhd.minecraftrequiem.event.ModTickEvents;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.guerkhd.minecraftrequiem.util.ExperienceHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.lang.reflect.Method;
import java.util.UUID;

import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.check;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.connect;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.hold;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.player;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.report;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.setFood;

/**
 * Behaviour that came with the fixes. Same names as in the 1.19.2 version.
 */
public class FixTests
{
    // The Stand Arrow decides on the server, and the server takes the XP.
    @GameTest
    public static void stand_arrow_server_side(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_arrow");
        p.addExperience(ExperienceHelper.getExperienceForLevel(35));
        int xpBefore = p.experienceTotal, levelBefore = p.experienceLevel;
        ItemStack arrow = new ItemStack(ModItems.STAND_ARROW);
        arrow.useItemRightClick(helper.getLevel(), p);
        int xpAfter = p.experienceTotal;
        PlayerStand s = PlayerStand.get(p);
        StandType type = s.getStandType();
        report("stand_arrow_server_side", "first arrow: stand " + type + ", XP " + xpBefore + " -> " + xpAfter + ", level " + levelBefore + " -> " + p.experienceLevel);
        check(s.getStandUser(), "no stand given");
        check(xpBefore - xpAfter == 825, "took " + (xpBefore - xpAfter) + " XP instead of 825");
        p.addExperience(ExperienceHelper.getExperienceForLevel(35));
        xpBefore = p.experienceTotal;
        arrow.useItemRightClick(helper.getLevel(), p);
        report("stand_arrow_server_side", "second arrow with a stand: " + s.getStandType() + ", XP " + xpBefore + " -> " + p.experienceTotal);
        check(s.getStandType() == type && p.experienceTotal == xpBefore, "second arrow accepted despite the stand");
        helper.succeed();
    }

    // The Stand Remover Arrow is used up and clears the bomb, and it has a recipe.
    @GameTest
    public static void remover_arrow_used_up_and_clears_bomb(GameTestHelper helper)
    {
        FakePlayer p = standUser(helper, "requiem_remover", StandType.KILLER_QUEEN, 1.5);
        PlayerStand s = PlayerStand.get(p);
        s.setBomb(true);
        ItemStack arrow = new ItemStack(ModItems.REMOVER_ARROW);
        arrow.useItemRightClick(helper.getLevel(), p);
        report("remover_arrow_used_up_and_clears_bomb", "after the remover arrow: standUser=" + s.getStandUser() + ", bomb=" + s.getBomb() + ", arrows in hand=" + arrow.stackSize);
        check(!s.getStandUser() && !s.getBomb(), "stand or bomb still there");
        check(arrow.stackSize == 0, "arrow not used up");
        boolean recipe = false;
        for(Object o : CraftingManager.getInstance().getRecipeList())
        {
            ItemStack output = ((IRecipe) o).getRecipeOutput();
            recipe |= output != null && output.getItem() == ModItems.REMOVER_ARROW;
        }
        check(recipe, "recipe missing");
        helper.succeed();
    }

    // A bomb without a target is cleared, and Magician's Red's fire resistance comes back after milk.
    @GameTest
    public static void lost_bomb_cleared_and_fire_resistance_kept(GameTestHelper helper) throws Exception
    {
        FakePlayer p = standUser(helper, "requiem_tick", StandType.MAGICIANS_RED, 1.5);
        PlayerStand s = PlayerStand.get(p);
        s.setBomb(true);
        Method clearLostBomb = ModTickEvents.class.getDeclaredMethod("clearLostBomb", EntityPlayer.class, PlayerStand.class);
        clearLostBomb.setAccessible(true);
        clearLostBomb.invoke(null, p, s);
        report("lost_bomb_cleared_and_fire_resistance_kept", "bomb without a target after clearLostBomb: bomb=" + s.getBomb());
        check(!s.getBomb(), "bomb flag stays set");
        StandManager.keepStandEffects(p, s);
        boolean first = p.isPotionActive(Potion.fireResistance);
        p.clearActivePotions(); // milk
        StandManager.keepStandEffects(p, s);
        boolean again = p.isPotionActive(Potion.fireResistance);
        report("lost_bomb_cleared_and_fire_resistance_kept", "fire resistance: given=" + first + ", back after milk=" + again);
        check(first && again, "fire resistance missing");
        helper.succeed();
    }

    // The spot behind an entity doesn't depend on where it looks up or down.
    @GameTest
    public static void behind_ignores_pitch(GameTestHelper helper) throws Exception
    {
        EntityZombie z = helper.spawn(new EntityZombie(helper.getLevel()), 2.5, 1, 2.5);
        z.rotationYaw = 30;
        z.rotationPitch = 80;
        Method behindTP = ModEvents.class.getDeclaredMethod("behindTP", EntityLivingBase.class, double.class);
        behindTP.setAccessible(true);
        Vec3 b = (Vec3) behindTP.invoke(null, z, 0);
        double dist = Math.sqrt(Math.pow(b.xCoord - z.posX, 2) + Math.pow(b.zCoord - z.posZ, 2));
        report("behind_ignores_pitch", String.format("distance at 80 degrees pitch: %.2f blocks", dist));
        check(Math.abs(dist - 1.5) < 1e-3, "distance " + dist);
        helper.succeed();
    }

    // The stand entity spawns, doesn't keep its user from sleeping and removes itself once its owner is gone.
    @GameTest
    public static void stand_entity_lifecycle(GameTestHelper helper)
    {
        WorldServer level = helper.getLevel();
        helper.setBlock(2, 1, 2, Blocks.bed, 0); // foot, facing south
        helper.setBlock(2, 1, 3, Blocks.bed, 8); // head

        FakePlayer p = standUser(helper, "requiem_stand", StandType.THE_WORLD, 3.5);
        level.spawnEntityInWorld(p); // so the stand entity finds its owner
        PlayerStand s = PlayerStand.get(p);
        StandManager.ensureStandEntity(p, s);
        EntityStand entity = s.getStandEntity();
        check(entity != null && entity.isEntityAlive(), "no stand entity");

        helper.runAfterDelay(2, () ->
        {
            report("stand_entity_lifecycle", "stand entity after 2 ticks: alive=" + entity.isEntityAlive() + String.format(", distance to owner %.2f blocks", entity.getDistanceToEntity(p)));
            check(entity.isEntityAlive(), "stand entity gone although its owner is there");
            EntityPlayer.EnumStatus result = p.sleepInBedAt(helper.x(2), helper.y(1), helper.z(3));
            report("stand_entity_lifecycle", "sleeping with the stand entity next to the bed: " + result);
            check(result == EntityPlayer.EnumStatus.OK, "stand entity blocks the bed: " + result);
            p.wakeUpPlayer(true, true, false);
            level.removeEntity(p); // the owner leaves
        });

        helper.runAfterDelay(5, () ->
        {
            report("stand_entity_lifecycle", "stand removed after its owner left: " + entity.isDead);
            check(entity.isDead, "orphaned stand stays");
            StandManager.ensureStandEntity(p, s);
            check(s.getStandEntity() != null && s.getStandEntity() != entity, "no new stand");
            helper.succeed();
        });
    }

    static FakePlayer standUser(GameTestHelper helper, String name, StandType type, double x)
    {
        FakePlayer p = player(helper, name);
        p.setPosition(helper.x(x), helper.y(1.0), helper.z(1.5));
        PlayerStand s = PlayerStand.get(p);
        s.makeStandUser(); s.setStandID(type.ordinal()); s.activateStand();
        return p;
    }

    static double horizontal(Entity a, Entity b) { return Math.sqrt(Math.pow(a.posX - b.posX, 2) + Math.pow(a.posZ - b.posZ, 2)); }

    // Highway to Hell skips stands: another player's stand entity 1 block away, Sheer Heart Attack 2, a pig 4.
    @GameTest
    public static void hth_skips_stands(GameTestHelper helper)
    {
        FakePlayer user = standUser(helper, "requiem_hth", StandType.HIGHWAY_TO_HELL, 1.5);
        FakePlayer other = standUser(helper, "requiem_kq", StandType.KILLER_QUEEN, 6.5);
        helper.spawn(EntityStand.create(other, StandType.KILLER_QUEEN), 2.5, 1, 1.5);
        EntitySheerHeartAttack sha = helper.spawn(new EntitySheerHeartAttack(helper.getLevel()), 3.5, 1, 1.5);
        EntityPig pig = helper.spawn(new EntityPig(helper.getLevel()), 5.5, 1, 1.5);
        float pig0 = pig.getHealth(), sha0 = sha.getHealth();
        MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(user, DamageSource.generic, 4f));
        report("hth_skips_stands", String.format("4 damage to the user mirrored: Sheer Heart Attack %.0f -> %.0f, pig %.0f -> %.0f", sha0, sha.getHealth(), pig0, pig.getHealth()));
        check(pig.getHealth() < pig0, "the damage went to an invulnerable stand or Sheer Heart Attack");
        helper.succeed();
    }

    // The stand entity is still there and behind its owner after 3605 ticks.
    @GameTest(timeoutTicks = 3700)
    public static void stand_entity_lasts(GameTestHelper helper)
    {
        FakePlayer owner = standUser(helper, "requiem_owner18", StandType.THE_WORLD, 1.5);
        helper.getLevel().spawnEntityInWorld(owner);
        PlayerStand s = PlayerStand.get(owner);
        StandManager.ensureStandEntity(owner, s);
        EntityStand entity = helper.watch(s.getStandEntity());
        helper.runAtTickTime(3605, () ->
        {
            report("stand_entity_lasts", "after 3605 ticks: alive=" + entity.isEntityAlive() + String.format(", distance to owner %.2f", horizontal(entity, owner)));
            helper.getLevel().removeEntity(owner);
            check(entity.isEntityAlive() && Math.abs(horizontal(entity, owner) - 1.5) < 0.1, "stand gone after 3 minutes or no longer behind its owner");
            helper.succeed();
        });
    }

    // The stand stays behind its owner while they look 80 degrees down.
    @GameTest
    public static void stand_behind_when_looking_down(GameTestHelper helper)
    {
        FakePlayer owner = standUser(helper, "requiem_owner21", StandType.THE_WORLD, 2.5);
        owner.rotationYaw = owner.rotationYawHead = 135;
        owner.rotationPitch = 80;
        helper.getLevel().spawnEntityInWorld(owner);
        PlayerStand s = PlayerStand.get(owner);
        StandManager.ensureStandEntity(owner, s);
        EntityStand entity = helper.watch(s.getStandEntity());
        helper.runAtTickTime(20, () ->
        {
            double fx = -Math.sin(Math.toRadians(135)), fz = Math.cos(Math.toRadians(135));
            double fwd = (entity.posX - owner.posX) * fx + (entity.posZ - owner.posZ) * fz;
            report("stand_behind_when_looking_down", String.format("stand entity, yaw 135, looking 80 degrees down, after 20 ticks: %.2f blocks %s the player", Math.abs(fwd), fwd > 0 ? "IN FRONT OF" : "behind"));
            helper.getLevel().removeEntity(owner);
            check(fwd < -1.2, String.format("stand in front of or inside the player (%.2f)", fwd));
            helper.succeed();
        });
    }

    // Sheer Heart Attack drops to the ground where it was placed and isn't saved with the chunk.
    @GameTest
    public static void sheer_heart_attack_falls(GameTestHelper helper)
    {
        EntitySheerHeartAttack sha = new EntitySheerHeartAttack(helper.getLevel());
        sha.addPotionEffect(new PotionEffect(ModEffects.BOMB.id, 100));
        helper.spawn(sha, 2.5, 4, 2.5);
        double startY = sha.posY;
        helper.runAfterDelay(30, () ->
        {
            double fallen = startY - sha.posY;
            boolean saved = sha.writeToNBTOptional(new NBTTagCompound());
            report("sheer_heart_attack_falls", String.format("fell %.2f blocks in 30 ticks, on the ground: %s, saved with the chunk: %s", fallen, sha.onGround, saved));
            check(sha.isEntityAlive() && sha.onGround && fallen > 1.5, String.format("Sheer Heart Attack hovers (fell %.2f blocks)", fallen));
            check(!saved, "Sheer Heart Attack is saved with the chunk");
            helper.succeed();
        });
    }

    // Highway to Hell's ability is a real hit on its user that arrives as ordinary damage.
    @GameTest
    public static void hth_hits_user(GameTestHelper helper)
    {
        float[] taken = {0};
        boolean[] generic = {false};
        FakePlayer p = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "requiem_hth22"))
        {
            @Override
            public boolean attackEntityFrom(DamageSource source, float amount)
            {
                taken[0] += amount;
                generic[0] = source == DamageSource.generic;
                return true;
            }
        };
        connect(p, new int[1]);
        p.setPosition(helper.x(1.5), helper.y(1.0), helper.z(1.5));
        ItemStack sword = new ItemStack(Items.diamond_sword);
        hold(p, sword);
        // A FakePlayer doesn't tick, so it doesn't pick up the sword's attributes by itself.
        p.getAttributeMap().applyAttributeModifiers(sword.getAttributeModifiers());
        EntityStand.hitUser(p);
        report("hth_hits_user", "diamond sword on the user: " + taken[0] + " damage (expected 8), ordinary damage: " + generic[0] + ", sword worn: " + (sword.getItemDamage() > 0));
        check(taken[0] == 8f && generic[0] && sword.getItemDamage() > 0, "wrong hit");
        helper.succeed();
    }

    // The damage Highway to Hell passes on has its user as the cause: vanilla checks PvP and teams, and kills count.
    @GameTest
    public static void hth_reflect_credits_user(GameTestHelper helper)
    {
        FakePlayer user = standUser(helper, "requiem_hth_cause", StandType.HIGHWAY_TO_HELL, 1.5);
        EntityPig pig = helper.spawn(new EntityPig(helper.getLevel()), 3.5, 1, 1.5);
        MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(user, DamageSource.generic, 4f));
        report("hth_reflect_credits_user", "the pig was last hurt by " + pig.getAITarget());
        check(pig.getAITarget() == user, "the damage passed on has no cause");
        helper.succeed();
    }

    // Food Leech only works in melee: not with thorns, explosions or Highway to Hell.
    @GameTest
    public static void food_leech_only_melee(GameTestHelper helper)
    {
        FakePlayer user = player(helper, "requiem_leech");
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

    // Three Freeze stops its target with its own speed modifier, without Slowness.
    @GameTest
    public static void three_freeze_stops(GameTestHelper helper)
    {
        EntityZombie zombie = helper.spawn(new EntityZombie(helper.getLevel()), 2.5, 1, 2.5);
        zombie.addPotionEffect(new PotionEffect(ModEffects.THREE_FREEZE.id, 20));
        double speed = zombie.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
        boolean slowness = zombie.isPotionActive(Potion.moveSlowdown);
        report("three_freeze_stops", "movement speed " + speed + ", Slowness: " + slowness);
        check(speed == 0 && !slowness, "Three Freeze doesn't stop the zombie on its own");
        helper.succeed();
    }

    // Three Freeze keeps the speed of players: the field of view depends on it. Their client holds them instead.
    @GameTest
    public static void three_freeze_keeps_player_speed(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_frozen");
        double before = p.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
        p.addPotionEffect(new PotionEffect(ModEffects.THREE_FREEZE.id, 20));
        double after = p.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
        report("three_freeze_keeps_player_speed", "movement speed " + before + " -> " + after);
        check(before == after, "Three Freeze changes the player's speed and with it the field of view");
        helper.succeed();
    }

    // Slimes move by jumping. Frozen ones hop in place.
    @GameTest
    public static void three_freeze_holds_slimes(GameTestHelper helper)
    {
        EntitySlime slime = helper.spawn(new EntitySlime(helper.getLevel()), 2.5, 1, 2.5);
        slime.addPotionEffect(new PotionEffect(ModEffects.THREE_FREEZE.id, 200));
        double[] start = {slime.posX, slime.posZ};
        double y = slime.posY;
        double[] height = new double[1];
        helper.onEachTick(() -> height[0] = Math.max(height[0], slime.posY - y));
        helper.runAtTickTime(90, () ->
        {
            double moved = BugReproTests.horizontal(slime, start);
            report("three_freeze_holds_slimes", String.format("size %d, hopped %.2f high, moved %.2f blocks", slime.getSlimeSize(), height[0], moved));
            check(height[0] > 0.3, "slime hasn't hopped");
            check(moved < 0.05, String.format("slime hops away (%.2f blocks)", moved));
            helper.succeed();
        });
    }

    // Hits on a target that is already frozen are free.
    @GameTest
    public static void three_freeze_costs_once(GameTestHelper helper)
    {
        FakePlayer user = player(helper, "requiem_echoes");
        user.theItemInWorldManager.setGameType(WorldSettings.GameType.SURVIVAL);
        PlayerStand s = PlayerStand.get(user);
        s.makeStandUser(); s.setStandID(StandType.ECHOES.ordinal()); s.activateStand();
        EntityPig pig = helper.spawn(new EntityPig(helper.getLevel()), 2.5, 1, 2.5);
        int[] cost = new int[2];
        for(int i = 0; i < 2; i++)
        {
            setFood(user, 20);
            MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(pig, DamageSource.causePlayerDamage(user), 1f));
            cost[i] = 20 - user.getFoodStats().getFoodLevel();
        }
        report("three_freeze_costs_once", "first hit: " + cost[0] + " food, second hit: " + cost[1] + " food");
        check(cost[0] > 0 && pig.isPotionActive(ModEffects.THREE_FREEZE), "first hit doesn't freeze");
        check(cost[1] == 0, "hitting a frozen target costs " + cost[1] + " food");
        helper.succeed();
    }
}

package net.guerkhd.minecraftrequiem.gametest;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.guerkhd.minecraftrequiem.stand.StandMath;
import net.guerkhd.minecraftrequiem.stand.StandManager;
import net.guerkhd.minecraftrequiem.stand.StandType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;

import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.player;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.report;
import static net.guerkhd.minecraftrequiem.gametest.BugReproTests.check;

/**
 * Tests of the fixes that need what only the fixed version has: StandManager, StandType, StandEntity.
 */
@GameTestHolder(MinecraftRequiem.MOD_ID)
@PrefixGameTestTemplate(false)
public class FixTests
{
    static PlayerStand stand(ServerPlayer p) { return p.getCapability(PlayerStandProvider.PLAYER_STAND).orElseThrow(IllegalStateException::new); }

    // The Stand Arrow decides on the server, and the server takes the XP.
    @GameTest(template = "empty")
    public static void stand_arrow_server_side(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_arrow");
        p.giveExperiencePoints(2045); // exactly level 35
        int xpBefore = p.totalExperience, levelBefore = p.experienceLevel;
        var first = ModItems.STAND_ARROW.get().use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        int xpAfter = p.totalExperience;
        PlayerStand s = stand(p);
        report("stand_arrow_server_side", "first arrow: " + first.getResult() + ", stand " + s.getStandType() + ", XP " + xpBefore + " -> " + xpAfter + ", level " + levelBefore + " -> " + p.experienceLevel);
        check(helper, s.getStandUser(), "no stand given");
        check(helper, xpBefore - xpAfter == 1395, "took " + (xpBefore - xpAfter) + " XP instead of 1395");
        p.getCooldowns().removeCooldown(ModItems.STAND_ARROW.get());
        var second = ModItems.STAND_ARROW.get().use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        report("stand_arrow_server_side", "second arrow with a stand: " + second.getResult() + ", XP " + p.totalExperience);
        check(helper, !(second.getResult().consumesAction()), "second arrow accepted despite the stand");
        helper.succeed();
    }

    // The Stand Remover Arrow is used up and clears the bomb, and it has a recipe.
    @GameTest(template = "empty")
    public static void remover_arrow_used_up_and_clears_bomb(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_remover");
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(StandType.KILLER_QUEEN.ordinal()); s.activateStand(); s.setBomb(true);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.REMOVER_ARROW.get()));
        ModItems.REMOVER_ARROW.get().use(helper.getLevel(), p, InteractionHand.MAIN_HAND);
        report("remover_arrow_used_up_and_clears_bomb", "after the remover arrow: standUser=" + s.getStandUser() + ", bomb=" + s.getBomb() + ", arrows in hand=" + p.getMainHandItem().getCount());
        check(helper, !s.getStandUser() && !s.getBomb(), "stand or bomb still there");
        check(helper, p.getMainHandItem().isEmpty(), "arrow not used up");
        var recipe = helper.getLevel().getRecipeManager().byKey(new ResourceLocation(MinecraftRequiem.MOD_ID, "remover_arrow"));
        report("remover_arrow_used_up_and_clears_bomb", "recipe remover_arrow loaded: " + recipe.isPresent());
        check(helper, recipe.isPresent(), "recipe missing");
        helper.succeed();
    }

    // A bomb without a target is cleared, and Magician's Red's fire resistance comes back after milk.
    @GameTest(template = "empty")
    public static void lost_bomb_cleared_and_fire_resistance_kept(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_tick");
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(StandType.MAGICIANS_RED.ordinal()); s.activateStand(); s.setBomb(true);
        try
        {
            Method checkBomb = net.guerkhd.minecraftrequiem.event.ModTickEvents.class.getDeclaredMethod("clearLostBomb", ServerPlayer.class, PlayerStand.class);
            checkBomb.setAccessible(true);
            checkBomb.invoke(null, p, s);
            report("lost_bomb_cleared_and_fire_resistance_kept", "bomb without a target after clearLostBomb: bomb=" + s.getBomb());
            check(helper, !(s.getBomb()), "bomb flag stays set");
            StandManager.keepStandEffects(p, s);
            boolean first = p.hasEffect(MobEffects.FIRE_RESISTANCE);
            p.removeAllEffects(); // milk
            StandManager.keepStandEffects(p, s);
            boolean again = p.hasEffect(MobEffects.FIRE_RESISTANCE);
            report("lost_bomb_cleared_and_fire_resistance_kept", "fire resistance: given=" + first + ", back after milk=" + again);
            check(helper, first && again, "fire resistance missing");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }

    // The ore vein comes from the datapack JSON alone.
    @GameTest(template = "empty")
    public static void ore_from_datapack_json(GameTestHelper helper)
    {
        var access = helper.getLevel().registryAccess();
        var placed = access.registryOrThrow(Registry.PLACED_FEATURE_REGISTRY).getOptional(new ResourceLocation(MinecraftRequiem.MOD_ID, "guerk_ore_placed"));
        var configured = access.registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getOptional(new ResourceLocation(MinecraftRequiem.MOD_ID, "guerk_ore"));
        String size = configured.map(ConfiguredFeature::config).filter(c -> c instanceof OreConfiguration).map(c -> String.valueOf(((OreConfiguration) c).size)).orElse("-");
        report("ore_from_datapack_json", "placed feature: " + placed.isPresent() + ", configured feature: " + configured.isPresent() + ", vein size " + size
                + ", placement " + placed.map(PlacedFeature::placement).map(Object::toString).orElse("-"));
        check(helper, placed.isPresent() && "5".equals(size), "ore JSON not loaded");
        helper.succeed();
    }

    // The spot behind an entity doesn't depend on where it looks up or down.
    @GameTest(template = "empty")
    public static void behind_ignores_pitch(GameTestHelper helper)
    {
        Zombie z = helper.spawn(EntityType.ZOMBIE, new Vec3(2.5, 1, 2.5));
        z.setNoAi(true);
        z.setYRot(30); z.setXRot(80);
        Vec3 b = StandMath.behind(z, 1.5);
        double dist = Math.sqrt(Math.pow(b.x - z.getX(), 2) + Math.pow(b.z - z.getZ(), 2));
        Vec3 view = z.getViewVector(1f);
        double old = Math.sqrt(Math.pow(view.x * 1.5, 2) + Math.pow(view.z * 1.5, 2));
        report("behind_ignores_pitch", String.format("distance at 80 degrees pitch: new %.2f, old (behindTP) %.2f blocks", dist, old));
        check(helper, Math.abs(dist - 1.5) < 1e-6, "distance " + dist);
        helper.succeed();
    }

    // The stand entity spawns, doesn't keep its user from sleeping and removes itself once its owner is gone.
    @GameTest(template = "empty")
    public static void stand_entity_lifecycle(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        level.setDayTime(18000);
        BlockPos head = new BlockPos(2, 1, 2);
        helper.setBlock(head, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.HEAD));
        helper.setBlock(head.south(), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.FOOT));

        FakePlayer p = player(helper, "requiem_stand");
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 1, 3.5));
        p.setPos(at.x, at.y, at.z);
        level.addNewPlayer(p); // so StandEntity.tick finds its owner
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(StandType.THE_WORLD.ordinal()); s.activateStand();
        StandManager.ensureStandEntity(p, s);
        StandEntity entity = s.getStandEntity();
        check(helper, entity != null && entity.isAlive(), "no stand entity");

        helper.runAfterDelay(2, () ->
        {
            report("stand_entity_lifecycle", "stand entity after 2 ticks: alive=" + entity.isAlive() + ", distance to owner " + String.format("%.2f", entity.distanceTo(p)) + " blocks");
            check(helper, entity.isAlive(), "stand entity gone although its owner is there");
            var result = p.startSleepInBed(helper.absolutePos(head));
            report("stand_entity_lifecycle", "sleeping with the stand entity next to the bed: " + result.left().map(Object::toString).orElse("slept"));
            check(helper, result.right().isPresent(), "stand entity blocks the bed: " + result);
            p.stopSleeping();
            level.removePlayerImmediately(p, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED); // the owner leaves
        });

        helper.runAfterDelay(5, () ->
        {
            report("stand_entity_lifecycle", "stand removed after its owner left: " + entity.isRemoved());
            check(helper, entity.isRemoved(), "orphaned stand stays");
            StandManager.ensureStandEntity(p, s);
            report("stand_entity_lifecycle", "ensureStandEntity spawns a new one: " + (s.getStandEntity() != null && s.getStandEntity() != entity));
            check(helper, s.getStandEntity() != null && s.getStandEntity() != entity, "no new stand");
            helper.succeed();
        });
    }

    static FakePlayer standUser(GameTestHelper helper, String name, StandType type, double x)
    {
        FakePlayer p = player(helper, name);
        Vec3 at = helper.absoluteVec(new Vec3(x, 1, 1.5));
        p.setPos(at.x, at.y, at.z);
        PlayerStand s = stand(p);
        s.makeStandUser(); s.setStandID(type.ordinal()); s.activateStand();
        return p;
    }

    static double horizontal(net.minecraft.world.entity.Entity a, net.minecraft.world.entity.Entity b) { return Math.sqrt(Math.pow(a.getX() - b.getX(), 2) + Math.pow(a.getZ() - b.getZ(), 2)); }

    // Highway to Hell skips stands: another player's stand entity 1 block away, Sheer Heart Attack 2, a pig 4.
    @GameTest(template = "empty")
    public static void hth_skips_stands(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        FakePlayer user = standUser(helper, "requiem_hth", StandType.HIGHWAY_TO_HELL, 1.5);
        FakePlayer other = standUser(helper, "requiem_kq", StandType.KILLER_QUEEN, 6.5);
        level.addNewPlayer(other);
        StandEntity standEntity = StandEntity.create(other, StandType.KILLER_QUEEN);
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 1, 1.5));
        standEntity.moveTo(at);
        level.addFreshEntity(standEntity);
        net.guerkhd.minecraftrequiem.entity.SheerHeartAttack sha = net.guerkhd.minecraftrequiem.entity.SheerHeartAttack.create(level, helper.absoluteVec(new Vec3(3.5, 1, 1.5)), 0f);
        level.addFreshEntity(sha);
        net.minecraft.world.entity.animal.Pig pig = helper.spawn(EntityType.PIG, new Vec3(5.5, 1, 1.5));
        pig.setNoAi(true);
        float pig0 = pig.getHealth(), sha0 = sha.getHealth();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingHurtEvent(user, net.minecraft.world.damagesource.DamageSource.GENERIC, 4f));
        report("hth_skips_stands", String.format("4 damage to the user mirrored: Sheer Heart Attack %.0f -> %.0f, pig %.0f -> %.0f", sha0, sha.getHealth(), pig0, pig.getHealth()));
        level.removePlayerImmediately(other, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        check(helper, pig.getHealth() < pig0, "the damage went to an invulnerable stand or Sheer Heart Attack");
        helper.succeed();
    }

    // The stand entity is still there and behind its owner after 3605 ticks, all at once instead of over 3 minutes.
    @GameTest(template = "empty")
    public static void stand_entity_lasts(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        FakePlayer owner = standUser(helper, "requiem_owner18", StandType.THE_WORLD, 1.5);
        level.addNewPlayer(owner);
        PlayerStand s = stand(owner);
        StandManager.ensureStandEntity(owner, s);
        StandEntity entity = s.getStandEntity();
        for(int i = 0; i < 3605 && !entity.isRemoved(); i++) level.tickNonPassenger(entity);
        report("stand_entity_lasts", "after " + entity.tickCount + " ticks: alive=" + entity.isAlive() + String.format(", distance to owner %.2f", horizontal(entity, owner)));
        level.removePlayerImmediately(owner, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
        check(helper, entity.tickCount >= 3605 && entity.isAlive() && Math.abs(horizontal(entity, owner) - 1.5) < 0.1, "stand gone after 3 minutes or no longer behind its owner");
        helper.succeed();
    }

    // The stand stays behind its owner while they look 80 degrees down.
    @GameTest(template = "empty")
    public static void stand_behind_when_looking_down(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        FakePlayer owner = standUser(helper, "requiem_owner21", StandType.THE_WORLD, 2.5);
        owner.setYRot(135); owner.setYHeadRot(135); owner.setXRot(80);
        level.addNewPlayer(owner);
        PlayerStand s = stand(owner);
        StandManager.ensureStandEntity(owner, s);
        StandEntity entity = s.getStandEntity();
        helper.runAtTickTime(20, () ->
        {
            double fx = -Math.sin(Math.toRadians(135)), fz = Math.cos(Math.toRadians(135));
            double fwd = (entity.getX() - owner.getX()) * fx + (entity.getZ() - owner.getZ()) * fz;
            report("stand_behind_when_looking_down", String.format("stand entity, yaw 135, looking 80 degrees down, after 20 ticks: %.2f blocks %s the player", Math.abs(fwd), fwd > 0 ? "IN FRONT OF" : "behind"));
            level.removePlayerImmediately(owner, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            check(helper, fwd < -1.2, String.format("stand in front of or inside the player (%.2f)", fwd));
            helper.succeed();
        });
    }

    // Sheer Heart Attack drops to the ground where it was placed and isn't saved with the chunk.
    @GameTest(template = "empty")
    public static void sheer_heart_attack_falls(GameTestHelper helper)
    {
        net.guerkhd.minecraftrequiem.entity.SheerHeartAttack sha = net.guerkhd.minecraftrequiem.entity.SheerHeartAttack.create(helper.getLevel(), helper.absoluteVec(new Vec3(2.5, 4, 2.5)), 0f);
        sha.addEffect(new MobEffectInstance(ModEffects.BOMB.get(), 100, 0, false, false));
        helper.getLevel().addFreshEntity(sha);
        double startY = sha.getY();
        helper.runAfterDelay(30, () ->
        {
            double fallen = startY - sha.getY();
            report("sheer_heart_attack_falls", String.format("fell %.2f blocks in 30 ticks, on the ground: %s, saved with the chunk: %s", fallen, sha.isOnGround(), sha.shouldBeSaved()));
            check(helper, sha.isAlive() && sha.isOnGround() && fallen > 1.5, String.format("Sheer Heart Attack hovers (fell %.2f blocks)", fallen));
            check(helper, !sha.shouldBeSaved(), "Sheer Heart Attack is saved with the chunk");
            helper.succeed();
        });
    }

    // Highway to Hell's ability is a real, fully charged hit on its user that arrives as ordinary damage.
    @GameTest(template = "empty")
    public static void hth_hits_user(GameTestHelper helper)
    {
        float[] taken = {0};
        boolean[] generic = {false};
        FakePlayer p = new FakePlayer(helper.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "requiem_hth22"))
        {
            { attackStrengthTicker = 100; } // fully charged

            @Override
            public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount)
            {
                taken[0] += amount;
                generic[0] = source == net.minecraft.world.damagesource.DamageSource.GENERIC;
                return true;
            }
        };
        ItemStack sword = new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD);
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);
        // A FakePlayer doesn't tick, so it doesn't pick up the sword's attributes by itself.
        p.getAttributes().addTransientAttributeModifiers(sword.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        StandEntity.hitUser(p);
        report("hth_hits_user", "diamond sword on the user: " + taken[0] + " damage (expected 7), ordinary damage: " + generic[0]
                + ", sword worn: " + (sword.getDamageValue() > 0));
        check(helper, taken[0] == 7f && generic[0] && sword.getDamageValue() > 0, "wrong hit");
        helper.succeed();
    }

    // The damage Highway to Hell passes on has its user as the cause: vanilla checks PvP and teams, and kills count.
    @GameTest(template = "empty")
    public static void hth_reflect_credits_user(GameTestHelper helper)
    {
        FakePlayer user = standUser(helper, "requiem_hth_cause", StandType.HIGHWAY_TO_HELL, 1.5);
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(3.5, 2, 1.5));
        pig.setNoAi(true);
        MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(user, DamageSource.GENERIC, 4f));
        report("hth_reflect_credits_user", "the pig was last hurt by " + pig.getLastHurtByMob());
        check(helper, pig.getLastHurtByMob() == user, "the damage passed on has no cause");
        helper.succeed();
    }

    // Food Leech only works in melee: not with thorns, explosions or Highway to Hell.
    @GameTest(template = "empty")
    public static void food_leech_only_melee(GameTestHelper helper)
    {
        FakePlayer user = player(helper, "requiem_leech");
        user.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GUERK_SWORD.get()));
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(2.5, 2, 2.5));
        pig.setNoAi(true);
        StringBuilder gained = new StringBuilder();
        boolean ok = true;
        for(DamageSource source : new DamageSource[] {DamageSource.playerAttack(user), DamageSource.thorns(user),
                DamageSource.explosion(user), DamageSource.indirectMagic(user, user)})
        {
            user.getFoodData().setFoodLevel(10);
            MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(pig, source, 1f));
            int food = user.getFoodData().getFoodLevel() - 10;
            gained.append(source.getMsgId()).append(' ').append(food).append("  ");
            ok &= food == (source.getMsgId().equals("player") ? ModItems.GUERK_FOOD_LEECH : 0);
        }
        report("food_leech_only_melee", "food gained: " + gained);
        check(helper, ok, "Food Leech outside melee: " + gained);
        helper.succeed();
    }

    // Three Freeze stops its target with its own speed modifier, without Slowness.
    @GameTest(template = "empty")
    public static void three_freeze_stops(GameTestHelper helper)
    {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new Vec3(2.5, 2, 2.5));
        zombie.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 20, 0, false, false, true));
        double speed = zombie.getAttributeValue(Attributes.MOVEMENT_SPEED);
        boolean slowness = zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
        report("three_freeze_stops", "movement speed " + speed + ", Slowness: " + slowness);
        check(helper, speed == 0 && !slowness, "Three Freeze doesn't stop the zombie on its own");
        helper.succeed();
    }

    // Three Freeze keeps the speed of players: the field of view depends on it. Their client holds them instead.
    @GameTest(template = "empty")
    public static void three_freeze_keeps_player_speed(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_frozen");
        double before = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
        p.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 20, 0, false, false, true));
        double after = p.getAttributeValue(Attributes.MOVEMENT_SPEED);
        report("three_freeze_keeps_player_speed", "movement speed " + before + " -> " + after);
        check(helper, before == after, "Three Freeze changes the player's speed and with it the field of view");
        helper.succeed();
    }

    // Slimes move by jumping. Frozen ones hop in place.
    @GameTest(template = "empty")
    public static void three_freeze_holds_slimes(GameTestHelper helper)
    {
        Slime slime = helper.spawn(EntityType.SLIME, new Vec3(2.5, 2, 2.5));
        slime.addEffect(new MobEffectInstance(ModEffects.THREE_FREEZE.get(), 200, 0, false, false, true));
        Vec3 start = slime.position();
        double[] height = new double[1];
        helper.onEachTick(() -> height[0] = Math.max(height[0], slime.getY() - start.y));
        helper.runAtTickTime(90, () ->
        {
            double moved = BugReproTests.horizontal(slime, start);
            report("three_freeze_holds_slimes", String.format("size %d, hopped %.2f high, moved %.2f blocks", slime.getSize(), height[0], moved));
            check(helper, height[0] > 0.3, "slime hasn't hopped");
            check(helper, moved < 0.05, String.format("slime hops away (%.2f blocks)", moved));
            helper.succeed();
        });
    }

    // Hits on a target that is already frozen are free.
    @GameTest(template = "empty")
    public static void three_freeze_costs_once(GameTestHelper helper)
    {
        FakePlayer user = player(helper, "requiem_echoes");
        PlayerStand s = stand(user);
        s.makeStandUser(); s.setStandID(StandType.ECHOES.ordinal()); s.activateStand();
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(2.5, 2, 2.5));
        int[] cost = new int[2];
        for(int i = 0; i < 2; i++)
        {
            user.getFoodData().setFoodLevel(20);
            MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(pig, DamageSource.playerAttack(user), 1f));
            cost[i] = 20 - user.getFoodData().getFoodLevel();
        }
        report("three_freeze_costs_once", "first hit: " + cost[0] + " food, second hit: " + cost[1] + " food");
        check(helper, cost[0] > 0 && pig.hasEffect(ModEffects.THREE_FREEZE.get()), "first hit doesn't freeze");
        check(helper, cost[1] == 0, "hitting a frozen target costs " + cost[1] + " food");
        helper.succeed();
    }
}

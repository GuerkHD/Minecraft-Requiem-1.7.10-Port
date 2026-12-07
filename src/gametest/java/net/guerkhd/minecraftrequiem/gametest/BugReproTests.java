package net.guerkhd.minecraftrequiem.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.guerkhd.minecraftrequiem.stand.PlayerStandProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Reproductions of the original version's bugs. They only use what the original version has too, and each checks
 * the behaviour after the fix.
 */
@GameTestHolder(MinecraftRequiem.MOD_ID)
@PrefixGameTestTemplate(false)
public class BugReproTests
{
    static final Logger LOG = LogUtils.getLogger();

    static FakePlayer player(GameTestHelper helper, String name)
    {
        FakePlayer p = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 pos = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.setPos(pos.x, pos.y, pos.z);
        return p;
    }

    static void check(GameTestHelper helper, boolean ok, String message) { if(!ok) throw new net.minecraft.gametest.framework.GameTestAssertException(message); }

    static void report(String test, String text) { LOG.info("REQUIEM-TEST {}: {}", test, text); }

    // The stand survives death. Same order as PlayerList.respawn: remove() (invalidates the capabilities), then
    // restoreFrom (fires PlayerEvent.Clone).
    @GameTest(template = "empty")
    public static void stand_survives_death(GameTestHelper helper)
    {
        FakePlayer old = player(helper, "requiem_old");
        old.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(s -> { s.makeStandUser(); s.setStandID(7); });
        old.remove(Entity.RemovalReason.DISCARDED);
        FakePlayer fresh = player(helper, "requiem_new");
        fresh.restoreFrom(old, false);
        boolean user = fresh.getCapability(PlayerStandProvider.PLAYER_STAND).map(PlayerStand::getStandUser).orElse(false);
        int id = fresh.getCapability(PlayerStandProvider.PLAYER_STAND).map(PlayerStand::getStandID).orElse(-1);
        report("stand_survives_death", "after respawn: standUser=" + user + ", standID=" + id);
        check(helper, user && id == 7, "stand lost on death (standUser=" + user + ", standID=" + id + ")");
        helper.succeed();
    }

    // Checks Minecraft, not the mod: in 1.19.2 ServerPlayer.moveTo(Vec3) sends a teleport packet itself, so the
    // original version's The World needed no extra one.
    @GameTest(template = "empty")
    public static void moveto_sends_teleport(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        net.minecraft.server.level.ServerPlayer p = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "requiem_move"), null);
        new ServerGamePacketListenerImpl(level.getServer(), new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), p);
        Vec3 start = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.setPos(start.x, start.y, start.z);
        try
        {
            Field awaiting = ServerGamePacketListenerImpl.class.getDeclaredField("awaitingPositionFromClient");
            awaiting.setAccessible(true);
            check(helper, awaiting.get(p.connection) == null, "a teleport is pending before moveTo");
            p.moveTo(helper.absoluteVec(new Vec3(3.5, 1, 3.5)));
            Object pending = awaiting.get(p.connection);
            report("moveto_sends_teleport", "after moveTo(Vec3) the server waits for the client to confirm the teleport to " + pending);
            check(helper, pending != null, "moveTo sent no teleport packet");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }

    // Eating Guerk Blocks until constipation sets in (80 %) neither crashes nor lets the player eat anything else.
    // Calls the same chain as LivingEntity.updatingUsingItem.
    @GameTest(template = "empty")
    public static void guerk_block_causes_constipation(GameTestHelper helper)
    {
        FakePlayer p = player(helper, "requiem_eater");
        try
        {
            Method complete = LivingEntity.class.getDeclaredMethod("completeUsingItem");
            complete.setAccessible(true);
            int bites = 0;
            while(bites < 50 && !p.hasEffect(ModEffects.CONSTIPATION.get()))
            {
                p.getFoodData().setFoodLevel(0);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.GUERK_BLOCK.get().asItem()));
                p.startUsingItem(InteractionHand.MAIN_HAND);
                check(helper, p.isUsingItem(), "Guerk Block can't be eaten");
                bites++;
                try { complete.invoke(p); }
                catch(InvocationTargetException e)
                {
                    report("guerk_block_causes_constipation", "crash at Guerk Block " + bites + ": " + e.getCause());
                    helper.fail("crash while eating: " + e.getCause());
                    return;
                }
            }
            report("guerk_block_causes_constipation", "constipated after " + bites + " Guerk Blocks, no exception");
            check(helper, p.hasEffect(ModEffects.CONSTIPATION.get()), "never constipated after 50 blocks");

            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.APPLE));
            p.startUsingItem(InteractionHand.MAIN_HAND);
            report("guerk_block_causes_constipation", "apple while constipated: isUsingItem=" + p.isUsingItem());
            check(helper, !(p.isUsingItem()), "apple eaten despite constipation");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }

    // Constipation also blocks cake. A right click like from the client, through ServerPlayerGameMode (fires
    // RightClickBlock).
    @GameTest(template = "empty")
    public static void constipation_blocks_cake(GameTestHelper helper)
    {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel, Blocks.CAKE);
        BlockPos abs = helper.absolutePos(rel);
        FakePlayer p = player(helper, "requiem_cake");
        p.getFoodData().setFoodLevel(0);
        p.addEffect(new MobEffectInstance(ModEffects.CONSTIPATION.get(), 600));
        p.gameMode.useItemOn(p, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
        int bites = helper.getLevel().getBlockState(abs).getValue(CakeBlock.BITES);
        report("constipation_blocks_cake", "cake slices eaten despite constipation: " + bites + ", food now " + p.getFoodData().getFoodLevel());
        check(helper, bites == 0, "cake eaten despite constipation");
        helper.succeed();
    }

    // A chicken in the air stays put in a time stop.
    @GameTest(template = "empty")
    public static void time_stop_freezes_falling(GameTestHelper helper)
    {
        Chicken chicken = helper.spawn(EntityType.CHICKEN, new Vec3(2.5, 4, 2.5));
        double y0 = chicken.getY();
        chicken.addEffect(new MobEffectInstance(ModEffects.TIME_STOP.get(), 60, 0, false, false, true));
        helper.runAfterDelay(20, () ->
        {
            double drop = y0 - chicken.getY();
            report("time_stop_freezes_falling", String.format("chicken sank %.3f blocks in 20 ticks of time stop", drop));
            check(helper, Math.abs(drop) < 0.01, String.format("chicken sinks in a time stop (%.3f blocks)", drop));
            helper.succeed();
        });
    }

    // Green Day (strength 0, so at the surface) leaves poison from elsewhere alone.
    @GameTest(template = "empty")
    public static void green_day_keeps_other_poison(GameTestHelper helper)
    {
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(2.5, 1, 2.5));
        pig.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 0));
        pig.addEffect(new MobEffectInstance(ModEffects.GREEN_DAY.get(), 100, 0));
        helper.runAfterDelay(5, () ->
        {
            MobEffectInstance poison = pig.getEffect(MobEffects.POISON);
            report("green_day_keeps_other_poison", "other poison after 5 ticks of Green Day: " + (poison == null ? "gone" : poison.getDuration() + " ticks left"));
            check(helper, poison != null, "Green Day removed poison from elsewhere");
            helper.succeed();
        });
    }

    // Constipation is a harmful effect.
    @GameTest(template = "empty")
    public static void constipation_is_harmful(GameTestHelper helper)
    {
        MobEffectCategory cat = ModEffects.CONSTIPATION.get().getCategory();
        report("constipation_is_harmful", "category of constipation: " + cat);
        check(helper, cat == MobEffectCategory.HARMFUL, "constipation is " + cat);
        helper.succeed();
    }

    // Walking mobs stop in a time stop too: two zombies walk the same distance, one of them in a time stop.
    static Zombie walker(GameTestHelper helper, double z)
    {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new Vec3(0.5, 1, z));
        zombie.setSilent(true);
        return zombie;
    }

    static void walkEast(GameTestHelper helper, Zombie zombie, double z)
    {
        Vec3 goal = helper.absoluteVec(new Vec3(5.5, 1, z));
        if(zombie.getNavigation().isDone()) zombie.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
    }

    static double horizontal(Entity e, Vec3 from)
    {
        double dx = e.getX() - from.x, dz = e.getZ() - from.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    // All callbacks are registered up front: GameTestInfo iterates over its tick map, and new entries added from a
    // running callback can break it.
    @GameTest(template = "empty")
    public static void time_stop_freezes_walking(GameTestHelper helper)
    {
        Zombie free = walker(helper, 1.5);
        Zombie stopped = walker(helper, 4.5);
        Vec3[] start = new Vec3[2];
        boolean[] hadPath = new boolean[1];
        helper.onEachTick(() ->
        {
            long t = helper.getTick();
            if(t >= 10 && t <= 40) { walkEast(helper, free, 1.5); walkEast(helper, stopped, 4.5); }
        });
        helper.runAtTickTime(10, () -> check(helper, free.isOnGround() && stopped.isOnGround(), "zombies haven't landed"));
        helper.runAtTickTime(15, () -> // both walk along a path by now; time stops for one of them
        {
            start[0] = free.position();
            start[1] = stopped.position();
            hadPath[0] = !stopped.getNavigation().isDone();
            stopped.addEffect(new MobEffectInstance(ModEffects.TIME_STOP.get(), 200, 0, false, false, true));
        });
        helper.runAtTickTime(35, () ->
        {
            double a = horizontal(free, start[0]), b = horizontal(stopped, start[1]);
            report("time_stop_freezes_walking", String.format("20 ticks (path before: %s): free zombie %.2f blocks, zombie in time stop %.2f blocks (%.0f %%), on ground=%s",
                    hadPath[0], a, b, a > 0 ? 100 * b / a : 0, stopped.isOnGround()));
            check(helper, a > 0.5, String.format("free zombie doesn't walk (%.2f)", a));
            check(helper, b < 0.05, String.format("zombie creeps along in a time stop (%.2f blocks)", b));
            helper.succeed();
        });
    }

    // The player tick handler runs once per tick, not for both phases. A real server tick of the player (doTick
    // fires PlayerTickEvent with START and END); Highway to Hell marks the nearest living entity, every mark is an
    // addEffect(GLOWING).
    @GameTest(template = "empty")
    public static void player_tick_handler_runs_once(GameTestHelper helper)
    {
        ServerLevel level = helper.getLevel();
        net.minecraft.server.level.ServerPlayer p = new net.minecraft.server.level.ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "requiem_ticker"), null);
        new ServerGamePacketListenerImpl(level.getServer(), new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), p);
        Vec3 at = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        p.setPos(at.x, at.y, at.z);
        p.getCapability(PlayerStandProvider.PLAYER_STAND).ifPresent(s -> { s.makeStandUser(); s.setStandID(6); s.activateStand(); });
        Pig pig = helper.spawn(EntityType.PIG, new Vec3(3.5, 1, 1.5));
        pig.setNoAi(true);
        int[] marks = new int[1];
        java.util.function.Consumer<net.minecraftforge.event.entity.living.MobEffectEvent.Added> counter = e ->
        {
            if(e.getEntity() == pig && e.getEffectInstance().getEffect() == MobEffects.GLOWING) marks[0]++;
        };
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, net.minecraftforge.event.entity.living.MobEffectEvent.Added.class, counter);
        try { p.doTick(); }
        finally { MinecraftForge.EVENT_BUS.unregister(counter); }
        report("player_tick_handler_runs_once", "marks on the pig in one player tick: " + marks[0]);
        check(helper, marks[0] == 1, "player tick handler ran " + marks[0] + " times in one tick");
        helper.succeed();
    }

    // The server turns away clients with another network version (NetworkInstance.tryClientVersionOnServer at login).
    @GameTest(template = "empty")
    public static void channel_rejects_other_versions(GameTestHelper helper)
    {
        try
        {
            Class<?> registry = Class.forName("net.minecraftforge.network.NetworkRegistry");
            Method find = registry.getDeclaredMethod("findTarget", net.minecraft.resources.ResourceLocation.class);
            find.setAccessible(true);
            java.util.Optional<?> channel = (java.util.Optional<?>) find.invoke(null, new net.minecraft.resources.ResourceLocation(MinecraftRequiem.MOD_ID, "messages"));
            check(helper, channel.isPresent(), "channel minecraftrequiem:messages not found");
            Object instance = channel.get();
            Method own = instance.getClass().getDeclaredMethod("getNetworkProtocolVersion");
            Method tryClient = instance.getClass().getDeclaredMethod("tryClientVersionOnServer", String.class);
            own.setAccessible(true); tryClient.setAccessible(true);
            String version = (String) own.invoke(instance);
            boolean acceptsOwn = (boolean) tryClient.invoke(instance, version);
            boolean acceptsOther = (boolean) tryClient.invoke(instance, "2");
            report("channel_rejects_other_versions", "channel version " + version + "; client with the same version accepted: " + acceptsOwn + ", client with \"2\" accepted: " + acceptsOther);
            check(helper, acceptsOwn && !acceptsOther, "server accepts another channel version");
        }
        catch(ReflectiveOperationException e) { helper.fail("Reflection: " + e); }
        helper.succeed();
    }
}

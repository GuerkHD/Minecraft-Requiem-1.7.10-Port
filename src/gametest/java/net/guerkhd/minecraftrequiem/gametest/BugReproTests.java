package net.guerkhd.minecraftrequiem.gametest;

import com.mojang.authlib.GameProfile;
import cpw.mods.fml.relauncher.ReflectionHelper;
import io.netty.channel.embedded.EmbeddedChannel;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.stand.PlayerStand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraftforge.common.util.FakePlayer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Bugs of the original version. Each test checks the behaviour after the fix. Same names as in the 1.19.2 version.
 */
public class BugReproTests
{
    static FakePlayer player(GameTestHelper helper, String name)
    {
        FakePlayer p = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), name));
        connect(p, new int[1]);
        p.setPosition(helper.x(1.5), helper.y(1.0), helper.z(1.5));
        return p;
    }

    /** A connection that leads nowhere: the code under test sends packets. Counts the particles sent to the player. */
    static void connect(EntityPlayerMP p, final int[] particles)
    {
        NetworkManager network = new NetworkManager(false);
        new EmbeddedChannel(network);
        new NetHandlerPlayServer(p.mcServer, network, p)
        {
            @Override
            public void sendPacket(Packet packet) { if(packet instanceof S2APacketParticles) particles[0]++; }
        };
    }

    static void check(boolean ok, String message) { if(!ok) throw new AssertionError(message); }

    static void report(String test, String text) { MinecraftRequiem.LOGGER.info("REQUIEM-TEST {}: {}", test, text); }

    /** FoodStats has no setter on a server. */
    static void setFood(EntityPlayer p, int level)
    {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("foodLevel", level);
        p.getFoodStats().readNBT(nbt);
    }

    static void hold(EntityPlayer p, ItemStack stack) { p.inventory.mainInventory[p.inventory.currentItem] = stack; }

    // The stand survives death.
    @GameTest
    public static void stand_survives_death(GameTestHelper helper)
    {
        FakePlayer old = player(helper, "requiem_old");
        PlayerStand.get(old).makeStandUser();
        PlayerStand.get(old).setStandID(7);
        old.setDead();
        FakePlayer fresh = player(helper, "requiem_new");
        fresh.clonePlayer(old, false); // fires PlayerEvent.Clone, like a respawn
        boolean user = PlayerStand.get(fresh).getStandUser();
        int id = PlayerStand.get(fresh).getStandID();
        report("stand_survives_death", "after respawn: standUser=" + user + ", standID=" + id);
        check(user && id == 7, "stand lost on death (standUser=" + user + ", standID=" + id + ")");
        helper.succeed();
    }

    // Eating Guerk Blocks until constipation sets in (80 %) neither crashes nor lets the player eat anything else.
    @GameTest
    public static void guerk_block_causes_constipation(GameTestHelper helper) throws Exception
    {
        FakePlayer p = player(helper, "requiem_eater");
        Method finish = EntityPlayer.class.getDeclaredMethod("onItemUseFinish");
        finish.setAccessible(true);
        int bites = 0;
        while(bites < 50 && !p.isPotionActive(ModEffects.CONSTIPATION))
        {
            setFood(p, 0);
            hold(p, new ItemStack(ModBlocks.GUERK_BLOCK));
            p.theItemInWorldManager.tryUseItem(p, helper.getLevel(), p.getHeldItem());
            check(p.isUsingItem(), "Guerk Block can't be eaten");
            bites++;
            try { finish.invoke(p); }
            catch(InvocationTargetException e) { throw new AssertionError("crash at Guerk Block " + bites, e.getCause()); }
        }
        report("guerk_block_causes_constipation", "constipated after " + bites + " Guerk Blocks, no exception");
        check(p.isPotionActive(ModEffects.CONSTIPATION), "never constipated after 50 blocks");

        setFood(p, 0);
        hold(p, new ItemStack(Items.apple));
        p.theItemInWorldManager.tryUseItem(p, helper.getLevel(), p.getHeldItem());
        report("guerk_block_causes_constipation", "apple while constipated: isUsingItem=" + p.isUsingItem());
        check(!p.isUsingItem(), "apple eaten despite constipation");
        helper.succeed();
    }

    // Constipation also blocks cake. A right click like from the client (fires PlayerInteractEvent).
    @GameTest
    public static void constipation_blocks_cake(GameTestHelper helper)
    {
        helper.setBlock(2, 1, 2, Blocks.cake, 0);
        FakePlayer p = player(helper, "requiem_cake");
        setFood(p, 0);
        p.addPotionEffect(new PotionEffect(ModEffects.CONSTIPATION.id, 600));
        p.theItemInWorldManager.activateBlockOrUseItem(p, helper.getLevel(), null, helper.x(2), helper.y(1), helper.z(2), 1, 0.5f, 0.5f, 0.5f);
        int bites = helper.getLevel().getBlockMetadata(helper.x(2), helper.y(1), helper.z(2));
        report("constipation_blocks_cake", "cake slices eaten despite constipation: " + bites + ", food now " + p.getFoodStats().getFoodLevel());
        check(bites == 0, "cake eaten despite constipation");
        helper.succeed();
    }

    // A chicken in the air stays put in a time stop.
    @GameTest
    public static void time_stop_freezes_falling(GameTestHelper helper)
    {
        EntityChicken chicken = helper.spawn(new EntityChicken(helper.getLevel()), 2.5, 4, 2.5);
        double y0 = chicken.posY;
        chicken.addPotionEffect(new PotionEffect(ModEffects.TIME_STOP.id, 60));
        helper.runAfterDelay(20, () ->
        {
            double drop = y0 - chicken.posY;
            report("time_stop_freezes_falling", String.format("chicken sank %.3f blocks in 20 ticks of time stop", drop));
            check(Math.abs(drop) < 0.01, String.format("chicken sinks in a time stop (%.3f blocks)", drop));
            helper.succeed();
        });
    }

    // Green Day (strength 0, so at the surface) leaves poison from elsewhere alone.
    @GameTest
    public static void green_day_keeps_other_poison(GameTestHelper helper)
    {
        EntityPig pig = helper.spawn(new EntityPig(helper.getLevel()), 2.5, 1, 2.5);
        pig.addPotionEffect(new PotionEffect(Potion.poison.id, 600));
        pig.addPotionEffect(new PotionEffect(ModEffects.GREEN_DAY.id, 100));
        helper.runAfterDelay(5, () ->
        {
            PotionEffect poison = pig.getActivePotionEffect(Potion.poison);
            report("green_day_keeps_other_poison", "other poison after 5 ticks of Green Day: " + (poison == null ? "gone" : poison.getDuration() + " ticks left"));
            check(poison != null, "Green Day removed poison from elsewhere");
            helper.succeed();
        });
    }

    // Constipation is a harmful effect.
    @GameTest
    public static void constipation_is_harmful(GameTestHelper helper)
    {
        // Potion.isBadEffect() only exists on clients.
        boolean harmful = ReflectionHelper.<Boolean, Potion>getPrivateValue(Potion.class, ModEffects.CONSTIPATION, "isBadEffect");
        report("constipation_is_harmful", "constipation is harmful: " + harmful);
        check(harmful, "constipation isn't harmful");
        helper.succeed();
    }

    static void walkEast(GameTestHelper helper, EntityZombie zombie, double z)
    {
        if(zombie.getNavigator().noPath()) zombie.getNavigator().tryMoveToXYZ(helper.x(5.5), helper.y(1), helper.z(z), 1.0);
    }

    static double horizontal(Entity e, double[] from)
    {
        double dx = e.posX - from[0], dz = e.posZ - from[1];
        return Math.sqrt(dx * dx + dz * dz);
    }

    // Walking mobs stop in a time stop too: two zombies walk the same distance, one of them in a time stop.
    @GameTest
    public static void time_stop_freezes_walking(GameTestHelper helper)
    {
        EntityZombie free = helper.spawn(new EntityZombie(helper.getLevel()), 0.5, 1, 1.5);
        EntityZombie stopped = helper.spawn(new EntityZombie(helper.getLevel()), 0.5, 1, 4.5);
        double[][] start = new double[2][];
        helper.onEachTick(() ->
        {
            if(helper.getTick() >= 10 && helper.getTick() <= 40) { walkEast(helper, free, 1.5); walkEast(helper, stopped, 4.5); }
        });
        helper.runAtTickTime(15, () -> // both walk along a path by now; time stops for one of them
        {
            check(free.onGround && stopped.onGround, "zombies haven't landed");
            check(!stopped.getNavigator().noPath(), "zombie has no path");
            start[0] = new double[] {free.posX, free.posZ};
            start[1] = new double[] {stopped.posX, stopped.posZ};
            stopped.addPotionEffect(new PotionEffect(ModEffects.TIME_STOP.id, 200));
        });
        helper.runAtTickTime(35, () ->
        {
            double a = horizontal(free, start[0]), b = horizontal(stopped, start[1]);
            report("time_stop_freezes_walking", String.format("20 ticks: free zombie %.2f blocks, zombie in time stop %.2f blocks, on ground=%s", a, b, stopped.onGround));
            check(a > 0.5, String.format("free zombie doesn't walk (%.2f)", a));
            check(b < 0.05, String.format("zombie creeps along in a time stop (%.2f blocks)", b));
            helper.succeed();
        });
    }

    // The player tick handler runs once per tick, not for both phases. A real tick of the player (fires PlayerTickEvent
    // with START and END); Highway to Hell marks the nearest living entity, every mark is a particle packet.
    @GameTest
    public static void player_tick_handler_runs_once(GameTestHelper helper)
    {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "requiem_ticker");
        EntityPlayerMP p = new EntityPlayerMP(player(helper, "requiem_server").mcServer, helper.getLevel(), profile, new ItemInWorldManager(helper.getLevel()));
        int[] marks = new int[1];
        connect(p, marks);
        p.setPosition(helper.x(1.5), helper.y(1.0), helper.z(1.5));
        PlayerStand s = PlayerStand.get(p);
        s.makeStandUser(); s.setStandID(6); s.activateStand();
        helper.spawn(new EntityPig(helper.getLevel()), 3.5, 1, 1.5);
        helper.getLevel().playerEntities.add(p); // so it gets the particles
        try { p.onUpdateEntity(); }
        finally { helper.getLevel().playerEntities.remove(p); }
        report("player_tick_handler_runs_once", "marks on the pig in one player tick: " + marks[0]);
        check(marks[0] == 1, "player tick handler ran " + marks[0] + " times in one tick");
        helper.succeed();
    }
}

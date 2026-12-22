package net.guerkhd.gastrolithicguerk.gametest;

import com.mojang.authlib.GameProfile;
import cpw.mods.fml.relauncher.ReflectionHelper;
import io.netty.channel.embedded.EmbeddedChannel;
import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.guerkhd.gastrolithicguerk.block.ModBlocks;
import net.guerkhd.gastrolithicguerk.effect.ModEffects;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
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
        connect(p);
        p.setPosition(helper.x(1.5), helper.y(1.0), helper.z(1.5));
        return p;
    }

    /** A connection that leads nowhere: the code under test sends packets. */
    static void connect(EntityPlayerMP p)
    {
        NetworkManager network = new NetworkManager(false);
        new EmbeddedChannel(network);
        new NetHandlerPlayServer(p.mcServer, network, p)
        {
            @Override
            public void sendPacket(Packet packet) {    }
        };
    }

    static void check(boolean ok, String message) { if(!ok) throw new AssertionError(message); }

    static void report(String test, String text) { GastrolithicGuerk.LOGGER.info("GUERK-TEST {}: {}", test, text); }

    /** FoodStats has no setter on a server. */
    static void setFood(EntityPlayer p, int level)
    {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("foodLevel", level);
        p.getFoodStats().readNBT(nbt);
    }

    static void hold(EntityPlayer p, ItemStack stack) { p.inventory.mainInventory[p.inventory.currentItem] = stack; }

    // Eating Guerk Blocks until constipation sets in (80 %) neither crashes nor lets the player eat anything else.
    @GameTest
    public static void guerk_block_causes_constipation(GameTestHelper helper) throws Exception
    {
        FakePlayer p = player(helper, "guerk_eater");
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
        FakePlayer p = player(helper, "guerk_cake");
        setFood(p, 0);
        p.addPotionEffect(new PotionEffect(ModEffects.CONSTIPATION.id, 600));
        p.theItemInWorldManager.activateBlockOrUseItem(p, helper.getLevel(), null, helper.x(2), helper.y(1), helper.z(2), 1, 0.5f, 0.5f, 0.5f);
        int bites = helper.getLevel().getBlockMetadata(helper.x(2), helper.y(1), helper.z(2));
        report("constipation_blocks_cake", "cake slices eaten despite constipation: " + bites + ", food now " + p.getFoodStats().getFoodLevel());
        check(bites == 0, "cake eaten despite constipation");
        helper.succeed();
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
}

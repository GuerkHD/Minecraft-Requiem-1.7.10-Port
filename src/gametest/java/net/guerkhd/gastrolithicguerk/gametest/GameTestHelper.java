package net.guerkhd.gastrolithicguerk.gametest;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.WorldServer;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * One running test, with the parts of the 1.17+ GameTestHelper the tests need. Positions are relative to the test's own
 * place in the world, with the ground at y 0.
 */
public class GameTestHelper
{
    private final WorldServer level;
    private final Method test;
    private final int timeout;
    private final int originX, originY, originZ;

    private final List<Entity> watched = new ArrayList<Entity>();
    private final List<Runnable> everyTick = new ArrayList<Runnable>();
    private final List<Runnable> callbacks = new ArrayList<Runnable>();
    private final List<Long> callbackTicks = new ArrayList<Long>();
    private long tick;
    private boolean succeeded;
    private Throwable failure;

    GameTestHelper(WorldServer level, Method test, int originX, int originY, int originZ)
    {
        this.level = level;
        this.test = test;
        this.timeout = test.getAnnotation(GameTest.class).timeoutTicks();
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
    }

    public WorldServer getLevel() { return level; }
    public long getTick() { return tick; }

    public double x(double x) { return originX + x; }
    public double y(double y) { return originY + y; }
    public double z(double z) { return originZ + z; }
    public int x(int x) { return originX + x; }
    public int y(int y) { return originY + y; }
    public int z(int z) { return originZ + z; }

    public void setBlock(int x, int y, int z, Block block, int meta) { level.setBlock(x(x), y(y), z(z), block, meta, 2); }

    public <T extends Entity> T spawn(T entity, double x, double y, double z)
    {
        entity.setPosition(x(x), y(y), z(z));
        if(entity instanceof EntityLiving) ((EntityLiving) entity).func_110163_bv(); // persistent, or it despawns far from players
        level.spawnEntityInWorld(entity);
        return watch(entity);
    }

    /** An entity that stood still because it left the world or never ticked must not pass for one that was stopped. */
    public <T extends Entity> T watch(T entity)
    {
        watched.add(entity);
        return entity;
    }

    public void onEachTick(Runnable callback) { everyTick.add(callback); }
    public void runAfterDelay(long delay, Runnable callback) { runAtTickTime(tick + delay, callback); }

    public void runAtTickTime(long time, Runnable callback)
    {
        callbackTicks.add(time);
        callbacks.add(callback);
    }

    public void succeed()
    {
        for(Entity entity : watched) if(entity.ticksExisted < tick - 1) throw new AssertionError(entity + " only lived " + entity.ticksExisted + " of " + tick + " ticks");
        succeeded = true;
    }

    // For the runner

    String getName() { return test.getName(); }
    Throwable getFailure() { return failure; }
    boolean isDone() { return succeeded || failure != null; }

    void start()
    {
        try { test.invoke(null, this); }
        catch(InvocationTargetException e) { failure = e.getCause(); }
        catch(IllegalAccessException e) { failure = e; }
    }

    void tick()
    {
        tick++;
        try
        {
            for(Runnable callback : everyTick) callback.run();
            for(int i = 0; i < callbacks.size() && !isDone(); i++) if(callbackTicks.get(i) == tick) callbacks.get(i).run();
        }
        catch(Throwable t) { failure = t; }

        if(!isDone() && tick >= timeout) failure = new AssertionError("not done after " + timeout + " ticks");
    }
}

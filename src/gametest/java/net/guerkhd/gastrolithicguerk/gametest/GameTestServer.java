package net.guerkhd.gastrolithicguerk.gametest;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Minecraft 1.7.10 has no GameTests, so this mod runs them (./gradlew runGameTestServer): all at once, each in its own
 * corner of a flat world, as fast as the server can tick. It isn't in the released jar.
 */
@Mod(modid = "gametest", name = "GameTests", version = "1", dependencies = "required-after:" + GastrolithicGuerk.MOD_ID)
public class GameTestServer
{
    private static final Class<?>[] TESTS = {BugReproTests.class, FixTests.class, HungryTests.class};

    /** Further apart than any ability reaches. */
    private static final int DISTANCE = 128;
    /** The chunks around a test that have to be loaded for its entities to move. */
    private static final int CHUNKS = 3;
    /** Top layer of a superflat world. */
    private static final int GROUND = 3;

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) throws Exception
    {
        String report;
        try
        {
            List<GameTestHelper> tests = runTests(MinecraftServer.getServer());
            StringBuilder failures = new StringBuilder();
            int failed = 0;
            for(GameTestHelper test : tests)
            {
                if(test.getFailure() == null) continue;
                failed++;
                failures.append(String.format("%n  %s: %s", test.getName(), test.getFailure()));
                GastrolithicGuerk.LOGGER.error(test.getName() + " failed", test.getFailure());
            }
            report = failed == 0 ? "All " + tests.size() + " tests passed" : failed + " of " + tests.size() + " tests failed:" + failures;
        }
        catch(Throwable t)
        {
            GastrolithicGuerk.LOGGER.error("The server crashed", t);
            report = "The server crashed: " + t;
        }

        // Read by the Gradle task, which fails unless all tests passed. The world isn't worth saving.
        Files.write(report, new File("gametest.txt"), Charsets.UTF_8);
        FMLCommonHandler.instance().exitJava(0, true);
    }

    private static List<GameTestHelper> runTests(MinecraftServer server)
    {
        WorldServer level = server.worldServerForDimension(0);
        level.levelSaving = true; // means "off", like /save-off: saving would unload the chunks around the tests
        level.getGameRules().setOrCreateGameRule("doMobSpawning", "false");
        // Always midnight: zombies don't burn and players can sleep.
        level.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
        level.setWorldTime(18000);

        List<GameTestHelper> tests = new ArrayList<GameTestHelper>();
        for(Class<?> tested : TESTS)
        {
            for(Method method : tested.getDeclaredMethods())
            {
                if(!method.isAnnotationPresent(GameTest.class)) continue;
                int x = (tests.size() + 1) * DISTANCE;
                for(int cx = -CHUNKS; cx <= CHUNKS; cx++) for(int cz = -CHUNKS; cz <= CHUNKS; cz++) level.getChunkFromChunkCoords((x >> 4) + cx, cz);
                tests.add(new GameTestHelper(level, method, x, GROUND, 0));
            }
        }
        for(GameTestHelper test : tests) test.start();

        boolean running = true;
        while(running)
        {
            // Without players the world stops after a minute.
            level.resetUpdateEntityTick();
            server.tick();

            running = false;
            for(GameTestHelper test : tests)
            {
                if(!test.isDone()) test.tick();
                running |= !test.isDone();
            }
        }
        return tests;
    }
}

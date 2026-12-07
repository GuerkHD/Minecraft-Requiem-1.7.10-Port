package net.guerkhd.minecraftrequiem.event;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Wherever a chest can hold an iron ingot, tool or armor piece, it can hold the Guerk one too, with the same odds, counts
 * and enchantments. Forge has no way to add an entry to a pool, so the copies go into the pool's entry array.
 */
@Mod.EventBusSubscriber(modid = MinecraftRequiem.MOD_ID)
public class GuerkLoot
{
    private static final String IRON = "minecraft:iron_";
    private static final Set<String> PARTS = Set.of("ingot", "sword", "pickaxe", "axe", "shovel", "hoe", "helmet", "chestplate", "leggings", "boots");
    private static final String ENTRIES = "f_79023_"; // LootPool.entries

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event)
    {
        if(!event.getName().getPath().startsWith("chests/")) return;

        Gson gson = Deserializers.createLootTableSerializer().create();
        LootPool pool;
        // Forge names a vanilla table's pools main, pool1, pool2, ...
        for(int i = 0; (pool = event.getTable().getPool(i == 0 ? "main" : "pool" + i)) != null; i++)
        {
            LootPoolEntryContainer[] entries = ObfuscationReflectionHelper.getPrivateValue(LootPool.class, pool, ENTRIES);
            List<LootPoolEntryContainer> withGuerk = new ArrayList<>(Arrays.asList(entries));
            for(LootPoolEntryContainer entry : entries)
            {
                JsonObject json = gson.toJsonTree(entry, LootPoolEntryContainer.class).getAsJsonObject();
                String name = GsonHelper.getAsString(json, "name", "");
                if(!name.startsWith(IRON) || !PARTS.contains(name.substring(IRON.length()))) continue;

                json.addProperty("name", MinecraftRequiem.MOD_ID + ":guerk_" + name.substring(IRON.length()));
                withGuerk.add(gson.fromJson(json, LootPoolEntryContainer.class));
            }
            if(withGuerk.size() > entries.length)
            {
                ObfuscationReflectionHelper.setPrivateValue(LootPool.class, pool, withGuerk.toArray(new LootPoolEntryContainer[0]), ENTRIES);
            }
        }
    }
}

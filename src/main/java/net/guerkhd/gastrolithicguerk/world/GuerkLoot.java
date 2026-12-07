package net.guerkhd.gastrolithicguerk.world;

import net.guerkhd.gastrolithicguerk.item.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Wherever a chest can hold an iron ingot, tool or armor piece, it can hold the Guerk one too, with the same odds and counts.
 */
public class GuerkLoot
{
    private static final String[] CHESTS = {ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.MINESHAFT_CORRIDOR, ChestGenHooks.PYRAMID_DESERT_CHEST,
            ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestGenHooks.PYRAMID_JUNGLE_DISPENSER, ChestGenHooks.STRONGHOLD_CORRIDOR,
            ChestGenHooks.STRONGHOLD_LIBRARY, ChestGenHooks.STRONGHOLD_CROSSING, ChestGenHooks.VILLAGE_BLACKSMITH, ChestGenHooks.BONUS_CHEST};

    public static void register()
    {
        Map<Item, Item> guerk = new HashMap<>();
        guerk.put(Items.iron_ingot, ModItems.GUERK_INGOT);
        guerk.put(Items.iron_sword, ModItems.GUERK_SWORD);
        guerk.put(Items.iron_pickaxe, ModItems.GUERK_PICKAXE);
        guerk.put(Items.iron_axe, ModItems.GUERK_AXE);
        guerk.put(Items.iron_shovel, ModItems.GUERK_SHOVEL);
        guerk.put(Items.iron_hoe, ModItems.GUERK_HOE);
        guerk.put(Items.iron_helmet, ModItems.GUERK_HELMET);
        guerk.put(Items.iron_chestplate, ModItems.GUERK_CHESTPLATE);
        guerk.put(Items.iron_leggings, ModItems.GUERK_LEGGINGS);
        guerk.put(Items.iron_boots, ModItems.GUERK_BOOTS);

        for(String chest : CHESTS)
        {
            ChestGenHooks info = ChestGenHooks.getInfo(chest);
            for(WeightedRandomChestContent loot : info.getItems(new Random()))
            {
                Item item = guerk.get(loot.theItemId.getItem());
                if(item != null) info.addItem(new WeightedRandomChestContent(new ItemStack(item), loot.theMinimumChanceToGenerateItem,
                        loot.theMaximumChanceToGenerateItem, loot.itemWeight));
            }
        }
    }
}

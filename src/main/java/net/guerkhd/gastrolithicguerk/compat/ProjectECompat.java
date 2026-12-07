package net.guerkhd.gastrolithicguerk.compat;

import net.guerkhd.gastrolithicguerk.item.ModItems;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Method;

/**
 * ProjectE: Guerk is worth as much as iron. ProjectE works out nuggets, blocks, tools and armor from the recipes.
 */
class ProjectECompat
{
    private static final int EMC = 256;

    static void init() throws Exception
    {
        Object emc = Class.forName("moze_intel.projecte.api.ProjectEAPI").getMethod("getEMCProxy").invoke(null);
        Method register = emc.getClass().getMethod("registerCustomEMC", ItemStack.class, int.class);
        register.setAccessible(true);
        for(ItemStack stack : new ItemStack[]{new ItemStack(ModItems.GUERK_INGOT), new ItemStack(ModItems.GUERK_DUST), ModCompat.ore()})
        {
            register.invoke(emc, stack, EMC);
        }
    }
}

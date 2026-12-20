package net.guerkhd.minecraftrequiem.compat;

import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.block.ModBlocks;
import net.guerkhd.minecraftrequiem.config.MinecraftRequiemCommonConfig;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Tinkers' Construct:
 * - Molten Guerk: melting ore (2 ingots), Guerk Dust, nuggets, ingots and blocks in the smeltery and casting them back.
 *   Tinkers generates all of these from the ore dictionary once a fluid type called "Guerk" exists.
 *   Guerk tools and armor melt like the iron ones: only undamaged, into the ingots they took.
 * - Guerk as a tool material (stats like the stone tier of the vanilla Guerk tools) that can be cast into tool parts.
 * - Guerk parts give tools the ability Hungry: Food Leech on hits and half a shank per mined food block (see
 *   ModEvents.isFood), a 1/3 chance per part.
 */
public class TinkersCompat
{
    /** Name of the Tinkers fluid type. Must match the ore dictionary suffix (ingotGuerk, oreGuerk, ...). */
    private static final String FLUID_TYPE = "Guerk";
    private static final String FLUID_NAME = "guerk.molten";
    private static final int MELTING_TEMPERATURE = 500;
    /** Tints the Tinkers tool parts. #BE29EC from the Guerk palette (the Guerk Ingot colors, see tools/guerk_palette.py). */
    private static final int COLOR = 0xBE29EC;

    private static Fluid moltenGuerk;
    /** False if another mod registered the fluid first; its textures are then that mod's business. */
    private static boolean ownFluid;

    static void preInit()
    {
        Fluid fluid = new Fluid(FLUID_NAME)
                .setUnlocalizedName(MinecraftRequiem.MOD_ID + ".molten_guerk")
                .setLuminosity(12)
                .setDensity(3000)
                .setViscosity(6000)
                .setTemperature(1000);

        // Another mod might already have registered a molten Guerk; share it instead.
        ownFluid = FluidRegistry.registerFluid(fluid);
        moltenGuerk = ownFluid ? fluid : FluidRegistry.getFluid(FLUID_NAME);
    }

    static void init() throws Exception
    {
        // Same call the Tinkers IMC handler makes, but under the name the ore dictionary recipes need.
        Class<?> fluidType = Class.forName("tconstruct.library.crafting.FluidType");
        fluidType.getMethod("registerFluidType", String.class, Block.class, int.class, int.class, Fluid.class, boolean.class)
                .invoke(null, FLUID_TYPE, ModBlocks.GUERK_BLOCK, 0, MELTING_TEMPERATURE, moltenGuerk, true);

        Object guerk = fluidType.getMethod("getFluidType", String.class).invoke(null, FLUID_TYPE);
        Method addMelting = Class.forName("tconstruct.library.crafting.Smeltery").getMethod("addMelting", fluidType, ItemStack.class, int.class, int.class);
        Item[] gear = {ModItems.GUERK_SWORD, ModItems.GUERK_PICKAXE, ModItems.GUERK_AXE, ModItems.GUERK_SHOVEL, ModItems.GUERK_HOE,
                ModItems.GUERK_HELMET, ModItems.GUERK_CHESTPLATE, ModItems.GUERK_LEGGINGS, ModItems.GUERK_BOOTS};
        int[] ingots = {2, 3, 3, 1, 2, 5, 8, 7, 4};
        for(int i = 0; i < gear.length; i++)
        {
            addMelting.invoke(null, guerk, new ItemStack(gear[i], 1, 0), 0, ingots[i] * 144);
        }

        int materialId = MinecraftRequiemCommonConfig.TINKERS_MATERIAL_ID;

        NBTTagCompound material = new NBTTagCompound();
        material.setInteger("Id", materialId);
        material.setString("Name", FLUID_TYPE);
        material.setString("localizationString", "material." + MinecraftRequiem.MOD_ID + ".guerk");
        material.setInteger("HarvestLevel", 1);
        material.setInteger("Durability", 131);
        material.setInteger("MiningSpeed", 400);
        material.setInteger("Attack", 1);
        material.setFloat("HandleModifier", 1.0f);
        material.setInteger("Reinforced", 0);
        material.setString("Style", EnumChatFormatting.LIGHT_PURPLE.toString());
        material.setInteger("Color", COLOR);
        FMLInterModComms.sendMessage(ModCompat.TINKERS, "addMaterial", material);

        NBTTagCompound casting = new FluidStack(moltenGuerk, 1).writeToNBT(new NBTTagCompound());
        casting.setInteger("MaterialId", materialId);
        FMLInterModComms.sendMessage(ModCompat.TINKERS, "addPartCastingMaterial", casting);
    }

    private static final String[] PARTS = {"Head", "Handle", "Accessory", "Extra"};

    /**
     * Hungry: every Guerk part of the tool is a 1/3 chance, so three or more always work.
     * Rolled for every hit (Food Leech) and every mined block (half a shank if it is food), see ModEvents.
     */
    public static boolean hungry(Random random, ItemStack stack)
    {
        int parts = guerkParts(stack);
        return parts > 0 && random.nextInt(3) < parts;
    }

    /**
     * Tinkers' own idea of effective, asked the way Forge and vanilla ask a tool: its harvest level for the block's tool,
     * or whether it can harvest the block's material. The scythe is a weapon and answers neither, so its materials are
     * read from the field Tinkers keeps them in.
     */
    public static boolean isEffective(ItemStack stack, Block block, int meta)
    {
        Item item = stack.getItem();
        String tool = block.getHarvestTool(meta);
        if(tool != null && item.getHarvestLevel(stack, tool) >= 0 || item.canHarvestBlock(block, stack)) return true;
        for(Material material : materials(item))
        {
            if(material == block.getMaterial()) return true;
        }
        return false;
    }

    /** Per tool class. Only a field is looked up: going through the methods would load client classes on a server. */
    private static final Map<Class<?>, Material[]> MATERIALS = new HashMap<Class<?>, Material[]>();

    private static Material[] materials(Item item)
    {
        Material[] materials = MATERIALS.get(item.getClass());
        if(materials != null) return materials;

        materials = new Material[0];
        try
        {
            Field field = item.getClass().getDeclaredField("materials");
            if(Modifier.isStatic(field.getModifiers()) && field.getType() == Material[].class)
            {
                field.setAccessible(true);
                materials = (Material[]) field.get(null);
            }
        }
        catch(ReflectiveOperationException | LinkageError e)
        {
            // Not there: the tool has answered above already, or is made for nothing.
        }
        MATERIALS.put(item.getClass(), materials);
        return materials;
    }

    private static int guerkParts(ItemStack stack)
    {
        if(stack == null || !stack.hasTagCompound()) return 0;
        NBTTagCompound tool = stack.getTagCompound().getCompoundTag("InfiTool");
        int parts = 0;
        for(String part : PARTS)
        {
            if(tool.hasKey(part) && tool.getInteger(part) == MinecraftRequiemCommonConfig.TINKERS_MATERIAL_ID) parts++;
        }
        return parts;
    }

    @SideOnly(Side.CLIENT)
    public static void registerFluidIcons(TextureMap map)
    {
        // Called again on every resource reload, which clears the atlas, so the icons are registered every time.
        if(!ownFluid) return;

        moltenGuerk.setIcons(map.registerIcon(MinecraftRequiem.MOD_ID + ":molten_guerk_still"),
                map.registerIcon(MinecraftRequiem.MOD_ID + ":molten_guerk_flow"));
    }
}

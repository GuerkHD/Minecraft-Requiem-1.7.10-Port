package net.guerkhd.minecraftrequiem.block;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.food.FoodProperties;
import net.guerkhd.minecraftrequiem.item.ModCreativeModeTab;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

public class ModBlock extends Block
{
    private final MapColor mapColor;
    private final FoodProperties food;

    /**
     * Hardness, blast resistance and sound are set where the block is registered, as vanilla does.
     * @param harvestLevel 1 = stone pickaxe, 2 = iron, 3 = diamond (1.19: needs_*_tool tags)
     */
    public ModBlock(String name, Material material, MapColor mapColor, int harvestLevel, FoodProperties food)
    {
        super(material);
        this.mapColor = mapColor;
        this.food = food;

        setBlockName(MinecraftRequiem.MOD_ID + "." + name);
        setBlockTextureName(MinecraftRequiem.MOD_ID + ":" + name);
        setCreativeTab(ModCreativeModeTab.MINECRAFTREQUIEM_TAB);
        setHarvestLevel("pickaxe", harvestLevel);
    }

    @Override
    public MapColor getMapColor(int meta)
    {
        return mapColor;
    }

    public FoodProperties getFood()
    {
        return food;
    }
}

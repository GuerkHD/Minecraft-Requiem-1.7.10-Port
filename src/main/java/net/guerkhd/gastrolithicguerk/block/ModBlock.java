package net.guerkhd.gastrolithicguerk.block;

import net.guerkhd.gastrolithicguerk.GastrolithicGuerk;
import net.guerkhd.gastrolithicguerk.food.FoodProperties;
import net.guerkhd.gastrolithicguerk.item.ModCreativeModeTab;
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

        setBlockName(GastrolithicGuerk.MOD_ID + "." + name);
        setBlockTextureName(GastrolithicGuerk.MOD_ID + ":" + name);
        setCreativeTab(ModCreativeModeTab.GUERK_TAB);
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

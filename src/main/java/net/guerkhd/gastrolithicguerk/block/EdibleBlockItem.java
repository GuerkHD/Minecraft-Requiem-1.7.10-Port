package net.guerkhd.gastrolithicguerk.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.guerkhd.gastrolithicguerk.food.FoodProperties;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * Block item that can also be eaten (right click into the air), like the 1.19 BlockItem with food properties.
 * Right clicking a block still places it.
 */
public class EdibleBlockItem extends ItemBlock
{
    private final FoodProperties food;

    /**
     * The eating crumbs are drawn from the item atlas, where the block's own icon would show some random item.
     * So the block texture is in textures/items as well.
     */
    @SideOnly(Side.CLIENT)
    private IIcon crumbIcon;

    /**
     * Item atlas (TextureStitchEvent). A block item's own registerIcons only ever gets the block atlas.
     */
    @SideOnly(Side.CLIENT)
    public static void registerCrumbIcons(IIconRegister itemAtlas)
    {
        for(Object item : Item.itemRegistry)
        {
            if(item instanceof EdibleBlockItem && ((EdibleBlockItem) item).food != null)
            {
                EdibleBlockItem edible = (EdibleBlockItem) item;
                edible.crumbIcon = itemAtlas.registerIcon(Block.blockRegistry.getNameForObject(edible.field_150939_a));
            }
        }
    }

    public EdibleBlockItem(Block block)
    {
        super(block);
        this.food = block instanceof ModBlock ? ((ModBlock) block).getFood() : null;
    }

    /**
     * Only the eating crumbs ask for the icon by damage alone, everything else goes through the stack below.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage)
    {
        return crumbIcon != null ? crumbIcon : super.getIconFromDamage(damage);
    }

    /**
     * Inventory, hand, item frame and dropped item keep the block's icon from the block atlas.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack)
    {
        return super.getIconFromDamage(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass)
    {
        return super.getIconFromDamage(damage);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack)
    {
        return food != null ? EnumAction.eat : EnumAction.none;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack)
    {
        return food != null ? food.getEatDuration() : 0;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World level, EntityPlayer player)
    {
        if(food != null && player.canEat(false))
        {
            player.setItemInUse(stack, getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World level, EntityPlayer player)
    {
        if(food == null) return stack;

        --stack.stackSize;
        player.getFoodStats().addStats(food.getNutrition(), food.getSaturationModifier());
        level.playSoundAtEntity(player, "random.burp", 0.5F, level.rand.nextFloat() * 0.1F + 0.9F);
        food.applyEffects(level, player);
        return stack;
    }
}

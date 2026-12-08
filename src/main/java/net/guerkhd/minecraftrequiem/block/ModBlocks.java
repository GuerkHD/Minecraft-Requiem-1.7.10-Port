package net.guerkhd.minecraftrequiem.block;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.guerkhd.minecraftrequiem.effect.ModEffects;
import net.guerkhd.minecraftrequiem.item.ModCreativeModeTab;
import net.guerkhd.minecraftrequiem.item.ModItems;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MinecraftRequiem.MOD_ID);

    // Hardness and blast resistance like gold: blocks 3 / 6, ore 3 / 3, deepslate ore 4.5 / 3.
    public static final RegistryObject<Block> GUERK_BLOCK = registerBlock("guerk_block",
            () -> new Block(BlockBehaviour
                    .Properties.of(Material.METAL, MaterialColor.COLOR_MAGENTA)
                    .strength(3f, 6f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()), ModCreativeModeTab.MINECRAFTREQUIEM_TAB, Foods.GUERK_BLOCK);

    public static final RegistryObject<Block> GUERK_ORE = registerBlock("guerk_ore",
            () -> new DropExperienceBlock(BlockBehaviour
                    .Properties.of(Material.STONE)
                    .strength(3f)
                    .requiresCorrectToolForDrops(),
                    UniformInt.of(1, 3)), ModCreativeModeTab.MINECRAFTREQUIEM_TAB, Foods.GUERK_ORE);
    public static final RegistryObject<Block> DEEPSLATE_GUERK_ORE = registerBlock("deepslate_guerk_ore",
            () -> new DropExperienceBlock(BlockBehaviour
                    .Properties.of(Material.STONE, MaterialColor.DEEPSLATE)
                    .strength(4.5f, 3f)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops(),
                    UniformInt.of(1, 3)), ModCreativeModeTab.MINECRAFTREQUIEM_TAB, Foods.DEEPSLATE_GUERK_ORE);


    public static final RegistryObject<Block> EDIBLE_GOLD_BLOCK = registerBlock("edible_gold_block",
            () -> new Block(BlockBehaviour
                    .Properties.of(Material.METAL, MaterialColor.GOLD)
                    .strength(3f, 6f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()), ModCreativeModeTab.MINECRAFTREQUIEM_TAB, Foods.EDIBLE_GOLD_BLOCK);
    // Softer than obsidian, but just as blast resistant.
    public static final RegistryObject<Block> GOLD_INFUSED_OBSIDIAN = registerBlock("gold_infused_obsidian",
            () -> new Block(BlockBehaviour
                    .Properties.of(Material.STONE)
                    .strength(30f, 1200f)
                    .requiresCorrectToolForDrops()), ModCreativeModeTab.MINECRAFTREQUIEM_TAB, null);

    /** The block and its item; with food, the item can be eaten. */
    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block, CreativeModeTab tab,
            @Nullable FoodProperties food)
    {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        Item.Properties properties = new Item.Properties().tab(tab);
        if(food != null) properties.food(food);
        ModItems.ITEMS.register(name, () -> new BlockItem(toReturn.get(), properties));
        return toReturn;
    }

    public static class Foods
    {
        public static final FoodProperties GUERK_BLOCK = new FoodProperties.Builder()
                .nutrition(20)
                .saturationMod(1.8f)
                .effect(() -> new MobEffectInstance(ModEffects.CONSTIPATION.get(), 300, 0, false, false, true), 0.8f)
                .build();

        public static final FoodProperties GUERK_ORE = new FoodProperties.Builder()
                .nutrition(2)
                .saturationMod(0.6f)
                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), 1)
                .build();

        public static final FoodProperties DEEPSLATE_GUERK_ORE = new FoodProperties.Builder()
                .nutrition(2)
                .saturationMod(0.6f)
                .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), 1)
                .build();

        public static final FoodProperties EDIBLE_GOLD_BLOCK = new FoodProperties.Builder()
                .nutrition(20)
                .saturationMod(1.8f)
                .alwaysEat()
                .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 1200, 0), 1)
                .build();
    }

    public static void register(IEventBus eventBus)
    {
        BLOCKS.register(eventBus);
    }
}

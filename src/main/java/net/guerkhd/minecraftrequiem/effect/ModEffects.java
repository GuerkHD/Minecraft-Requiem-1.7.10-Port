package net.guerkhd.minecraftrequiem.effect;

import net.guerkhd.minecraftrequiem.MinecraftRequiem;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects
{
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MinecraftRequiem.MOD_ID);

    // The color tints an effect's particles. Only Green Day's mold shows them (green, like Green Day in the HUD);
    // the other effects are always given with their particles hidden.
    public static final RegistryObject<MobEffect> TIME_STOP = MOB_EFFECTS.register("time_stop",
            () -> new TimeStopEffect(MobEffectCategory.HARMFUL, 0));
    public static final RegistryObject<MobEffect> BOMB = MOB_EFFECTS.register("bomb",
            () -> new BombEffect(MobEffectCategory.HARMFUL, 0));
    public static final RegistryObject<MobEffect> GREEN_DAY = MOB_EFFECTS.register("green_day",
            () -> new GreenDayEffect(MobEffectCategory.HARMFUL, 0x00AA00));
    // Movement speed 0 (the attribute can't go lower). Not for players: their field of view follows their speed, and it
    // doesn't stop them from jumping away or swimming. Their client ignores the movement keys instead (ClientEvents).
    public static final RegistryObject<MobEffect> THREE_FREEZE = MOB_EFFECTS.register("three_freeze",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0)
            {
                @Override
                public void addAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier)
                {
                    if(!(entity instanceof Player)) super.addAttributeModifiers(entity, attributes, amplifier);
                }
            }.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                    "0aaf8260-e21a-4dd4-b6c2-046f429978bb", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<MobEffect> EPITAPH = MOB_EFFECTS.register("epitaph",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0) { });
    // Harmful: it used to be registered as beneficial, which matters for mods that cure bad effects.
    public static final RegistryObject<MobEffect> CONSTIPATION = MOB_EFFECTS.register("constipation",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0) { });

    public static void register(IEventBus eventBus)
    {
        MOB_EFFECTS.register(eventBus);
    }
}

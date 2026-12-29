package br.tonymansao;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(TonyMod.ID)
public class TonyMod {
    public static final String ID = "tonymansao";

    public static final DeferredRegister<EntityType<?>> ENTIDADES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);

    public static final RegistryObject<EntityType<TonyEntity>> TONY =
            ENTIDADES.register("tony", () ->
                    EntityType.Builder.<TonyEntity>of(
                            TonyEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(10)
                            .updateInterval(2)
                            .build("tony"));

    public TonyMod() {
        IEventBus bus =
                FMLJavaModLoadingContext.get().getModEventBus();

        ENTIDADES.register(bus);
        bus.addListener(this::registrarAtributos);
    }

    private void registrarAtributos(EntityAttributeCreationEvent event) {
        event.put(TONY.get(), TonyEntity.atributos().build());
    }
}

package com.george.progreso;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;

/** Armadura Abisal (piedra negra y redstone). Proteccion igual a la netherita. */
public final class Armadura {
    public static Item CASCO, PECHERA, PANTALON, BOTAS;

    public static void registrar() {
        EnumMap<ArmorItem.Type, Integer> defensa = new EnumMap<>(ArmorItem.Type.class);
        defensa.put(ArmorItem.Type.HELMET, 3);
        defensa.put(ArmorItem.Type.CHESTPLATE, 8);
        defensa.put(ArmorItem.Type.LEGGINGS, 6);
        defensa.put(ArmorItem.Type.BOOTS, 3);
        defensa.put(ArmorItem.Type.BODY, 11);

        Holder<ArmorMaterial> material = Registry.registerForHolder(
                BuiltInRegistries.ARMOR_MATERIAL,
                ResourceLocation.fromNamespaceAndPath("progreso", "abisal"),
                new ArmorMaterial(defensa, 15, SoundEvents.ARMOR_EQUIP_NETHERITE,
                        () -> Ingredient.of(Items.REDSTONE_BLOCK), List.of(), 3.0f, 0.1f));

        CASCO = pieza("abisal_casco", material, ArmorItem.Type.HELMET);
        PECHERA = pieza("abisal_pechera", material, ArmorItem.Type.CHESTPLATE);
        PANTALON = pieza("abisal_pantalon", material, ArmorItem.Type.LEGGINGS);
        BOTAS = pieza("abisal_botas", material, ArmorItem.Type.BOOTS);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> {
            e.accept(CASCO);
            e.accept(PECHERA);
            e.accept(PANTALON);
            e.accept(BOTAS);
        });
    }

    private static Item pieza(String id, Holder<ArmorMaterial> material, ArmorItem.Type tipo) {
        return Registry.register(BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath("progreso", id),
                new ArmorItem(material, tipo,
                        new Item.Properties().durability(tipo.getDurability(37)).fireResistant()));
    }

    private Armadura() {}
}

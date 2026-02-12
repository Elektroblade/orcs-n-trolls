package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;

public class MurynstilArmorItem extends ArmorItem {
    public MurynstilArmorItem(ArmorMaterial material, Type type, Item.Settings settings) {
        super(material, type, settings);
    }

    @Override
    public int getEnchantability() {
        return 18;
    }
}

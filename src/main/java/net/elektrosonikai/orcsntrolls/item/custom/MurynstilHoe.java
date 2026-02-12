package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.HoeItem;
import net.minecraft.item.ToolMaterial;

public class MurynstilHoe extends HoeItem implements MurynstilToolItem {
    public MurynstilHoe(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }
}

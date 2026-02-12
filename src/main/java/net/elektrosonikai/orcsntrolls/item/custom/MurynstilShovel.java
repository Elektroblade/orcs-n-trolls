package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.ShovelItem;
import net.minecraft.item.ToolMaterial;

public class MurynstilShovel extends ShovelItem implements MurynstilToolItem {
    public MurynstilShovel(ToolMaterial material, float attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }
}

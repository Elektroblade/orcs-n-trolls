package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.AxeItem;
import net.minecraft.item.ToolMaterial;

public class MurynstilAxe extends AxeItem implements MurynstilToolItem {
    public MurynstilAxe(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }
}

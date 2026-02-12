package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterial;

public class MurynstilPickaxe extends PickaxeItem implements MurynstilToolItem {
    public MurynstilPickaxe(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }
}

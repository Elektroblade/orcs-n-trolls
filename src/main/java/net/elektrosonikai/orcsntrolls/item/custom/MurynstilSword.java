package net.elektrosonikai.orcsntrolls.item.custom;

import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;

public class MurynstilSword extends SwordItem implements MurynstilToolItem {
    public MurynstilSword(ToolMaterial material, int attackDamage, float attackSpeed, Settings settings) {
        super(material, attackDamage, attackSpeed, settings);
    }
}

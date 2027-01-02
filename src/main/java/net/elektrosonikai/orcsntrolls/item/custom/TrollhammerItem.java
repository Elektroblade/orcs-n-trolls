package net.elektrosonikai.orcsntrolls.item.custom;

import net.elektrosonikai.orcsntrolls.util.ModTags;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ToolMaterial;

/**
 * A pickaxe, axe, shovel and hoe in one, made for a cave troll's item slot. What it does there is in
 * {@link net.elektrosonikai.orcsntrolls.entity.dig.TrollDigging}.
 */
public class TrollhammerItem extends MiningToolItem {
    private final float trollDamage;

    /**
     * @param trollDamage what every hit deals when a troll attacks with it
     * @param attackDamage, attackSpeed in a player's hand, as for any other tool
     */
    public TrollhammerItem(ToolMaterial material, float trollDamage, float attackDamage, float attackSpeed, Settings settings) {
        super(attackDamage, attackSpeed, material, ModTags.Blocks.TROLLHAMMER_MINEABLE, settings);
        this.trollDamage = trollDamage;
    }

    public float getTrollDamage() {
        return this.trollDamage;
    }
}

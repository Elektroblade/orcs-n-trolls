package net.elektrosonikai.orcsntrolls.item.custom;

import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;

public class MurynstilToolMaterial implements ToolMaterial {

    @Override
    public int getDurability() {
        return 2560;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return 10.0F;
    }

    @Override
    public float getAttackDamage() {
        return 5.0F;
    }

    @Override
    public int getMiningLevel() {
        return 5;
    }

    @Override
    public int getEnchantability() {
        return 18;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.ofItems(ModItems.MURYNSTIL_INGOT);
    }
}

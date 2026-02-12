package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.CrossbowItem;

public class MurynstilCrossbowItem extends CrossbowItem implements MurynstilToolItem {
    public MurynstilCrossbowItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getEnchantability() {
        return 18;
    }
}

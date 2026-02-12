package net.elektrosonikai.orcsntrolls.item.custom;

import net.minecraft.item.BowItem;

public class MurynstilBowItem extends BowItem implements MurynstilToolItem {
    public MurynstilBowItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getEnchantability() {
        return 18;
    }
}

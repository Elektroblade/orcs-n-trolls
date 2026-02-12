package net.elektrosonikai.orcsntrolls.item.custom;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.TridentItem;

public class MurynstilTridentItem extends TridentItem {

    private final Multimap<EntityAttribute, EntityAttributeModifier> murynstilAttributes;

    public MurynstilTridentItem(Settings settings) {
        super(settings);

        ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier> builder =
                ImmutableMultimap.builder();

        // Vanilla trident base values
        builder.put(
                EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(
                        ATTACK_DAMAGE_MODIFIER_ID,
                        "Murynstil trident damage",
                        9.0, // 8 (vanilla) + 1
                        EntityAttributeModifier.Operation.ADDITION
                )
        );

        builder.put(
                EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(
                        ATTACK_SPEED_MODIFIER_ID,
                        "Murynstil trident speed",
                        -2.9,
                        EntityAttributeModifier.Operation.ADDITION
                )
        );

        this.murynstilAttributes = builder.build();
    }

    @Override
    public Multimap<EntityAttribute, EntityAttributeModifier> getAttributeModifiers(
            net.minecraft.entity.EquipmentSlot slot
    ) {
        if (slot == net.minecraft.entity.EquipmentSlot.MAINHAND) {
            return this.murynstilAttributes;
        }
        return super.getAttributeModifiers(slot);
    }
}

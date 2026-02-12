package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.custom.UrukIsen1Entity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class UrukIsen1Renderer extends MobEntityRenderer<UrukIsen1Entity, UrukIsen1Model<UrukIsen1Entity>> {
    private static final Identifier TEXTURE = new Identifier(OrcsNTrolls.MOD_ID, "textures/entity/uruk_isen_1.png");

    public UrukIsen1Renderer(EntityRendererFactory.Context context) {
        super(context, new UrukIsen1Model<>(context.getPart(ModModelLayers.URUK_ISEN_1)), 0.7f);
    }

    @Override
    public Identifier getTexture(UrukIsen1Entity entity) {
        return TEXTURE;
    }
}

package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class CaveTroll1Renderer extends MobEntityRenderer<CaveTroll1Entity, CaveTroll1Model<CaveTroll1Entity>> {
    private static final Identifier TEXTURE = new Identifier(OrcsNTrolls.MOD_ID, "textures/entity/cave_troll_1.png");

    public CaveTroll1Renderer(EntityRendererFactory.Context context) {
        super(context, new CaveTroll1Model<>(context.getPart(ModModelLayers.CAVE_TROLL_1)), 2.5f);
        this.addFeature(new TrollToolFeature(this, context.getItemRenderer()));
    }

    @Override
    public Identifier getTexture(CaveTroll1Entity entity) {
        return TEXTURE;
    }
}

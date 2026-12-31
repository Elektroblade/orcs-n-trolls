package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.elektrosonikai.orcsntrolls.entity.custom.GorthirEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class GorthirRenderer extends MobEntityRenderer<GorthirEntity, GorthirModel<GorthirEntity>> {
    private static final Identifier TEXTURE = new Identifier(OrcsNTrolls.MOD_ID, "textures/entity/chief_lieutenant_gorthir.png");

    public GorthirRenderer(EntityRendererFactory.Context context) {
        super(context, new GorthirModel<>(context.getPart(ModModelLayers.GORTHIR)), 1.2f);
        this.addFeature(new GorthirSpark1Feature(this));
    }

    @Override
    public Identifier getTexture(GorthirEntity entity) {
        return TEXTURE;
    }
}

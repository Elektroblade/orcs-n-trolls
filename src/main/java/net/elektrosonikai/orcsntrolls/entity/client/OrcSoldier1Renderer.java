package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.custom.OrcSoldier1Entity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class OrcSoldier1Renderer extends MobEntityRenderer<OrcSoldier1Entity, OrcSoldier1Model<OrcSoldier1Entity>> {
    private static final Identifier TEXTURE = new Identifier(OrcsNTrolls.MOD_ID, "textures/entity/orc_soldier_1.png");

    public OrcSoldier1Renderer(EntityRendererFactory.Context context) {
        super(context, new OrcSoldier1Model<>(context.getPart(ModModelLayers.ORC_SOLDIER_1)), 0.7f);
    }

    @Override
    public Identifier getTexture(OrcSoldier1Entity entity) {
        return TEXTURE;
    }
}

package net.elektrosonikai.orcsntrolls.entity.client;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class ModModelLayers {
    public static final EntityModelLayer PORCUPINE =
            new EntityModelLayer(new Identifier(OrcsNTrolls.MOD_ID, "porcupine"), "main");
    public static final EntityModelLayer ORC_SOLDIER_1 =
            new EntityModelLayer(new Identifier(OrcsNTrolls.MOD_ID, "orc_soldier_1"), "main");
    public static final EntityModelLayer URUK_ISEN_1 =
            new EntityModelLayer(new Identifier(OrcsNTrolls.MOD_ID, "uruk_isen_1"), "main");
    public static final EntityModelLayer CAVE_TROLL_1 =
            new EntityModelLayer(new Identifier(OrcsNTrolls.MOD_ID, "cave_troll_1"), "main");
    public static final EntityModelLayer GORTHIR =
            new EntityModelLayer(new Identifier(OrcsNTrolls.MOD_ID, "chief_lieutenant_gorthir"), "main");
}

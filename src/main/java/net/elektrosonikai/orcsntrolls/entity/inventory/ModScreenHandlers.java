package net.elektrosonikai.orcsntrolls.entity.inventory;

import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.inventory.CaveTroll1ScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreenHandlers {

    public static final ScreenHandlerType<CaveTroll1ScreenHandler> CAVE_TROLL_1 =
            new ExtendedScreenHandlerType<>(CaveTroll1ScreenHandler::new);

    public static void register() {
        Registry.register(
                Registries.SCREEN_HANDLER,
                new Identifier(OrcsNTrolls.MOD_ID, "cave_troll_1"),
                CAVE_TROLL_1
        );
    }
}
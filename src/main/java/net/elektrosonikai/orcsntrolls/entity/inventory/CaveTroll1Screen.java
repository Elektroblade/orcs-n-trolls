package net.elektrosonikai.orcsntrolls.entity.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import net.elektrosonikai.orcsntrolls.OrcsNTrolls;
import net.elektrosonikai.orcsntrolls.entity.custom.CaveTroll1Entity;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;

public class CaveTroll1Screen extends HandledScreen<CaveTroll1ScreenHandler> {

    private static final Identifier BACKGROUND = new Identifier(OrcsNTrolls.MOD_ID, "textures/gui/cave_troll_inventory_gui_1.png");

    public CaveTroll1Screen(CaveTroll1ScreenHandler handler, PlayerInventory inv, Text title) {
        super(handler, inv, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
    }

    @Override
    protected void init() {
        super.init();

        this.addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Troll Storage"),
                        button -> {
                            if (this.handler instanceof CaveTroll1ScreenHandler) {
                                sendOpenTrollStoragePacket();
                            }
                        }
                ).dimensions(
                        this.x + 120,
                        this.y + 6,
                        80,
                        20
                ).build()
        );
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;

        // Draw the GUI background
        context.drawTexture(BACKGROUND, x, y, 0, 0, backgroundWidth, backgroundHeight,
                backgroundWidth, backgroundHeight);

        // Draw the troll preview
        drawEntityPreview(context.getMatrices(), x + 79, y + 60, 30f,
                x + 51 - mouseX, y + 75 - mouseY, handler.getTroll());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Draw plain dark background behind the GUI
        context.fillGradient(0, 0, this.width, this.height, 0xFF000000, 0xFF000000);

        // Draw the GUI texture
        super.render(context, mouseX, mouseY, delta);

        // Draw tooltips
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }

    public static void drawEntityPreview(MatrixStack matrices, int x, int y, float scale, float mouseX, float mouseY, CaveTroll1Entity troll) {
        MinecraftClient client = MinecraftClient.getInstance();
        EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();

        // Create a temporary "fake" troll for rendering
        CaveTroll1Entity previewTroll = troll;

        float prevYaw = troll.getYaw();
        float prevBodyYaw = troll.bodyYaw;
        float prevPitch = troll.getPitch();
        float prevHeadYaw = troll.headYaw;
        float prevPrevHeadYaw = troll.prevHeadYaw;
        float prevScale = scale;

        previewTroll.setYaw(30F + prevYaw);        // face the screen
        previewTroll.bodyYaw = 45F + prevBodyYaw;
        previewTroll.headYaw = 0F + prevHeadYaw;
        previewTroll.prevHeadYaw = 0.0F + prevPrevHeadYaw;

        previewTroll.setPitch(45F + prevPitch);

        // Calculate rotation from mouse
        float rotY = (float) Math.atan(mouseX / 40.0F) * 20.0F;
        float rotX = (float) Math.atan(mouseY / 40.0F) * 20.0F;

        matrices.push();
        matrices.translate(x + 12, y - 45, 1050.0D);
        matrices.scale(0.34f*scale, 0.34f*scale, 0.34f*scale);

        matrices.multiply(new Quaternionf().rotationYXZ(
                (float) Math.toRadians(-rotY),
                (float) Math.toRadians(rotX),
                0f
        ));

        dispatcher.render(previewTroll, 0, 0, 0, 0F, 1F, matrices, client.getBufferBuilders().getEntityVertexConsumers(), 15728880);

        previewTroll.setYaw(prevYaw);
        previewTroll.bodyYaw = prevBodyYaw;
        previewTroll.setPitch(prevPitch);
        previewTroll.headYaw = prevHeadYaw;
        previewTroll.prevHeadYaw = prevPrevHeadYaw;

        matrices.pop();
    }

    public void sendOpenTrollStoragePacket()
    {
        ClientPlayNetworking.send(
                OrcsNTrolls.OPEN_TROLL_TOOL_STORAGE_PACKET,
                PacketByteBufs.empty()
        );
    }
}
package socketed.client.gui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import socketed.SocketedCommon;
import socketed.api.common.socketable.ISocketable;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.socket.GenericSocket;
import socketed.api.socket.gem.GemType;
import socketed.api.util.SocketedUtil;
import socketed.common.container.ContainerSocketing;
import socketed.common.container.SocketingLogic;

public class GuiSocketing extends AbstractContainerScreen<ContainerSocketing> {
    
    private static final ResourceLocation SOCKETING_GUI_TEXTURE = new ResourceLocation(SocketedCommon.MODID, "textures/gui/container/socketing.png");
    private static final ResourceLocation ICON_LOCKED_TEXTURE = new ResourceLocation(SocketedCommon.MODID, "textures/gui/container/icon_locked.png");
    private static final ResourceLocation ICON_DISABLED_TEXTURE = new ResourceLocation(SocketedCommon.MODID, "textures/gui/container/icon_disabled.png");
    private static final ResourceLocation SLOT_INVALID_TEXTURE = new ResourceLocation(SocketedCommon.MODID, "textures/gui/container/slot_invalid.png");
    
    //Same height as double chest
    private static final int GUI_HEIGHT = 222;
    private static final int FILLED_SOCKET_FRAME_TIME = 2;

    public GuiSocketing(ContainerSocketing menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageHeight = GUI_HEIGHT;
        this.inventoryLabelY = this.imageHeight - 94;
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if(!this.menu.getCarried().isEmpty() || this.hoveredSlot == null) return;
        Slot slot = this.hoveredSlot;
        if(slot.hasItem()) {
            super.renderTooltip(graphics, mouseX, mouseY);
        }
        else if(slot instanceof ContainerSocketing.SlotGem) {
            ItemStack socketable = this.menu.getSlot(0).getItem();
            if(socketable.isEmpty()) return;
            ISocketable itemSockets = SocketableHandler.get(socketable);
            if(itemSockets == null || itemSockets.getSocketCount() <= 0) return;
            GenericSocket socket = itemSockets.getSocketAt(slot.getContainerSlot() - 1);
            if(socket == null) return;
            graphics.renderTooltip(this.font, Component.literal("  ").append(socket.getSocketTooltip().copy().withStyle(ChatFormatting.BOLD)), mouseX, mouseY);
        }
    }
    
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xE0E0E0, true);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xE0E0E0, true);

        ItemStack socketable = this.menu.getSlot(0).getItem();
        if(!socketable.isEmpty()) {
            ISocketable itemSockets = SocketableHandler.get(socketable);
            if(itemSockets != null && itemSockets.getSocketCount() == 0) {
                Component noSockets = Component.translatable("socketed.socketinggui.nosockets");
                graphics.drawString(this.font, noSockets, SocketingLogic.CENTER_X + 8 - this.font.width(noSockets) / 2, SocketingLogic.CENTER_Y - 11, 0xAA0000, false);
            }
        }
    }

    private double getTime(float partialTicks) {
        return this.minecraft == null || this.minecraft.level == null ? 0 : this.minecraft.level.getGameTime() + partialTicks;
    }

    private void drawSocketCircuit(GuiGraphics graphics, int socketCount, float partialTicks) {
        int xCenter = this.leftPos + SocketingLogic.CENTER_X + 8;
        int yCenter = this.topPos + SocketingLogic.CENTER_Y + 8;
        Matrix4f matrix = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        SocketCircuit.generate(socketCount, this.getTime(partialTicks), (xOffset, yOffset, red, green, blue) -> {
            float xPos = xCenter + xOffset;
            float yPos = yCenter + yOffset;
            buffer.vertex(matrix, xPos, yPos + 1, 0).color(red, green, blue, 255).endVertex();
            buffer.vertex(matrix, xPos + 1, yPos + 1, 0).color(red, green, blue, 255).endVertex();
            buffer.vertex(matrix, xPos + 1, yPos, 0).color(red, green, blue, 255).endVertex();
            buffer.vertex(matrix, xPos, yPos, 0).color(red, green, blue, 255).endVertex();
        });
        graphics.flush();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        graphics.blit(SOCKETING_GUI_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        ItemStack socketable = this.menu.getSlot(0).getItem();
        ISocketable itemSockets = socketable.isEmpty() ? null : SocketableHandler.get(socketable);
        int socketCount = itemSockets == null ? 0 : itemSockets.getSocketCount();
        double angleIncr = 2.0D * Math.PI / Math.max(1, socketCount);
        
        //outer circle always renders
        this.drawSocketCircuit(graphics, socketCount, partialTicks);
        
        if(socketCount <= 0) return;
        int xCent = SocketingLogic.CENTER_X - 1;
        int yCent = SocketingLogic.CENTER_Y - 1;
        
        ItemStack cursorStack = this.menu.getCarried();
        GemType gemType = SocketedUtil.getGemTypeFromItemStack(cursorStack);
        int frame = (int)(this.getTime(0) / FILLED_SOCKET_FRAME_TIME % 16);
        for(int socketIndex = 0; socketIndex < socketCount; socketIndex++) {
            GenericSocket socket = itemSockets.getSocketAt(socketIndex);
            if(socket == null) continue;
            int x = this.leftPos + xCent + (int)(SocketingLogic.RADIUS * Math.sin(socketIndex * angleIncr));
            int y = this.topPos + yCent - (int)(SocketingLogic.RADIUS * Math.cos(socketIndex * angleIncr));
            
            if(socket.isEmpty()) {
                graphics.blit(socket.getSocketTexture(), x - 7, y - 7, 0, 0, 32, 32, 32, 32);
            }
            else {
                graphics.blit(socket.getSocketTexture(), x - 7, y - 7, (frame % 4) * 32, (frame / 4) * 32, 32, 32, 128, 128);
            }
            
            boolean disabled = socket.isDisabled();
            boolean locked = socket.isLocked();
            
            if(locked || (!cursorStack.isEmpty() && !SocketingLogic.canAcceptGemType(socketable, socketIndex, gemType))) {
                graphics.blit(SLOT_INVALID_TEXTURE, x + 1, y + 1, 0, 0, 16, 16, 16, 16);
            }
            
            if(disabled && locked) {
                graphics.blit(ICON_DISABLED_TEXTURE, x - 1, y + 17 + 1, 3, 3, 10, 10, 16, 16);
                graphics.blit(ICON_LOCKED_TEXTURE, x + 9, y + 17, 3, 3, 10, 10, 16, 16);
            }
            else if(disabled) {
                graphics.blit(ICON_DISABLED_TEXTURE, x + 4, y + 17 + 1, 3, 3, 10, 10, 16, 16);
            }
            else if(locked) {
                graphics.blit(ICON_LOCKED_TEXTURE, x + 4, y + 17, 3, 3, 10, 10, 16, 16);
            }
        }
    }
}
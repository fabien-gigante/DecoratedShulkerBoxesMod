package com.fabien_gigante.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.fabien_gigante.DecoratedShulkerBoxesModClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ShulkerBoxMenu;

@Mixin(ShulkerBoxScreen.class)
public abstract class ShulkerBoxScreenMixin extends AbstractContainerScreen<ShulkerBoxMenu> {
    private static final Identifier DYED_TEXTURE = Identifier.fromNamespaceAndPath(DecoratedShulkerBoxesModClient.MOD_ID, "textures/gui/container/dyed_shulker_box.png");

    public ShulkerBoxScreenMixin(ShulkerBoxMenu handler, Inventory inventory, Component title) { super(handler, inventory, title); }

    @Inject(method="extractBackground", at=@At("TAIL"))
    protected void extractBackground(GuiGraphicsExtractor context, CallbackInfo ci) {
        int color = DecoratedShulkerBoxesModClient.getColor(this.menu);
        if (color != 0)
            context.blit(GuiPipeline.TEXTURED, DYED_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256, color);
    }

    // extractLabels is inherited from AbstractContainerScreen: override it here to draw the decorated labels
    @Override
    protected void extractLabels(GuiGraphicsExtractor context) {
        int color = DecoratedShulkerBoxesModClient.getColor(this.menu);
        if (color == 0) { super.extractLabels(context); return; }
        int titleColor = DecoratedShulkerBoxesModClient.isDarkColor(color) ? 0xffffffff : 0xff404040;
        context.text(this.font, this.title, this.titleLabelX, this.titleLabelY + 1, titleColor, false);
        context.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY + 1, 0xff404040, false);
    }
}

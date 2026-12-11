package com.simplescrolltooltips.mixin;

import com.simplescrolltooltips.SimpleScrollToolTipsClient;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Container-specific slot tracking only: which item slot the player hovers,
 * so the scroll auto-resets when moving between slots. Scroll/key input and
 * the position offset are handled universally in MixinMouseHandler,
 * MixinScreen and MixinGuiGraphicsExtractor.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class MixinAbstractContainerScreen<T extends AbstractContainerMenu> extends Screen {

    //? if >=26.4 {
    /*@Shadow
    protected abstract net.minecraft.client.gui.components.inventory.SlotWidget getHoveredSlot();*/
    //?} else {
    @Shadow
    protected Slot hoveredSlot;
    //?}

    @Unique
    private Slot simplescrolltooltips_previousSlot;

    //? if >=26.4 {
    /*@Inject(method = "extractRenderState", at = @At("HEAD"))*/
    //?} else {
    @Inject(method = "extractTooltip", at = @At("HEAD"))
    //?}
    private void onExtractTooltip(CallbackInfo ci) {
        SimpleScrollToolTipsClient main = SimpleScrollToolTipsClient.getInstance();
        if (main == null) return;

        //? if >=26.4 {
        /*var widget = getHoveredSlot();
        Slot currentSlot = widget == null ? null : widget.slot();*/
        //?} else {
        Slot currentSlot = this.hoveredSlot;
        //?}
        if (currentSlot != this.simplescrolltooltips_previousSlot) {
            this.simplescrolltooltips_previousSlot = currentSlot;
            main.onSlotHover(currentSlot);
        }
    }

    @SuppressWarnings("unused")
    protected MixinAbstractContainerScreen() {
        super(null);
    }
}

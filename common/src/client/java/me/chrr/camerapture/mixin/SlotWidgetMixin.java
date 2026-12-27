package me.chrr.camerapture.mixin;

import me.chrr.camerapture.gui.SizedSlot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void applySizedSlot(CallbackInfo ci) {
        SlotWidget self = (SlotWidget) (Object) this;
        if (self.slot() instanceof SizedSlot sizedSlot) {
            ((AbstractWidget) (Object) self).setSize(sizedSlot.getWidth(), sizedSlot.getHeight());
        }
    }
}
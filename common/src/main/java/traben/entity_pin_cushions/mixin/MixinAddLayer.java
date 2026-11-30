package traben.entity_pin_cushions.mixin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import traben.entity_pin_cushions.PinCushionLayer;
import traben.entity_pin_cushions.PinCushionRenderState;

@Mixin(value = LivingEntityRenderer.class, priority = 2000)
public abstract class MixinAddLayer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {

    @Shadow protected M model;

    @Shadow protected abstract boolean addLayer(final RenderLayer<S, M> layer);

    @Inject(method = "<init>", at = @At(value = "TAIL"))
    private void entityPinCushions$addLayers(final EntityRendererProvider.Context context, final EntityModel<?> model, final float shadowRadius, final CallbackInfo ci) {
        // players already render stuck arrows & stingers in vanilla
        if (!(this.model instanceof PlayerModel)) {
            try {
                @SuppressWarnings("unchecked")
                LivingEntityRenderer<?, S, M> self = (LivingEntityRenderer<?, S, M>) (Object) this;
                addLayer(new PinCushionLayer.ArrowLayer<>(context, self));
                addLayer(new PinCushionLayer.BeeStingerLayer<>(context, self));
            } catch (Exception e) {
                System.out.println("Failed to add custom stuck arrows layer to " + this.getClass().getName());
            }
        }
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At(value = "TAIL"))
    private void entityPinCushions$extractCounts(final T entity, final S state, final float partialTicks, final CallbackInfo ci) {
        ((PinCushionRenderState) state).entityPinCushions$set(entity.getId(), entity.getArrowCount(), entity.getStingerCount());
    }
}

package traben.entity_pin_cushions.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import traben.entity_pin_cushions.PinCushionRenderState;

@Mixin(LivingEntityRenderState.class)
public class MixinLivingEntityRenderState implements PinCushionRenderState {

    @Unique private int entityPinCushions$id = 0;
    @Unique private int entityPinCushions$arrowCount = 0;
    @Unique private int entityPinCushions$stingerCount = 0;

    @Override
    public int entityPinCushions$getId() {
        return entityPinCushions$id;
    }

    @Override
    public int entityPinCushions$getArrowCount() {
        return entityPinCushions$arrowCount;
    }

    @Override
    public int entityPinCushions$getStingerCount() {
        return entityPinCushions$stingerCount;
    }

    @Override
    public void entityPinCushions$set(final int id, final int arrowCount, final int stingerCount) {
        this.entityPinCushions$id = id;
        this.entityPinCushions$arrowCount = arrowCount;
        this.entityPinCushions$stingerCount = stingerCount;
    }
}

package traben.entity_pin_cushions;

/**
 * Duck interface applied to {@link net.minecraft.client.renderer.entity.state.LivingEntityRenderState}
 * so the stuck arrow / stinger counts are captured during render state extraction and are
 * still available when the layer is submitted later.
 */
public interface PinCushionRenderState {
    int entityPinCushions$getId();

    int entityPinCushions$getArrowCount();

    int entityPinCushions$getStingerCount();

    void entityPinCushions$set(int id, int arrowCount, int stingerCount);
}

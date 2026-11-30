package traben.entity_pin_cushions;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.animal.bee.BeeStingerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.StuckInBodyLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import org.jetbrains.annotations.Nullable;
import traben.entity_pin_cushions.mixin.ModelPartAccessor;

import java.util.*;

public abstract class PinCushionLayer<T extends LivingEntityRenderState, M extends EntityModel<? super T>, MS> extends RenderLayer<T, M> {

    protected StuckInBodyLayer.PlacementStyle placementStyle;
    private final Model<MS> model;
    private final MS modelState;
    private final Identifier texture;

    public PinCushionLayer(final RenderLayerParent<T, M> renderer, final Model<MS> model, final MS modelState, final Identifier texture, final StuckInBodyLayer.PlacementStyle placementStyle) {
        super(renderer);
        this.model = model;
        this.modelState = modelState;
        this.texture = texture;
        this.placementStyle = placementStyle;
    }

    protected abstract int numStuck(PinCushionRenderState state);

    private static Map<String, ModelPart> children(ModelPart part) {
        return ((ModelPartAccessor) (Object) part).entityPinCushions$getChildren();
    }

    private static List<ModelPart.Cube> cubes(ModelPart part) {
        return ((ModelPartAccessor) (Object) part).entityPinCushions$getCubes();
    }

    private void submitStuckItem(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, float x, float y, float z, int outlineColor) {
        float f = Mth.sqrt(x * x + z * z);
        float g = (float)(Math.atan2(x, z) * (double)(180F / (float)Math.PI));
        float h = (float)(Math.atan2(y, f) * (double)(180F / (float)Math.PI));
        poseStack.rotateDegrees(Axis.YP, g - 90.0F);
        poseStack.rotateDegrees(Axis.ZP, h);
        submitNodeCollector.submitModel(this.model, this.modelState, poseStack, this.texture, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
    }

    @Override
    public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords, final T renderState, final float yRot, final float xRot) {
        PinCushionRenderState pinState = (PinCushionRenderState) renderState;
        int i = this.numStuck(pinState);
        if (i > 0) {
            RandomSource randomSource = RandomSource.create(pinState.entityPinCushions$getId());
            for (int j = 0; j < i; ++j) {
                Random partRand = new Random(j);
                poseStack.pushPose();
                M model = getParentModel();

                Pair<ModelPart,Runnable> modelPart = bestFromListMutable(new ArrayList<>(List.of(model.root())), partRand, poseStack, true);

                if (modelPart == null) {
                    poseStack.popPose();
                    return;
                }

                modelPart.getSecond().run();//transforms

                float f = randomSource.nextFloat();
                float g = randomSource.nextFloat();
                float h = randomSource.nextFloat();

                if (this.placementStyle == StuckInBodyLayer.PlacementStyle.ON_SURFACE) {
                    int n = randomSource.nextInt(3);
                    switch (n) {
                        case 0 -> f = snapToFace(f);
                        case 1 -> g = snapToFace(g);
                        default -> h = snapToFace(h);
                    }
                }

                if (!cubes(modelPart.getFirst()).isEmpty()) {
                    ModelPart.Cube cube = modelPart.getFirst().getRandomCube(randomSource);
                    float k = Mth.lerp(f, cube.minX, cube.maxX) / 16.0F;
                    float l = Mth.lerp(g, cube.minY, cube.maxY) / 16.0F;
                    float m = Mth.lerp(h, cube.minZ, cube.maxZ) / 16.0F;
                    poseStack.translate(k, l, m);
                }

                f = -1.0F * (f * 2.0F - 1.0F);
                g = -1.0F * (g * 2.0F - 1.0F);
                h = -1.0F * (h * 2.0F - 1.0F);
                this.submitStuckItem(poseStack, submitNodeCollector, lightCoords, f, g, h, renderState.outlineColor);
                poseStack.popPose();
            }

        }
    }

    private static float snapToFace(float value) {
        return value > 0.5F ? 1.0F : 0.5F;
    }

    @Nullable
    private Pair<ModelPart,Runnable> bestFromListMutable(List<ModelPart> partsMutable, Random randomSource, PoseStack poseStack, boolean firstIteration) {
        Collections.shuffle(partsMutable, randomSource);
        //try children instead
        for (ModelPart modelPart : partsMutable) {
            if (modelPart.visible) {
                if (!cubes(modelPart).isEmpty() && !modelPart.skipDraw) {
                    return Pair.of(modelPart, () -> modelPart.translateAndRotate(poseStack));
                }
                var children = children(modelPart);
                if (children.isEmpty()) continue;

                var child = bestFromListMutable(new ArrayList<>(children.values()), randomSource, poseStack, false);
                if (child != null){
                    var runnable = child.getSecond();
                    return Pair.of(child.getFirst(), () -> {
                        modelPart.translateAndRotate(poseStack);
                        runnable.run();
                    });
                }
            }
        }
        if (firstIteration && !partsMutable.isEmpty()) {
            var part = partsMutable.getFirst();
            return Pair.of(part, () -> part.translateAndRotate(poseStack));
        }
        return null;
    }

    public static class ArrowLayer<T extends LivingEntityRenderState, M extends EntityModel<? super T>> extends PinCushionLayer<T, M, ArrowRenderState> {

        public ArrowLayer(EntityRendererProvider.Context context, LivingEntityRenderer<?, T, M> renderer) {
            super(renderer,
                    new ArrowModel(context.bakeLayer(ModelLayers.ARROW)),
                    new ArrowRenderState(),
                    TippableArrowRenderer.NORMAL_ARROW_LOCATION,
                    StuckInBodyLayer.PlacementStyle.IN_CUBE);
        }

        protected int numStuck(PinCushionRenderState state) {
            return state.entityPinCushions$getArrowCount();
        }
    }

    public static class BeeStingerLayer<T extends LivingEntityRenderState, M extends EntityModel<? super T>> extends PinCushionLayer<T, M, Unit> {
        private static final Identifier BEE_STINGER_LOCATION = Identifier.withDefaultNamespace("textures/entity/bee/bee_stinger.png");

        public BeeStingerLayer(EntityRendererProvider.Context context, LivingEntityRenderer<?, T, M> renderer) {
            super(renderer,
                    new BeeStingerModel(context.bakeLayer(ModelLayers.BEE_STINGER)),
                    Unit.INSTANCE,
                    BEE_STINGER_LOCATION,
                    StuckInBodyLayer.PlacementStyle.ON_SURFACE);
        }

        protected int numStuck(PinCushionRenderState state) {
            return state.entityPinCushions$getStingerCount();
        }
    }
}

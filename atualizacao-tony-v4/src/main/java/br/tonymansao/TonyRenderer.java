package br.tonymansao;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class TonyRenderer extends MobRenderer<TonyEntity, EntityModel<TonyEntity>> {
    private final EntityModel<TonyEntity> humano;
    private final EntityModel<TonyEntity> monstro;

    private static ResourceLocation textura(String nome) {
        return new ResourceLocation(TonyMod.ID, "textures/entity/" + nome + ".png");
    }

    public TonyRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new TonyModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        humano = model;
        monstro = new MonstroModel(ctx.bakeLayer(MonstroModel.CAMADA));
        addLayer(new EyesLayer<TonyEntity, EntityModel<TonyEntity>>(this) {
            @Override public RenderType renderType() { return RenderType.eyes(textura("olhos")); }
            @Override public void render(PoseStack ps, MultiBufferSource buf, int luz, TonyEntity e, float a, float b, float c, float d, float f, float g) {
                if (e.fase() == 2) super.render(ps, buf, luz, e, a, b, c, d, f, g);
            }
        });
    }

    @Override public void render(TonyEntity e, float giro, float parcial, PoseStack ps, MultiBufferSource buf, int luz) {
        model = e.fase() == 2 ? monstro : humano;
        super.render(e, giro, parcial, ps, buf, luz);
    }

    @Override public ResourceLocation getTextureLocation(TonyEntity e) {
        return textura(e.fase() == 2 ? "monstro" : "tony");
    }

    @Override protected void scale(TonyEntity e, PoseStack ps, float parcial) {
        float s = e.fase() == 2 ? 1.1F : 1F;
        ps.scale(s, s, s);
    }
}

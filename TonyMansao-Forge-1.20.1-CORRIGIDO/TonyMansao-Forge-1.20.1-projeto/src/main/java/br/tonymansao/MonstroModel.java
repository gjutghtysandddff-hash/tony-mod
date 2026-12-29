package br.tonymansao;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class MonstroModel extends HierarchicalModel<TonyEntity> {
    public static final ModelLayerLocation CAMADA = new ModelLayerLocation(new ResourceLocation(TonyMod.ID, "monstro"), "main");
    private final ModelPart raiz, cabeca, mandibula, bracoD, bracoE, pernaD, pernaE;

    public MonstroModel(ModelPart raiz) {
        this.raiz = raiz;
        cabeca = raiz.getChild("cabeca");
        mandibula = cabeca.getChild("mandibula");
        bracoD = raiz.getChild("braco_d");
        bracoE = raiz.getChild("braco_e");
        pernaD = raiz.getChild("perna_d");
        pernaE = raiz.getChild("perna_e");
    }

    public static LayerDefinition criar() {
        MeshDefinition malha = new MeshDefinition();
        PartDefinition r = malha.getRoot();
        r.addOrReplaceChild("corpo", CubeListBuilder.create().texOffs(0, 0).addBox(-10, -18, -5, 20, 18, 10), PartPose.offset(0, 12, 0));

        CubeListBuilder topo = CubeListBuilder.create().texOffs(0, 30).addBox(-8, -14, -7, 16, 9, 14)
            .texOffs(64, 0).addBox(-7, -5, -5, 14, 8, 8);
        for (int x = -7; x <= 6; x += 2) topo.texOffs(100, 40).addBox(x, -5, -7, 1, 3, 1);
        PartDefinition cab = r.addOrReplaceChild("cabeca", topo, PartPose.offset(0, -6, 0));

        CubeListBuilder baixo = CubeListBuilder.create().texOffs(64, 18).addBox(-8, 0, -10, 16, 4, 11);
        for (int x = -6; x <= 5; x += 2) baixo.texOffs(100, 40).addBox(x, -3, -10, 1, 3, 1);
        cab.addOrReplaceChild("mandibula", baixo, PartPose.offset(0, 3, 1));

        for (int lado : new int[]{-1, 1}) {
            CubeListBuilder b = CubeListBuilder.create();
            if (lado == 1) b.mirror();
            b.texOffs(0, 56).addBox(-3.5F, -2, -4, 7, 22, 8).texOffs(32, 56).addBox(-4.5F, 18, -5, 9, 7, 10);
            for (int y = 2; y <= 17; y += 5) b.texOffs(100, 48).addBox(lado == 1 ? 3.5F : -5.5F, y, -1, 2, 2, 3);
            r.addOrReplaceChild(lado == -1 ? "braco_d" : "braco_e", b, PartPose.offset(lado * 13.5F, -4, 0));

            CubeListBuilder p = CubeListBuilder.create();
            if (lado == 1) p.mirror();
            p.texOffs(72, 56).addBox(-3.5F, 0, -3.5F, 7, 12, 7);
            r.addOrReplaceChild(lado == -1 ? "perna_d" : "perna_e", p, PartPose.offset(lado * 5, 12, 0));
        }
        return LayerDefinition.create(malha, 128, 128);
    }

    @Override public ModelPart root() { return raiz; }

    @Override public void setupAnim(TonyEntity e, float passo, float forca, float idade, float giro, float inclina) {
        cabeca.yRot = giro * 0.017453F * 0.5F;
        mandibula.xRot = 0.1F + Math.abs(Mth.sin(idade * 0.15F)) * 0.4F;
        pernaD.xRot = Mth.cos(passo * 0.6F) * forca;
        pernaE.xRot = -pernaD.xRot;
        bracoD.xRot = -pernaD.xRot * 0.7F - 0.2F;
        bracoE.xRot = pernaD.xRot * 0.7F - 0.2F;
        bracoD.zRot = 0.2F + Mth.sin(idade * 0.08F) * 0.05F;
        bracoE.zRot = -bracoD.zRot;
    }
}

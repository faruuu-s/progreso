package com.george.progreso;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Dibuja el modelo propio de la armadura y el brillo animado. */
public class ArmaduraRender implements ArmorRenderer {
    private static final ResourceLocation TEXTURA = textura("abisal");
    private static final ResourceLocation[] BRILLO = new ResourceLocation[8];
    static {
        for (int i = 0; i < 8; i++) BRILLO[i] = textura("abisal_brillo_" + i);
    }

    private HumanoidModel<LivingEntity> casco, pecho, pantalon, botas;

    private static ResourceLocation textura(String nombre) {
        return ResourceLocation.fromNamespaceAndPath("progreso", "textures/armor/" + nombre + ".png");
    }

    public static void registrar() {
        ArmorRenderer.register(new ArmaduraRender(),
                Armadura.CASCO, Armadura.PECHERA, Armadura.PANTALON, Armadura.BOTAS);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, LivingEntity entidad,
                       EquipmentSlot slot, int luz, HumanoidModel<LivingEntity> base) {
        if (casco == null) {
            casco = casco();
            pecho = pecho();
            pantalon = pantalon();
            botas = botas();
        }
        HumanoidModel<LivingEntity> modelo = switch (slot) {
            case HEAD -> casco;
            case CHEST -> pecho;
            case LEGS -> pantalon;
            default -> botas;
        };
        base.copyPropertiesTo(modelo);
        modelo.setAllVisible(false);
        switch (slot) {
            case HEAD -> modelo.head.visible = true;
            case CHEST -> {
                modelo.body.visible = true;
                modelo.rightArm.visible = true;
                modelo.leftArm.visible = true;
            }
            case LEGS -> {
                modelo.body.visible = true;
                modelo.rightLeg.visible = true;
                modelo.leftLeg.visible = true;
            }
            default -> {
                modelo.rightLeg.visible = true;
                modelo.leftLeg.visible = true;
            }
        }
        ArmorRenderer.renderPart(matrices, buffers, luz, stack, modelo, TEXTURA);
        VertexConsumer brillo = buffers.getBuffer(RenderType.eyes(BRILLO[(entidad.tickCount / 3) % 8]));
        modelo.renderToBuffer(matrices, brillo, luz, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }

    // Modelos: las coordenadas de textura coinciden con abisal.png
    private static HumanoidModel<LivingEntity> casco() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p0 = raiz.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4f, -8f, -4f, 8f, 8f, 8f, new CubeDeformation(0.6f))
                .texOffs(48, 16).addBox(-4f, -10f, -3f, 8f, 1f, 7f, new CubeDeformation(0.2f))
                .texOffs(180, 16).addBox(-3f, -11f, -2f, 6f, 1f, 6f, new CubeDeformation(0f))
                .texOffs(158, 0).addBox(-1f, -12f, -4f, 2f, 2f, 9f, new CubeDeformation(0f))
                .texOffs(128, 0).addBox(-6f, -6f, -4f, 2f, 7f, 6f, new CubeDeformation(0f))
                .texOffs(128, 0).addBox(4f, -6f, -4f, 2f, 7f, 6f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p1 = raiz.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p2 = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p3 = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p4 = raiz.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p5 = raiz.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p6 = p0.addOrReplaceChild("frente_der", CubeListBuilder.create()
                .texOffs(86, 26).addBox(-5f, -8f, 0f, 5f, 3f, 2f, new CubeDeformation(0f))
                .texOffs(144, 26).addBox(-5f, -5f, 0.3f, 5f, 2f, 1f, new CubeDeformation(0.05f))
                .texOffs(20, 26).addBox(-5f, -3f, 0f, 5f, 4f, 2f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, -6.3f, 0f, 0.32f, 0f));
        PartDefinition p7 = p0.addOrReplaceChild("frente_izq", CubeListBuilder.create()
                .texOffs(86, 26).addBox(0f, -8f, 0f, 5f, 3f, 2f, new CubeDeformation(0f))
                .texOffs(144, 26).addBox(0f, -5f, 0.3f, 5f, 2f, 1f, new CubeDeformation(0.05f))
                .texOffs(20, 26).addBox(0f, -3f, 0f, 5f, 4f, 2f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, -6.3f, 0f, -0.32f, 0f));
        PartDefinition p8 = p0.addOrReplaceChild("cuerno1_der", CubeListBuilder.create()
                .texOffs(204, 16).addBox(-1.5f, -1.5f, 0f, 3f, 3f, 4f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(-5f, -7f, 0f, 0.15f, -0.35f, 0f));
        PartDefinition p9 = p8.addOrReplaceChild("cuerno2_der", CubeListBuilder.create()
                .texOffs(34, 26).addBox(-1f, -1f, 0f, 2f, 2f, 4f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, 3.5f, 0.4f, 0f, 0f));
        PartDefinition p10 = p9.addOrReplaceChild("cuerno3_der", CubeListBuilder.create()
                .texOffs(114, 26).addBox(-0.5f, -0.5f, 0f, 1f, 1f, 3f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, 3.5f, 0.5f, 0f, 0f));
        PartDefinition p11 = p0.addOrReplaceChild("cuerno1_izq", CubeListBuilder.create()
                .texOffs(204, 16).addBox(-1.5f, -1.5f, 0f, 3f, 3f, 4f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(5f, -7f, 0f, 0.15f, 0.35f, 0f));
        PartDefinition p12 = p11.addOrReplaceChild("cuerno2_izq", CubeListBuilder.create()
                .texOffs(34, 26).addBox(-1f, -1f, 0f, 2f, 2f, 4f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, 3.5f, 0.4f, 0f, 0f));
        PartDefinition p13 = p12.addOrReplaceChild("cuerno3_izq", CubeListBuilder.create()
                .texOffs(114, 26).addBox(-0.5f, -0.5f, 0f, 1f, 1f, 3f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, 3.5f, 0.5f, 0f, 0f));
        return new HumanoidModel<>(LayerDefinition.create(malla, 256, 256).bakeRoot());
    }

    private static HumanoidModel<LivingEntity> pecho() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p0 = raiz.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p1 = raiz.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4f, 0f, -2f, 8f, 12f, 4f, new CubeDeformation(0.35f))
                .texOffs(198, 0).addBox(-4f, 0f, -4f, 8f, 8f, 2f, new CubeDeformation(0f))
                .texOffs(156, 26).addBox(-3f, 8f, -3f, 6f, 2f, 1f, new CubeDeformation(0.15f))
                .texOffs(170, 26).addBox(-4f, 10f, -3f, 8f, 2f, 1f, new CubeDeformation(0.05f))
                .texOffs(180, 0).addBox(-4f, 0f, 2f, 8f, 10f, 1f, new CubeDeformation(0.3f)),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p2 = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3f, -2f, -2f, 4f, 12f, 4f, new CubeDeformation(0.2f))
                .texOffs(218, 16).addBox(-3.5f, 2f, -2.5f, 5f, 2f, 5f, new CubeDeformation(0.25f))
                .texOffs(28, 16).addBox(-3.5f, 4.5f, -2.5f, 5f, 4f, 5f, new CubeDeformation(0.3f))
                .texOffs(238, 16).addBox(-3f, 9f, -2f, 4f, 3f, 4f, new CubeDeformation(0.5f))
                .texOffs(46, 26).addBox(-4f, 9f, -2f, 1f, 2f, 4f, new CubeDeformation(0.2f)),
                PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p3 = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1f, -2f, -2f, 4f, 12f, 4f, new CubeDeformation(0.2f))
                .texOffs(218, 16).addBox(-1.5f, 2f, -2.5f, 5f, 2f, 5f, new CubeDeformation(0.25f))
                .texOffs(28, 16).addBox(-1.5f, 4.5f, -2.5f, 5f, 4f, 5f, new CubeDeformation(0.3f))
                .texOffs(238, 16).addBox(-1f, 9f, -2f, 4f, 3f, 4f, new CubeDeformation(0.5f))
                .texOffs(46, 26).addBox(3f, 9f, -2f, 1f, 2f, 4f, new CubeDeformation(0.2f)),
                PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p4 = raiz.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p5 = raiz.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p6 = p1.addOrReplaceChild("costado_der", CubeListBuilder.create()
                .texOffs(78, 16).addBox(-2f, 0f, 0f, 2f, 7f, 1f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(-4f, 0f, -3.6f, 0f, 0.6f, 0f));
        PartDefinition p7 = p1.addOrReplaceChild("gola_der", CubeListBuilder.create()
                .texOffs(84, 16).addBox(-5f, -1.5f, -0.5f, 5f, 2f, 6f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, -3.5f, 0f, 0f, -0.33f));
        PartDefinition p8 = p1.addOrReplaceChild("costado_izq", CubeListBuilder.create()
                .texOffs(78, 16).addBox(0f, 0f, 0f, 2f, 7f, 1f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(4f, 0f, -3.6f, 0f, -0.6f, 0f));
        PartDefinition p9 = p1.addOrReplaceChild("gola_izq", CubeListBuilder.create()
                .texOffs(84, 16).addBox(0f, -1.5f, -0.5f, 5f, 2f, 6f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(0f, 0f, -3.5f, 0f, 0f, 0.33f));
        PartDefinition p10 = p2.addOrReplaceChild("aleta_der", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-0.5f, 0f, -2.5f, 1f, 5f, 5f, new CubeDeformation(0.2f)),
                PartPose.offsetAndRotation(-4f, 4f, 0f, 0f, 0f, 0.16f));
        PartDefinition p11 = p2.addOrReplaceChild("hombro_der", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5f, -2.5f, -3.5f, 7f, 3f, 7f, new CubeDeformation(0f))
                .texOffs(56, 26).addBox(-2.5f, -3.5f, -2.5f, 5f, 1f, 5f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(-1.8f, -1.2f, 0f, 0f, 0f, -0.28f));
        PartDefinition p12 = p11.addOrReplaceChild("lama_der", CubeListBuilder.create()
                .texOffs(106, 16).addBox(-3f, 0f, -3.3f, 6f, 2f, 6f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(-1.2f, 0.5f, 0f, 0f, 0f, -0.18f));
        PartDefinition p13 = p11.addOrReplaceChild("lamb_der", CubeListBuilder.create()
                .texOffs(130, 16).addBox(-2.5f, 0f, -3f, 5f, 2f, 6f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(-1.8f, 2.1f, 0f, 0f, 0f, -0.26f));
        PartDefinition p14 = p3.addOrReplaceChild("aleta_izq", CubeListBuilder.create()
                .texOffs(218, 0).addBox(-0.5f, 0f, -2.5f, 1f, 5f, 5f, new CubeDeformation(0.2f)),
                PartPose.offsetAndRotation(4f, 4f, 0f, 0f, 0f, -0.16f));
        PartDefinition p15 = p3.addOrReplaceChild("hombro_izq", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5f, -2.5f, -3.5f, 7f, 3f, 7f, new CubeDeformation(0f))
                .texOffs(56, 26).addBox(-2.5f, -3.5f, -2.5f, 5f, 1f, 5f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(1.8f, -1.2f, 0f, 0f, 0f, 0.28f));
        PartDefinition p16 = p15.addOrReplaceChild("lama_izq", CubeListBuilder.create()
                .texOffs(106, 16).addBox(-3f, 0f, -3.3f, 6f, 2f, 6f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(1.2f, 0.5f, 0f, 0f, 0f, 0.18f));
        PartDefinition p17 = p15.addOrReplaceChild("lamb_izq", CubeListBuilder.create()
                .texOffs(130, 16).addBox(-2.5f, 0f, -3f, 5f, 2f, 6f, new CubeDeformation(0f)),
                PartPose.offsetAndRotation(1.8f, 2.1f, 0f, 0f, 0f, 0.26f));
        return new HumanoidModel<>(LayerDefinition.create(malla, 256, 256).bakeRoot());
    }

    private static HumanoidModel<LivingEntity> pantalon() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p0 = raiz.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p1 = raiz.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-4f, 0f, -2f, 8f, 12f, 4f, new CubeDeformation(0.25f))
                .texOffs(152, 16).addBox(-4f, 10f, -3f, 8f, 2f, 6f, new CubeDeformation(0.35f))
                .texOffs(122, 26).addBox(-2f, 9f, -4f, 4f, 3f, 1f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p2 = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p3 = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p4 = raiz.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2f, 0f, -2f, 4f, 12f, 4f, new CubeDeformation(0.2f))
                .texOffs(188, 26).addBox(-2f, 3f, -3f, 4f, 2f, 1f, new CubeDeformation(0f))
                .texOffs(100, 26).addBox(-2.5f, 5f, -3.5f, 5f, 3f, 2f, new CubeDeformation(0f))
                .texOffs(208, 26).addBox(-1.5f, 4f, -3.2f, 3f, 1f, 1f, new CubeDeformation(0f))
                .texOffs(198, 26).addBox(-2f, 8f, -3f, 4f, 2f, 1f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p5 = raiz.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2f, 0f, -2f, 4f, 12f, 4f, new CubeDeformation(0.2f))
                .texOffs(188, 26).addBox(-2f, 3f, -3f, 4f, 2f, 1f, new CubeDeformation(0f))
                .texOffs(100, 26).addBox(-2.5f, 5f, -3.5f, 5f, 3f, 2f, new CubeDeformation(0f))
                .texOffs(208, 26).addBox(-1.5f, 4f, -3.2f, 3f, 1f, 1f, new CubeDeformation(0f))
                .texOffs(198, 26).addBox(-2f, 8f, -3f, 4f, 2f, 1f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p6 = p4.addOrReplaceChild("falda_f_der", CubeListBuilder.create()
                .texOffs(76, 26).addBox(-2f, 0f, -1f, 4f, 5f, 1f, new CubeDeformation(0.15f)),
                PartPose.offsetAndRotation(0f, -1f, -2.8f, -0.2f, 0f, 0f));
        PartDefinition p7 = p4.addOrReplaceChild("falda_l_der", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-0.5f, 0f, -3f, 1f, 6f, 6f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(-2.6f, -1f, 0f, 0f, 0f, 0.2f));
        PartDefinition p8 = p5.addOrReplaceChild("falda_f_izq", CubeListBuilder.create()
                .texOffs(76, 26).addBox(-2f, 0f, -1f, 4f, 5f, 1f, new CubeDeformation(0.15f)),
                PartPose.offsetAndRotation(0f, -1f, -2.8f, -0.2f, 0f, 0f));
        PartDefinition p9 = p5.addOrReplaceChild("falda_l_izq", CubeListBuilder.create()
                .texOffs(144, 0).addBox(-0.5f, 0f, -3f, 1f, 6f, 6f, new CubeDeformation(0.1f)),
                PartPose.offsetAndRotation(2.6f, -1f, 0f, 0f, 0f, -0.2f));
        return new HumanoidModel<>(LayerDefinition.create(malla, 256, 256).bakeRoot());
    }

    private static HumanoidModel<LivingEntity> botas() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p0 = raiz.addOrReplaceChild("head", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p1 = raiz.addOrReplaceChild("body", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0f, 0f, 0f, 0f, 0f, 0f));
        PartDefinition p2 = raiz.addOrReplaceChild("right_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p3 = raiz.addOrReplaceChild("left_arm", CubeListBuilder.create(),
                PartPose.offsetAndRotation(5f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition p4 = raiz.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-2f, 0f, -2f, 4f, 12f, 4f, new CubeDeformation(0.45f))
                .texOffs(0, 26).addBox(-2.5f, 7f, -2.5f, 5f, 2f, 5f, new CubeDeformation(0.25f))
                .texOffs(132, 26).addBox(-2f, 10f, -4f, 4f, 2f, 2f, new CubeDeformation(0.3f))
                .texOffs(216, 26).addBox(-1.5f, 11f, -5f, 3f, 1f, 1f, new CubeDeformation(0.2f)),
                PartPose.offsetAndRotation(-1.9f, 12f, 0f, 0f, 0f, 0f));
        PartDefinition p5 = raiz.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-2f, 0f, -2f, 4f, 12f, 4f, new CubeDeformation(0.45f))
                .texOffs(0, 26).addBox(-2.5f, 7f, -2.5f, 5f, 2f, 5f, new CubeDeformation(0.25f))
                .texOffs(132, 26).addBox(-2f, 10f, -4f, 4f, 2f, 2f, new CubeDeformation(0.3f))
                .texOffs(216, 26).addBox(-1.5f, 11f, -5f, 3f, 1f, 1f, new CubeDeformation(0.2f)),
                PartPose.offsetAndRotation(1.9f, 12f, 0f, 0f, 0f, 0f));
        return new HumanoidModel<>(LayerDefinition.create(malla, 256, 256).bakeRoot());
    }
}

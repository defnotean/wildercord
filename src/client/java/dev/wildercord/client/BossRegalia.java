package dev.wildercord.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Attachments inherit the existing encounter's head, bell, core or shell animation.
 * The final 20 x 12 texels carry forged metal and an independently lit inset. */
public final class BossRegalia {
    private final PartDefinition joint;
    private final int u, v;
    private int count;

    public BossRegalia(PartDefinition joint, int width, int height) {
        this.joint = joint;
        u = width - 20;
        v = height - 12;
    }

    /** Each piece is centred at its given position. The illuminated insets use the right tile. */
    public void facet(float x, float y, float z, float w, float h, float d, float pitch, float roll, boolean lit) {
        joint.addOrReplaceChild("regalia_" + count++, CubeListBuilder.create().texOffs(u + (lit ? 12 : 0), v)
            .addBox(-w*.5F,-h*.5F,-d*.5F,w,h,d), PartPose.offsetAndRotation(x,y,z,pitch,0,roll));
    }

    public void pendant(float x, float y, float z, int links) {
        for (int i = 0; i < links; i++) facet(x,y+i*1.5F,z, .7F,1.7F,.7F,0,0,false);
        facet(x,y+links*1.5F,z,1.7F,1.7F,1,0,.7854F,true);
    }
}

package dev.wildercord.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The eight 128 by 32 material swatches of the anchored guardians. Each moving part
 * retains its own transform and each panel has a local pivot at its centre. */
public final class GuardianPanels {
    public enum Finish { STONE, IRON, BODY, BRASS, ENAMEL, GLASS, LIGHT, WHITE }
    private final PartDefinition parent;
    private final int firstColumn;
    private int count;

    public GuardianPanels(PartDefinition parent) {
        this(parent,0);
    }

    /** A model with a hand-painted skin keeps its original UVs in the first columns. */
    public GuardianPanels(PartDefinition parent, int firstColumn) {
        this.parent = parent;
        this.firstColumn = firstColumn;
    }

    public GuardianPanels joint(String name, float x, float y, float z) {
        return new GuardianPanels(parent.addOrReplaceChild(name,CubeListBuilder.create(),PartPose.offset(x,y,z)),firstColumn);
    }

    public void box(Finish material, float x, float y, float z, float w, float h, float d) {
        panel(material,x,y,z,w,h,d,0,0,0);
    }

    public void roll(Finish material, float x, float y, float z, float w, float h, float d, float angle) {
        panel(material,x,y,z,w,h,d,0,0,angle);
    }

    public void panel(Finish material, float x, float y, float z, float w, float h, float d,
                      float pitch, float yaw, float roll) {
        if (2*(w+d)>128 || h+d>32) throw new IllegalArgumentException("Panel crosses material " + material);
        int index = material.ordinal();
        var cube = CubeListBuilder.create().texOffs(firstColumn+128*(index%2),32*(index/2))
            .addBox(-w/2,-h/2,-d/2,w,h,d);
        parent.addOrReplaceChild("plate_"+count++,cube,PartPose.offsetAndRotation(x,y,z,pitch,yaw,roll));
    }

    /** A vertical wheel with a clear centre, for the survey dial and mount. */
    public void wheel(Finish material, float y, float z, float radius, float thickness, int segments) {
        float width = (float)(2*radius*Math.tan(Math.PI/segments))+.12F;
        for (int i=0; i<segments; i++) {
            float turn = (float)(2*Math.PI*i/segments);
            float x = radius*(float)Math.sin(turn);
            roll(material,x,y-radius*(float)Math.cos(turn),z,width,thickness,thickness,turn);
        }
    }

    /** A horizontal band, leaving the inside hollow so the tongue is visible. */
    public void rim(Finish material, float y, float radius, float height, float depth, int n) {
        float width = (float)(2*radius*Math.tan(Math.PI/n))+.12F;
        for (int i=0; i<n; i++) {
            float a = (float)(2*Math.PI*i/n);
            panel(material,-radius*(float)Math.sin(a),y,-radius*(float)Math.cos(a),
                width,height,depth,0,a,0);
        }
    }
}

package dev.wildercord.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.wildercord.client.compat.RenderCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Vector3f;
import static java.lang.Math.*;

/** Keep a close speaker's words in the frame. World-space depth still
 * hides the paper behind walls. The diamond stays over the speaker
 * even when the words have to slide sideways. */
public final class SpokenLine {
    private SpokenLine(){}
    record Paper(float pixel,float dx,float dy){}
    static Paper fit(float x,float y,float halfWidth,float halfHeight,float size,int width,int lines){
        if(!(halfWidth>.04F && halfHeight>.04F) || abs(x)>1.09F*halfWidth ||
            y< -1.13F*halfHeight || y>1.62F*halfHeight || width<1 || lines<1)return null;
        float pixel=min(size,min(halfHeight*.0093F,halfWidth*1.18F/(width+5)));
        float margin=halfWidth*.935F-(width*.5F+1)*pixel;
        float top=.91F*halfHeight-(10*lines+7)*pixel;
        float bottom=-.88F*halfHeight;
        return new Paper(pixel,clamp(x,-margin,margin)-x,clamp(y,bottom,max(bottom,top))-y);
    }

    public static void submit(EntityRenderState view,PoseStack pose,SubmitNodeCollector out,
            CameraRenderState camera,Component words,float lift,float opacity,int wrap,int ink,boolean vault){
        Font font=Minecraft.getInstance().font;
        var lines=font.split(words,wrap);
        int width=0;
        for(var line:lines)width=max(width,font.width(line));
        double x=view.x-camera.pos.x,y=view.y+lift-camera.pos.y,z=view.z-camera.pos.z;
        var point=camera.orientation.transformInverse(new Vector3f((float)x,(float)y,(float)z));
        var p=camera.projectionMatrix;
        var fit=fit(point.x,point.y,-point.z/abs(p.m00()),-point.z/abs(p.m11()),
            vault?.0179F:.0195F,width,lines.size());
        if(fit==null)return;
        int a=round(opacity*255);
        int color=a<<24 | 0xffeed4;
        int paper=round(opacity*224)<<24 | ink;
        // In the low arcade keep the paper this side of the swinging
        // bell. Move along the sight line, preserving angular size.
        float inset=vault?.294F:0;
        pose.pushPose();
        try{
            pose.translate(-x*inset,lift-y*inset,-z*inset);
            RenderCompat.rotate(pose,camera.orientation);
            pose.translate(0,fit.dy*(1-inset),0);
            float scale=fit.pixel*(1-inset);
            pose.scale(scale,-scale,scale);
            float row=-10*lines.size()-6;
            float shift=fit.dx/fit.pixel;
            for(var line:lines){
                out.submitText(pose,shift-font.width(line)*.5F,row,line,false,Font.DisplayMode.NORMAL,
                    LightCoordsUtil.FULL_BRIGHT,color,paper,0);
                row+=10;
            }
            out.submitText(pose,-3,-5,Component.literal("◆").getVisualOrderText(),false,Font.DisplayMode.NORMAL,
                LightCoordsUtil.FULL_BRIGHT,a<<24 | 0xffba61,0,0);
        }finally{pose.popPose();}
    }
}
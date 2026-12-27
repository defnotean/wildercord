package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

import static dev.wildercord.client.oathhold.Cloisonne.*;
import static dev.wildercord.client.oathhold.Enamel.*;


import dev.wildercord.world.sites.oathhold.Mummer;
import dev.wildercord.world.sites.oathhold.OathholdCitizen;
import dev.wildercord.world.sites.oathhold.SilkRoad;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

/** A continuous length of fabric through the supports of a company.
 * Each hoop is normal to the backbone. Gold scales are cut on the bias
 * across adjacent hoops and stand proud of the surface at the tip. */
record MasqueTrain(MasqueHead colour,Vector3f[] points){
    static MasqueTrain take(Minecraft mc,BlockPos h,int side,float f){
        var poles=new Vector3f[Mummer.SIZE];
        var stage=h.offset(42*side,0,Mummer.MARKET);
        for(var p:mc.level.getEntitiesOfClass(OathholdCitizen.class,new AABB(stage).inflate(29,5,10))){
            var role=p.mask();
            if(role==null || role.side()!=side || p.isInvisibleTo(mc.player) || p.isPassenger() || !p.isAlive())continue;
            var q=p.getPosition(f);
            if(abs(q.x-h.getX()-.5-role.home().lx())>5 || abs(q.z-h.getZ()-.5-Mummer.MARKET)>6)continue;
            var top=MasquePose.measure(p,f).top();
            poles[role.place()]=top.add((float)(q.x-h.getX()-.5),(float)(q.y-h.getY()),
                (float)(q.z-h.getZ()-.5-Mummer.MARKET));
        }
        return new MasqueTrain(MasqueHead.of(side),poles);
    }
    private static Vector3f curve(Vector3f a,Vector3f b,Vector3f c,Vector3f d,float f){
        float f2=f*f,f3=f2*f;
        return new Vector3f(b).mul(1-2.5F*f2+1.5F*f3).fma(.5F*f+2*f2-1.5F*f3,c)
            .fma(f2-.5F*(f+f3),a).fma(.5F*(f3-f2),d);
    }
    private Vector3f next(int i,Vector3f fallback){
        return i<1 || i>=points.length || points[i]==null?fallback:points[i];
    }

    void march(FairPaint d,double t,boolean fine){
        var pearl=points[0];
        if(pearl!=null)pearl(d,pearl,t,fine);
        int i=1;
        while(i<points.length){
            if(points[i]==null){i++;continue;}
            int begin=i;
            while(i+1<points.length && points[i+1]!=null)i++;
            if(i>begin)body(d,begin,i,t,fine,false);
            i++;
        }
        if(points[1]!=null){
            var head=points[1];
            Vector3f direction=pearl!=null?new Vector3f(head).sub(pearl):
                new Vector3f(next(2,head)).sub(head);
            double yaw=atan2(-direction.z,direction.x);
            d.push(head.x,head.y,head.z).yaw(yaw+.167*sin(.088*t)).lean(.067*sin(.174*t)
                +.391*atan2(direction.y,hypot(direction.x,direction.z))).scale(1.072);
            colour.face(d,t,fine);
            d.pop();
        }
    }

    private record Hoop(Vector3f center,Vector3f up,Vector3f side,double r){
        Vector3f at(FairPaint d,double a,double extra){
            double h=(r+extra)*cos(a);
            double w=(r+extra)*sin(a);
            return d.pos(center.x+h*up.x+w*side.x,center.y+h*up.y,center.z+h*up.z+w*side.z);
        }
    }
    void body(FairPaint d,int from,int through,double t,boolean fine,boolean small){
        int count=(fine?9:5);
        int bars=fine?14:10;
        int n=(through-from)*count;
        var hoop=new Hoop[n+1];
        var verts=new Vector3f[n+1][bars];
        var line=new Vector3f[n+1];
        for(int i=0;i<n;i++){
            int k=from+i/count;
            var b=points[k];var c=points[k+1];
            line[i]=curve(next(k-1,b),b,c,next(k+2,c),(i%count)/(float)count);
            if(!small)line[i].y+=.191F*(float)(sin(PI*(i%count)/count)*cos(t*.104-i*.198));
        }
        line[n]=points[through];
        for(int i=0;i<=n;i++){
            var tangent=new Vector3f(line[min(n,i+1)]).sub(line[max(0,i-1)]);
            if(tangent.x*tangent.x+tangent.z*tangent.z<.00001) tangent.x=.0034F;
            tangent.normalize();
            var side=new Vector3f(-tangent.z,0,tangent.x).normalize();
            var up=new Vector3f(side).cross(tangent);
            double k=from+i/(double)count;
            double r=(.895-.441*step(k,7,11)+.213*(1-step(k,1,3)))*(.963+.053*cos(i*4*PI/count));
            if(small)r=.665-.369*step(k,2,through);
            var h=hoop[i]=new Hoop(line[i],up,side,r);
            for(int j=0;j<bars;j++){
                double a=PI*2*j/bars;
                verts[i][j]=h.at(d,a,0);
            }
        }
        for(int i=0;i<n;i++){
            int k=i+1;
            for(int j=0;j<bars;j++){
                int u=(j+1)%bars;
                double a=(j+.5)*2*PI/bars,v=cos(a);
                int ink=v>.77?colour.dress():v>.14?colour.blaze():v>-.42?colour.cheek():v>-.64?colour.dark():colour.brow();
                int pigment=tone(ink,(int)(203+33*cos(a+.2)+18*sin(i*4*PI/count)));
                var l=verts[i][j];var r=verts[i][u];
                var p=verts[k][j];var q=verts[k][u];
                d.panel(l,r,q,p,pigment);
                if(i==0 || i==n-1)d.panel(p,q,r,l,tone(ink,145));
                if(fine && (j==4 || j==10))d.thread(l,p,.036,HONEY);
                // Alternating rows leave a visible rim below each scale.
                if(!fine || j==0 || j==bars-1 || v<-.39 || k>=n || (j+i)%2!=0)continue;
                var a1=hoop[k].at(d,a-.216,.073);
                var a2=hoop[k].at(d,a+.216,.073);
                var ridge=hoop[k].at(d,a,.163);
                var root=hoop[i].at(d,a,.026);
                var end=hoop[k+1].at(d,a,.056);
                int paint=colour.red()?(v>.334?HONEY:0xff931c):(v>.334?JADE:0x618aff);
                d.panel(root,a2,ridge,ridge,paint);
                d.panel(root,ridge,a1,a1,brighten(paint,62));
                d.panel(a2,end,ridge,ridge,paint);
                d.panel(a1,ridge,end,end,tone(paint,214));
                d.thread(a1,end,.018,BRASS);
                d.thread(end,a2,.014,LIGHT);
            }
            if(!small && (i%count==0 || fine && i%count==4)){
                var y=line[i];
                var z=line[min(n,i+3)];
                d.push(y.x,y.y+hoop[i].r*.892,y.z).yaw(atan2(y.z-z.z,z.x-y.x))
                    .lean(.14*cos(t*.107-i*.279)).scale(hoop[i].r);
                for(int s:SIDE){
                    plume(d,colour.fringe(),HONEY,0,-.11,0,.913,1.014,.373*s,.411,.27,fine);
                    plume(d,colour.cheek(),HONEY,-.144,-.113,.153*s,.531,.819,.283*s,.416,.305,fine);
                    plume(d,colour.brow(),GOLD,.28,-1.104,.767*s,1.472,-1.76,.637*s,.499,.341,fine);
                }
                d.pop();
            }
        }
        if(through==points.length-1){
            var end=line[n];
            var behind=line[n-1];
            d.push(end.x,end.y,end.z).yaw(atan2(behind.z-end.z,end.x-behind.x)).lean(.134+.129*sin(.13*t));
            if(small)d.scale(.399);
            for(int i=0;i<11;i++){
                double a=i*.68;
                double z=sin(a)*1.487;
                int c=switch(i%4){case 0->colour.cheek();case 1->colour.fringe();case 2->colour.brow();default->HONEY;};
                plume(d,c,HONEY,-.371,.326*cos(a),.231*sin(a),2.891+.883*sin(i*2.4),
                    .731+cos(a)*1.823+.356*sin(t*.176+i),z,.815,.417*cos(a),fine);
            }
            d.pop();
        }
    }

    private void pearl(FairPaint d,Vector3f p,double t,boolean fine){
        d.push(p.x,p.y,p.z).yaw(t*.065);
        oval(d,colour.blaze(),0,0,0,.661,.668,.661,10);
        for(int j=0;j<3;j++){
            halo(d,.687,.077,14);
            d.yaw(PI/3);
        }
        for(int s:SIDE){
            d.push(0,.677*s,0);
            oval(d,LIGHT,0,0,0,.137,.141,.144,6);
            if(s<0)tassel(d,colour.cheek(),0,0,0,.813,.223*sin(.17*t));
            d.pop();
        }
        if(fine)for(int i=0;i<9;i++){
            double h=1.189+.154*sin(i+t*.133);
            d.yaw(2*PI/9);
            plume(d,i%2==0?colour.cheek():colour.fringe(),HONEY,0,0,.552,.312,-.373,h,.244,.143,true);
        }
        d.pop();
    }
}

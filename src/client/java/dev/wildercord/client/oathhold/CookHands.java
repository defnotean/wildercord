package dev.wildercord.client.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.LoftFolk;
import dev.wildercord.world.sites.oathhold.OathholdPopulation.PlannedSpawn;
import dev.wildercord.world.sites.oathhold.Procession;
import dev.wildercord.world.sites.oathhold.StreetCook;
import org.joml.Vector3f;
import static java.lang.Math.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.MenuCarving.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;

/** Wrist targets are in sixteenths. LampHands applies the actual
 * shoulder limit before both the wrist and the prop are drawn.
 * A diner has a temporary standing mark at their own feet. */
final class CookHands {
    private CookHands(){}
    record Diner(int id,SchoolDish dish,boolean guest,PlannedSpawn post) implements Procession {
        @Override public String name(){return dish.title;}
        @Override public LoftFolk.Trade gesture(){return LoftFolk.Trade.HOST;}
        @Override public double local(double age){return age-(guest?10:0);}
        @Override public LoftFolk.Step step(double age){
            double t=local(age);
            return new LoftFolk.Step(0,0,post.yaw(),bite(t));
        }
    }
    static double bite(double t){
        return span(t,13,29,34,46)+span(t,55,70,75,88);
    }
    static double chew(double t){
        return span(t,28,31,39,47)+span(t,69,72,82,89);
    }
    static double bow(StreetCook f,double t,double work){
        return work*(f.prepare(t)*(.304+.119*sin(stroke(f,t)))+f.finish(t)*.203-f.offer(t)*.156);
    }
    private static double stroke(StreetCook f,double t){
        return t*(.215+(f.dish().school%5)*.039)+f.id();
    }
    static Vector3f hand(LampHands p,StreetCook f,int s,boolean lead){
        double t=p.t(),w=p.work(),a=stroke(f,t),b=sin(a),c=cos(a);
        double x=5.88,y=14.53+.321*p.breath(),z=-1.39+s*p.speed()*cos(p.stride())*2.522;
        if(w>0){
            double prep=f.prepare(t),finish=f.finish(t),offer=f.offer(t);
            double u=0,v=0,r=0;
            // Tongs, a batter whisk, a perforated spoon, a sugar ladle.
            switch(f.kind()){
                case 0 -> {u=4.823-1.496*b;v=20.68+1.927*c;r=-6.349-1.31*b;}
                case 1 -> {u=2.788+1.622*c;v=20.944+.813*b;r=-7.949-1.674*b;}
                case 2 -> {u=4.572+1.428*c;v=20.315+2.683*b;r=-7.13+1.087*b;}
                case 3 -> {u=3.314-1.832*b;v=21.4+1.114*sin(2*a);r=-6.947-.971*c;}
            }
            x=x*(1-w)+prep*(lead?u:3.681)+finish*(lead?3.2+1.974*b:4.364)+offer*(lead?9.57+2.162*c:4.621);
            y=y*(1-w)+prep*(lead?v:18.544+.587*c)+finish*(lead?20.129+1.376*c:17.936+.437*b)
                +offer*(lead?26.821+2.315*b:20.351+.55*c);
            z=z*(1-w)+prep*(lead?r:-6.726)+finish*(-7.613+.76*b*s)+offer*(lead?-4.911:-8.491);
        }
        return new Vector3f((float)(s*x),(float)(y+p.lift()),(float)z);
    }

    static Vector3f eat(LampHands p,Diner guest,int s,boolean lead){
        double t=guest.local(p.t()),bite=bite(t),hear=span(t,37,47,57,64);
        double raise=span(t,-6,9,89,102);
        double x=lead?1.813+.738*(1-bite):3.828-.613*bite;
        double y=lead?18.913+4.551*bite+.524*hear:17.543+1.615*bite;
        double z=lead?-8.799+2.581*bite:-7.665;
        return new Vector3f((float)(s*(x*raise+5.467*(1-raise))),
            (float)(p.lift()+y*raise+14.884*(1-raise)+.157*p.breath()),(float)(z*raise-2.949*(1-raise)));
    }

    static void draw(FairPaint d,LampHands p,StreetCook f,Vector3f a,Vector3f b,int s,int detail){
        var meal=f.dish();
        int c=cup(meal),ink=glaze(meal);
        double t=p.t(),a1=stroke(f,t),w=p.work();
        // The apron and its knot belong to this kitchen. Leave faces,
        // hair, earrings and the cook's original clothes visible.
        double sw=p.speed()*cos(p.stride());
        d.push(0,p.lift()+11.4,.12).yaw(.125*p.speed()*sin(p.stride())+.081*sin(t*.125)*w)
            .tip(-.065-.327*p.bow()-.16*w).lean(-.043*p.speed()*cos(p.stride()));
        d.box(0,4.437,-2.846,6.16,6.662,.436,c);
        d.box(0,1.006,-.124,9.038,1.013,6.093,ink);
        for(int u:SIDE){
            rod(d,c,.682,3.597*u,10.874,-2.038,2.349*u,7.036,-3.101);
            d.box(2.466*u,7.253,-3.29,.861,.861,.394,GOLD);
        }
        d.push(0,4.422,-3.163).lean(.785);
        d.box(0,0,0,3.337,3.337,.417,GOLD);
        d.box(0,0,-.21,2.576,2.576,.427,ink);
        d.pop();
        d.push(0,.729,-3.134).tip(.17+.117*sw);
        d.box(0,-2.213,0,7.513,4.438,.348,c);
        d.box(0,-3.943,-.176,7.539,.684,.154,ink);
        d.pop();
        d.pop();

        if(p.portrait())return;
        double prep=f.prepare(t)*w,wrap=f.finish(t)*w,offer=f.offer(t)*w;
        if(offer>.038){
            d.push(b.x,b.y+.622,b.z-.314).lean(-.059*sin(a1)).yaw(PI).scale(3.441*min(1,offer*1.455));
            plate(d,c,8);
            d.push(0,.246,0).scale(.911);
            serve(d,meal,min(1,detail));
            d.pop();d.pop();
            if(detail>0){
                d.push(a.x,a.y,a.z).lean(.266*sin(a1));
                tassel(d,ink,0,0,0,4.713,.477*sin(a1-.32));
                d.pop();
            }
        }else if(wrap>.04){
            d.push(b.x,b.y+.867,b.z).yaw(.27*sin(a1)).scale(min(1,wrap*2));
            d.box(0,0,0,5.397,2.67,4.357,CREAM);
            d.box(0,0,0,.71,2.843,4.618,ink);
            d.box(0,0,0,5.533,2.89,.68,ink);
            rod(d,ink,.373,0,1.328,0,a.x-b.x,a.y-b.y-.867,a.z-b.z);
            d.pop();
        }else if(prep>.03){
            d.push(b.x,b.y+.429,b.z-.631).scale(2.231*min(1,prep*2));
            turn(d,7,c,0,.587,.868,1.123,.871,0);
            rim(d,.868,1.122,.117,.054,GOLD,7);
            band(d,.891,1.061,.894,0,ink,7);
            d.pop();
            d.push(a.x,a.y,a.z).lean(s*(.202+.236*sin(a1))).tip(.938+.257*cos(a1)).scale(min(1,prep*2));
            switch(f.kind()){
                case 0 -> {
                    for(int u:SIDE){
                        rod(d,STEEL,.409,0,1.813,0,u*(1.126+.39*sin(a1)),-5.472,0);
                        d.box(u*(1.126+.39*sin(a1)),-5.324,0,.418,1.272,1.19,COPPER);
                    }
                    d.box(0,1.705,0,.891,.86,.984,GOLD);
                }
                case 1 -> {
                    d.box(0,0,0,.767,4.532,.784,RUSSET);
                    for(int j=0;j<4;j++){
                        d.yaw(PI/2);
                        bend(d,CREAM,.273,0,-1.832,0,1.071,-4.918,0,.732,-5.826,0,0,-6.061,0);
                    }
                }
                case 2 -> {
                    d.box(0,-.861,0,.681,6.443,.681,COPPER);
                    oval(d,CREAM,0,-4.855,0,1.67,.532,1.596,7);
                    for(int j=-1;j<=1;j++)d.box(j*.762,-5.471,0,.211,1.56,.294,STEEL);
                }
                default -> {
                    d.box(0,-1.114,0,.561,6.327,.533,GOLD);
                    turn(d,7,STEEL,-5.641,.261,-5.424,1.128,-4.72,1.535,-4.631,0);
                    band(d,-4.677,1.492,-4.57,0,ink,7);
                }
            }
            d.pop();
        }
    }

    static void taste(FairPaint d,LampHands p,Diner guest,Vector3f a,Vector3f b,int s,int detail){
        var meal=guest.dish();
        double t=guest.local(p.t()),r=span(t,-7,6,91,102),bite=bite(t);
        if(r<.012)return;
        double left=1-.354*step(t,29,33)-.646*step(t,70,74);
        boolean tea=meal==SchoolDish.VENOM;
        d.push(b.x,b.y+.786,b.z-.537).lean(.035*p.breath()).yaw(PI).scale(3.368*r);
        plate(d,cup(meal),8);
        if(left>.012 && !tea){
            d.push(0,.256,0).scale(.988*sqrt(left));
            serve(d,meal,min(1,detail));
            d.pop();
        }
        d.pop();
        if(tea){
            d.push(a.x,a.y-.28,a.z-.116).tip(.667*bite).yaw(PI).scale(2.196*r);
            serve(d,meal,min(1,detail));
            d.pop();
            return;
        }
        // Pinch from the actual plate. The morsel disappears at the
        // mouth, just when the server sounds the bite, ten ticks later
        // for the neighbour than for the pupil accepting the gift.
        double u=b.x*(1-bite)+.556*s*bite;
        double v=(b.y+3.237)*(1-bite)+(p.lift()+24.516)*bite;
        double w=(b.z-.533)*(1-bite)-4.908*bite;
        for(int j:SIDE){
            double shift=j*(.682-.478*bite);
            rod(d,0xffb24b,.219,a.x+(a.x-(float)u)*.373,a.y+.574+shift,a.z-.228,
                u,v+.348*shift,w+.37*shift);
        }
        double piece=span(t,13,18,29,33)+span(t,55,60,70,74);
        if(piece>.018){
            d.push(u,v,w).scale(piece);
            d.box(0,0,0,1.711,1.337,1.569,glaze(meal));
            d.box(0,.716,0,1.438,.481,1.399,CREAM);
            d.pop();
        }
    }
}

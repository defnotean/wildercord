package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.PilotGlass.*;
import static java.lang.Math.*;
import org.joml.Vector3f;

/** Wrist-space props for the work shifts. The two family colours stay
 * visible behind the straps even when someone puts down a tool. */
final class BellTools {
    private BellTools(){}
    static int color(BellCrew f){
        if(f.rescue())return switch(f.id()%5){case 0->0xe68631;case 1->0x216f7f;case 2->0x3f958b;case 3->0x2f4f71;default->0xb14c25;};
        int a=f.side()<0?TEAL:RUBY,b=f.side()<0?SEA:CARMINE;
        return switch(f.id()%4){case 0->a;case 1->b;case 2->brighten(a,27);default->tone(b,182);};
    }
    static boolean wear(FairPaint d,BellCrew f,Vector3f hi,Vector3f lo,Vector3f mid,
                          double t,int s,int detail,double work,double lift){
        int c=color(f),edge=f.side()<0?SKY:STAR;
        int dark=tone(c,146);
        boolean apron=switch(f.task()){case DIVER,TOOLS,LENS,COOK,REEF->true;default->false;};
        d.push(0,14.18+lift,0);
        d.box(0,0,0,8.83,1.94,5.17,dark);
        d.box(0,.05,0,8.996,.784,5.34,c);
        d.box(-s*2.683,.18,-2.72,1.177,1.541,.512,GOLD);
        if(apron){
            int cloth=f.task()==BellCrew.Task.COOK?PEARL:c;
            d.box(0,2.951,-2.344,6.127,5.36,.523,cloth);
            d.box(0,-2.174,-2.652,7.782,4.927,.491,cloth);
            d.box(0,-3.801,-2.928,7.56,.39,.206,edge);
            for(int i:BOTH){
                rod(d,f.side()>0?DARK:RUSSET,.736,2.199*i,4.83,-2.44,3.31*i,7.662,-1.061);
                if(detail>0)rod(d,RUSSET,.69,3.31*i,7.662,1.956,-2.496*i,.468,2.469);
            }
        }
        if(f.task()==BellCrew.Task.DIVER){
            for(int i:BOTH){
                d.push(i*2,0,3.29);
                turn(d,8,COPPER,-.877,.242,-.121,1.314,5.799,1.31,6.617,.43);
                for(double y:new double[]{.856,4.36})rim(d,y,1.423,.871,.153,STEEL,8);
                d.pop();
            }
        }
        d.pop();
        int n=detail==0?7:12;
        switch(f.task()){
            case LIFE->{
                d.push(mid.x,mid.y-.35,mid.z-.731).tip(.81+.42*work);
                ring(d,4.696,0xed6721,n);
                for(int i:BOTH){
                    d.box(i*4.223,0,0,1.014,1.099,1.481,PEARL);
                    d.box(0,0,i*4.223,1.515,1.094,1.015,PEARL);
                }
                d.pop();
                for(int i:BOTH){
                    d.box(2.41*i,17.212+lift,-2.337,2.859,6.36,1.349,0xe56c1e);
                    d.box(2.41*i,18.439+lift,-3.024,2.868,.94,.111,PEARL);
                }
                bend(d,0xf5b65e,.327,lo.x,lo.y,lo.z,lo.x,lo.y-6.832,lo.z+1.174,4.435*s,14.89+lift,-2.24);
            }
            case DIVER->{
                // Turned brass helmet with a glazed front and a wire grille.
                d.push(mid.x,mid.y-.81,mid.z-.796).tip(.197+.232*work);
                turn(d,n,COPPER,-3.773,4.411,-3.142,4.162,-1.713,3.376,.586,3.647,2.931,2.55,3.684,0);
                rim(d,-3.466,4.466,.896,.18,GOLD,n);
                d.push(0,.054,-3.32).tip(-PI/2);
                turn(d,n,DEEP,-.514,2.37,.414,2.203,.584,1.87,.912,0);
                rim(d,.347,2.444,.754,.184,GOLD,n);
                d.pop();
                for(int i:BOTH){
                    d.box(i*3.421,0,0,1.813,2.679,1.859,OXIDE);
                    if(detail>0){
                        d.box(i*.626,0,-4.203,.173,4.091,.22,BRONZE);
                        d.box(0,i*.626,-4.203,4.091,.171,.212,BRONZE);
                    }
                }
                d.pop();
            }
            case LENS->{
                d.push(lo.x,lo.y+.39,lo.z-.717).lean(.235*s).tip(.36);
                oval(d,SEA,0,.188,0,3.88,.692,3.88,n);
                rim(d,.149,3.911,.811,.203,GOLD,n);
                oval(d,SKY,1,.784,1,.556,.131,1.621,6);
                d.pop();
                rod(d,PEARL,1.271,hi.x,hi.y,hi.z,lo.x+.877*s+sin(t*.281)*work,lo.y+1.32,lo.z);
            }
            case TOOLS->{
                d.push(lo.x,lo.y,lo.z-.284).tip(.44).scale(.79,1,1.21);
                ring(d,2.791,STEEL,n);
                d.pop();
                d.push(hi.x,hi.y,hi.z).lean(.366*s+.651*work*sin(t*.266+f.id()));
                d.box(0,0,0,.856,7.821,.913,RUSSET);
                d.box(0,3.713,0,5.131,2.413,2.641,STEEL);
                d.box(-2.269*s,3.713,0,.977,2.564,2.692,0xabe1e8);
                d.box(0,3.713,0,1.11,2.673,2.828,GOLD);
                d.pop();
            }
            case TENDER->{
                d.push(lo.x,lo.y-1.672,lo.z-.631).tip(.51);
                for(int i=0;i<3;i++){
                    d.push(0,.753*i,0);
                    ring(d,3.317,i==1?RUSSET:GOLD,n);
                    d.pop();
                }
                d.pop();
                bend(d,0xf1bd79,.61,lo.x,lo.y,lo.z,mid.x,mid.y-2.229,mid.z-.692,hi.x,hi.y,hi.z,
                    hi.x+s*.884,hi.y-5.622,hi.z-.513);
            }
            case COOK,REEF->{
                boolean reef=f.task()==BellCrew.Task.REEF;
                d.push(lo.x,lo.y-.253,lo.z-.496);
                turn(d,n,dark,-2.842,1.873,-2.511,2.456,1.093,3.12);
                turn(d,n,GOLD,.785,3.183,1.272,3.178,1.318,2.76);
                turn(d,n,reef?SEA:0xf3a447,1.067,2.868,1.22,0);
                d.pop();
                if(reef){
                    d.push(hi.x,hi.y,hi.z-.231).lean(s*.381);
                    oval(d,SKY,0,0,0,2.62,.918,.848,7);
                    d.box(-s*2.42,0,0,.736,2.436,.273,TEAL);
                    d.box(s*1.318,.154,-.851,.442,.432,.202,DEEP);
                    d.pop();
                }else{
                    rod(d,OXIDE,.634,hi.x,hi.y+2.194,hi.z,mid.x,mid.y-2.891,mid.z-.182);
                    oval(d,COPPER,mid.x,mid.y-2.94,mid.z,1.419,.648,1.414,6);
                }
            }
            default->{return false;}
        }
        return true;
    }
    private static void ring(FairPaint d,double r,int c,int n){
        turn(d,n,c,-.518,r-.638,-.432,r,.443,r,.53,r-.633,-.518,r-.638);
    }
    static final int BRONZE=0xba7336;
}

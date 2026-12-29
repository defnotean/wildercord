package dev.wildercord.client.oathhold;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

import dev.wildercord.world.sites.oathhold.SillFolk;
import org.joml.Vector3f;
import static dev.wildercord.client.oathhold.CrownWorkshop.PAIR;

/** Repeated trades share a silhouette, with small local differences
 * in fabric, the side of the clasp and the flowers worked into a hat. */
final class WindowDress {
    private WindowDress(){}
    private static final int[] CLOTH={
        0xab1c2b,0x910833,0x185b37,0x76302b,0x097374,0x163398,0x155386,0x710b6c,0x532470,
        0x233ca9,0xb5212e,0xa60835,0x193967,0x146645,0x113798};
    private static final int[] HEM={
        0xffbc4a,0xee2754,0x77bf48,0xe48143,0x35cbaf,0x3a8ef7,0x37a7be,0xda469c,0xa858ce,
        0x737eff,0xf2b48c,0xfa394b,0xb21b34,0x9ccc52,0xd5323c};
    static final int WALNUT=0x552131,SADDLE=0x9b4d2d,LINEN=0xffdfab,JADE=0x42b964,STRAW=0xe79a36;
    static int cloth(SillFolk f){
        int c=CLOTH[f.job().ordinal()];
        return switch((f.id()+f.shop().seed())%3){
            case 0->brighten(c,22);
            case 1->tone(c,215);
            default->c;
        };
    }
    static int trim(SillFolk f){return HEM[f.job().ordinal()];}
    static void wear(FairPaint d,LampHands h,SillFolk f,int k){
        int c=cloth(f),edge=trim(f);
        double t=h.t();
        d.push(0,11.4+h.lift(),0).rotate(h.spine());
        tunic(d,h,f,c,edge,k);
        if(f.buyer())ErrandBasket.pack(d,h,f,c,k);
        d.pop();
        var top=h.spine().transform(new Vector3f(0,11.85F,0));
        d.push(top.x,11.4+h.lift()+top.y,top.z).rotate(h.gaze());
        d.push(0,switch(f.job()){
            case INK,MUSIC,CASH->.838;
            case FISH,IRON,HORSE,CLOTH->.416;
            default->0;
        },0);
        cap(d,f,t,c,edge,k);
        d.pop();
        d.pop();
    }

    private static void tunic(FairPaint d,LampHands h,SillFolk f,int c,int edge,int k){
        double drift=h.speed()*sin(h.stride());
        int belt=f.buyer()?WALNUT:c;
        d.box(0,.976,0,10.5,1.614,7.64,belt);
        d.box(0,.422,0,10.61,.377,7.776,edge);
        if(k>0){
            d.box(-.118,.942,-4.119,2.523,1.715,.601,GOLD);
            d.box(-.118,.942,-4.476,1.496,.906,.232,belt);
        }
        boolean cloth=switch(f.job()){
            case BREAD,HORSE,IRON,LUNCH,TEA,BLOOMS->true;
            default->false;
        };
        if(cloth){
            int bib=f.job()==SillFolk.Job.IRON || f.job()==SillFolk.Job.HORSE?SADDLE:
                f.job()==SillFolk.Job.TEA || f.job()==SillFolk.Job.BLOOMS?LINEN:c;
            d.box(0,4.383,-3.889,7.912,6.291,.531,bib);
            for(int s:PAIR){
                beam(d,c,1.411,.712,s*3.869,10.51,-3.681,s*2.757,6.257,-4.052);
                if(k>0)d.box(s*2.902,6.726,-4.483,.729,.752,.54,GOLD);
            }
            d.push(0,.592,-3.669).tip(-.121-.146*h.speed()).lean(.061*drift);
            d.box(0,-1.86,0,8.813,3.773,.62,bib);
            d.box(0,-3.272,-.323,8.997,.606,.317,edge);
            d.pop();
            if(k>0){
                d.box(-.978,3.086,-4.381,4.431,1.913,.512,SADDLE);
                d.box(-.978,3.736,-4.682,4.56,.396,.389,GOLD);
                for(int i=0;i<3;i++)d.box(i*1.057-1.918,4.823,-4.368,.431,2.013+i*.362,.397,i==1?edge:LINEN);
            }
        }else{
            // High collar and split shoulder mantle. The tail clears
            // the swept knee on the street.
            d.box(0,9.23,.236,11.238,2.859,8.547,c);
            d.box(0,8.088,.214,11.527,.531,8.826,edge);
            for(int s:PAIR){
                d.box(s*5.342,9.246,.319,3.667,2.449,6.464,c);
                beam(d,edge,1.218,.662,s*3.994,9.495,-4.197,s*1.018,6.069,-4.117);
                if(k>0)beam(d,GOLD,.314,.414,s*4.376,9.46,-4.622,s*1.188,5.87,-4.498);
                d.push(s*3.172,-.057,.026).tip(-.203+.172*drift*s).lean(s*.243);
                d.box(0,-2.219,0,4.306,4.856,7.707,c);
                d.box(0,-4.289,0,4.393,.57,7.831,edge);
                d.pop();
            }
            d.push(0,6.417,-4.496).lean(PI*.25);
            d.box(0,0,0,1.73,1.73,.626,GOLD);
            d.box(0,0,-.425,1.1,1.1,.35,edge);
            d.pop();
        }
        if(k>0){
            int s=(f.id()+f.shop().seed())%2==0?-1:1;
            d.box(s*4.814,.744,-2.713,2.32,3.725,3.597,WALNUT);
            d.box(s*4.814,1.656,-4.42,2.582,1.699,.534,SADDLE);
            d.box(s*4.814,1.04,-4.724,.668,.869,.374,GOLD);
        }
    }

    static void flower(FairPaint d,int color,int k){
        if(k==0){d.box(0,0,0,2.726,2.324,2.133,color);return;}
        for(int j=0;j<5;j++){
            d.push(0,0,0).lean(j*2*PI/5);
            d.push(0,.897,0).tip(.472);
            d.box(.043,0,0,1.346,1.779,1.038,j%2==0?color:brighten(color,57));
            d.pop();d.pop();
        }
        d.push(0,0,-.68).lean(.51);d.box(0,0,0,1.226,1.213,1.043,GOLD);d.pop();
    }
    private static void leaf(FairPaint d,int s,double x,double y,double z,double t,int k){
        plume(d,JADE,0xa9d351,x,y,z,x+s*(3.516+.231*sin(t*.214)),y+3.533,z-.515,2.692,.153*s,k>0);
        if(k>0)plume(d,0x5e9e32,0xc4e138,x,y,z,x+3.31*s,y+1.084,z-1.43,1.853,.116*s,false);
    }

    private static void cap(FairPaint d,SillFolk f,double t,int c,int edge,int k){
        int s=f.shop().colour()==0?1:-1;
        double flap=.218*sin(t*.211+f.id());
        switch(f.job()){
            case BREAD,LUNCH->{
                double r=f.job()==SillFolk.Job.BREAD?1:.815;
                d.box(0,7.368,0,10.713,2.046,10.53,LINEN);
                d.box(0,6.721,-.193,10.868,.335,10.914,SNOWCAP);
                d.push(.264*s,8.148,-.12).lean(.109*s).scale(1,r,1);
                d.box(0,.942,0,11.033,2.388,10.699,SNOWCAP);
                if(k>0)for(int j=-1;j<=1;j++){
                    d.push(j*3.843,1.027,0).lean(-j*.192);
                    d.box(0,0,0,4.391,j==0?4.617:3.821,11.662,j>0?0xffeac6:SNOWCAP);
                    d.pop();
                }
                d.pop();
            }
            case IRON->{
                d.box(0,7.212,0,10.342,1.601,10.453,WALNUT);
                for(int i:PAIR){
                    d.push(i*2.321,7.427,-5.274).yaw(PI);
                    d.push(0,0,0).tip(PI*.5);
                    turn(d,7,0x112440,-.102,1.625,.356,1.626,.364,0);d.pop();
                    halo(d,1.723,.463,8);
                    d.box(.35,.585,.463,1.219,.368,.387,0x85f8fd);
                    d.pop();
                }
            }
            case FISH,ROWER,PORTER->{
                d.box(0,7.237,.05,10.582,2.383,10.648,c);
                d.box(0,6.538,.05,10.827,.578,10.794,f.job()==SillFolk.Job.PORTER?GOLD:edge);
                if(f.job()==SillFolk.Job.PORTER){
                    d.box(0,6.332,-5.936,10.838,.427,2.629,c);
                    d.push(0,7.337,-5.368).lean(PI*.25);
                    d.box(0,0,0,1.486,1.486,.331,GOLD);d.pop();
                }else{
                    d.box(3.815*s,7.061,4.678,2.641,2.229,3.113,edge);
                    for(int j:PAIR)plume(d,c,edge,3.815*s,7.1,4.943,(6.243+j)*s,4.831+j*1.514+flap,6.362,1.561,.351*s,k>0);
                }
            }
            case INK,HORSE,BLOOMS->{
                boolean straw=f.job()==SillFolk.Job.BLOOMS;
                boolean book=f.job()==SillFolk.Job.INK;
                d.push(0,7.16,0).lean((book?.079:.133)*s);
                double r=straw?8.292:book?5.891:7.32;
                turn(d,10,straw?STRAW:c,-.641,5.018,-.236,r,.097,r,.604,5.693,book?4.577:2.632,book?6.316:4.15,book?4.577:2.632,0);
                rim(d,.127,r+.031,.372,.136,straw?LINEN:edge,10);
                rim(d,1.127,5.614,.642,.189,straw?c:GOLD,10);
                if(book){
                    d.push(0,2.493,-6.252).yaw(PI);
                    for(int i=0;i<3;i++){
                        d.push(0,0,0).lean(i*PI/3);
                        d.box(0,0,0,.444,3.304,.599,GOLD);d.pop();
                    }
                    d.pop();
                }else if(straw){
                    leaf(d,s,3.781*s,1.241,-4.047,t,k);
                    d.push(3.772*s,1.258,-4.486);
                    flower(d,edge,k);d.pop();
                }else plume(d,LINEN,GOLD,3.344*s,1.027,-4.654,7.447*s,5.899+flap,-4.156,2.415,-.487*s,k>0);
                d.pop();
            }
            case CASH,MUSIC->{
                d.box(0,7.302,0,10.777,2.147,10.942,c);
                d.box(0,6.566,-.111,10.812,.693,10.996,GOLD);
                d.push(.392*s,8.33,.152).lean(.251*s);
                d.box(0,.51,.129,9.846,2.87,9.795,edge);
                d.box(s*4.676,-.473,.516,4.772,2.365,6.773,c);
                if(k>0)tassel(d,GOLD,6.491*s,-.713,-.3,3.087,.32*s+flap);
                d.pop();
                d.push(-1.788*s,8.292,-5.467);
                oval(d,GOLD,0,0,0,1.472,1.454,.433,8);
                oval(d,c,.592,.353,-.286,1.186,1.131,.397,7);
                d.pop();
                if(k>0 && f.job()==SillFolk.Job.MUSIC){
                    for(int i:PAIR){d.push(1.964*i,4.397,-5.328).yaw(PI);halo(d,1.377,.188,8);d.pop();}
                    d.box(0,4.555,-5.422,1.391,.218,.198,COPPER);
                }
            }
            default->{
                boolean herb=f.job()==SillFolk.Job.TEA;
                d.box(0,7.173,.043,10.461,1.191,10.438,c);
                if(herb || f.job()==SillFolk.Job.READER){
                    oval(d,herb?0xf3e5dc:WALNUT,-1.306*s,8.522,3.601,2.896,2.612,2.889,8);
                    d.box(-1.438*s,7.914,3.513,5.808,.546,5.917,edge);
                }
                if(herb)leaf(d,s,3.944*s,6.802,-3.654,t,k);
                else{
                    d.push(3.573*s,7.058,-4.791).lean(.273*s);
                    flower(d,f.job()==SillFolk.Job.READER?GOLD:edge,k);d.pop();
                    if(k>0){
                        d.push(4.824*s,6.789,-2.784).scale(.793);
                        flower(d,CLARET,k);d.pop();
                    }
                }
                for(int j:PAIR){
                    d.box(5.263*j,3.919,-1.771,.392,2.633,.396,COPPER);
                    d.box(5.273*j,2.61,-1.769,.759,.937,.715,GOLD);
                }
            }
        }
    }
}

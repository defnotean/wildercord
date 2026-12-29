package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.MarketHand;
import dev.wildercord.world.sites.oathhold.LastBasket;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.MarketCarving.*;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static dev.wildercord.world.sites.oathhold.MarketHand.Role.*;
import static java.lang.Math.*;

/** Twelve covered scales fastened to the real posts in Herring Hall.
 * Forward is towards the public aisle. The two actual weights swing
 * towards the active paddle. Only this visitor's mark stops the beam. */
final class HerringLight {
    private HerringLight(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(eye.x-home.getX()-712)>156 || abs(eye.z-home.getZ()-MarketHand.ROW)>104)return;
        var level=mc.level;
        var card=LastBasket.read(mc.player);
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        KnifeRack.submit(ctx,mc,home,mat,card,night);
        for(int k=0;k<MarketHand.STALLS;k++){
            var f=MarketHand.by(k,SCALES);
            var base=home.offset(f.centre(),1,MarketHand.ROW+7*f.side());
            double x=base.getX()+.5,z=base.getZ()+.5,y=base.getY();
            double r=eye.distanceToSqr(x,y+3,z);
            if(r>84*84 || !camera.cullFrustum.isVisible(new AABB(x-6,y,z-9,x+6,y+10,z+9)))continue;
            var hook=base.above(5);
            if(!level.hasChunkAt(hook) || !level.getBlockState(hook).is(Blocks.STRIPPED_SPRUCE_WOOD) ||
                !level.getBlockState(base.west(4)).is(Blocks.GOLD_BLOCK) ||
                !level.getBlockState(base.east(4)).is(Blocks.GOLD_BLOCK))continue;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            int side=card.decision(k),detail=r<20*20?2:r<42*42?1:0;
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,ink)->{
                var d=new FairPaint(pose,ink);
                d.stallLight(night);
                d.push(0,0,0).yaw(f.side()>0?PI:0);
                draw(d,f,side,t,detail,night);
                d.pop();
            });
            stack.popPose();
        }
    }

    static double tip(MarketHand f,int who,double t){
        if(who==3)return 0;
        if(who>0)return f.side()*(who==1?-.191:.191);
        return f.side()*(f.peer(EAST).call(t)-f.peer(WEST).call(t))*.192+.022*sin(.164*t);
    }

    private static void balance(FairPaint d,MarketHand f,int who,double t,int detail){
        double angle=tip(f,who,t);
        int sides=detail==2?14:8;
        turn(d,sides,GOLD,0,.396,.142,.344,.27,.169,.466,.117,1.371,.106,1.561,.161,1.681,.091);
        d.push(0,1.483,0).lean(angle);
        for(int s:SIDE){
            int colour=s==f.side()?PAPRIKA:AZURE;
            bend(d,GOLD,.107,.092*s,0,0,.511*s,.051,0,.878*s,-.057,0,1.249*s,.031,0);
            d.push(1.232*s,0,0).lean(-angle);
            if(detail>0)oval(d,COPPER,0,0,0,.116,.089,.096,6);
            for(int j=0;j<3;j++){
                double a=j*2*PI/3+.614;
                rod(d,GOLD,.021,0,0,0,.482*sin(a),-.871,.482*cos(a));
            }
            turn(d,sides,GOLD,-1.168,.079,-1.124,.247,-.897,.504,-.865,.443,-1.026,.246,-1.068,0);
            rim(d,-.876,.534,.075,.046,CANDLE,sides);
            if(detail>0)turn(d,9,colour,-1.024,.161,-.897,.243,-.84,.139,-.735,.113,-.683,0);
            d.pop();
        }
        d.push(0,0,0).tip(PI/2);
        turn(d,sides,COPPER,-.14,.338,.117,.372,.131,.288);
        turn(d,sides,LINEN,.135,.293,.143,0);d.pop();
        rod(d,PAPRIKA,.064,0,-.096,.16,0,.229,.16);
        if(detail>0){
            d.push(0,0,.173).lean(PI/4);
            d.box(0,0,0,.126,.126,.023,CHERRY);d.pop();
        }
        d.pop();
        d.box(0,1.911,0,.115,.356,.119,OXIDE);
        if(detail>0)glint(d,0,2.121,0,.232,GOLD);
    }

    // A house can be recognised from either end of the hall, before
    // the visitors' red and blue flags turn to show the final verdict.
    private record Livery(int tile,int pillar,int weave,int cut){}
    private static final Livery[] HOUSES={
        new Livery(0x067e74,0xe62926,0x2769b9,0),  // sponge
        new Livery(0xad4820,0x164953,0x098688,1),  // copper
        new Livery(0x2c76c3,0x163979,0x48abce,3),  // last ice
        new Livery(0x6d9330,0xae3f21,0xc75b19,2),  // pumpkin
        new Livery(0x393966,0x792035,0x634193,3),  // chain
        new Livery(0x215fc4,0x315384,0x184589,0),  // silver
        new Livery(0x417f39,0x176560,0x69993c,2),  // kelp
        new Livery(0xd28710,0x881929,0xc1351d,3),  // leaf
        new Livery(0x703c98,0x213a6f,0x109f9d,1),  // lantern
        new Livery(0xb83257,0x21635a,0xb61748,2),  // melon
        new Livery(0xcc651f,0x54282f,0xd88313,1),  // straw
        new Livery(0x9c152b,0xa51818,0xc72a22,0)   // red
    };

    static int grip(int lot){return HOUSES[lot].tile();}

    private static void finial(FairPaint d,Livery l){
        int tile=l.tile();
        switch(l.cut()){
            case 0 -> {
                stem(d,tile,1,8,-.717,.001,0,.179,-.263,.12,0,.329,-.1,.521,0,.273,.207,.81,0,.24,.609,.767,0,.188,.77,.474,0,.131,.658,.264,0,.06);
                stem(d,CREST,.71,6,-.73,.05,.215,.061,-.39,.32,.222,.109,-.236,.797,.141,.112,.191,1.029,.11,.078,.56,.893,.097,.042);
                oval(d,PEARL,.69,.312,.061,.167,.163,.148,8);
            }
            case 1 -> {
                turn(d,8,tile,.035,.37,.46,.531,.79,.326,.99,.106);
                rim(d,.409,.581,.096,.05,CANDLE,8);
                turn(d,8,GOLD,.906,.284,1.021,.218,1.623,.019);
            }
            case 2 -> {
                for(int i=-2;i<=2;i++){
                    d.push(0,0,0).lean(.489*i);
                    plume(d,i%2==0?tile:brighten(tile,94),GOLD,0,0,0,0,1.37-.111*abs(i),0,.449,.134,false);
                    d.pop();
                }
                turn(d,7,GOLD,0,.417,.287,.311,.461,.079);
            }
            default -> {
                d.push(0,.762,0).tip(PI/2);
                turn(d,12,GOLD,-.094,.519,-.088,.766,.082,.766,.076,.534,-.094,.519);
                d.pop();
                d.push(0,.779,0).lean(PI/4);
                d.box(0,0,0,.484,.484,.375,tile);
                d.box(0,0,0,.236,.236,.39,CANDLE);d.pop();
                turn(d,6,GOLD,1.433,.199,1.897,.017);
            }
        }
    }

    private static double ridge(int cut,int i){
        double u=i/7.;
        return switch(cut){
            case 1 -> 8.437-2.541*u;
            case 2 -> 7.526-1.846*u*u+(i==7?.629:0.);
            case 3 -> 8.311-2.86*pow(u,.63)+(i>=6?(i-5)*.423:0.);
            default -> 7.912-2.19*pow(u,.756)+(i==7?.271:0.);
        };
    }

    // Stepped ridge tiles under a bowed gold eave. Each roof breaks
    // out from the old striped awning at the back of the stand.
    private static void roof(FairPaint d,int detail,Livery house){
        int tile=house.tile();
        double top=ridge(house.cut(),0);
        for(int s:SIDE){
            double prev=top;
            for(int i=0;i<7;i++){
                double u=i*.779,v=u+.779;
                double y=ridge(house.cut(),i+1);
                double a=.5*(u+v);
                d.push(a*s,(prev+y)*.5,-.67).lean(atan2(y-prev,v-u)*s);
                double w=hypot(v-u,y-prev);
                d.box(0,0,0,w+.172,.269,4.63,i%2==0?tile:brighten(tile,23));
                d.box(0,-.224,1.976,w+.144,.289,.462,tone(house.pillar(),i%2==0?164:202));
                d.box(0,.047,2.361,w+.054,.171,.134,tone(tile,161));
                d.box(0,-.137,2.349,w+.104,.122,.133,GOLD);
                if(detail>0){
                    d.box(0,.188,2.294,w+.071,.12,.244,brighten(tile,73));
                    d.box(w*.417*s,.213,0,.122,.101,4.732,tone(tile,151));
                }
                d.pop();
                prev=y;
            }
            if(detail>0){
                d.push(0,0,0);
                stem(d,COPPER,.78,6,.21*s,6.963,1.481,.214,1.123*s,6.219,1.527,.248,2.581*s,5.941,1.523,.184,4.629*s,5.729,1.485,.131);
                d.pop();
            }
        }
        d.box(0,top,-.412,.407,.339,5.108,GOLD);
        if(detail>0){
            d.push(0,top+.13,1.359);
            finial(d,house);
            turn(d,9,GOLD,-.157,.688,-.051,.733,.086,.422);d.pop();
        }
        d.box(0,5.511,1.213,9.961,.274,.293,OXIDE);
        d.box(0,5.691,1.298,9.361,.096,.293,GOLD);
    }

    static void streamer(FairPaint d,int fabric,double t,boolean fine){
        double y=0,z=0;
        int steps=fine?6:2;
        for(int i=1;i<=steps;i++){
            double q=i/(double)steps;
            double v=-1.838*q,w=q*.227*sin(t*.068+3.174*q);
            d.panel(d.pos(-.437,y,z),d.pos(-.437,v,w),d.pos(.437,v,w),d.pos(.437,y,z),
                i==1?tone(fabric,176):i==steps?brighten(fabric,31):fabric);
            y=v;z=w;
        }
        for(int h:SIDE){
            var corner=d.pos(h*.437,y-.451,z-.05);
            d.panel(d.pos(0,y,z),d.pos(h*.437,y,z),corner,corner,fabric);
            rod(d,CANDLE,.045,0,y+.092,z+.02,h*.437,y-.329,z-.018);
        }
        if(fine){
            double a=.136*sin(t*.068+1.905)+.047;
            bend(d,LINEN,.079,-.336,-1.141,a,-.141,-.971,a,0,-1.106,a,.111,-.946,a,.364,-1.032,a);
        }
    }

    // The three heraldic fish mark the entrance and the two end
    // lots. Inland houses hang their wares in pairs of enamel wings.
    static void pendant(FairPaint d,MarketHand f,int detail){
        int i=f.lot();
        if(i==0 || i==5 || i==11){
            d.push(0,-1.052,0).scale(2.155,2.049,1.36);
            fish(d,i==11,true,detail);
            d.pop();
            return;
        }
        var l=HOUSES[i];
        int wing=brighten(l.tile(),29);
        for(int s:SIDE){
            d.push(0,-1.352,0).scale(s,1,1);
            for(int j=0;j<3;j++){
                int color=j==0?GOLD:j==1?wing:brighten(wing,86);
                if(detail>0){
                    plume(d,color,CANDLE,.67,-.206,0,2.295-.169*j,1.024-.389*j,-.073*j,.309,.174,detail>1);
                }else{
                    rod(d,color,.164,.673,-.221,0,2.246-.159*j,.991-.381*j,-.076*j);
                }
            }
            d.pop();
            if(detail>0){
                d.box(.517*s,-.309,0,.044,.677,.043,GOLD);
                d.push(.551*s,-.477,0).lean(PI/4);
                d.box(0,0,0,.174,.174,.155,CANDLE);
                d.pop();
            }
        }
        d.push(0,-1.766,.103).scale(i==7?1.49:1.133);
        goods(d,i,detail);d.pop();
    }

    private static void crest(FairPaint d,MarketHand f,int winner,double t,int detail){
        double sway=.044*sin(t*.067+f.lot());
        d.push(0,5.639,1.609).tip(sway);
        for(int s:SIDE){
            int dye=winner==3?0xe39012:(winner==0?s==f.side():winner==1)?PAPRIKA:AZURE;
            rod(d,GOLD,.066,1.533*s,.031,0,1.419*s,-.581,0);
            d.push(s*3.166,0,.032).tip(s*.038*sin(t*.11));
            streamer(d,dye,t+s*3.2,detail>0);
            d.pop();
        }
        pendant(d,f,detail);
        if(detail>0){
            for(int s:SIDE){
                stem(d,GOLD,1,6,0,-1.851,0,.04,.628*s,-1.935,0,.07,1.391*s,-1.701,0,.078,
                    1.636*s,-1.829,0,.069,1.562*s,-1.967,0,.043,1.409*s,-1.918,0,.016);
            }
            if(winner!=0)glint(d,-.521,-.442,.272,.18+.049*sin(t*.14),LINEN);
        }
        d.pop();
    }
    private static void cloth(FairPaint d,int strips,int tint){
        for(int j=0;j<strips;j++){
            int c=j%2==1?LINEN:tint;
            double x=(j-(strips-1)*.5)*.333;
            d.box(x,1.03,0,.333,.07,1.117,c);
            d.box(x,.852,.549,.333,.373,.049,tone(c,211));
        }
        d.box(0,.664,.555,strips*.333,.034,.061,GOLD);
    }
    private static void trestle(FairPaint d,MarketHand f,int side,double t,int detail,boolean night){
        double swing=.047*t+f.lot();
        for(int s:SIDE){
            d.push(s*4,0,0);
            d.box(0,2.5,0,1.053,3.03,1.048,s<0?HOUSES[f.lot()].pillar():tone(HOUSES[f.lot()].pillar(),226));
            for(int j=0;j<2;j++){
                double y=j==0?1.143:3.835;
                d.box(0,y,0,1.167,.207,1.178,COPPER);
                d.box(0,y+.078,0,1.207,.084,1.217,GOLD);
            }
            if(detail>0){
                d.box(0,2.652,.558,.065,2.117,.079,GOLD);
                for(int k:SIDE){
                    bend(d,GOLD,.073,0,1.871,.556,k*.449,1.482,.553);
                    bend(d,GOLD,.117,0,3.558,.561,k*.474,3.067,.557);
                    bend(d,CANDLE,.071,0,2.662,.584,k*.192,2.881,.591);
                }
                d.box(0,4.537,0,1.291,.129,1.281,OXIDE);
                d.box(0,4.399,0,1.334,.176,1.394,GOLD);
            }
            d.pop();
            d.push(s*3.522,0,1);
            cloth(d,6,f.side()==s?CHERRY:AZURE);
            d.push(-s*.322,1.077,0).yaw(s*.139).scale(.566,.539,.445);
            if(detail==0){
                turn(d,7,REED,0,.715,.82,1,.862,0);
            }else if(s==f.side())catchOfDay(d,f.lot()%2!=0,detail);
            else{
                willow(d,detail);
                d.push(0,.911,0).scale(.939);
                goods(d,f.lot(),detail);
                d.pop();
            }
            d.pop();
            if(detail!=0){
                d.push(s*.505,1.084,0).scale(.669);
                herb(d,detail);
                d.pop();
                for(int j=0;j<3;j++)
                    d.box(s*.342,.338+j*.146,.55,.815,.114,.072,j%2==0?REED:COPPER);
                d.push(s*1.478,1,0);
                d.box(0,.319,0,.548,.664,.544,OXIDE);
                glow(d);
                d.box(0,.358,0,.521,.529,.573,0xffcb55);
                d.box(0,.361,0,.592,.467,.494,CANDLE);
                if(detail==2)glint(d,.019,.39,.318,.144+.024*cos(swing),PEARL);
                d.stallLight(night);
                for(int k:SIDE)for(int h:SIDE)d.box(k*.283,.311,h*.29,.046,.683,.067,DARK);
                turn(d,8,COPPER,.678,.507,.873,.163,1.041,.094);
                d.pop();
            }
            d.pop();
        }

        d.push(0,0,-2);
        cloth(d,15,HOUSES[f.lot()].weave());
        d.push(0,1.094,0);
        balance(d,f,side,t,detail);d.pop();
        d.pop();
    }

    // Each half of the rope goes as far as the middle of the street.
    // No low panels cross the procession behind the marlin.
    private static void rope(FairPaint d,double t,int detail,int lot){
        double z=0,y=6.663;
        for(int j=1;j<=7;j++){
            double w=j,h=6.663-1.13*j*(14-j)/49.;
            rod(d,OXIDE,.054,-4.876,y,z,-4.876,h,w);
            if(j%2==0){
                d.push(-4.876,h,w).yaw(PI*.5).tip(.077*sin(t*.058+j*.39)).scale(.48);
                streamer(d,(j/2+lot)%2==0?PAPRIKA:MARINE,t+j,detail>0);
                d.pop();
            }else if(j==3 || j==7 && lot<6){
                d.push(-4.876,h,w).lean(.11*sin(t*.053+j));
                d.box(0,-.216,0,.061,.436,.056,OXIDE);
                turn(d,8,GOLD,-.907,.12,-.835,.233,-.521,.249,-.406,.157);
                turn(d,8,PAPRIKA,-.813,.253,-.714,.313,-.571,.279,-.51,.243);
                if(detail>0)tassel(d,CANDLE,0,-.89,0,.523,.112*sin(.083*t));
                d.pop();
            }
            z=w;y=h;
        }
    }
    // A turned hoop projects over the street. Anyone arriving from
    // the west or the village can read the lot before seeing its stall.
    static void bracket(FairPaint d,MarketHand f,double t,int detail){
        double a=f.side()*4.083;
        d.push(a,4.928,.569).yaw(PI*.5);
        d.box(-1.633,0,0,3.287,.143,.186,OXIDE);
        d.box(-1.618,.052,0,3.362,.073,.213,GOLD);
        if(detail>0){
            bend(d,COPPER,.111,0,-.97,0,-.441,-.814,0,-.816,-.423,0,-1.76,0,0);
            d.push(-3.199,.004,0).lean(PI/4);
            d.box(0,0,0,.291,.29,.273,CANDLE);d.pop();
        }
        d.push(-2.381,0,0).tip(.077*sin(t*.064+f.lot()));
        d.box(0,-.219,0,.071,.456,.092,GOLD);
        d.push(0,-1.261,0).yaw(.176*sin(t*.039+f.lot()));
        int n=detail>1?18:10;
        d.push(0,0,0).tip(PI/2);
        turn(d,n,GOLD,-.073,.833,-.076,.939,.067,.937,.068,.837,-.073,.833);
        if(detail>1)rim(d,0,.972,.032,.026,HOUSES[f.lot()].weave(),n);
        d.pop();
        d.push(0,-(f.lot()==5 || f.lot()==11?.229:.392),0).scale(.74);
        goods(d,f.lot(),detail>1 && f.lot()!=5 && f.lot()!=11?1:0);d.pop();
        if(detail>0){
            d.box(0,-.838,0,.419,.064,.373,COPPER);
            tassel(d,HOUSES[f.lot()].pillar(),0,-.901,0,.381,.103*cos(t*.071));
        }
        d.pop();d.pop();d.pop();
    }
    static void draw(FairPaint d,MarketHand f,int side,double t,int detail,boolean night){
        roof(d,detail,HOUSES[f.lot()]);
        crest(d,f,side,t,detail);
        trestle(d,f,side,t,detail,night);
        if(detail>0)bracket(d,f,t,detail);
        if(f.lot()%6!=2 && f.lot()%6!=3){
            d.push(0,0,0);
            // South and north meet over the same brick.
            if(f.side()>0)d.scale(-1,1,1);
            rope(d,t+f.lot()%6*27,detail,f.lot());
            d.pop();
        }
    }
}

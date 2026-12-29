package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.Berth;
import dev.wildercord.world.sites.oathhold.OathholdCitizenRules.Archetype;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;

/** Two straps on the hem above the lamp barrel. The relief faces both
 * the street and the shop, with the fine wirework cut away at distance. */
final class BerthSign {
    private BerthSign(){}
    private static final int CHALK=0xfff8dd, SEA=0x46ced5, RUBY=0xf4453d, LEAF=0x9fd452;
    private static final int[] SIDES={-1,1};

    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(abs(abs(eye.z-home.getZ())-246)>70 || abs(eye.x-home.getX()-703)>260 ||
                abs(eye.y-home.getY()-4)>48)return;
        var level=mc.level;
        boolean night=Playbill.night(level.getOverworldClockTime());
        double t=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        HarbourRigging.submit(ctx,mc,home,mat,t,night);
        for(var h:Berth.LOTS){
            // The fifth of a block towards the door clears both rigging
            // posts at the southern houses, even from lantern height.
            int s=h.turn();
            double x=home.getX()+h.X(-3)+.5+s*.2,y=home.getY()+5,z=home.getZ()+h.Z(12)+.5;
            double r=eye.distanceToSqr(x,y-1,z);
            if(r>48*48 || !camera.cullFrustum.isVisible(new AABB(x-1,y-2,z-.5,x+1,y+.1,z+.5))
                    || !h.intact(level,home))continue;
            var stack=ctx.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            double roll=.038*sin(.08*t+h.x())+.012*cos(.144*t+h.z());
            ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                d.push(0,0,0).yaw(s>0?0:PI);
                draw(d,h.job(),r<19*19,roll);
                d.pop();
            });
            stack.popPose();
        }
    }

    private static void draw(FairPaint d,Archetype job,boolean near,double swing){
        d.preserveFaces();
        var paint=switch(job){
            case BAKER_COOK -> 0x71183c;
            case SCHOLAR_SCRIBE -> 0x272853;
            case FISHMONGER_SAILOR -> 0x0c3166;
            case CLOTHIER_TAILOR -> 0x274156;
            case CARPENTER_MASON -> 0x155039;
            case JEWELER_BANKER -> 0x373564;
            case ALCHEMIST_HERBALIST -> 0x35224d;
            case BLACKSMITH -> 0x612134;
            default -> 0x153b46;
        };
        d.box(0,-.019,0,.565,.065,.15,STEEL);
        d.push(0,-.035,0).tip(swing);
        for(int i:SIDES){
            d.box(.229*i,-.195,0,.064,.376,.066,GOLD);
            if(near)d.box(i*.229,-.103,0,.117,.097,.105,COPPER);
        }
        d.push(0,-1.045,0);
        d.box(0,.708,0,1.825,.102,.175,DARK);
        d.box(0,.627,0,1.679,.083,.16,GOLD);
        d.box(0,.08,0,1.576,1.08,.145,paint);
        d.box(0,-.501,0,1.387,.125,.151,paint);
        d.box(0,-.599,0,1.111,.11,.15,paint);
        d.box(0,-.691,0,.791,.084,.169,GOLD);
        if(near)for(int i:SIDES){
            d.box(.758*i,.078,0,.079,1.067,.179,COPPER);
            d.box(.752*i,.49,0,.11,.11,.21,CANDLE);
            d.box(.613*i,-.485,0,.157,.154,.184,COPPER);
        }
        for(int side:SIDES){
            d.push(0,0,0).yaw(side>0?0:PI);
            switch(job){
                case FISHMONGER_SAILOR -> herring(d,near);
                case ALCHEMIST_HERBALIST -> mortar(d,near);
                case BAKER_COOK -> bread(d,near);
                case CLOTHIER_TAILOR -> button(d,near);
                case SCHOLAR_SCRIBE -> ledger(d,near);
                case CARPENTER_MASON -> saw(d,near);
                case BLACKSMITH -> iron(d,near);
                case JEWELER_BANKER -> balance(d,near);
                case CITY_WATCHMAN -> watch(d,near);
                default -> {}
            }
            d.pop();
        }
        d.pop();
        d.pop();
    }

    /** Horizontal sections of a cut-out, lower edge first. */
    private static void chip(FairPaint d,int c,double z,double y,double a,double b,double h,double u,double v){
        d.panel(d.pos(a,y,z),d.pos(b,y,z),d.pos(v,h,z),d.pos(u,h,z),c);
    }

    private static void herring(FairPaint d,boolean near){
        d.push(0,.011,0).lean(.19);
        chip(d,CANDLE,.089,.152,-.13,.238,.416,-.238,-.144);
        chip(d,GOLD,.091,-.334,-.147,-.056,-.121,-.113,.174);
        chip(d,SEA,.103,-.074,-.393,.607,.083,-.39,.579);
        chip(d,SEA,.101,.079,-.397,.57,.263,-.032,.229);
        chip(d,CHALK,.112,-.254,-.066,.232,-.064,-.393,.56);
        for(int s:SIDES){
            d.push(-.35,0,0).scale(1,s,1);
            chip(d,GOLD,.119,-.017,-.224,.065,.275,-.313,-.237);
            d.pop();
        }
        d.box(.338,.095,.135,.122,.121,.061,STEEL);
        if(near){
            d.box(.36,.116,.172,.046,.044,.018,CHALK);
            chip(d,0x158aa0,.132,-.125,-.23,-.163,.053,-.007,.103);
            d.line(.177,.139,.14,.16,-.111,.14,.02,CHALK);
            for(int j=0;j<3;j++)d.box(-.17+j*.106,.134,.136,.046,.061,.025,CHALK);
        }
        d.pop();
    }

    private static void mortar(FairPaint d,boolean near){
        d.push(-.228,.222,.098).lean(.698);
        d.box(0,0,0,.138,.741,.049,CANDLE);
        if(near)d.box(0,.297,.027,.213,.121,.055,GOLD);
        d.pop();
        d.line(.121,.068,.135,.327,.48,.135,.027,LEAF);
        for(int s:SIDES){
            d.push(.231,.265,.138).lean(-s*.72);
            chip(d,s>0?LEAF:0x55c194,0,0,-.05,.05,.163,-.128,.116);
            chip(d,s>0?LEAF:0x55c194,.001,.163,-.128,.116,.308,-.045,.036);
            d.pop();
        }
        chip(d,CHALK,.157,-.335,-.229,.229,.035,-.456,.456);
        d.box(0,.072,.156,.982,.124,.093,GOLD);
        d.box(0,-.392,.133,.647,.147,.063,GOLD);
        if(near){
            chip(d,COPPER,.171,-.314,-.206,-.124,.002,-.408,-.279);
            d.box(.092,-.143,.181,.284,.064,.04,0x2d976d);
            d.box(.092,-.143,.188,.063,.237,.041,0x2d976d);
            d.box(0,.091,.21,.897,.042,.033,CANDLE);
        }
    }

    private static void bread(FairPaint d,boolean near){
        d.push(.028,-.117,0).lean(.126);
        d.box(0,.015,.107,1.213,.335,.07,COPPER);
        d.box(0,.135,.124,1.129,.33,.081,GOLD);
        d.box(0,.327,.126,.844,.127,.069,CANDLE);
        chip(d,CANDLE,.147,-.251,-.409,.409,-.13,-.577,.577);
        for(int k=-1;k<=1;k++){
            d.push(.278*k,.239,.187).lean(-.444);
            d.box(0,0,0,.086,.308,.038,OXIDE);
            if(near)d.box(.068,0,0,.044,.279,.046,CHALK);
            d.pop();
        }
        d.pop();
        if(near){
            for(int s:SIDES){
                d.line(.174*s,-.338,.169,.49*s,-.455,.169,.016,GOLD);
                for(int j=0;j<3;j++)d.box((.268+.092*j)*s,-.328-.04*j,.165,.061,.084,.026,CANDLE);
            }
        }
    }

    private static void button(FairPaint d,boolean near){
        // One of the buttons that taps against the line on wet nights.
        d.push(-.168,-.02,.088).tip(PI/2);
        int n=near?16:8;
        turn(d,n,GOLD,0,.434,.042,.419,.047,0);
        turn(d,n,RUBY,.051,.36,.053,0);
        if(near)rim(d,.058,.312,.016,.022,0x951736,n);
        d.pop();
        for(int a:SIDES)for(int b:SIDES)d.box(-.167+.12*a,.119*b,.16,.103,.104,.034,STEEL);
        d.line(-.533,-.453,.183,.546,.474,.183,.039,CHALK);
        if(near){
            d.line(-.286,-.117,.181,-.044,.113,.181,.026,GOLD);
            d.line(-.284,.117,.181,-.048,-.109,.181,.026,CANDLE);
            d.line(.352,.391,.188,.469,.534,.188,.018,CHALK);
            d.line(.469,.534,.188,.54,.47,.188,.018,CHALK);
            d.line(.466,.46,.211,.603,.215,.211,.023,RUBY);
            d.line(.603,.215,.211,.396,-.234,.211,.023,RUBY);
            d.line(.396,-.234,.211,.468,-.417,.211,.021,RUBY);
        }
    }

    private static void ledger(FairPaint d,boolean near){
        d.box(0,-.268,.098,1.157,.212,.054,RUBY);
        for(int s:SIDES){
            d.push(0,-.065,0).scale(s,1,1);
            chip(d,CHALK,.138,-.27,0,.547,.193,.004,.544);
            chip(d,CANDLE,.143,.192,.004,.544,.294,.246,.509);
            chip(d,COPPER,.151,-.257,.469,.535,.202,.469,.535);
            if(near)for(int k=0;k<3;k++)d.box(.238,-.167+k*.109,.157,.315,.035,.021,DARK);
            d.pop();
        }
        d.box(0,-.109,.179,.062,.516,.035,GOLD);
        d.push(.237,.157,0).lean(-.669);
        d.box(0,0,.178,.059,.957,.036,GOLD);
        chip(d,SEA,.203,-.11,-.05,.055,.167,-.154,.159);
        chip(d,SEA,.203,.166,-.154,.159,.461,-.017,.028);
        if(near)d.box(0,.186,.222,.026,.388,.027,CHALK);
        d.pop();
    }

    private static void saw(FairPaint d,boolean near){
        d.push(.015,.089,0).lean(-.531);
        chip(d,CHALK,.096,-.105,-.334,.678,.129,-.414,.691);
        d.box(-.437,.006,.114,.431,.471,.061,GOLD);
        d.box(-.482,.031,.162,.138,.239,.05,DARK);
        for(int j=0;j<6;j++){
            double x=-.218+j*.16;
            chip(d,CANDLE,.12,-.228,x-.02,x+.012,-.097,x-.098,x+.051);
        }
        if(near){
            d.box(.187,.079,.142,.956,.047,.025,SEA);
            d.box(-.315,.028,.162,.067,.071,.036,OXIDE);
        }
        d.pop();
        d.line(-.554,-.344,.124,-.214,-.108,.124,.036,COPPER);
        d.line(-.382,-.452,.124,-.112,-.273,.124,.035,GOLD);
    }

    private static void iron(FairPaint d,boolean near){
        chip(d,CHALK,.115,-.194,-.228,.268,.027,-.579,.534);
        d.box(.107,-.013,.112,.909,.175,.078,CHALK);
        d.box(.004,-.225,.116,.359,.213,.078,0x8eb9cb);
        chip(d,CHALK,.163,-.405,-.47,.468,-.261,-.153,.136);
        d.push(.139,.265,0).lean(.412);
        d.box(.124,0,.135,.913,.096,.065,GOLD);
        d.box(-.215,0,.142,.225,.364,.087,0xe86a33);
        if(near){
            d.box(-.211,-.143,.171,.271,.102,.057,CANDLE);
            d.box(-.203,.133,.171,.299,.057,.057,COPPER);
        }
        d.pop();
        if(near)for(int j=0;j<3;j++){
            d.push(-.239,.072,.147).lean(.399+j*.351);
            d.box(0,.221,0,.037,.205-.024*j,.024,GOLD);
            d.pop();
        }
    }

    private static void balance(FairPaint d,boolean near){
        d.box(0,.001,.117,.092,.874,.058,GOLD);
        d.box(0,-.413,.118,.471,.109,.061,GOLD);
        d.push(0,.275,.13).lean(.097);
        d.box(0,0,0,1.187,.078,.051,CANDLE);
        d.pop();
        for(int s:SIDES){
            d.push(.433*s,.275+.042*s,.118);
            for(int q:SIDES)d.line(0,0,.045,.203*q,-.487,.045,near?.016:.029,GOLD);
            chip(d,CHALK,.071,-.597,-.107,.107,-.453,-.251,.251);
            if(s>0){
                chip(d,RUBY,.079,-.443,-.014,.014,-.322,-.105,.105);
                chip(d,0xff9174,.08,-.321,-.105,.105,-.258,-.061,.061);
            }else{
                d.box(0,-.373,.071,.179,.153,.059,COPPER);
                if(near)for(int j=0;j<3;j++)d.box(0,-.418+j*.051,.089,.188,.026,.042,CANDLE);
            }
            d.pop();
        }
        if(near){
            d.push(0,.274,.182).lean(PI/4);
            d.box(0,0,0,.141,.141,.066,RUBY);
            d.pop();
        }
    }

    private static void watch(FairPaint d,boolean near){
        for(int s:SIDES){
            d.push(0,0,.107).lean(s*.894);
            d.box(0,.138,0,.086,.957,.062,CHALK);
            d.box(0,-.422,0,.353,.089,.066,GOLD);
            d.box(0,-.534,0,.116,.284,.074,COPPER);
            d.pop();
        }
        chip(d,GOLD,.155,-.491,-.05,.05,-.144,-.343,.343);
        chip(d,GOLD,.155,-.148,-.343,.343,.354,-.388,.388);
        chip(d,0x24449c,.167,-.381,-.029,.029,-.108,-.277,.277);
        chip(d,0x24449c,.167,-.116,-.277,.277,.278,-.308,.308);
        chip(d,CHALK,.178,-.256,-.05,.05,.456,-.059,.059);
        chip(d,CHALK,.18,-.036,-.235,.235,.058,-.238,.238);
        if(near){
            d.push(0,.026,.196).lean(PI/4);
            d.box(0,0,0,.161,.16,.041,RUBY);
            d.box(0,0,.036,.064,.063,.039,CANDLE);
            d.pop();
        }
    }
}

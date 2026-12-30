package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.FishRow;
import dev.wildercord.world.sites.oathhold.Playbill;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.DARK_OAK_LOG;
import static net.minecraft.world.level.block.Blocks.LANTERN;

/** Trade on the street side, the ledger's title on the way out.
 * An object from each account hangs clear of the raised thresholds.
 * Both sets of supports predate the addition of the work tables. */
final class FishSigns {
    private FishSigns(){}
    private static final int INK=0x1f2843, WHITE=0xffedce, JADE=0x65d3b3, RED=0xe74339,
        BLUE=0x2866c8, ASH=0xb1abb7, SKY=0x95cef1;
    private static final int[] SIDES={-1,1};

    static void submit(LevelRenderContext c,Minecraft mc,BlockPos home,Identifier mat){
        var cam=c.levelState().cameraRenderState;
        var eye=cam.pos;
        double y=home.getY();
        if(eye.y<y-6 || eye.y>y+18)return;
        var level=mc.level;
        boolean night=Playbill.night(level.getOverworldClockTime());
        for(var shop:FishRow.SHOPS){
            double x=home.getX()+533.5,z=home.getZ()+shop.z+.5;
            double distance=eye.distanceToSqr(x,y+6,z);
            var stack=c.poseStack();
            if(distance<48*48 && cam.cullFrustum.isVisible(new AABB(x-1,y+5,z-5,x+1,y+9,z+5))
                    && mounts(mc,home.offset(533,8,shop.z),true)){
                boolean fine=distance<22*22;
                stack.pushPose();
                stack.translate(x-eye.x,y-eye.y,z-eye.z);
                c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                    var d=new FairPaint(pose,out);
                    d.stallLight(night);
                    d.push(0,0,0).yaw(PI/2);
                    sign(d,shop,fine);
                    d.pop();
                });
                boolean front=eye.x>x;
                if(fine)BirdsongWalk.label(c,mc,0,5.584,.155,front?90:-90,
                    front?shop.sign():shop.title(),3.73F,.048F,0xfff0c7);
                stack.popPose();
            }

            double a=x-15,b=z+4*shop.side;
            if(eye.distanceToSqr(a,y+6,b)>17*17 ||
                    !cam.cullFrustum.isVisible(new AABB(a-5,y+5,b-1,a+5,y+8,b+1)) ||
                    !mounts(mc,home.offset(518,6,shop.z+4*shop.side),false))continue;
            stack.pushPose();
            stack.translate(a-eye.x,y-eye.y,b-eye.z);
            c.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,out)->{
                var d=new FairPaint(pose,out);
                d.stallLight(night);
                d.push(0,0,0).yaw(shop.side>0?PI:0);
                shelf(d,shop);
                d.pop();
            });
            stack.popPose();
        }
    }

    private static boolean mounts(Minecraft mc,BlockPos mid,boolean street){
        var level=mc.level;
        for(int s:SIDES){
            var hook=street?mid.offset(0,0,4*s):mid.offset(5*s,0,0);
            if(!level.hasChunkAt(hook) || !level.getBlockState(hook).is(DARK_OAK_LOG))return false;
            if(street && !level.getBlockState(hook.below(4)).is(LANTERN))return false;
        }
        return level.hasChunkAt(mid) && level.getBlockState(mid).isAir();
    }

    private static void sign(FairPaint d,FishRow f,boolean fine){
        int colour=switch(f){
            case SMOKEHOUSE->0x277698;
            case CUSTOMS->0x453893;
            case LINES->0x9b3022;
            case KETTLES->0xb94f16;
            case PIGMENTS->0x76399b;
            case PILOTS->0x146665;
            case WARDEN->0x2f457e;
            case OUTFITTERS->0x1d7560;
            case NAILS->0x743629;
            case PRAYER->0x83471b;
        };
        d.box(0,8.374,0,8.12,.261,.23,OXIDE);
        for(int s:SIDES){
            d.box(s*1.826,6.972,0,.078,2.84,.086,GOLD);
            d.box(s*1.826,8.394,0,.27,.381,.325,COPPER);
            d.box(s*2.087,5.593,0,.167,.681,.257,GOLD);
            if(fine){
                d.line(s*3.57,8.36,0,s*1.84,7.24,0,.066,COPPER);
                d.box(s*1.826,6.83,0,.206,.206,.207,WHITE);
            }
        }
        d.box(0,5.585,0,4.22,.719,.207,GOLD);
        d.box(0,5.585,0,4.037,.618,.28,INK);
        d.push(0,6.953,0);
        d.box(0,0,0,2.876,1.947,.16,colour);
        d.box(0,.001,0,2.065,2.19,.135,colour);
        for(int s:SIDES){
            d.box(s*1.45,0,0,.062,2.04,.206,GOLD);
            d.box(0,s*1.092,0,2.169,.052,.212,GOLD);
            d.box(s*1.625,0,0,.382,.089,.083,COPPER);
        }
        for(int s:SIDES){
            d.push(0,0,s*.106).yaw(s<0?PI:0);
            badge(d,f,fine);
            d.pop();
        }
        d.pop();
    }

    private static void badge(FairPaint d,FishRow f,boolean fine){
        switch(f){
            case SMOKEHOUSE->{
                oval(d,SKY,-.25,0,0,.864,.454,.184,fine?10:6);
                d.panel(d.pos(.45,.12,.038),d.pos(1.19,.558,.038),
                    d.pos(1.19,-.558,.038),d.pos(.45,-.12,.038),JADE);
                d.box(-.764,.057,.164,.125,.141,.086,INK);
                if(fine)for(int i=-1;i<=1;i++)
                    rod(d,WHITE,.046,.288*i-.17,.52,.074,.288*i-.07,.823,.074);
            }
            case CUSTOMS->{
                d.box(0,0,0,.121,1.647,.127,GOLD);
                d.box(0,-.745,0,.95,.118,.139,CANDLE);
                d.box(0,.438,0,1.982,.152,.154,GOLD);
                for(int s:SIDES){
                    for(int u:SIDES)d.line(.799*s,.486,.08,.799*s+.37*u,-.304,.08,.031,WHITE);
                    d.box(.799*s,-.324,.061,.868,.143,.228,WHITE);
                    d.box(.799*s,-.483,.061,.43,.184,.204,GOLD);
                }
            }
            case LINES->{
                d.push(-.21,.16,.034).tip(PI/2);
                for(int i=0;i<3;i++)rim(d,0,.744-.21*i,.146,.061,i==1?CANDLE:GOLD,fine?12:7);
                d.pop();
                bend(d,WHITE,.106,.52,.19,.111,.91,-.51,.11,.65,-.792,.11);
                d.box(.624,-.781,.101,.353,.213,.222,ASH);
            }
            case KETTLES->{
                d.push(0,0,.237).scale(1,1,.319);
                turn(d,fine?12:6,COPPER,-.648,.519,-.351,.827,.231,.782,.424,.544);
                rim(d,.404,.633,.153,.065,GOLD,8);
                for(int s:SIDES)rod(d,WHITE,.116,s*.873,.016,.053,s*.525,.742,.05);
                d.box(0,.746,.056,1.28,.145,.146,WHITE);
                d.pop();
            }
            case PIGMENTS->{
                d.push(0,0,.206).scale(1,1,.312);
                turn(d,8,SKY,-.743,.637,-.572,.714,.249,.251,.81,.25);
                rim(d,.79,.353,.123,.052,WHITE,8);
                d.box(0,-.351,.66,.537,.297,.09,BLUE);
                d.pop();
                if(fine)for(int s:SIDES)oval(d,JADE,s*.818,.21,.011,.121,.123,.117,6);
            }
            case PILOTS->{
                d.push(0,0,.046).tip(PI/2);
                rim(d,0,.879,.117,.054,GOLD,fine?12:8);
                d.pop();
                for(int i=0;i<8;i++){
                    d.push(0,0,.152).lean(i*PI/4);
                    d.box(0,.387,0,.114,i%2==0?1.056:.652,.136,i==0?RED:WHITE);
                    d.pop();
                }
            }
            case WARDEN->{
                for(int i=-2;i<=2;i++){
                    double x=i*.39;
                    d.box(x,.109,.053,.158,1.492,.16,ASH);
                    d.box(x,-.686,.053,.092,.291,.111,WHITE);
                }
                for(int s:SIDES)d.box(0,s*.387,.134,2.219,.161,.111,GOLD);
            }
            case OUTFITTERS->{
                d.box(0,-.081,.018,.998,1.531,.201,SKY);
                for(int s:SIDES){
                    rod(d,WHITE,.339,s*.359,.519,.108,s*.986,-.38,.116);
                    rod(d,INK,.107,s*.328,.66,.189,0,.313,.193);
                }
                d.box(0,-.39,.192,.102,.876,.083,GOLD);
            }
            case NAILS->{
                d.push(0,0,.091).lean(.688);
                d.box(0,-.153,0,.187,1.93,.187,GOLD);
                d.box(0,.534,0,1.41,.484,.294,ASH);
                d.box(.619,.534,0,.235,.631,.325,WHITE);
                d.pop();
                d.push(.37,-.228,.253).lean(-.685);
                d.box(0,0,0,.135,1.186,.129,WHITE);
                d.box(0,.585,0,.543,.108,.139,GOLD);
                d.pop();
            }
            case PRAYER->{
                for(int i=-1;i<=1;i++){
                    double x=.576*i,h=1.077-abs(i)*.327;
                    d.box(x,-.681+h*.5,.047,.271,h,.194,WHITE);
                    oval(d,GOLD,x,h-.428,.132,.128,.233,.094,6);
                }
                d.box(0,-.686,.063,1.878,.147,.225,GOLD);
            }
        }
    }

    // The high ledge leaves room for the clerk below. Keep the thin
    // rigging on the real uprights even when a player removes a desk.
    private static void shelf(FairPaint d,FishRow f){
        d.box(0,6.746,0,10.14,.142,.176,OXIDE);
        for(int s:SIDES){
            d.box(s*1.491,6.079,0,.072,1.413,.077,COPPER);
            d.box(s*1.491,6.744,0,.192,.225,.227,GOLD);
            d.box(s*1.491,5.47,0,.149,.234,.876,GOLD);
        }
        d.box(0,5.442,0,3.182,.146,.831,DARK);
        d.box(0,5.519,0,3.089,.056,.841,COPPER);
        d.push(0,5.544,0);
        switch(f){
            case SMOKEHOUSE->{
                // The messenger's basket, large enough to wear as a hat.
                d.push(-.28,0,0).scale(1.61,1,.97);
                turn(d,10,RUSSET,0,.316,.56,.435);
                for(int j=0;j<4;j++)rim(d,.094+j*.143,.36+j*.03,.063,.02,GOLD,10);
                for(int s:SIDES)rod(d,COPPER,.051,s*.417,.523,0,s*.222,.916,0);
                d.box(0,.915,0,.47,.067,.064,GOLD);
                d.pop();
                d.push(.742,.18,0).lean(.193);
                oval(d,SKY,0,0,0,.429,.14,.126,8);
                d.box(-.256,.024,.116,.05,.048,.032,INK);
                d.pop();
            }
            case CUSTOMS->{
                for(int i=0;i<3;i++){
                    d.box(-.32,.105+.202*i,0,1.431-.111*i,.204,.734,i==0?BLUE:ASH);
                    d.box(-.257,.119+.202*i,.376,1.165-.124*i,.045,.034,i==0?SKY:WHITE);
                }
                d.box(-.701,.313,.009,.128,.644,.812,GOLD);
                d.box(.795,.078,0,.757,.163,.491,BLUE);
                for(int k=0;k<7;k++)d.box(.497+.098*k,.163,.171,.022,.03,k%3==0?.129:.062,CANDLE);
            }
            case LINES->{
                for(int j=0;j<5;j++)rim(d,.066+j*.099,.401,.105,.019,GOLD,10);
                bend(d,CANDLE,.06,.394,.367,0,.671,.507,0,.98,.162,.044);
                d.box(.962,.126,.02,.276,.255,.207,ASH);
                d.line(-.383,.195,0,-1.252,.049,0,.054,WHITE);
                for(int i=0;i<3;i++)d.box(-.588-i*.211,.16-.034*i,0,.105,.159,.133,RED);
            }
            case KETTLES->{
                for(int i=-2;i<=2;i++){
                    double x=i*.415;
                    rod(d,ASH,.066,x,.049,.248,x+.152,.799,-.139);
                    oval(d,WHITE,x+.144,.785,-.126,.135,.201,.076,7);
                }
                d.box(0,.159,.307,2.023,.312,.084,COPPER);
                d.box(0,.078,.064,2.245,.109,.583,OXIDE);
                for(int s:SIDES)d.box(s*.931,.17,.071,.14,.372,.527,GOLD);
            }
            case PIGMENTS->{
                for(int i=-1;i<=1;i++){
                    d.push(.698*i,0,0);
                    int hue=i==0?BLUE:i<0?SKY:JADE;
                    turn(d,8,hue,0,.225,.196,.318,.477,.27,.594,.109,.754,.11);
                    rim(d,.71,.137,.059,.021,WHITE,8);
                    d.box(0,.816,0,.161,.159,.164,COPPER);
                    d.box(0,.294,.276,.263,.213,.091,WHITE);
                    for(int j=0;j<=i+1;j++)d.box(.06*(j-(i+1)*.5),.298,.32,.026,.147,.029,INK);
                    d.pop();
                }
            }
            case PILOTS->{
                for(int i=0;i<3;i++)rod(d,i==1?OXIDE:COPPER,.151,-1.15,.084+.134*i,.072*i,
                    -.12,.093+.14*i,.06*i);
                d.box(-.546,.225,.064,.088,.471,.39,GOLD);
                d.push(.585,0,0);
                turn(d,8,COPPER,0,.289,.128,.241,.156,.267);
                turn(d,8,CANDLE,.146,.203,.651,.203);
                turn(d,8,GOLD,.616,.29,.811,.121,.839,0);
                d.pop();
            }
            case WARDEN->{
                d.push(0,.032,0).scale(1.807,1,1);
                turn(d,12,INK,-.03,.418,.053,.408,.087,.287,.553,.234,.62,0);
                rim(d,.186,.287,.161,.024,RED,12);
                d.box(0,.2,.286,.136,.189,.069,GOLD);
                d.pop();
                d.box(.856,.061,.013,.717,.129,.487,WHITE);
                d.box(.819,.138,.09,.101,.051,.116,RED);
            }
            case OUTFITTERS->{
                d.box(0,.125,0,1.84,.243,.711,ASH);
                d.box(-.226,.381,.035,1.493,.276,.695,BLUE);
                d.box(-.136,.583,.035,1.254,.154,.702,SKY);
                rod(d,WHITE,.217,-.535,.62,.216,.532,.256,.328);
                for(int s:SIDES)d.box(.406+s*.067,.324,.431,.067,.067,.025,GOLD);
            }
            case NAILS->{
                d.box(-.677,.056,0,.733,.113,.452,OXIDE);
                d.box(-.617,.293,0,.059,.47,.061,ASH);
                d.box(-.617,.531,0,.201,.069,.183,WHITE);
                d.push(.442,0,0);
                for(int s:SIDES){
                    d.panel(d.pos(-.693,.441,0),d.pos(.684,.441,0),
                        d.pos(.417,0,s*.176),d.pos(-.391,0,s*.176),s>0?WHITE:SKY);
                    d.panel(d.pos(0,.841,0),d.pos(.315,.287,s*.091),
                        d.pos(-.293,.287,s*.091),d.pos(0,.841,0),CANDLE);
                }
                d.pop();
            }
            case PRAYER->{
                d.box(0,.055,0,2.112,.105,.744,WHITE);
                for(int j=-1;j<=1;j++){
                    double x=.674*j;
                    d.push(x,.101,-.031);
                    turn(d,8,GOLD,0,.176,.074,.147,.226,.109,.199,.068);
                    d.pop();
                    // Three empty sockets and a name on a chart.
                    for(int k=0;k<4;k++)d.box(x-.111+.076*k,.108,.251,.033,.016,.112,INK);
                }
            }
        }
        d.pop();
    }
}

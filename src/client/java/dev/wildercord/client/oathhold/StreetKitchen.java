package dev.wildercord.client.oathhold;

import dev.wildercord.cooking.SchoolDish;
import dev.wildercord.world.sites.oathhold.GuildSquare;
import dev.wildercord.world.sites.oathhold.Lane;
import dev.wildercord.world.sites.oathhold.Playbill;
import dev.wildercord.world.sites.oathhold.SecondHelping;
import dev.wildercord.world.sites.oathhold.StreetCook;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.Carving.*;
import static dev.wildercord.client.oathhold.TurnedMetal.*;
import static dev.wildercord.client.oathhold.Enamel.*;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.MenuCarving.*;
import static dev.wildercord.client.oathhold.Cloisonne.SIDE;
import static java.lang.Math.*;

/** Walk down the street and look up at the enormous model meal.
 * One carving on the sign, a covered stove and a stack of plates.
 * A visitor's return ties three little gold bells below the ring. */
final class StreetKitchen {
    private StreetKitchen(){}
    static void submit(LevelRenderContext ctx,Minecraft mc,BlockPos home,Identifier mat){
        var camera=ctx.levelState().cameraRenderState;
        var eye=camera.pos;
        if(eye.y<home.getY()-17 || eye.y>home.getY()+61)return;
        int cx=Lane.center((int)floor(eye.x)-home.getX());
        int cz=Lane.center((int)floor(eye.z)-home.getZ());
        int range=96;
        var level=mc.level;
        var card=SecondHelping.read(mc.player);
        double time=level.getGameTime()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean night=Playbill.night(level.getOverworldClockTime());
        for(int i=cx-range;i<=cx+range;i+=48)for(int j=cz-range;j<=cz+range;j+=48){
            var g=GuildSquare.at(i,j);
            if(g==null)continue;
            for(int k=0;k<4;k++){
                var f=StreetCook.at(g,k);
                var base=home.offset(f.counterX(),3,f.counterZ());
                double x=base.getX()+.5,z=base.getZ()+.5,y=base.getY();
                double r=eye.distanceToSqr(x,y+2,z);
                if(r>62*62 || (eye.z-z)*f.side() < -7 ||
                    !camera.cullFrustum.isVisible(new AABB(x-5,y-1,z-4,x+5,y+7,z+4)))continue;
                var hook=base.offset(0,3,-f.side());
                if(!level.hasChunkAt(hook) || !level.hasChunkAt(base.west(3)) || !level.hasChunkAt(base.east(3)) ||
                    !level.getBlockState(hook).is(Blocks.SEA_LANTERN) ||
                    !level.getBlockState(base.below()).is(Blocks.STRIPPED_MANGROVE_WOOD) ||
                    !level.getBlockState(base.below().west(3)).is(Blocks.GOLD_BLOCK) ||
                    !level.getBlockState(base.below().east(3)).is(Blocks.GOLD_BLOCK))continue;
                var stack=ctx.poseStack();
                stack.pushPose();
                stack.translate(x-eye.x,y-eye.y,z-eye.z);
                int detail=r<15*15?2:r<30*30?1:0;
                var dish=f.dish();
                int bells=card.returned(dish)?3:card.answer(dish)?2:card.packed(dish)?1:0;
                ctx.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(mat),(pose,ink)->{
                    var d=new FairPaint(pose,ink);
                    d.push(0,0,0).yaw(f.side()<0?PI:0);
                    draw(d,f,time,detail,bells,night);
                    d.pop();
                });
                stack.popPose();
            }
        }
    }

    static void draw(FairPaint d,StreetCook f,double time,int detail,int bells,boolean night){
        var meal=f.dish();
        int c=cup(meal),ink=glaze(meal);
        double t=time+f.id()*23,call=f.offer(time);
        d.stallLight(night);
        // Two curved braces from the overhang, edged in hammered gold.
        for(int s:SIDE){
            d.box(2.998*s,3.44,.241,.184,.241,2.321,DARK);
            d.box(2.998*s,3.44,1.231,.244,.311,.217,GOLD);
            rod(d,COPPER,.131,s*3.206,3.421,1.169,s*1.171,4.542,1.254);
            if(detail>0){
                bend(d,GOLD,.078,s*3.329,3.422,1.209,s*2.076,3.755,1.229,s*1.607,4.277,1.245);
                tassel(d,c,s*1.952,3.895,1.238,.919,.113*sin(.093*t+s));
            }
        }
        // Bring the pivot out past the striped valance. Even the
        // outward edge of the tallest fold clears the back of the disk.
        d.box(0,4.689,-.514,.232,2.39,.237,DARK);
        d.box(0,5.821,.672,.268,.194,2.694,DARK);
        d.box(0,5.848,1.902,.322,.321,.406,GOLD);
        for(int s:SIDE)rod(d,COPPER,.092,s*1.979,3.566,.541,s*.119,5.801,1.946);
        d.push(0,5.811,1.921).tip(.039*sin(t*.057)-call*.099).lean(.034*sin(t*.074));
        d.push(0,-1.427,0);
        int n=detail>1?32:detail>0?20:12;
        d.push(0,0,0).tip(PI/2);
        turn(d,n,c,-.114,0,-.114,1.376,.077,1.417,.08,0);
        d.pop();
        if(detail>0)halo(d,1.429,.161,n);
        else{
            d.push(0,0,0).tip(PI/2);
            rim(d,0,1.529,.319,.071,GOLD,n);
            band(d,.16,1.45,.156,1.369,GOLD,n);
            d.pop();
        }
        glow(d);
        double pitch=switch(meal){
            case DUNE -> .366;
            case HOURGLASS,VENOM,RIME,STONE -> .199;
            case DAWN,IRON,GALE,CRIMSON -> .127;
            default -> .04;
        };
        d.push(0,-.916,.611).tip(pitch).scale(1.194,1.226,.846);
        serve(d,meal,detail);
        d.pop();
        if(detail>0)for(int j=-1;j<=1;j++)for(int s:SIDE){
            d.push(0,0,.174).lean(s*(PI/2+j*.47));
            plume(d,ink,GOLD,0,.971,0,0,1.338,0,.208,-.012,false);
            d.pop();
        }
        if(detail>0)for(int s:SIDE)glint(d,.817*s,.862+.106*sin(t*.088+s),.697,
            .117+.031*sin(t*.073+s)+.117*call,CANDLE);
        for(int j=0;j<bells;j++){
            d.push(0,0,.138).lean(.36*(j-(bells-1)*.5));
            d.push(0,-1.399,.071).lean(.134*sin(t*.141+j));
            turn(d,7,GOLD,-.461,0,-.454,.17,-.31,.114,-.21,.091,-.147,.02,0,.031);
            rim(d,-.437,.18,.052,.02,CANDLE,7);
            d.box(0,-.485,0,.108,.139,.117,OXIDE);
            d.pop();
            d.pop();
        }
        d.pop();
        d.pop();

        d.stallLight(night);
        for(int s:SIDE){
            drape(d,s,ink,c,f.kind(),t,detail,night);
            lamp(d,2.989*s,3.381,1.127,ink,c,t+s*11,detail,night);
        }
        // Three higher shelves for service and display. Slab-height
        // boards either side expose the tongs and paper from the street.
        for(int j=-1;j<=1;j++){
            double x=j*3;
            d.box(x,-.265,.537,.998,.552,.076,c);
            d.box(x,.021,.058,.994,.031,1.067,c);
            d.box(x,-.089,.577,.997,.052,.052,GOLD);
            if(detail>0){
                d.push(x,-.296,.594).lean(.785);
                d.box(0,0,0,.257,.257,.038,GOLD);
                d.box(0,0,.017,.192,.192,.041,ink);
                d.pop();
            }
        }
        d.push(0,-.497,0).scale(1,.559,1);
        d.box(0,-.397,.541,7.029,.843,.071,c);
        d.box(0,-.669,.589,7.053,.167,.032,ink);
        d.box(0,-.791,.603,7.057,.061,.049,GOLD);
        if(detail==0){d.pop();return;}
        for(int s:SIDE)d.box(s*1.5,.023,.024,1.972,.029,1.033,c);
        d.box(0,-.089,.577,7.049,.052,.053,GOLD);
        for(int j=-5;j<=5;j++){
            d.push(j*.597,-.37,.606);
            if(detail>1 && (j&1)==0)embroidery(d,meal);
            else{
                d.lean(PI/4);
                d.box(0,0,0,.288,.288,.024,GOLD);
                d.box(0,0,.019,.213,.213,.031,j%2==0?ink:c);
                if(detail>1)for(int s:SIDE)d.box(.206*s,-.206*s,0,.077,.077,.042,CREAM);
            }
            d.pop();
        }
        d.pop();
        // Leave the middle open for the cook to serve and greet you.
        d.push(0,-.497,0);
        stove(d,f,t,detail,night);
        d.push(1.767,.043,.031);
        d.box(0,.043,0,1.292,.084,.783,0xe0a657);
        d.box(0,.126,0,1.004,.097,.769,CREAM);
        d.box(0,.181,0,.11,.021,.772,ink);
        d.pop();
        double packing=f.finish(time);
        if(packing<.97){
            d.push(1.762,.237,.05).yaw(.13).scale(.365*(1-packing));
            serve(d,meal,0);
            d.pop();
        }
        d.pop();
        for(int s:SIDE){
            d.push(s*3.11,.046,-.022).scale(.374);
            int count=s<0?4:2;
            for(int i=0;i<count;i++){
                plate(d,i%2==0?ink:c,8);
                d.push(0,.219,0);
            }
            if(detail>1)serve(d,meal,0);
            for(int i=0;i<=count;i++)d.pop();
        }
    }

    // The ribbon under each worktop carries a little club emblem.
    private static void embroidery(FairPaint d,SchoolDish meal){
        int dye=glaze(meal);
        switch(meal){
            case EMBER -> {
                for(int i=-1;i<=1;i++)plume(d,i==0?CANDLE:dye,CREAM,0,-.218,0,
                    .24*i,.215-abs(i)*.116,0,.194,-.376,false);
            }
            case IRON -> {
                d.box(.009,-.179,0,.286,.071,.054,CREAM);
                d.box(0,-.02,0,.155,.249,.051,GOLD);
                d.box(0,.151,0,.417,.118,.057,CREAM);
            }
            case THUNDER -> bend(d,CANDLE,.082,.205,.237,0,-.098,-.01,0,.107,.008,0,-.216,-.225,0);
            case CRIMSON -> {
                for(int s:SIDE)plume(d,CREAM,GOLD,.014,.041,0,.235*s,-.226,0,.161,.383*s,false);
                d.lean(.785);
                d.box(.093,.091,.03,.182,.182,.057,dye);
            }
            case STARLIT -> {
                for(int i=0;i<5;i++){
                    plume(d,GOLD,CANDLE,0,-.033,0,0,.258,0,.213,0,false);
                    d.lean(PI*.4);
                }
            }
            case HOURGLASS -> {
                for(int s:SIDE){
                    d.box(0,.196*s,0,.365,.052,.04,GOLD);
                    rod(d,CREAM,.057,-.137*s,-.19,0,.137*s,.19,0);
                }
            }
            case ECHO -> {
                for(int i=0;i<3;i++){
                    double a=.075+.077*i;
                    bend(d,i==0?CREAM:dye,.047,-.127+.094*i,-a,0,-.044+.121*i,0,0,-.127+.094*i,a,0);
                }
            }
            case VENOM -> {
                bend(d,LIME,.074,-.197,-.148,0,-.046,-.212,0,.151,-.136,0,.036,-.018,0,
                    -.142,.046,0,-.12,.181,0,.165,.165,0);
                d.box(.181,.15,.017,.132,.107,.063,GOLD);
            }
            case DAWN -> {
                d.box(0,-.16,0,.484,.047,.051,CREAM);
                for(int j=-2;j<=2;j++){
                    d.push(0,-.125,0).lean(.642*j);
                    d.box(0,.221,0,.043,.182,.041,GOLD);
                    d.pop();
                }
            }
            case VERDANT -> {
                for(int s:SIDE)plume(d,s>0?LIME:PEA,GOLD,0,-.191,0,s*.21,.172,0,.24,-s*.43,false);
                d.box(0,-.112,.03,.037,.225,.052,CREAM);
            }
            case DUNE -> {
                for(int s:SIDE)bend(d,s==1?CREAM:GOLD,.068,-.231,-.021+s*.093,0,.031,.117+s*.093,0,.231,-.135+s*.093,0);
            }
            case GALE -> {
                bend(d,CREAM,.059,-.237,.054,0,.087,.054,0,.143,.166,0,.062,.227,0);
                bend(d,dye,.059,-.166,-.047,0,.212,-.047,0,.166,-.164,0,.069,-.21,0);
            }
            case TIDE -> {
                plume(d,GOLD,CANDLE,-.237,0,0,.131,.015,0,.303,.083,false);
                for(int s:SIDE)plume(d,CREAM,GOLD,.08,.01,0,.243,.173*s,0,.109,0,false);
                d.box(-.121,.046,.047,.045,.052,.03,cup(meal));
            }
            case RIME -> {
                for(int i=0;i<3;i++){
                    d.lean(PI/3);
                    d.box(0,0,0,.058,.427,.043,CREAM);
                }
            }
            case HOLLOW -> {
                d.lean(.785);
                d.box(0,0,0,.312,.312,.046,dye);
                d.box(-.043,-.04,.026,.245,.235,.045,cup(meal));
                d.box(-.079,-.062,.053,.084,.085,.043,GOLD);
            }
            case STONE -> {
                bend(d,CREAM,.061,-.232,-.179,0,0,.23,0,.234,-.179,0);
                d.box(0,-.181,0,.385,.054,.052,GOLD);
                d.box(0,-.073,0,.112,.12,.05,dye);
            }
        }
    }

    private static void drape(FairPaint d,int s,int ink,int c,int mode,double t,int detail,boolean night){
        double lip=s*4;
        d.box(lip,2.872,.181,.171,.173,2.028,GOLD);
        for(int i=0;i<5;i++){
            double x=s*(.479+.864*i);
            double y=switch(mode){
                case 1 -> 3.781-.15*i;
                case 2 -> 3.581;
                case 3 -> 5.229-.37*i;
                default -> 3.367;
            };
            double h=mode==1?.627:.91;
            d.push(x,y,.816+.042*(i%2)).tip(-.148+.072*sin(t*.067+i*1.38+.512*s));
            int silk=i%2==0?ink:CREAM;
            d.box(0,-h*.47,0,.884,h,.111,silk);
            d.box(0,.083,0,.885,.288,1.098,silk);
            d.box(0,-h,.016,.899,.091,.14,c);
            if(detail>0){
                d.box(0,-h+.107,.078,.884,.056,.056,GOLD);
                for(int j=-2;j<=2;j++)plume(d,i%2==0?c:ink,GOLD,.168*j,-h+.07,.102,
                    .168*j,-h-.243+.038*abs(j),.124,.198,0,false);
            }
            d.pop();
        }
        if(detail==0)return;
        // The pergola has a live trailing vine. Sugar houses fly a
        // paper fan. Other pitches have a striped tie round the post.
        if(mode==1){
            for(int i=0;i<11;i++){
                double x=s*3.87+.162*sin(t*.062+i*.79);
                double y=3.94-i*.228;
                plume(d,i%2==0?0x539919:0x317646,LIME,x,y,1.104,x+(i%2==0?.284:-.277),y-.426,1.138,.327,.018,false);
                if(i%3==0)oval(d,0xff89bf,x,y-.067,1.182,.163,.144,.135,5);
            }
        }else if(mode==3){
            for(int j=-3;j<=3;j++){
                d.push(lip,2.113,1.068).lean(j*.279-s*.462);
                plume(d,j%2==0?ink:CREAM,GOLD,0,0,0,0,1.17,.112,.429,.057,false);
                d.pop();
            }
            tassel(d,c,lip,2.162,1.136,.762,.131*sin(t*.082));
        }else{
            for(int j:SIDE)plume(d,c,ink,lip,2.648,1.015,lip+j*.291,1.081,1.154,.467,j*.142,true);
            d.box(lip,2.641,1.021,.624,.328,.312,ink);
        }
    }

    private static void lamp(FairPaint d,double x,double y,double z,int c,int edge,double t,int detail,boolean night){
        d.push(x,y,z).lean(.097*sin(t*.053));
        int n=detail==0?6:10;
        double h=1.03+.049*sin(t*.105);
        d.box(0,-.268,0,.066,.551,.068,STEEL);
        d.push(0,-h,0);
        glow(d);
        turn(d,n,c,-.677,0,-.508,.286,-.358,.459,.31,.451,.491,.283,.607,0);
        turn(d,n,CANDLE,-.162,.467,.138,.465);
        d.stallLight(night);
        for(int s:SIDE){
            rim(d,.541*s,.309,.152,.054,edge,n);
            if(detail>0){
                rim(d,.49*s,.339,.047,.029,GOLD,n);
                rim(d,.241*s,.473,.047,.024,GOLD,n);
                d.push(.431*s,0,0).lean(.785);
                d.box(0,0,.154,.192,.201,.197,edge);
                d.pop();
            }
        }
        if(detail>0)tassel(d,c,0,-.514,0,.728,.181*sin(t*.095));
        d.pop();
        d.pop();
    }
    private static void stove(FairPaint d,StreetCook f,double t,int detail,boolean night){
        d.push(-1.728,.042,-.016);
        int n=detail>1?12:8;
        int c=cup(f.dish());
        turn(d,n,STEEL,0,.472,.109,.391,.26,.41,.306,.534,.311,0);
        glow(d);
        rim(d,.174,.423,.087,.034,0xff6428,n);
        d.stallLight(night);
        rim(d,.297,.568,.066,.041,COPPER,n);
        switch(f.kind()){
            case 0 -> {
                d.box(0,.377,0,1.386,.14,.851,STEEL);
                for(int j=-4;j<=4;j++)d.box(j*.124,.462,0,.047,.067,.884,COPPER);
                d.push(0,.518,0).scale(.339).tip(-1.115);
                serve(d,f.dish(),0);
                d.pop();
            }
            case 1 -> {
                d.push(-.01,.32,0);
                turn(d,n,c,0,.258,.14,.421,.368,.477,.526,.396,.68,.276,.68,0);
                rim(d,.681,.303,.068,.032,GOLD,n);
                turn(d,n,c,.673,.284,.776,.088,.824,0);
                stem(d,COPPER,1,6,-.301,.218,0,.134,-.541,.311,0,.113,-.728,.58,0,.051,-.81,.567,0,.112);
                bend(d,GOLD,.072,-.381,.469,0,-.431,.921,0,-.273,1.081,0,.218,1.081,0,.381,.916,0,.348,.467,0);
                d.pop();
            }
            case 2 -> {
                turn(d,n,0xd87626,.304,.501,.739,.539,.746,0);
                rim(d,.371,.532,.064,.023,GOLD,n);
                rim(d,.639,.562,.088,.037,GOLD,n);
                d.push(0,.737,.074).tip(-.139-.12*f.prepare(t-f.id()*23));
                turn(d,n,0xfbaf4d,0,.548,.052,.559,.149,.343,.159,0);
                d.box(0,.176,0,.208,.084,.068,OXIDE);
                d.pop();
            }
            default -> {
                turn(d,n,COPPER,.3,.321,.377,.509,.569,.676,.57,.611,.466,0);
                turn(d,n,glaze(f.dish()),.554,.636,.56,0);
                for(int s:SIDE)d.box(.685*s,.524,0,.327,.092,.151,DARK);
            }
        }
        glow(d);
        // White twists of vapour rise and break at different heights.
        for(int i=0;i<(detail>1?3:1);i++){
            double a=t/49+.292*i;
            double u=a-floor(a);
            double x=(i-1)*.182+.113*sin(9*u+i)+.184*u;
            double y=.739+.948*u+(f.kind()==1?.428:f.kind()==2?.162:0);
            double r=.051*sin(PI*u);
            if(r>.006)stem(d,CREAM,.65,4,x,y,0,.001,x+.081,y+.159,-.03,r,x-.102,y+.319,-.088,r*.813,x+.019,y+.558,-.042,.001);
        }
        d.stallLight(night);
        d.pop();
    }
}

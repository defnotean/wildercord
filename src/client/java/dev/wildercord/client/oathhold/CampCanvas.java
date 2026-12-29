package dev.wildercord.client.oathhold;

import dev.wildercord.Wildercord;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.Quilt;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static dev.wildercord.client.oathhold.StitchPattern.*;
import static java.lang.Math.*;

/** A real gap for the fire and one square for each story. Roll out
 * from the hearth facing the host. If a tree, stream or wall covers
 * a square, put the newest stitches on the closest dry ground. */
public final class CampCanvas {
    private CampCanvas(){}
    private static final Identifier WHITE=Wildercord.id("textures/entity/aura/haze.png");
    private static final int GOLD=0xffc044,BRAID=0xb25f21,SILK=0xffe69a,IVORY=0xfff3cd;
    private static final int[] WARM={0x892838,0x344375,0x1b5b5a,0x8a294b,0x312560,0x955622};
    private static final int[] COOL={0x22356c,0x115655,0x20668a,0x621e57,0x312360,0x334290};
    private static final int[] BOTH={-1,1};
    private static final double TURN=PI/2;
    record Square(int x,int z){
        int ring(){return max(abs(x),abs(z));}
        long bit(){return 1L<<((z+3)*7+x+3);}
        BlockPos at(BlockPos p,int side){
            return switch(side){
                case 0->p.offset(x,0,z);
                case 1->p.offset(z,0,-x);
                case 2->p.offset(-x,0,-z);
                default->p.offset(-z,0,x);
            };
        }
        double bearing(){return abs(atan2(x,z))+(x<0?.0001:0);}
    }
    static final List<Square> WALK=plan();
    private static List<Square> plan(){
        var a=new ArrayList<Square>();
        for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++)if(i!=0 || j!=0)a.add(new Square(i,j));
        a.sort(Comparator.comparingInt(Square::ring).thenComparingDouble(Square::bearing));
        return List.copyOf(a);
    }
    record Tile(Square s,StitchPattern image,int dye,int thread,boolean lead){}
    static int extent(int n){return n<8?1:n<24?2:3;}
    static List<Tile> cut(Quilt b,long dry){
        var tiles=new ArrayList<Tile>();
        if(b.size()==0 || dry==0)return tiles;
        var colours=b.wind()?COOL:WARM;
        int room=Long.bitCount(dry)-b.size();
        long pending=b.sewn();
        boolean first=true;
        int badges=0;
        for(var s:WALK){
            if((dry&s.bit())==0 || s.ring()>extent(b.size()))continue;
            boolean emblem=!first && room>0 && badges<2 && s.x==0 && s.z<0;
            int dye=colours[floorMod(s.x*5+s.z*3+s.ring()*2,colours.length)];
            int trim=b.wind()?0x77cfe2:0xff9666;
            StitchPattern image;
            if(emblem){
                image=badges++==0?FOX:b.wind()?KITE:SUN;
                dye=0x1d2552;
                trim=GOLD;
                room--;
            }else if(pending!=0){
                int index=first?b.lead():Long.numberOfTrailingZeros(pending);
                var tag=Keepsake.at(index);
                image=of(tag,b.turned(tag));
                trim=first?GOLD:b.turned(tag)?0x8de4f0:0xff9b70;
                if(first)dye=0x252452;
                pending&=~tag.bit;
            }else{
                image=badges==0 && room>0 && s.z<0?FOX:STAR;
                if(image==FOX)badges++;
                room--;
            }
            tiles.add(new Tile(s,image,dye,trim,first));
            first=false;
        }
        return List.copyOf(tiles);
    }

    public static void submit(LevelRenderContext context){
        var mc=Minecraft.getInstance();
        var level=mc.level;
        if(mc.player==null || level==null)return;
        var state=context.levelState().cameraRenderState;
        var eye=state.pos;
        for(var host:level.players()){
            SaucerPaint.submit(context,host);
            var a=QuiltFire.at(host);
            if(a==null || a.hearth().dimension()!=level.dimension())continue;
            var at=a.hearth().pos();
            double x=at.getX()+.5,y=at.getY(),z=at.getZ()+.5,dist=eye.distanceToSqr(x,y,z);
            if(dist>44*44 || !state.cullFrustum.isVisible(new AABB(at).inflate(4,2,4)) || !level.hasChunkAt(at))continue;
            double t=level.getGameTime()-a.start()+mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            if(t<0 || t>=QuiltFire.ROLL)continue;
            var b=a.cloth();
            long available=0;
            for(var s:WALK){
                if(s.ring()>extent(b.size()))break;
                if(QuiltFire.floor(level,s.at(at,a.side())))available|=s.bit();
            }
            if(available==0)continue;
            var pieces=cut(b,available);
            var sleeve=MossFold.extract(host,a,pieces,dist);
            var house=PaxHome.extract(host,a,pieces,dist);
            var stack=context.poseStack();
            stack.pushPose();
            stack.translate(x-eye.x,y-eye.y,z-eye.z);
            context.submitNodeCollector().order(1).submitCustomGeometry(stack,RenderTypes.entityCutout(WHITE),(pose,out)->{
                var d=new FairPaint(pose,out);
                if(sleeve!=null)sleeve.draw(d,t,dist);
                if(house!=null)house.draw(d,t,dist);
                d.yaw(TURN*a.side());
                weave(d,pieces,b,t,dist);
            });
            stack.popPose();
        }
    }

    private static void weave(FairPaint d,List<Tile> pieces,Quilt b,double t,double dist){
        long covered=0;
        for(var tile:pieces)covered|=tile.s.bit();
        int i=0;
        for(var tile:pieces){
            var s=tile.s;
            double delay=3.15*(s.ring()-1)+i++*.237;
            double open=span(t,delay,delay+13,QuiltFire.ROLL-13-delay,QuiltFire.ROLL-delay);
            if(open<.02)continue;
            double flutter=sin(PI*open);
            double height=.0095+.11*flutter;
            d.push(s.x,height,s.z).scale(open,1,open);
            if(flutter>.01)d.tip(.286*flutter*signum(s.z)).lean(-.286*flutter*signum(s.x));
            int dye=tile.dye;
            int trim=tile.lead?GOLD:tile.thread;
            d.box(0,.016,0,.999,.032,.999,tone(dye,156));
            d.patch(0,.034,0,.973,.973,tone(dye,208));
            d.patch(0,.036,0,.887,.887,dye);
            for(int j=0;j<4;j++){
                int dx=j==1?1:j==3?-1:0,dz=j==0?1:j==2?-1:0;
                int nx=s.x+dx,nz=s.z+dz;
                boolean edge=abs(nx)>3 || abs(nz)>3 || (covered&(1L<<((nz+3)*7+nx+3)))==0;
                boolean hearth=nx==0 && nz==0;
                int binding=edge?(b.wind()?0x168699:0xcd343d):trim;
                d.patch(0,.038,.451,.895,edge?.082:.026,binding);
                d.patch(.446,.041,.446,.078,.078,edge?GOLD:trim);
                d.patch(.446,.044,.446,.036,.036,edge?IVORY:dye);
                if(dist<529){
                    for(int n=-2;n<=2;n++)
                        d.patch(n*.165,.041,.432,.079,.016,edge||tile.lead?SILK:brighten(dye,83));
                    if(edge){
                        d.patch(0,.043,.475,.92,.018,GOLD);
                        if(!hearth)for(int n=-3;n<=3;n++){
                            double tip=.548+.018*cos(n*2+t*.123);
                            d.box(n*.132,.013,tip,.041,.022,.142,(n&1)==0?GOLD:trim);
                            d.box(n*.132,.013,tip+.069,.062,.024,.058,(n&1)==0?SILK:IVORY);
                        }
                    }
                    if(tile.lead || b.houses()==11){
                        d.patch(0,.046,.389,.776,.021,GOLD);
                        d.patch(.366,.048,.366,.077,.077,SILK);
                    }
                }
                d.yaw(TURN);
            }
            if(dist<900 || tile.lead)
                embroider(d,tile.image,tile.image==STAR?.057:.079,.051);
            if(tile.lead && dist<289){
                for(int side:BOTH){
                    double phase=(t/48+side*.25)%1;
                    if(phase<0)phase++;
                    double h=.058+.041*sin(phase*PI);
                    d.box(side*(phase-.5)*.79,h,.389*side,.042,.031,.042,IVORY);
                }
            }
            d.pop();
        }
    }

    static void embroider(FairPaint d,StitchPattern art,double scale,double y){
        for(var row:art.rows()){
            double x=(row.from()+row.to()-9)*.5*scale;
            d.patch(x,y,(row.z()-4)*scale,scale*(row.to()-row.from()),scale,row.rgb());
        }
    }
}

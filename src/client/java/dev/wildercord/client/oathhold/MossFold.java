package dev.wildercord.client.oathhold;

import dev.wildercord.folk.MossRest;
import dev.wildercord.lore.Keepsake;
import dev.wildercord.world.sites.oathhold.QuiltFire;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import static dev.wildercord.client.oathhold.FairPaint.*;
import static java.lang.Math.*;

/** The extra roll opens along the far edge of its square, leaving
 * the host's story in view. Its lining goes under a second guest. */
record MossFold(Pad roll,@Nullable Pad bed,boolean spruce) {
    private static final int MOSS=0x19524c,FIR=0x14353c,INK=0x1e2334,RUSSET=0xb25030,
        CREAM=0xffe6b4,MILK=0xfff4dc,AMBER=0xf7aa36,TAN=0xc28a55,BRASS=0x984f19;
    record Pad(int x,int z,double height,long delay){
        double angle(){return abs(x)>abs(z)?copySign(PI/2,x):z<0?PI:0;}
        double open(double t){return span(t,delay,delay+15,QuiltFire.ROLL-40,QuiltFire.ROLL-30);}
    }
    static @Nullable MossFold extract(Player player,QuiltFire.Spread cloth,List<CampCanvas.Tile> squares,double dist){
        if(dist>28*28)return null;
        var s=MossRest.frame(player);
        if(s==null || s.fire()!=cloth.start())return null;
        var roll=pad(player,cloth,squares,s.corner(),s.opened());
        if(roll==null)return null;
        var guest=s.shared()<0?null:pad(player,cloth,squares,s.pillow(),s.shared());
        return new MossFold(roll,guest,s.spruce());
    }
    private static @Nullable Pad pad(Player host,QuiltFire.Spread cloth,List<CampCanvas.Tile> squares,BlockPos at,long start){
        var hearth=cloth.hearth().pos();
        int x=at.getX()-hearth.getX(),z=at.getZ()-hearth.getZ();
        if(at.getY()!=hearth.getY() || abs(x)>3 || abs(z)>3 || at.equals(hearth)
            || !QuiltFire.floor(host.level(),at))return null;
        boolean quilt=false;
        for(var tile:squares)if(tile.s().at(hearth,cloth.side()).equals(at)){
            quilt=true;
            break;
        }
        return new Pad(x,z,quilt?.061:.002,start-cloth.start());
    }
    void draw(FairPaint d,double t,double distance){
        double open=roll.open(t);
        boolean near=distance<16*16;
        if(open>.02){
            d.push(roll.x,roll.height,roll.z).yaw(roll.angle());
            d.push(0,0,.385).scale(open,open,open);
            cylinder(d,spruce?MOSS:RUSSET,near);
            d.pop();
            d.pop();
        }
        if(bed==null)return;
        double spread=bed.open(t);
        if(spread<=.02)return;
        // Unroll from the edge nearest the flames. Keep the dog on the ground.
        d.push(bed.x,bed.height,bed.z).yaw(bed.angle());
        d.push(0,0,-.435*(1-spread)).scale(.65+.35*spread,spread,spread);
        lining(d,near,t);
        d.pop();
        d.pop();
    }
    private void cylinder(FairPaint d,int colour,boolean near){
        d.box(0,.037,0,.77,.074,.182,FIR);
        d.box(0,.081,0,.792,.090,.193,colour);
        d.box(0,.134,0,.76,.036,.142,brighten(colour,41));
        d.box(0,.158,0,.74,.018,.092,CREAM);
        for(int i=-1;i<=1;i+=2){
            d.box(.248*i,.086,0,.071,.17,.208,BRASS);
            d.box(.248*i,.094,.099,.055,.079,.024,AMBER);
            d.box(.248*i,.094,.111,.031,.043,.017,FIR);
            if(!near)continue;
            d.box(.248*i,.171,0,.033,.009,.186,AMBER);
            d.box(.397*i,.077,0,.018,.108,.12,CREAM);
            d.box(.408*i,.077,0,.011,.075,.083,colour);
            d.box(.416*i,.069,.008,.01,.032,.053,TAN);
            d.box(.421*i,.061,-.023,.01,.025,.052,MILK);
        }
        if(!near)return;
        d.push(0,.132,-.105).tip(.54);
        d.box(0,0,0,.24,.021,.172,INK);
        d.patch(0,.011,0,.21,.148,FIR);
        CampCanvas.embroider(d,StitchPattern.of(Keepsake.PAW,spruce),.016,.013);
        d.pop();
        for(int k=-3;k<=3;k++)
            d.line(.055*k-.017,.093,.099,.055*k+.015,.106,.099,.005,CREAM);
    }
    private void lining(FairPaint d,boolean near,double t){
        int dye=spruce?MOSS:RUSSET;
        d.box(0,.012,0,.81,.024,.87,INK);
        d.box(0,.032,0,.86,.022,.79,dye);
        d.box(0,.034,0,.781,.019,.852,dye);
        d.patch(0,.047,0,.74,.75,TAN);
        d.patch(0,.048,0,.68,.69,CREAM);
        d.box(0,.069,.32,.643,.076,.131,TAN);
        d.box(0,.109,.32,.57,.034,.101,CREAM);
        d.box(0,.127,.32,.42,.015,.079,MILK);
        if(!near)return;
        for(int side=-1;side<=1;side+=2){
            for(int k=-3;k<=3;k++){
                d.line(.366*side,.051,k*.092-.031,.394*side,.051,k*.092+.018,.009,AMBER);
                d.patch(.312*side,.05,k*.082,.028,.032,MILK);
            }
            d.box(.228*side,.125,.32,.04,.02,.122,dye);
        }
        for(int k=-4;k<=4;k++){
            double x=k*.077;
            double tip=.021+sin(t*.11+k)*.009;
            d.box(x,.051,-.397,.025,.017,.052,MILK);
            d.line(x,.05,-.409,x+.012,tip,-.48,.011,AMBER);
            d.box(x+.012,tip,-.48,.037,.021,.029,CREAM);
        }
        d.push(0,.053,-.196);
        d.patch(0,0,0,.26,.252,FIR);
        CampCanvas.embroider(d,StitchPattern.of(Keepsake.PAW,false),.025,.002);
        d.pop();
    }
}

package dev.wildercord.world.sites.oathhold;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Bring together sixteen real addresses, one of each type per district.
 * The local origin retains the same eight-block chunk offset as the city. */
public final class WardSurvey {
    private WardSurvey(){}
    private record Sample(int x,int z,int u,int v){
        int dx(){return u-x;}
        int dz(){return v-z;}
    }
    private static final List<Sample> SAMPLES=List.of(
        new Sample(-888,-72,-64,32),
        new Sample(-744,-648,-16,32),
        new Sample(-840,-168,-64,80),
        new Sample(-888,-888,-16,80),
        new Sample(120,-696,80,32),
        new Sample(552,-456,32,32),
        new Sample(168,-504,80,80),
        new Sample(120,-792,32,80),
        new Sample(-840,264,-64,176),
        new Sample(-792,600,-16,176),
        new Sample(-888,504,-64,128),
        new Sample(-888,264,-16,128),
        new Sample(120,408,80,176),
        new Sample(72,360,32,176),
        new Sample(312,72,80,128),
        new Sample(264,696,32,128)
    );

    /** Eight more real blocks in a second clearing. This covers both
     * types of well in every quarter and all nine workshop trades. */
    private static final List<Sample> WELLS=List.of(
        new Sample(-840,-888,176,32),
        new Sample(72,-504,224,32),
        new Sample(-888,600,272,32),
        new Sample(120,696,320,32),
        new Sample(-888,-792,176,80),
        new Sample(168,-360,224,80),
        new Sample(-888,504,272,80),
        new Sample(72,408,320,80)
    );

    public record Sill(String trade,int x,int z,int face,Block work,int bench){}
    public record Well(String name,int x,int z,int bucket){}
    public static List<Sill> sills(){
        var list=new ArrayList<Sill>();
        for(var s:WELLS){
            var town=WardPlan.at(s.x-20,s.z-20);
            var pair=WardStreets.addresses(town);
            for(int i=0;i<pair.length;i++){
                var w=ServiceWindow.at(town,pair[i],i);
                list.add(new Sill(w.trade().name().toLowerCase(java.util.Locale.ROOT),s.dx()+w.u(w.hand()*4),
                    s.dz()+w.z(),w.face(),ServiceWindow.tool(w.trade()).getBlock(),
                    w.home()==0?s.dx()+w.u(-w.hand()*4):0));
            }
        }
        return list;
    }
    public static List<Well> wells(){
        var list=new ArrayList<Well>();
        for(var s:WELLS){
            var town=WardPlan.at(s.x-20,s.z-20);
            boolean roof=town.roll()/3%3==2;
            String name=WardStreets.theme(town).name().toLowerCase(java.util.Locale.ROOT);
            list.add(new Well(name+(roof?"_hoist":"_spring"),s.u,s.v,roof?-1:1));
        }
        return list;
    }
    public static void draw(OathholdCanvas c){draw(c,SAMPLES);}
    public static void courtyards(OathholdCanvas c){draw(c,WELLS);}

    private static void draw(OathholdCanvas c,List<Sample> sites){
        for(var s:sites){
            var clip=c.clip();
            if(!c.intersects(s.u-24,s.v-24,s.u+23,s.v+23))continue;
            var bound=new BoundingBox(Math.max(clip.minX(),s.u-24),clip.minY(),Math.max(clip.minZ(),s.v-24),
                Math.min(clip.maxX(),s.u+23),clip.maxY(),Math.min(clip.maxZ(),s.v+23));
            var b=new OathholdCanvas(c.level(),bound,s.dx(),c.baseY(),s.dz(),c.random());
            OathholdOuterWards.build(b);
            OathholdPopulation.build(b);
        }
    }

    public enum Kind { BED, PERSON, KERB, FOUNDRY, SHOP, DOOR, ATTIC, LINK }
    public record Stop(int x,int y,int z,Kind kind){}

    public static List<Stop> route(){
        var list=new ArrayList<Stop>();
        var citizens=OathholdPopulation.sampleAllPlannedCitizens();
        for(var s:SAMPLES){
            var b=WardPlan.at(s.x-20,s.z-20);
            for(var f:Roundsman.ALL){
                var p=f.post();
                int dx=p.lx()-s.x,dz=p.lz()-s.z;
                if(dx>=-24 && dx<=23 && dz>=-24 && dz<=23)
                    list.add(new Stop(p.lx()+s.dx(),1,p.lz()+s.dz(),Kind.KERB));
            }
            // The eastern road of the Lily foundry reaches the exact
            // west edge of a sample. Include the whole clipped road,
            // just as we do for the delivery rounds above.
            for(var f:BellFoundry.ALL){
                var p=f.post();
                int dx=p.lx()-s.x,dz=p.lz()-s.z;
                if(dx>=-24 && dx<=23 && dz>=-24 && dz<=23)
                    list.add(new Stop(p.lx()+s.dx(),p.ly(),p.lz()+s.dz(),Kind.FOUNDRY));
            }
            for(var p:citizens)if(Math.abs(p.lx()-s.x)<=22 && Math.abs(p.lz()-s.z)<=22){
                list.add(new Stop(p.lx()+s.dx(),p.ly(),p.lz()+s.dz(),Kind.PERSON));
            }
            if(b.layout()==WardPlan.Layout.HOUSE){
                int x=10,z=b.copper()?19:18;
                for(int i=0;i<b.rotation();i++){
                    int next=b.mainWidth()-1-z;
                    z=x;
                    x=next;
                }
                list.add(new Stop(s.dx()+b.left()+x,2,s.dz()+b.back()+z,Kind.DOOR));
            }
            var homes=WardStreets.addresses(b);
            var cross=GalleryLink.forBlock(b,homes);
            if(cross!=null)for(int u=-6;u<=6;u++)
                list.add(new Stop(cross.x()+u+s.dx(),7,cross.z()+s.dz(),Kind.LINK));
            for(var home:homes){
                int x=s.dx()+home.x(),z=s.dz()+home.z();
                list.add(new Stop(x,2,z,Kind.SHOP));
                var house=home.house();
                if(house.attic())list.add(new Stop(x,2+house.top(),z,Kind.ATTIC));
                for(int i=1;i<house.floors();i++){
                    list.add(new Stop(x+house.turn()*house.pillowX(),2+5*i,z+house.turn()*house.pillowZ(),Kind.BED));
                }
            }
        }
        return list;
    }
}

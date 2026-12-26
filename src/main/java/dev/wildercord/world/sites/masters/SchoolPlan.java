package dev.wildercord.world.sites.masters;

import dev.wildercord.world.dungeons.Stonework;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;


/**
 * One immutable block plan per school, stored by vertical column. A 129
 * block facade can cross 81 chunks. Resolve its ornament and curves once
 * instead of rasterising the entire mountain for every chunk.
 */
final class SchoolPlan {
    static final int R=64, SIZE=R*2+1, BELOW=40, ABOVE=125;
    static final int NONE=-127;
    private static final ConcurrentHashMap<String,SchoolPlan> PLANS=new ConcurrentHashMap<>();

    static SchoolPlan of(String school){
        return PLANS.computeIfAbsent(school,SchoolPlan::build);
    }

    private static SchoolPlan build(String school){
        var plan=new Drawing();
        switch(school){
            case "ember","crimson" -> FurnacePalace.raise(plan,school.equals("crimson"));
            case "gale","thunder" -> StormPalace.raise(plan,school.equals("thunder"));
            case "stone","iron" -> QuarryPalace.raise(plan,school.equals("iron"));
            case "rime","tide" -> WaterPalace.raise(plan,school.equals("tide"));
            case "verdant","venom" -> GrovePalace.raise(plan,school.equals("venom"));
            case "dune","hourglass" -> DesertPalace.raise(plan,school.equals("hourglass"));
            case "starlit","dawn" -> SkyPalace.raise(plan,school.equals("dawn"));
            case "hollow","echo" -> ResonancePalace.raise(plan,school.equals("echo"));
            default -> throw new IllegalArgumentException(school);
        }
        return plan.freeze();
    }

    record Stone(Block rock,Block wall,Block edge,Block road,Block stair,Block lamp,Block finish) {}

    private static final ConcurrentHashMap<String,SchoolPlan> CAMPUSES=new ConcurrentHashMap<>();
    static final Extent PLATEAU=new Extent(R,R);
    static final Extent OLD_CAMPUS=new Extent(82,31);
    static final Extent CAMPUS=new Extent(115,31);

    static SchoolPlan campus(String school){
        return CAMPUSES.computeIfAbsent(school,name->{
            Drawing drawing=new Drawing(CAMPUS);
            SectCampus.build(drawing,name);
            return drawing.freeze();
        });
    }

    record Extent(int across,int inward){
        int width(){return across*2+1;}
        int depth(){return inward*2+1;}
        int index(int x,int z){
            if(Math.abs(x)>across || Math.abs(z)>inward)
                throw new IllegalArgumentException("School extent "+x+"/"+z+" outside "+this);
            return (z+inward)*width()+x+across;
        }
    }

    private final Extent shape;
    private final Column[] columns;
    final Stone stone;
    final int blocks;

    private SchoolPlan(Column[] columns,Stone stone,int blocks,Extent shape){
        this.shape=shape;
        this.columns=columns;
        this.stone=stone;
        this.blocks=blocks;
    }

    static final class Column {
        final byte grade;
        final byte[] heights;
        final BlockState[] states;

        Column(int grade,BlockState[] src,int n){
            this.grade=(byte)grade;
            heights=new byte[n];
            states=new BlockState[n];
            for(int i=0,j=0;i<src.length;i++){
                if(src[i]==null)continue;
                heights[j]=(byte)(i-BELOW);
                states[j++]=src[i];
            }
        }

        BlockState at(int y){
            if(y< -BELOW || y>=ABOVE)return null;
            int i=Arrays.binarySearch(heights,(byte)y);
            return i<0?null:states[i];
        }
    }

    Column column(int x,int z){return columns[shape.index(x,z)];}

    static final class Drawing {
        private final Extent shape;
        private final int[] land;
        private final BlockState[][] ink;
        private Stone stone;
        final Stonework p=new Stonework(this::put,this::grade);

        Drawing(){this(PLATEAU);}

        Drawing(Extent shape){
            this.shape=shape;
            land=new int[shape.width()*shape.depth()];
            Arrays.fill(land,NONE);
            ink=new BlockState[land.length][];
        }

        private int index(int x,int z){return shape.index(x,z);}

        void setStone(Stone stone){this.stone=stone;}
        Stone stone(){return stone;}

        private void put(int x,int y,int z,BlockState state){
            int col=index(x,z);
            if(y< -BELOW || y>=ABOVE)throw new IllegalArgumentException(state+" at "+x+"/"+y+"/"+z);
            if(ink[col]==null)ink[col]=new BlockState[ABOVE+BELOW];
            ink[col][y+BELOW]=state;
        }

        /** The top of a foundation. Columns without one are allowed to
         * bridge the landscape, so sky arches never flatten whole hills. */
        private void grade(int x,int y,int z,BlockState state){
            land[index(x,z)]=y;
            put(x,y,z,state);
        }

        void floor(int x,int y,int z,Block block){grade(x,y,z,block.defaultBlockState());}

        void tile(int x0,int y,int z0,int x1,int z1,Block block){
            for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)floor(x,y,z,block);
        }

        int height(int x,int z){return land[index(x,z)];}

        private SchoolPlan freeze(){
            var result=new Column[ink.length];
            int count=0;
            for(int i=0;i<ink.length;i++){
                if(ink[i]==null)continue;
                int n=0;
                for(var b:ink[i])if(b!=null)n++;
                result[i]=new Column(land[i],ink[i],n);
                count+=n;
            }
            return new SchoolPlan(result,java.util.Objects.requireNonNull(stone),count,shape);
        }
    }
}

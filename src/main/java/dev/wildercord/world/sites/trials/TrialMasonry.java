package dev.wildercord.world.sites.trials;

import net.minecraft.world.level.block.state.BlockState;

import static dev.wildercord.world.sites.trials.TrialMasonry.Material.*;

/**
 * The annulus outside a Trial's fighting floor. All coordinates are local, including
 * those on the far side. No chunk or world reads affect which stone gets placed.
 */
enum TrialMasonry {
    LEYLINE, CRUCIBLE, ECLIPSE;

    enum Material { FOOT, WALL, TRIM, INSET, LENS, LIGHT }
    @FunctionalInterface interface Pattern {
        void put(Material material, int x, int y, int z);
    }
    @FunctionalInterface interface Place {
        void set(BlockState state, int x, int y, int z);
    }

    void build(Place out, BlockState foot, BlockState wall, BlockState trim, BlockState inset,
               BlockState glass, BlockState light) {
        BlockState[] stones = {foot,wall,trim,inset,glass,light};
        draw((m,x,y,z) -> out.set(stones[m.ordinal()], x, y+6, z));
    }

    private static final int[] SETBACK = {5,4,3,3,2,2,1,1,1,0,0,0,0,0};

    void draw(Pattern out) {
        for (int quarter=0; quarter<4; quarter++) {
            // The four corner towers face along the diagonal. The inner corner is
            // the original suspended lantern and chain, left in the open.
            int turn = quarter;
            Pattern rotated = (m,x,y,z) -> {
                switch (turn) {
                    case 0 -> out.put(m,x,y,z);
                    case 1 -> out.put(m,40-z,y,x);
                    case 2 -> out.put(m,40-x,y,40-z);
                    default -> out.put(m,z,y,40-x);
                }
            };
            for (int mirror=0; mirror<2; mirror++) {
                Pattern side = mirror==0 ? rotated : (m,x,y,z) -> rotated.put(m,z,y,x);
                tower(side);
                // Leave the stepped north gate and its five-wide approach clear.
                arcade(side,mirror==0 ? turn==0 : turn==1);
            }
        }
    }

    /** The side wall sweeps around the circular arena. Pairs of illuminated
     * lancets lead the eye inward to the staged pillars already on the floor. */
    private void arcade(Pattern p, boolean entry) {
        for (int x=7; x<=(entry ? 15 : 20); x++) {
            int depth = SETBACK[x-7];
            int bay = x==20 ? 0 : (x-7)%4;
            int rise = bay==0 ? 0 : bay==2 ? 2 : 1;
            int arch = switch (this) {
                case LEYLINE -> 8+rise;
                case CRUCIBLE -> 7+(rise>0 ? 1 : 0);
                case ECLIPSE -> 7+rise*2;
            };
            if (bay==0) {
                for (int y=1; y<=arch+3; y++) {
                    p.put(y==1 || y==6 || y==arch+2 ? TRIM : WALL,x,y,depth);
                    if (depth>0 && y<=6) p.put(y==5 ? LIGHT : y==1 ? TRIM : FOOT,x,y,depth-1);
                }
                p.put(LIGHT,x,arch+3,depth);
            } else {
                for (int y=2; y<=5; y++)
                    p.put(bay==2 ? y==4 ? LIGHT : INSET : WALL,x,y,depth);
                p.put(TRIM,x,6,depth);
                p.put(INSET,x,arch,depth);
                p.put(TRIM,x,arch+1,depth);
                if (this==CRUCIBLE) p.put(bay==2 ? LIGHT : WALL,x,arch+2,depth);
                if (this==ECLIPSE && bay==2) p.put(LIGHT,x,arch+2,depth);
            }
            if (depth>0 && SETBACK[x-6]<depth) {
                // Stitch diagonal steps in the cornice and anchor the hanging lights.
                p.put(WALL,x,arch,depth-1);
                p.put(TRIM,x,arch+1,depth-1);
            }
        }
    }

    private void tower(Pattern p) {
        int high = this==ECLIPSE ? 13 : this==CRUCIBLE ? 15 : 16;
        // Two stepped plinths, one for each side of the open corner chamber.
        for (int x=1; x<=6; x++) for (int z=1; z<=x; z++) {
            if (x==6 && z>=5) continue;
            for (int y=-6; y<=1; y++) {
                p.put(y==1 || y==-1 ? TRIM : FOOT,x,y,z);
            }
        }
        for (int y=2; y<=high; y++) {
            boolean course = y==3 || y==7 || y==high-1;
            for (int x=2; x<=6; x++) {
                p.put(course ? TRIM : x==4 ? INSET : WALL,x,y,2);
                if (x==2 || x==6 || y<=4)
                    p.put(course ? TRIM : FOOT,x,y,3);
            }
            if (course) for (int x=1; x<=6; x++) p.put(TRIM,x,y,1);
            if (y>3 && !course) {
                p.put(y%4==1 ? LIGHT : INSET,4,y,2);
                p.put(y%4==1 ? LENS : TRIM,4,y,1);
            }
            if (y<=5 || y>=high-3) {
                p.put(y==5 || y==high ? TRIM : WALL,2,y,1);
                p.put(y==5 || y==high ? TRIM : WALL,6,y,1);
            }
        }
        for (int x=2; x<=6; x++) {
            p.put(WALL,x,high,3);
            p.put(TRIM,x,high,4);
        }
        switch (this) {
            case LEYLINE -> spire(p,high);
            case CRUCIBLE -> flue(p,high);
            case ECLIPSE -> crescent(p,high);
        }
    }

    private static void spire(Pattern p,int high) {
        for (int y=high+1; y<=23; y++) {
            int inset = (y-high)/3;
            int x = 2+inset;
            p.put(y==23 ? LIGHT : y%3==0 ? INSET : FOOT,x,y,x);
            p.put(y==22 ? LIGHT : TRIM,6,y,2+inset);
            p.put(y%2==0 ? WALL : INSET,5,y,2+inset);
            if (y<=20) p.put(y==19 ? LIGHT : WALL,4,y,2+inset);
        }
        p.put(TRIM,5,23,5);
        p.put(LIGHT,5,24,5);
        p.put(TRIM,5,25,5);
    }

    private static void flue(Pattern p,int high) {
        // Crenellated stacks. Colour comes from fired clay and glass, without fire blocks.
        for (int y=high+1; y<=22; y++) {
            boolean lip = y==high+1 || y==21;
            for (int x=2; x<=5; x++) {
                p.put(lip ? TRIM : x==4 ? y==20 ? LIGHT : INSET : WALL,x,y,2);
                p.put(lip ? TRIM : x==4 ? LIGHT : FOOT,x,y,5);
                if (lip) p.put(FOOT,x,y,1);
            }
            if (y<=19) p.put(y==19 ? TRIM : WALL,6,y,3);
        }
        p.put(WALL,6,19,4);
        p.put(FOOT,6,19,5);
        p.put(TRIM,6,23,6);
        p.put(LIGHT,6,24,6);
    }

    private static void crescent(Pattern p,int high) {
        // A split white canopy around a suspended dark crystal.
        int[] curve = {2,1,1,1,2,2,3,4,5,6};
        for (int i=0; i<curve.length; i++) {
            int depth = curve[i], y = high+1+i;
            for (int x=3; x<=6; x++) {
                p.put(x==3 ? TRIM : x==4 ? INSET : WALL,x,y,depth);
                if (i>0 && depth!=curve[i-1]) p.put(x==4 ? LIGHT : WALL,x,y,curve[i-1]);
            }
            if (i==3) p.put(LIGHT,5,y,depth);
        }
        p.put(TRIM,6,24,6);
        p.put(LIGHT,6,25,6);
    }
}

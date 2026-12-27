package dev.wildercord.world.sites.oathhold;

/** Numbering and positions are safe to read before the block registry
 * is ready. The two columns align with the seating at the Long Table. */
public final class ClockworkHouse {
    private ClockworkHouse(){}
    public static final int WALK=-132;
    public static int side(int i){return i<3?-1:1;}
    public static int x(int i){return WALK+side(i)*6;}
    public static int y(int i){return i%3==0?0:16;}
    public static int z(int i){return switch(i%3){case 0->-24;case 1->-67;default->-88;};}
    public static int ending(int meal,int i){
        if((FamilySupper.served(meal)&1<<i)==0)return 0;
        return FamilySupper.second(meal,i)?2:1;
    }
}

package dev.wildercord.world.sites.oathhold;

/** Registry-free lot rules shared between the ward builders and census.
 * The old first-lot rolls also select the additional householders here. */
record WardPlan(int cx,int cz,int roll){
    enum Layout { COMMON, HOUSE, STREET, COURT }
    static WardPlan at(int x0,int z0){
        return new WardPlan(x0+20,z0+20,OathholdOrigin.hash(x0,77,z0));
    }
    int first(){return OathholdOrigin.hash(cx-20,3,cz-20);}
    boolean householder(){return roll>=18 && roll%2==0 && first()%3!=2;}
    int front(){return (roll&1)==0?1:-1;}
    boolean copper(){return (roll&2)==2;}
    int rotation(){return (roll/4)%4;}
    int mainWidth(){return copper()?22:21;}
    int left(){return cx-10-(copper() && front()>0?1:0);}
    int back(){return cz-(front()>0?20:copper()?1:0);}
    Layout layout(){return roll<18?Layout.COMMON:roll<50?Layout.HOUSE:roll<82?Layout.STREET:Layout.COURT;}
    boolean east(){return cx>0;}
    boolean north(){return cz<0;}
}

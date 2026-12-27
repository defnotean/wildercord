package dev.wildercord.world.sites.oathhold;

import java.util.List;
import static java.lang.Math.*;

/** Local storefront coordinates. Each has a beam for an illuminated
 * sign and a real counter below, at the edge of the carriageway. */
public final class ShopWindow {
    private final Frontage.Lot lot;
    private ShopWindow(Frontage.Lot lot){this.lot=lot;}
    public static final List<ShopWindow> ALL=Frontage.LOTS.stream().map(ShopWindow::new).toList();
    public int x(int u,int v){return lot.x(u,v);}
    public int z(int u,int v){return lot.z(u,v);}
    public float yaw(){return lot.yaw();}
    public int shop(){return lot.shop().ordinal();}
    public int sill(){return lot.sill();}
    public int trim(){return lot.cut();}
    public int middle(){return lot.middle();}
    public int side(){return lot.hand();}
    public int pattern(){return pattern(lot);}
    public int design(){return design(lot);}
    static int design(Frontage.Lot h){
        return switch(h.shop()){
            case SILK,DYE,SAILS,INCENSE->0;
            case SHIELDS,STEEL,BOWS,LEATHER->1;
            case GLASS,BALM,SILVER,CHARTS->2;
            case BREAD,QUILL,CATCH,PASTRY->3;
        };
    }
    static int pattern(Frontage.Lot h){
        int n=h.middle()/48;
        return floorMod(n*5+(h.hand()<0?3:0)+(h.middle()%48>24?2:0)+h.road().ordinal(),6);
    }
}

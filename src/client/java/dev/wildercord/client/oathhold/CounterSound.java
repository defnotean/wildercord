package dev.wildercord.client.oathhold;

import dev.wildercord.world.sites.oathhold.SillFolk;

/** Contacts of AtTheWindow's left and right tools. Sample one selected
 * stroke per cycle, in game time shared with the hand solver. No late
 * catch-up after a conversation, a missed stroke or an inaudible visit. */
final class CounterSound {
    private CounterSound(){}
    static String at(SillFolk f,long t){
        int p=f.workPeriod(), k=Math.floorMod(t+f.id()*21,p);
        // Once the customer gets their attention they put down the tool.
        if(f.attention(t)>.26 || f.step(t).work()<.55)return null;
        return switch(f.job()){
            case BREAD->k==0?"roll":null;             // forward pass
            case CLOTH->k==0?"bolt":null;             // work stretched
            case TEA->k==(p+4)/8?"pestle":null;        // cos(4c) bottom
            case IRON->k==(p+3)/6?"file":null;        // cos(3c) bottom
            case HORSE->k==(p+4)/8?"chip":null;       // sin(2c) end of cut
            case INK->k==p/2?"brush":null;            // return across paper
            case FISH->k==0?"drop":null;              // fish held high
            case CASH->k==p/2?"count":null;           // coin back on table
            case MUSIC->k==p/4?"spring":null;         // thumb winds box
            case DANCER->k==(p+4)/8?"fan":null;
            case READER->k==0?"turn":null;
            case PORTER->k==p/2?"purse":null;
            case LUNCH->k==p/4?"wipe":null;
            case ROWER->k==p/4?"rig":null;
            case BLOOMS->k==0?"leaf":null;
        };
    }
}

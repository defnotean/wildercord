package dev.wildercord.client;

/** A delayed spawn gets half a second at most. Never reopen over a
 * changed screen, combat, or an actor who has already moved away. */
enum GreetingArrival {
    WAIT, SHOW, DROP;
    static GreetingArrival step(int age,boolean clear,boolean ready,boolean found,boolean nearby){
        if(age<0 || age>10 || !clear || !ready)return DROP;
        if(!found)return age<10?WAIT:DROP;
        return nearby?SHOW:DROP;
    }
}

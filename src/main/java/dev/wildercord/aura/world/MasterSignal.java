package dev.wildercord.aura.world;

import java.util.Locale;

/**
 * One per encounter. A change is published on the decision tick, even for a
 * three-tick tell. A held pose allocates no label and queues no name update.
 */
final class MasterSignal {
    private static final String PREFIX="boss.wildercord.master.";
    private int school=-1, challengers;
    private long seconds;
    private String label;
    private MasterTechniques.Technique form;

    String lobby(int school,int challengers,long seconds){
        if(this.challengers==challengers && this.seconds==seconds && same(school,"prepare",null))return null;
        this.challengers=challengers;
        this.seconds=seconds;
        return mark(school,"prepare",null);
    }

    String attack(int school,MastersRules.Move move,MasterTechniques.Technique form,
                  boolean pursuit,boolean crosswind,boolean fracture){
        if(move==MastersRules.Move.TECHNIQUE){
            if(form==null)return status(school,"technique");
            return same(school,"technique",form)?null:mark(school,"technique",form);
        }
        if(move==MastersRules.Move.PURSUIT_BREAK && pursuit)return status(school,"pursuit_strike");
        if(move==MastersRules.Move.CROSSWIND_REPRISE && crosswind)return status(school,"crosswind_reply");
        if(move==MastersRules.Move.STONE_FRACTURE && fracture)return status(school,"fracture_reply");
        // Compare the stable enum name before forming the localized key.
        return status(school,move.name());
    }

    String rest(int school,boolean broken,boolean burning,boolean breathing,boolean guard,boolean open){
        return status(school,broken?"broken":burning?"afterburn":breathing?"breathing":
            guard?"guard":open?"recover":"ready");
    }

    private String status(int school,String label){
        return same(school,label,null)?null:mark(school,label,null);
    }

    private boolean same(int school,String label,MasterTechniques.Technique form){
        return school==this.school && label.equals(this.label) && form==this.form;
    }

    private String mark(int school,String label,MasterTechniques.Technique form){
        this.school=school;
        this.label=label;
        this.form=form;
        return form==null?PREFIX+label.toLowerCase(Locale.ROOT):form.translationKey();
    }
}

"""Residents of the upper court, from the gate duel to the archives."""
from rig_art import SIDES
from sect_court_stitch import figure
from sect_court_heads import face, crown, sweep, knot, long_tail
from sect_court_duel import field
from sect_court_pose import ready,settle
from sect_anatomy import set_pose


def make(i,school):
    p=figure(i,school)
    face(p,i)
    crown(p,i)
    if i in (12,13):
        sweep(p,i)
        if i==12:
            knot(p)
            field(p)
        else:
            from sect_court_duel import ceremony
            long_tail(p)
            ceremony(p)
    elif i in (14,15):
        from sect_court_watch import marshal
        marshal(p,i==15)
    elif i==16:
        from sect_court_regalia import instructor
        instructor(p)
    elif i==17:
        from sect_court_regalia import elder
        elder(p)
    elif i==18:
        from sect_court_service import archivist
        archivist(p)
    elif i==19:
        from sect_court_service import sweeper
        sweeper(p)
    elif i==20:
        from sect_court_garden import gardener
        gardener(p)
    else:raise ValueError(i)
    return p


def finish(p,i):
    # Rebase all duty tools in sect_anatomy.equip after this hook.
    if i==14:
        from sect_court_watch import hammer
        hammer(p)
    if i==20:
        from sect_court_garden import spade
        from sect_court_service import broom
        spade(p)
        broom(p)
    assert p.rig.joints['kit_bowl'].data['parent']=='grip_right'


def pose(p,i):
    if i==20:
        from sect_court_garden import offering
        from sect_court_service import sweeping
        sweeping(p)
        offering(p)
    if i==19:
        from sect_court_service import tips_hat,sweeping
        tips_hat(p)
        sweeping(p)
    if i==18:
        from sect_court_service import taking_notes
        taking_notes(p)
    if i in (14,15):
        from sect_court_watch import on_watch
        on_watch(p,i)
    if i==17:
        from sect_court_regalia import invocation
        invocation(p)
    if i==16:
        from sect_court_regalia import folded
        folded(p)
    if i in (12,13):
        ready(p,i)
        for a in p.rig.clips.values():
            at=a is p.rig.clips['animation.'+p.role+'.at_ease']
            for k in range(4):
                bend=(3,5,7,12)[k] if at and i==12 else (57,61,2,2)[k] if at else (38,43,47,59)[k]
                set_pose(a,'digit_'+str(k),(bend,0,0),(.86,0,.42),k*.043)
    settle(p,i)

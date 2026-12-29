"""Residents of the upper court, from the gate duel to the archives."""
from rig_art import SIDES
from sect_court_stitch import figure
from sect_court_heads import face, crown, sweep, knot, long_tail
from sect_court_duel import field
from sect_court_pose import ready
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
    else:raise ValueError(i)
    return p


def finish(p,i):
    # Rebase all duty tools in sect_anatomy.equip after this hook.
    assert p.rig.joints['kit_bowl'].data['parent']=='grip_right'


def pose(p,i):
    if i in (12,13):
        ready(p,i)
        for a in p.rig.clips.values():
            at=a is p.rig.clips['animation.'+p.role+'.at_ease']
            for k in range(4):
                bend=(3,5,7,12)[k] if at and i==12 else (97,86,2,1)[k] if at else (38,43,47,59)[k]
                set_pose(a,'digit_'+str(k),(bend,0,0),(.86,0,.42),k*.043)

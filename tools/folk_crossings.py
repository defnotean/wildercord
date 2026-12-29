"""The sixteen working travellers. Keep RoadHand's public names, clocks
and order, and emit the same five independent UUID dye channels.
"""
from folk_palette import weave
from folk_road_cut import person,ROLES
from folk_road_faces import portrait
from folk_road_motion import perform
import folk_road_river as river
import folk_road_hill as hill
import folk_road_meadow as meadow
import folk_road_post as post


def traveller(job,costume):
    assert costume.__name__==ROLES[job]
    p=person(job)
    portrait(p,p.fit)
    costume(p,p.fit)
    perform(p,p.fit)
    return p


def miller():
    return traveller(0,river.miller)


def netweaver():
    return traveller(1,river.netweaver)


def boatwright():
    return traveller(2,river.boatwright)


def tutor():
    return traveller(3,river.tutor)


def delver():
    return traveller(4,hill.delver)


def factor():
    return traveller(5,hill.factor)


def runesmith():
    return traveller(6,hill.runesmith)


def courier():
    return traveller(7,hill.courier)


def papermaker():
    return traveller(8,meadow.papermaker)


def beekeeper():
    return traveller(9,meadow.beekeeper)


def shepherd():
    return traveller(10,meadow.shepherd)


def herbalist():
    return traveller(11,meadow.herbalist)


def lightkeeper():
    return traveller(12,post.lightkeeper)


def assayer():
    return traveller(13,post.assayer)


def surveyor():
    return traveller(14,post.surveyor)


def lookout():
    return traveller(15,post.lookout)


PEOPLE=(miller,netweaver,boatwright,tutor,delver,factor,runesmith,courier,
        papermaker,beekeeper,shepherd,herbalist,lightkeeper,assayer,surveyor,lookout)


def write(g):
    from folk_vigil import write as vigil
    vigil(g)
    for draw in PEOPLE:
        p=draw()
        weave(p.rig,p.swatches).write(g)

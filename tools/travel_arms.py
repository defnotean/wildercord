"""The sword left in a ruin and the hunting hook.
Author sharp faces separately so axe contact follows the beard and heel.
"""
import json
from master_forge import (Forge,DESIGNS,RIDGE,FRAME,GEM,
                          DARK,FACE,BEVEL,EDGE,BLACK,METAL,GOLD,GRIP,RUNE,HOT,STONE)
from disciple_blades import BLUE_STEEL,COLD,OXIDE,grip,guard,forge as jian

PLATE=[COLD,BLUE_STEEL,OXIDE,BLACK,OXIDE,BLUE_STEEL,COLD]
RIM=[COLD,BLUE_STEEL,BLACK,COLD]
SCAR=[RUNE,HOT,RUNE,HOT]


def fallen(row):
    f=Forge('fallen')
    grip(f,3)
    f.pair([(0,3.7,1.73,1.53),(5,3.85,1.05,1.04),(7.65,1.5,.24,.43)],RIM)
    for s in (-1,1):
        f.barb(s*5.75,3.2,s*7,6,1.13,FRAME)
        f.stone(s*5.7,3.21,.73,.91,1.1,colors=FRAME)
    start=len(f.faces)
    f.sword([(4,0,2.33,1.19),(6,0,3.29,1.25),(13.46,0,3.06,1.12),
             (14.1,-.39,2.67,1.07),(15.67,0,3.02,1.04),(23.34,0,2.93,1),
             (24.08,.45,2.5,.98),(24.7,.38,2.61,.96),(26,0,2.95,.94),
             (30.9,0,2.74,.91),(36.84,-.32,2.26,.8),(41.3,0,.04,.04)],PLATE)
    stop=len(f.faces)
    for s in (-1,1):
        path=[(0,6.5),(-.11,11),(1.05,13.68),(-.69,15.4),(-.56,20.11),
              (-1.37,23.51),(.63,25.24),(-.55,28.8),(.55,33.5),(.15,39.65)]
        f.trim([(x,y,.16 if i<8 else .08,.14) for i,(x,y) in enumerate(path)],SCAR,s*.84)
        for x,y,u,v in [(1,13.68,2.74,14.5),(-.7,15.4,-2.42,17.5),(-1.38,23.51,-2.2,24.34),
                        (.63,25.24,2.48,22.6),(-.55,28.8,-2.45,29.24),(.55,33.5,2.3,35.9)]:
            f.barb(x,y,u,v,.18,SCAR,s*.83)
        for u in (-1,1):
            f.barb(u*1.9,4.37,u*2.8,10,.62,FRAME,s*1.06)
    return pack(f,row,start,stop)


def null_hook(row):
    f=Forge('hunter')
    f.loft([(-7,0,.81,.81),(26,0,.91,.91)],RIDGE,[BLACK,GRIP,OXIDE,BLACK])
    for j in range(12):
        y=j*1.38-5.67
        f.loft([(y,0,.92,.92),(y+.5,0,.9,.9)],RIDGE,[OXIDE,BLUE_STEEL,GRIP,BLACK])
    for y in (-6.5,7.5,15.3,20.1,26.1):
        f.loft([(y-.72,0,1,1),(y,0,1.4,1.4),(y+.53,0,.98,.98)],RIDGE,RIM)
    f.stone(0,24.41,2.89,3.18,1.71,colors=RIM)
    f.stone(0,24.3,1.51,1.84,1.92,colors=GEM)
    start=len(f.faces)
    # Asymmetric hooked top and biting tips. Offset the whole edge on
    # +X, which becomes the leading edge on the downstroke in game.
    f.sword([(14.1,9.84,.03,.03),(17.79,8.64,.99,.76),(19.7,7.68,1.67,.96),
             (21.75,6,3.09,1.09),(22.64,4.58,4.37,1.17),(25.34,4.11,4.7,1.24),
             (29.42,5.41,3.11,1.06),(32.61,6.85,.03,.03)],PLATE)
    f.barb(-.3,24.64,-5.43,21.46,2.16,RIM)
    f.barb(0,26.7,-1.58,31.16,1.67,RIM)
    stop=len(f.faces)
    for s in (-1,1):
        f.trim([(3,24.1,.36,.22),(4.73,24.21,.36,.24),(5.7,27.43,.31,.24),
                (7.32,28.62,.02,.02)],SCAR,1.01*s)
        f.trim([(4.73,24.21,.23,.19),(6.81,23.9,.41,.27),(6.18,21.61,.42,.26),
                (8.16,21.91,.21,.21),(9.22,17.13,.04,.04)],SCAR,s*.92)
    f.barb(0,18.61,4.83,21.91,.85,RIM)
    f.stone(0,-6.16,1.23,1.21,1.07,colors=RIM)
    return pack(f,row,start,stop)


def pack(f,row,start,stop):
    return dict(row=row,points=f.points,faces=f.faces,steel=start,stop=stop)


def travel(school,row):
    # A light professional blade with a ring pommel, a narrow groove and
    # a shortened point. Apprentice inlays grow up to this ancestor's outline.
    blade=jian(school,row,3)
    blade['points']=[(round(x*.94,4),round(y*(.92 if y>0 else 1),4),z) for x,y,z in blade['points']]
    blade['spine']=[[round(y*.92,4),round(x*.94,4)] for y,x in blade['spine']]
    f=Forge(school)
    f.circle(0,-6.03,1.37,.27,mats=FRAME,count=10)
    f.stone(0,-6.1,.59,.71,1.81,colors=GEM)
    count=len(blade['points'])
    blade['points']+=f.points
    blade['faces']+=[(m,a+count,b+count,c+count,d+count) for m,a,b,c,d in f.faces]
    return blade


def write(g):
    models={}
    for row,fn in enumerate(DESIGNS):
        models['fallen/'+fn.__name__]=fallen(row)
        models['teacher/'+fn.__name__]=travel(fn.__name__,row)
        if fn.__name__=='hollow':
            models['hunter']=null_hook(row)
    (g.ASSETS/'rigs/road_arms.json').write_text(
        json.dumps(models,separators=(',',':'))+'\n',encoding='utf8',newline='\n')

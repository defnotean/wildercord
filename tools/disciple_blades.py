"""Four apprenticeships of the jian. All dimensions are in model pixels
measured from the palm. Inlaid channels run up both broad faces. These
are exercises, separate from the sixteen duellists' combat meshes."""
import json
import math

from master_forge import (Forge,DESIGNS,GROOVE,RIDGE,FRAME,GEM,
                          DARK,FACE,BEVEL,EDGE,BLACK,METAL,GOLD,GRIP,RUNE,HOT,STONE)
ASH,MAPLE,BLUE_STEEL,COLD,OXIDE=range(11,16)
PLAIN=[MAPLE,GRIP,ASH,MAPLE]
PIN=[GOLD,METAL,METAL,GOLD]
LIT=[RUNE,RUNE,HOT,STONE]

# Width, sweep, tip kick, and a sequence of point heights. The eye can
# follow the parent weapon in the changing silhouette, even edge on.
PROFILES={
    'ember':(1.54,.12,.2, (1,.89,1.1,.92,1.13,.93,.78)),
    'gale':(1.26,1.61,1.8,(1,.98,.91,.86,.91,1.08,1.09)),
    'stone':(2.31,0,0,    (1,1.16,1.09,1.02,1.15,1.12,.91)),
    'rime':(1.46,0,0,     (1,1.28,.84,.68,.6,.64,.97)),
    'thunder':(1.71,-.75,2.2,(1,.71,.79,.91,1.07,.89,1.21)),
    'verdant':(1.62,1.03,.64,(1,.84,.79,1.25,1.32,.9,.57)),
    'hollow':(1.64,-.72,1.84,(1,1.12,.61,.58,.63,1.21,1.53)),
    'starlit':(1.35,0,0,  (1,1.41,.98,.72,.78,.61,.49)),
    'hourglass':(1.91,0,0,(1,1.24,.91,.52,.88,1.12,.73)),
    'crimson':(1.41,2.36,1.26,(1,.88,.98,1.04,.95,.87,1.02)),
    'tide':(1.85,-1.88,-.5,(1,.93,.96,1.26,.95,1.27,1.31)),
    'iron':(2.18,0,.54,   (1,1.2,1.11,1.14,1.17,1.13,1.11)),
    'dune':(1.74,2.48,.95,(1,.88,1,1.22,1.31,1.33,1.14)),
    'echo':(1.62,0,0,     (1,.96,.82,1.04,.87,1.08,.99)),
    'dawn':(1.93,.56,1.08,(1,1.34,.86,.97,1.14,1.32,.72)),
    'venom':(1.57,-1.12,-.5,(1,.83,.97,1.12,.93,.97,1.31)),
}


def grip(f,tier):
    finish=PLAIN if tier==0 else FRAME
    f.loft([(-5.6,0,.82,.77),(3.5,0,.82,.78)],RIDGE,[BLACK,GRIP,GRIP,BLACK])
    for i in range(5):
        y=-4.84+i*1.54
        mat=METAL if i in (0,4) else ASH if tier==0 else FACE
        f.loft([(y,0,.88,.81),(y+.35,0,.9,.83)],RIDGE,[mat]*4)
    f.stone(0,-5.64,1.57,1.62,1.4,colors=finish)
    f.stone(0,-5.64,.88,.96,1.6,colors=GEM)
    f.stone(0,3.81,2.11,1.69,1.49,colors=finish)
    if tier:
        f.stone(0,3.81,1.17,1.27,1.91)


def guard(f,t):
    if t==0:
        f.pair([(0,3.51,.84,.93),(2.8,3.51,.94,1.1),(3.73,3.19,.48,.61)],PLAIN)
        return
    if t==1:
        f.pair([(0,3.54,.76,.91),(3.1,3.69,.89,1.1),
                (4.51,4.61,.57,.66),(5.07,6.21,.033,.042)],PIN)
        return
    f.pair([(0,3.6,.86,1.27),(3.49,3.71,1,1.09),(5.72,5.31,.76,.92),
            (6.65,7.27,.039,.041)],FRAME)
    if t==2:
        for s in (-1,1):f.barb(2.07*s,3.41,5.11*s,2.04,.68,PIN)
        return
    # The highest grade earns the school's signature guard.
    name=f.name
    for s in (-1,1):
        if name=='ember':
            for i in range(4):
                f.barb(s*(2.67+i*.96),3.45+i*.59,s*(5.53+i*.96),2.04+i*1.89,.72,PIN)
            f.barb(s*1.5,3.67,s*3.69,9.39,1.18,FRAME)
            f.barb(s*1.18,4.71,s*3.43,8.27,.53,GEM,-.41)
        elif name=='gale':
            for j in range(3):f.barb(s*2.32,3.91,s*(6.5+j),7.24-j*2.34,.91-j*.13,PIN)
        elif name=='stone':
            f.trim([(s*1.46,3.94,1,1),(s*4,4.21,1.24,1.23),(s*4,8.71,1.55,.86),
                    (s*3.54,9.02,.67,.68)],FRAME)
            f.stone(s*4,7.44,.66,1.12,1.57)
        elif name=='rime':
            for j in range(3):
                f.stone(s*(3.07+1.5*j),4.52+j*.6,.77,4.18-j*.68,.95,colors=PIN)
        elif name=='thunder':
            f.trim([(s*2,3.4,.77,.94),(s*6,8.41,1.3,.93),(s*3,7.19,.81,.94),
                    (s*6,12.35,.046,.12)],LIT)
        elif name=='verdant':
            for j in range(3):
                f.barb(s*(2+j),3.7,s*(3.6+j*1.87),10.49-j*3,1.3,FRAME,swell=.55)
        elif name=='hollow':
            f.circle(s*4,4,2.4,.44,mats=FRAME,count=10)
            f.stone(s*4,4,.91,1.86,1.51)
        elif name=='starlit':
            f.stone(s*4,4,2.61,.67,.81,colors=PIN)
            f.stone(s*4,4,.72,3.19,1.13)
        elif name=='hourglass':
            f.trim([(s*2,2.2,.5,.5),(s*5,2.2,.67,.88),(s*2.1,6.1,.71,.82),
                    (s*5.5,11,.39,.59)],PIN)
        elif name=='crimson':
            f.trim([(s*2,3,.51,.93),(s*4,.51,1.17,.93),(s*4.32,-.85,.68,.51),
                    (s*2.5,-2,.1,.06)],FRAME)
        elif name=='tide':
            f.circle(4.4*s,6.2,2.5,.7,start=-70 if s==1 else 30,end=176 if s==1 else 252,count=9)
            f.stone(4.4*s,6.2,.88,1.78,1.3)
        elif name=='iron':
            f.trim([(s*.74,4,1.14,1.17),(s*5.83,4,1.54,1.39),(s*7.41,1.87,1.21,1.12)],FRAME)
            f.stone(s*5.79,4,.73,.78,1.75,colors=LIT)
        elif name=='dune':
            f.barb(s*2.13,4.21,s*7.77,1.44,1.07,PIN)
            f.circle(s*4.72,3.13,1.51,.44,count=8)
        elif name=='echo':
            for j in range(2):
                f.trim([(s*(2+j),3.37,.78,1.17),(s*(4.17+j),7.31,.84,.91),
                        (s*(4.83+j*2),11.81-2*j,.23,.44)],PIN)
        elif name=='dawn':
            for j in range(4):f.barb(s*(2+j),4,s*(3.6+j*1.71),11.85-j*2.51,.68,PIN)
        elif name=='venom':
            f.barb(s*5.74,5.32,s*6.57,.14,.94,FRAME)
            f.stone(s*4.91,4.93,.61,1.1,1.43)


def forge(name,row,t):
    f=Forge(name)
    grip(f,t)
    guard(f,t)
    start=len(f.faces)
    r,bow,kick,width=PROFILES[name]
    end=(28.7,31.7,34.7,38.2)[t]
    gain=(.13,.43,.75,1.)[t]
    reach=(end-4)/7
    stations=[]
    for i,v in enumerate(width):
        u=i/6
        bend=u*u*bow
        if name in ('ember','venom'):bend+=math.sin(i*2.24)*.7
        if name=='thunder':bend+=.96*(i%2)
        w=1.19+(v*r-1.19)*gain
        stations.append((4+i*reach,gain*bend,w,.68+t*.076))
    stations.append((end,(bow+kick)*gain,.029,.04))
    mat=([MAPLE,ASH,ASH,MAPLE,ASH,ASH,MAPLE] if t==0 else
         [COLD,BLUE_STEEL,COLD,OXIDE,COLD,BLUE_STEEL,COLD] if t==1 else
         [EDGE,FACE,BEVEL,DARK,BEVEL,FACE,EDGE])
    f.sword(stations,mat)
    if t==3 and name=='echo':
        for s in (-1,1):f.barb(s*.49,19,s*2.66,end-.8,.94)
    if t>=2 and name in ('stone','iron'):
        for i in (1,3,5):
            y,x,w,_=stations[i]
            for s in (-1,1):f.barb(x+s*w*.74,y,x+s*w*1.36,y+1.75,.66)
    stop=len(f.faces)
    if t:
        for side in (-1,1):
            depth=side*(.58+t*.069)
            run=(0,3,5,8)[t]
            f.trim([(x,y,.092+t*.063 if i+1<run else .026,.19)
                    for i,(y,x,w,d) in enumerate(stations[:run])],LIT,depth)
            if t>=2:
                for i in range(1,run-1):
                    y,x,w,d=stations[i]
                    v,u,ww,_=stations[i+1]
                    sign=1 if i%2 else -1
                    f.barb(x,y-.4,u+ww*.62*sign,v-.2,.21,GEM,depth)
                    if t==3:f.barb(x,y-.4,u-ww*.62*sign,v-.2,.21,GEM,depth)
    # The same centerline that was used for the actual forged cross
    # sections lets both hands steer a curved blade into contact.
    return dict(row=row,points=f.points,faces=f.faces,steel=start,stop=stop,
                spine=[[round(y,4),round(x,4)] for y,x,_,_ in stations])


def write(g,atlas,swatch):
    data={}
    for row,fn in enumerate(DESIGNS):
        for m,colour in enumerate(('af693a','f1b66b','888c9e','e2edf7','453f53')):
            atlas.paste(swatch(colour,row*37+m),((11+m)*32,32*row))
        for rank in range(4):
            data[fn.__name__+'/'+str(rank)]=forge(fn.__name__,row,rank)
    (g.ASSETS/'rigs/disciple_blades.json').write_text(
        json.dumps(data,separators=(',',':'))+'\n',encoding='utf8',newline='\n')

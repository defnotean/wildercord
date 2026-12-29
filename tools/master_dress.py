"""Layered sleeves, shaped hems and working hands for the sword schools."""
from master_tailor import bell, pendant, gem, knot
from rig_art import arc

S=(-1,1)
# Inner leg, top boot, shoe, tunic and long tie. Colours independent
# of those used in the projecting spell, even on the fastest phase.
LAYERS={
    'ember':('char','ivory','char','char','garnet'),
    'gale':('depth','mint','ivory','mint','lagoon'),
    'stone':('basalt','char','steel','basalt','lava'),
    'rime':('midnight','sable','midnight','midnight','cerulean'),
    'thunder':('amethyst','midnight','sable','iris','gold'),
    'verdant':('ivory','fir','pine','fir','leaf'),
    'hollow':('sable','plum','plum','black','orchid'),
    'starlit':('midnight','midnight','iris','midnight','ivory'),
    'hourglass':('char','walnut','walnut','char','gold'),
    'crimson':('sable','wine','wine','sable','garnet'),
    'tide':('cobalt','midnight','char','cobalt','ivory'),
    'iron':('char','steel','steel','steel','walnut'),
    'dune':('ivory','char','char','walnut','scarlet'),
    'echo':('ivory','plum','iris','plum','mauve'),
    'dawn':('lava','ivory','ivory','ivory','gold'),
    'venom':('sable','iris','iris','plum','lime')
}


def feet(p):
    key=p.school
    pants,boot,shoe,_,_=LAYERS[key]
    m=p.metal
    w=p.shoe
    for s,leg,calf,foot in p.sides('leg','shin','foot'):
        wide=key in ('stone','thunder','ember','echo','dune','verdant')
        hem=key in ('rime','dawn','hollow','tide','hourglass','crimson','venom','starlit')
        leg.box(pants,s*.18,-2.91,0,w+(.36 if wide else 0),6.23,w+.37)
        if wide:
            leg.box(pants,s*.73,-3.64,-.1,w+1.41,4.46,w+1.74,rz=-s*6)
            calf.box(pants,s*.53,-.42,-.13,w+1.52,2.14,w+1.57,rz=-s*9)
            leg.box(pants,s*1.04,-3.48,-.52*w-.66,w,4.82,.73,rz=s*9,
                    north='sigil' if key=='thunder' else pants)
            calf.box('char' if key!='echo' else p.dark,s*.29,-1.47,-.08,w+.53,.68,w+.84)
        calf.box(boot,.02*s,-2,.03,w-.26,4.37,w+.11)
        if key in ('iron','venom','rime','starlit','gale','crimson'):
            calf.box(boot,0,-.68,.01,w+.09,2.61,w+.42)
            calf.box(m,s*.18,-.14,-.14,w+.21,.51,w+.53,rz=-s*9)
            calf.box(m,-.26*s,-2.11,-w*.5-.18,.34,3.8,.42,rz=-s*8)
        if key=='iron':
            leg.box('steel',0,-1.61,-.32,4.64,3.2,4.96)
            calf.box('steel',0,0,-2.03,4.15,2.96,1.64,rz=s*12)
            calf.box(m,0,.42,-2.93,3.43,.42,.51,rz=s*12)
        if key in ('gale','dune','ember','rime','stone'):
            hue='paper' if key in ('gale','ember') else m
            for j in range(3):
                calf.box(hue,0,-3.31+j*.98,.04,w+.09,.44,w+.33,rz=s*(-1)**j*9)
        if key in ('ember','gale','thunder','verdant','dune','echo'):
            calf.box('hide' if key=='ember' else m,0,-3.51,-.01,w+.06,.56,w+.56)
        if hem:
            calf.box(m,.01,-3.67,-.13,w+.11,.36,w+.43,rz=-s*6)
        # Toe and heel share a plane. A guard can roll off either.
        foot.box(shoe,.04*s,-.78,-.22,w,1.91,w+.5)
        foot.box(shoe,.09*s,-1.11,-1.76,w+.07,1.43,w+.36)
        foot.box('char' if key in ('stone','iron','dune') else 'paper' if key=='ember' else m,
                 .05*s,-1.81,-.97,w+.21,.38,w+2.11)
        if key in ('stone','iron','venom','rime','dune'):
            foot.box(m,0,-.66,-w*.5-1.57,w+.09,.43,.6,rz=s*4)
            foot.box(m,.13*s,-.97,-w*.5-1.96,.43,1.21,.29)
        if key=='stone':
            foot.box('steel',0,.05,-.64,w+.37,1.04,w+1.66)
            foot.box('char',0,.51,-.09,w+.61,.73,w+1.42)
            gem(calf,'gold','basalt',0,-2.31,-2.21,.87)


def gauntlet(p,b,s,skin):
    # The local point (0,-1,0) remains on the solver's grip. Curl
    # separate knuckles around it, with an opposing thumb on the near side.
    w=p.hand
    b.box(skin,s*.38,-.84,.49,w*.73,2.17,w*.76)
    b.box(skin,0,-.95,-.61,w*.83,2.01,1.1)
    for j in range(4):
        t=-.15-j*.55
        b.box(skin,s*.27,t,-1.11,w*.69,.53,.92,rx=-4-j*4)
        b.box(skin if p.school!='hollow' else 'gold',-s*w*.26,t,-.71,.78,.52,1.1,ry=-s*21)
    b.box(skin,-s*w*.38,-.56,-.36,1,1.52,1.51,rz=s*22)
    if p.school in ('stone','venom','iron','echo','hourglass'):
        b.box(p.dark,s*.03,.19,.02,w+.33,1.23,w+.5)
        b.box(p.metal,s*.03,-.17,.02,w+.4,.35,w+.53)


def plate(b,s,hue,edge,x,y,z,w,h,d,rz):
    b.box(hue,s*x,y,z,w,h,d,rz=rz*s)
    b.box(edge,s*x,y-h*.4,z-d*.5,w+.14,.4,.37,rz=rz*s)


def leaves(b,s,base,tip,y,z,width=1.1,count=4):
    for j in range(count):
        b.box(base,s*(.12+j*.84),y-.79*j,z+.21*j,width*1.85,3.82-.21*j,2.71,rz=s*(31+j*4))
        b.box(tip,s*(.37+j*.84),y-.42-.79*j,z-1.29+.21*j,.37,3.11-.21*j,.4,rz=s*(31+j*4))


def arms(p):
    k=p.school
    c,a,d,t,m=p.cloth,p.light,p.dark,p.contrast,p.metal
    for s,b,f,h in p.sides('arm','forearm','hand'):
        bare=(k in ('ember','stone','thunder','verdant','echo') or
              k in ('tide','crimson') and s<0 or k=='gale')
        hand='char' if k in ('iron','stone','hollow') else 'skin'
        upper='skin' if bare else 'ivory' if k=='dune' else c
        fore='skin' if k in ('ember','gale','verdant','echo') else d
        scale=p.hand
        b.box(upper,0,-.96,0,scale+.56,5.18,scale+.67)
        b.box(upper,0,-3.32,0,scale+.24,2.07,scale+.36)
        f.box(fore,0,-1.78,.02,scale,4.65,scale+.08)
        gauntlet(p,h,s,hand)
        if bare:b.box('skin',s*.44,-.62,-.14,scale+.27,3.43,scale+.65,rz=-s*9)
        if k in ('ember','thunder','dune','crimson','tide','echo','gale'):
            cuff='walnut' if k=='ember' else c if k in ('echo','gale') else d
            f.box(cuff,.04*s,-2.53,.03,scale+.33,2.85,scale+.59)
            for j in range(3 if k in ('ember','gale') else 2):
                f.box(m if k!='gale' else 'mint',.05*s,-3.59+j*(.98 if k in ('ember','gale') else 2.21),
                      .01,scale+.51,.48,scale+.82,rz=-s*6)
        if k=='ember' and s>0:
            for j in range(3):
                plate(b,s,c,'lava' if j==1 else 'wine',1.07+j*.52,1.37-j*1.31,0,
                      5.38-j*.57,1.95,5.96-j*.26,-25)
            gem(b,m,p.lamp,1.93,-.33,-3.07,.78)
        if k=='gale' and s<0:
            for j in range(3):
                leaves(b,s,'white','ivory',-1.89-j*1.86,-.76-j*.49,1.22,3)
            for j in range(3):
                f.box('ivory',s*(1.26+j*.75),-2.06-j*1.64,.92,1.86,5.1,4.16,rz=14*s)
                f.box('white',s*(1.76+j*.75),-2.58-j*1.68,-1.11,1.29,4.47,1.37,rz=23*s)
        if k=='stone':
            for j in range(3):
                plate(b,s,c,d,.35+j*.98,2.06-1.47*j,.21,5.16+.36*j,2.23,6.86-j*.23,-s*4-6)
                b.box('tawny',s*(1.12+j*.82),1.69-j*1.38,-3.28,2.45,.59,.62,rz=-s*39)
            for j in range(3):
                f.box(c,s*.1,-.69-1.21*j,.18,5.08-j*.33,1.56,5.46-j*.39)
                f.box(a,s*(.76-j*.55),-.63-1.21*j,-2.44,.53,1.65,.46,rz=-s*24)
            b.box(p.lamp,s*3.19,-1.45,-3.22,1.11,.55,.64,rz=s*8)
        if k=='rime':
            b.box('snow',.33*s,-1.74,.14,4.38,5.78,4.72,rz=-s*6)
            leaves(b,s,'frost','glacier',.24,-1.52,1.32,4)
            f.box('midnight',0,-1.77,.04,2.94,4.73,3.32)
            for j in range(4):
                f.box('ivory',0,-.53-j*.95,-1.68,3.01,.34,.42,rz=(-1)**j*31)
        if k=='thunder':
            b.box(c,s*.35,1.32,0,5.18,1.67,4.97,rz=-s*28,north='quilt')
            b.box(m,0,-2.81,.01,4.28,1.16,4.56)
            b.box('tawny',.03*s,-2.14,.03,4.41,.36,4.67)
        if k in ('verdant','hollow','dawn','hourglass','tide','starlit') and not (s<0 and k=='tide'):
            silk=t if k=='verdant' else a if k=='hourglass' else c
            edge='mauve' if k=='hollow' else m
            b.box(silk,0,-2.41,.13,scale+1.5,3.91,scale+1.65,rz=-s*7)
            if k=='starlit' and s>0:
                f.box(c,0,-2.28,0,3.13,3.51,3.62)
                for j in range(2):f.box(edge,0,-3.91+j*2.97,0,3.26,.51,3.71)
            else:
                spread=2.46 if k in ('hollow','dawn','verdant') else 1.37
                f.box(silk,s*.06,-1.69,.59,scale+1.18,4.41,scale+2.26)
                for j in range(3):
                    width=scale+1.43+j*.19
                    f.box(silk,s*.22,-2.28-j*.64,2.35+j*spread,width,3.42,spread+1.22,rx=11)
                    f.box(edge,s*.23,-3.95-j*.65,2.38+j*spread,width+.22,.55,spread+1.42,rx=11)
                f.box(edge,.09*s,-3.48,-1.68,scale+1.31,.62,.83,north='braid')
        if k=='iron':
            for j in range(3):
                w=(5.89 if s<0 else 4.66)-j*.36
                plate(b,s,c,a,.89+j*.41,(2.14 if s<0 else 1.48)-j*1.58,0,w,1.99,5.99,-19)
                for dx in (-1,1):b.box(m,s*1.19+dx*1.41,1.7-j*1.49,-3.19,.6,.67,.49,rz=45)
            for j in range(3):
                f.box('steel',0,-.62-j*1.27,0,4.11-j*.26,1.31,4.43-j*.29)
                f.box(m,0,-.04-j*1.27,0,4.25-j*.26,.31,4.54-j*.29)
        if k=='hourglass' and s<0:
            b.box('walnut',-.51,1.13,0,6.22,6.06,6.36,rz=11)
            b.hoop(m,-.74,1.41,-3.42,2.77,.68,.86,n=16)
            b.hoop(a,-.74,1.41,-3.83,1.67,.56,.48,n=13)
            for j in range(10):
                x,y,_=arc(-.74,1.41,2.14,j*36)
                b.box(m,x,y,-3.74,.54,.91,.61,rz=j*36-90)
            gem(b,'brass',p.lamp,-.74,1.39,-3.97,.69)
        if k=='crimson':
            if s>0:
                for j in range(3):
                    plate(b,s,c,'brass',.92+j*.48,1.16-j*1.15,.11,5.26-j*.61,1.61,5.32-j*.32,-23)
                b.box(a,3.03,1.99,.61,4.17,1.34,3.83,rz=39)
                b.box(t,4.99,3.26,.97,1.94,.62,1.72,rz=32)
            else:
                b.box('char',0,-2.91,0,3.42,.52,3.54)
                knot(f,t,a,-1.48,-3.4,-1.48,.69)
                f.path(t,[(-2.1,-3.49,-1.3),(-3.18,-5.47,-.37),(-3.66,-7.32,.34)],.7,.51)
        if k=='dune':
            plate(b,s,'walnut',m,.28,.98,.16,4.35,1.53,5.21,-11)
            if s<0:plate(b,s,'walnut',m,.61,-.41,.13,4.31,1.36,5.28,-17)
            b.box('ivory',0,-2.87,.26,4.43,2.53,4.68,rx=-8)
        if k=='echo':
            for j in range(3):
                plate(b,s,c,a,.13+.38*j,-.17-j*.82,.13,4.21,.94,4.63,-12)
                if j<2:bell(b,s*(2.47+j*.42),-1.38-j*1.07,-1.36,1-j*.17)
            bell(b,1.28*s,-2.97,-2,.67)
        if k=='venom':
            if s<0:
                for j in range(3):
                    plate(b,s,c,a,.55+j*.33,.88-j*1.11,-.15,4.44-j*.31,1.21,4.42,-12)
                    b.box(m,.22,-1.24*j,-2.19,3.74,.68,.86,rz=26)
                for j in range(3):
                    f.box(m,0,-.45-j*1.34,.03,3.32,.67,3.22,rz=24)
            else:
                b.box(m,0,-3.51,0,3.11,.6,3.28)
                f.box(m,0,-3.42,0,2.93,.48,3.02)


def middle(p):
    k=p.school
    _,_,_,tunic,sash=LAYERS[k]
    c,a,d,t,m=p.cloth,p.light,p.dark,p.contrast,p.metal
    b,f,q=p.chest,p.torso,p.hips
    w=p.shoulders
    j=p.waist
    # Shoulder, rib and waist hinge on separate bones. Short folds keep
    # a twisting parry from opening a seam down to the sky behind it.
    b.box(tunic,0,2.89,.03,w,6.69,4.88,north='quilt' if k=='thunder' else tunic)
    b.box(tunic,0,.16,.03,(w+j)*.51,2.62,4.68)
    b.box('skin' if k not in ('iron','venom','hollow') else d,0,5.97,.01,3.38,2.11,3.41)
    f.box(tunic,0,3.39,0,j,6.54,4.58)
    f.box(d,0,.64,.1,j+.11,3.79,4.85)
    if k in ('ember','tide','gale','rime','crimson','verdant','venom','hourglass','dawn','hollow'):
        color={'ember':'garnet','gale':'teal','tide':'lagoon','rime':'ivory',
               'hourglass':'indigo','crimson':'garnet','venom':'royal','hollow':'plum'}.get(k,c)
        for s in S:
            if k=='tide' and s<0:
                b.box('skin',-2.43,4.31,-.01,4.36,4.47,5.17,rz=-11)
                b.box(c,-1.43,4.37,-2.8,1.09,5.34,.56,rz=28)
            elif k=='gale' and s<0:
                b.box('mint',-2.21,4.56,-1.91,3.09,3.33,1.88,rz=-31)
            else:
                b.box(color,s*w*.215,3.32,-2.59-.24*s,1.49,7.42,.62,rz=-s*33)
                b.box(m,s*(w*.19+.51),3.29,-2.96-.24*s,.33,7.13,.39,rz=-s*33)
        if k in ('ember','gale','tide','verdant','rime'):
            x={'ember':-2.53,'gale':1.68,'tide':2.33,'verdant':.45,'rime':0}[k]
            b.box(tunic if k!='gale' else c,x,2.51,-3.11,3.68 if k!='verdant' else 6.03,
                  4.76,.41,rz=9 if x else 0,north='sigil')
    if k in ('rime','dawn'):
        for s in S:
            for z in (-1.74,1.54):
                leaves(b,s,'white','snow' if k=='rime' else 'ivory',4.48,z,1.31,6)
                b.box('white',s*4.22,4.38,z,4.34,1.97,2.86,rz=-s*22)
        if k=='dawn':
            for ang in range(0,180,30):
                b.box(m,0,2.71,-3.65,.49,6.69,.53,rz=ang)
            b.hoop(m,0,2.71,-3.87,1.49,.62,.74,12)
            gem(b,m,p.lamp,0,2.71,-4.21,1.3)
    if k in ('gale','dune','thunder','hollow','ember','starlit'):
        hue={'gale':'depth','dune':'scarlet','thunder':'iris','hollow':'plum','ember':'wine','starlit':'midnight'}[k]
        for s in S:
            b.box(hue,s*2.83,5.83,.29,1.81,2.91,5.19,rz=-s*22)
            b.box('gold' if k in ('thunder','starlit') else hue,s*2.97,7.27,.21,1.86,.43,5.38,rz=-s*22)
        if k in ('gale','dune','hollow'):
            b.box(hue,-.03,5.38,-2.72,7.89,1.49,1.68,rz=-11)
            b.box(hue,.04,5.97,-2.91,7.67,.93,1.35,rz=9)
    if k=='stone':
        b.box(c,0,2.74,-2.58,8.79,5.21,1.41,north='sigil')
        for s in S:
            for i in range(3):f.box(c,2.12*s,2.64+i*1.21,-2.51,4.12,1.26,.82,rz=s*7)
    if k=='iron':
        b.box('char',0,4.71,-1.87,7.77,2.88,3.13,north='quilt')
        for j in range(7):
            b.box(a,(j-3)*1.11,4.12+.17*(j-3)**2,-3.6,1.24,1.21,.45,rz=45)
            b.box('char',(j-3)*1.11,4.12+.17*(j-3)**2,-3.91,.73,.67,.16,rz=45)
    if k in ('iron','dune'):
        b.box('walnut',-.35,2.14,-2.68,1.28,9.41,.72,rz=-54)
        gem(b,m,'char',-.13,2.27,-3.1,1.11)
    if k=='thunder':
        b.box(d,0,2.92,-2.42,.8,6.14,.56,rz=-8)
        for j in range(3):b.box(m,.28-j*.27,5.27-j*2.21,-2.93,1.73,.81,.69)
    if k=='starlit':
        for j in range(3):
            b.box(a,-3.84-j*.59,4.62-j*1.71,-1.52,5.02+j,2.97,4.08,rz=23,north='sigil')
            b.box(m,-3.99-j*.59,3.33-j*1.71,-3.64,5.02+j,.35,.47,rz=23)
        gem(b,m,'silver',1.15,2.03,-2.71,1.01)
    if k=='echo':
        for s in S:
            b.box(c,s*2.05,2.74,-1.71,2.89,5.16,2.39,rz=-s*9,north='sigil')
        b.box('plum',0,5.79,-.11,4.37,1.29,4.17)
        gem(b,m,'plum',.23,5.76,-2.32,.64)
    if k=='venom':
        for j in range(4):
            b.box('royal',-2.81+j,4.49-.88*j,-2.41-j*.21,2.42,2.11,1.07,rz=29,north='sigil')
    for i in range(3 if k=='iron' else 2 if k in ('thunder','hourglass','hollow','crimson') else 1):
        f.box(sash,0,2.11+i*1.94,-i*.16,j+.68,1.98 if not i else 1.18,5.63+i*.36,
              rz=3 if not i else -3,north='braid' if k in ('hourglass','thunder') else sash)
        if k=='iron':
            f.box('gold',.22,2.1+i*1.94,-3.27-i*.36,2.79,1.59,.46)
            f.box('walnut',.21,2.11+i*1.94,-3.59-i*.36,1.98,.89,.33)
    if k in ('ember','stone','crimson','tide','dune'):
        knot(f,sash,sash if k!='stone' else a,1.26,2.21,-3.48,1.12 if k=='stone' else .92)
    else:
        gem(f,m if k!='thunder' else a,c if k!='rime' else 'silver',.64,2.2,-3.31,1.25)
    if k in ('hollow','hourglass','dune','thunder'):
        for s in S:gem(b,m,d,s*2.52,1.22,-3.01,.67)
    if k=='thunder':
        f.box('tawny',.33,2.36,-3.51,4.09,4.16,.76,north='sigil')
        f.path(m,[(1.61,4.36,-4.04),(-.62,1.88,-4.04),(1.12,2.09,-4.04),(-1.42,-1.13,-4.04)],.78,.51)
    if k=='verdant':
        for s in S:
            f.box('leaf',s*1.97,1.01,-3.41,1.26,4.82,.89,rz=-s*61)

# Length, spread, material on each side. The front flaps are bound to
# the advancing thigh and the back folds to the two independent coat tails.
FOLDS={
    'ember':(7.66,3.41,'garnet','wine'),
    'gale':(6.87,2.14,'teal','mint'),
    'stone':(7.48,4.05,'basalt','basalt'),
    'rime':(11.23,3.01,'snow','frost'),
    'thunder':(3.14,2.76,'iris','tawny'),
    'verdant':(7.83,2.67,'fir','leaf'),
    'hollow':(11.27,2.36,'plum','sable'),
    'starlit':(9.14,2.76,'midnight','iris'),
    'hourglass':(8.56,3.03,'tawny','cobalt'),
    'crimson':(8.94,2.78,'garnet','wine'),
    'tide':(10.27,3.12,'cobalt','lagoon'),
    'iron':(5.71,2.91,'steel','char'),
    'dune':(8.35,2.53,'walnut','tawny'),
    'echo':(6.62,2.05,'orchid','amethyst'),
    'dawn':(11.26,3.62,'ivory','lava'),
    'venom':(5.12,2.07,'iris','plum')
}


def skirts(p):
    k=p.school
    c,a,d,t,m=p.cloth,p.light,p.dark,p.contrast,p.metal
    n,span,right,left=FOLDS[k]
    for s,l,coat in p.sides('leg','coat'):
        cloth=right if s<0 else left
        tall=n>7.6
        dy=n+(1.47*s if k in ('venom','starlit','ember','dune') else 0)
        for j in range(3):
            at=span*(.45+.29*j)
            y=1.82-(j+.59)*dy/3
            edge=m if k not in ('echo','hollow','rime','venom') else a
            roll=s*(20-j*4)
            if k=='crimson' and s>0 and j>0:continue
            l.box(cloth,s*at,y,.11,4.17,dy*.45,5.81+.47*j,rz=roll)
            l.box(edge,s*(at+.12),y-dy*.193,-2.87-j*.26,4.57,.39,.46,rz=roll)
            if k=='stone':
                l.box('char',s*(at+.77),y+.44,-2.66-j*.23,1.94,dy*.44,1.12,rz=roll)
                l.box('tawny',s*(at+.87),y-.26,-3.27-j*.21,1.94,.29,.37,rz=roll)
            if k in ('echo','crimson','tide','rime','venom') and (k in ('venom','echo') or j==2):
                l.box(cloth,s*(at-.74),y+.13,-3.01-j*.29,4.05,dy*.39,.55,
                      rz=roll,north='sigil')
            if k in ('dawn','tide','rime','hollow'):
                l.box(t if k!='hollow' else c,.12*s,y,-2.99,4.38,n*.55,1.33,rz=s*4)
        h=min(10.71,n+1.91)
        if k in ('hollow','starlit','ember','crimson','tide','rime','dawn','dune','verdant'):
            h=10.87 if k!='verdant' else 9.99
        coat.box(cloth,1.87*s,-h*.4,.84,5.48,h,1.61,rz=s*18,rx=-6,south='sigil')
        coat.box(d if k!='rime' else 'white',s*3.85,-h*.61,1.26,2.33,h*.86,1.3,rz=s*26)
        coat.box(m if k not in ('hollow','rime') else a,s*2.98,-h*.87,1.57,5.75,.61,1.39,rz=s*13)
        if k=='hollow':
            coat.box('orchid',s*4.51,-7.4,2.11,.87,6.88,.79,rz=s*19)
        if k in ('starlit','gale','verdant','ember','hourglass','crimson','tide','dawn','dune','rime','stone'):
            # Pick one leg for the long panel on asymmetrical robes.
            split= k in ('stone','hourglass','rime','tide','dawn')
            if split or s<0:
                width=3.74 if split else 5.15
                collar='ivory' if k in ('hourglass','dawn') else 'lava' if k=='stone' else 'snow' if k=='rime' else cloth
                l.box(collar,s*.03,1.29-dy*.48,-3.93,width,dy+.31,.64,
                      rz=s*(5 if split else 16),north=collar if k in ('rime','stone') else 'sigil')
                if k in ('rime','stone'):
                    l.box(collar,s*1.17,2.98-dy,-4.37,3.23,3.91,.37,rz=s*7,north='sigil')
                l.box(m,s*.48,1.32-dy,-4.2,width+.17,.43,.56,rz=s*9)
        if k=='venom' and s>0:
            l.box('willow',.66,-2.46,-3.36,1.59,8.81,.74,rz=19)
            l.box('leaf',1.43,-1.82,-3.05,1.11,7.93,.73,rz=25)
        if k=='starlit' and s<0:
            coat.box('royal',-3.59,-4.26,1.88,5.31,12.66,.96,rz=-18,north='sigil')
        if k=='iron' and s>0:
            for z in range(5):
                l.box('silver',1.49+z*.51,.89-z*1.59,-3.98,1.49,2.41,.63,rz=19)
                l.box('char',1.53+z*.51,.91-z*1.59,-4.37,.83,1.63,.37,rz=19)
    r=p.ribbons
    hue=LAYERS[k][4]
    if k in ('rime','gale','dawn','crimson','stone','ember','echo','tide','starlit','venom','dune'):
        for s in (1,-1) if k in ('ember','stone','starlit','venom','tide') else (1,):
            x=-.32+s*.74
            r.box(hue,x,-2.83,1.06,1.31,6.14,1.18,rz=11*s)
            r.box(hue,x+.93*s,-6.72,1.37,1.04,3.62,1.11,rz=18*s)
            r.box(m,x+1.31*s,-7.91,1.5,1.27,.65,1.4,rz=18*s)
        if k=='rime':
            for j in range(4):
                p.hips.box('cobalt' if j%2 else 'frost',-.61,1.28-1.07*j,-4.57,.84,.98,.87,rz=39)
        pendant(p.hips,hue,m,1.57,-1.12,-4.66,4.79,.79)
    # The long case is worn behind the hip. The separate pommel only
    # appears while the right hand is empty.
    p.scabbard.box(d,.12,0,8.11,1.61,2.14,28.64)
    for z in (-5.81,-4.27,18.24,22.19):
        p.scabbard.box(m,.11,0,z,1.82,2.44,.54)
    grip=p.sheath_hilt
    grip.box(d,0,0,-3.78,1.36,1.39,7.91)
    for j in range(5):
        grip.box(hue,0,0,-1.36-j*1.19,1.49,1.53,.61,rx=-23 if k in ('gale','dune','starlit') else 23)
    grip.box(m,0,0,-.12,1.62,5.55,.86)
    grip.box(m,0,0,-7.69,1.91,1.86,1.34,rx=45)
    grip.box(p.lamp,.16,0,-8.29,1.24,1.3,1.21,rx=45)
    for sign in S:
        if k in ('gale','dawn','rime','verdant'):
            for n in range(3):
                grip.box(a,0,sign*(1.72+.41*n),.29+.57*n,1.21,.78,2.36,rx=sign*(19*n-34))
        elif k in ('ember','starlit','hollow','thunder','dune','tide'):
            grip.box(m,0,sign*2.87,.48,1.22,1.57,1.32,rx=-sign*21)
            grip.box(m,0,sign*2.89,1.41,.79,.93,1.68,rx=sign*17)
        elif k in ('stone','iron'):
            grip.box(c,0,sign*2.97,0,1.66,1.42,1.41)
    if k in ('echo','hourglass','tide'):
        grip.hoop(m,0,0,-.43,1.73,.59,.37,n=12)
    if k=='dune':
        pendant(grip,'scarlet',m,.36,-2.81,-.49,3.72,.64)
    if k=='iron':
        for j in range(4):grip.hoop('silver',0,-1.18-j*.87,-7.59,.63,.27,.24,n=7)


def habit(p):
    feet(p)
    arms(p)
    middle(p)
    skirts(p)

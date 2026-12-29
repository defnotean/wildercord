"""Split the long walking hems into a leading fall and a train.

A single rigid cone clipped the front knee when long steps rolled over
the toe, and pitching the whole cone away exposed the back heel. Retain
the width and the outer pattern on both faces. A narrow, recessed lining
covers the moving seam. Everything stays under hem for the blanket mask.
"""
from math import cos,sin,radians
from rig_art import SIDES
from sect_anatomy import angles,transpose
from folk_motion import matrix,product
from folk_portraits import DESK,MASTER,SMITH,HERB,BAKER,SAILOR,SCHOLAR,BANKER,CLERIC,MARKET
from folk_street_motion import continuous,apply,shift
from folk_street_basics import BOOT


def inset(box,side):
    # Deliberately share the UV addresses: weaving labels those faces
    # with the same dye channels as the rest of the costume.
    out=box.copy()
    sections=[]
    for x,z,w,d,r,bend,tip in box['wildercord_sections']:
        span=d*(.804 if side else .718)
        width=w-(.037 if side>0 else .239 if not side else 0)
        sections.append([x,round(z+side*(d-span)*.5,4),round(width,4),
                         round(span,4),r,bend,tip])
    out['wildercord_sections']=sections
    return out


def split(a):
    hem=a.rig.joints['hem']
    train=hem.joint('train',*hem.point)
    lining=hem.joint('lining',*hem.point)
    main=hem.boxes[0]
    forward=[]
    for box in hem.boxes:
        x,y,z=box['origin']
        width,h,depth=box['size']
        if width>8 and depth>5 and abs(z+depth*.5)<.18 and 'wildercord_sections' in box:
            forward.append(inset(box,-1))
            train.boxes.append(inset(box,1))
            lining.boxes.append(inset(box,0))
        elif z+depth*.5>.157:
            train.boxes.append(box)
        else:
            forward.append(box)
    hem.boxes[:]=forward
    return main


def ring_clearance(box,pts,angle,side,band):
    # Test the chamfered inner wall at the height of the advancing
    # knee, the boot top and the heel. A dipped hem follows the leading
    # shoe, but leaves the toe visible below the cloth.
    y0=box['origin'][1]
    depth=box['origin'][2]+box['size'][2]*.5
    length=box['size'][1]
    low,high=box['wildercord_sections']
    si=sin(radians(angle*side))
    co=cos(radians(angle))
    clearance=20
    for x,y,z in pts:
        height=band+y*co+z*si
        if height<y0-.081:continue
        u=max(0,min(1,(height-y0)/length))
        cz=depth+low[1]+u*(high[1]-low[1])
        w=low[2]+u*(high[2]-low[2])
        d=low[3]+u*(high[3]-low[3])
        r=low[4]+u*(high[4]-low[4])
        taper=max(0,abs(x)-w*.5+r)
        gap=(z*co-y*si-cz)*side+d*.5-taper
        clearance=min(clearance,gap)
    return clearance


def markers(a,f,t):
    chest=matrix(shift(a,'body',t))
    cloth=matrix(shift(a,'hem',t))
    inv=transpose(product(chest,cloth))
    dx,dy,dz=shift(a,'hem',t,'position')
    wx,wy,wz=apply(chest,(dx,dy+f.band-14.18,dz))
    def local(x,y,z):return apply(inv,(x-wx,y-wy-14.18,z-wz))
    shoe=BOOT[f.job][2]
    if f.job==SAILOR and f.v:shoe=2.344
    width=min(4.011,shoe*1.192)
    for s,suffix in SIDES:
        high=matrix(shift(a,'leg_'+suffix,t))
        low=product(high,matrix(shift(a,'shin_'+suffix,t)))
        x,y,z=apply(high,(0,-7.35,0))
        x+=s*2.07
        y+=14.54
        for side in (-1,1):
            for dx in (-.21,.21):
                u,v,w=apply(high,(dx*width,3.166,.583*width*side))
                yield local(x+u,y+v,z+w)
                for h,r in ((.43,.571*width),(-1.479,.59*shoe),(-4.441,.593*shoe)):
                    u,v,w=apply(low,(dx*width,h,r*side))
                    yield local(x+u,y+v,z+w)


def opening(hem,pts,side,band):
    lower,upper=0,30
    if ring_clearance(hem,pts,0,side,band)>.114:return 0
    for _ in range(7):
        mid=.5*(lower+upper)
        if ring_clearance(hem,pts,mid,side,band)<.114:
            lower=mid
        else:
            upper=mid
    return upper


def folds(a,f,times):
    if f.job not in (DESK,MASTER,SMITH,HERB,BAKER,SAILOR,SCHOLAR,BANKER,CLERIC,MARKET):
        return
    single=f.job==SAILOR and f.v==0
    box=a.rig.joints['hem'].boxes[0] if single else split(a)
    values={}
    for t in times:
        pts=tuple(markers(a,f,t))
        front=opening(box,pts,1,f.band)
        back=0 if single else opening(box,pts,-1,f.band)
        values[t]=(front,back)
    # Smooth the release behind the rising foot without cutting off
    # the leading edge. The last sample repeats the first for a clean loop.
    keys=sorted(times)[:-1]
    forward={}
    rear={}
    lining={}
    for i,t in enumerate(keys):
        def lag(k):
            x=values[t][k]
            p=values[keys[(i-1)%len(keys)]][k]
            n=values[keys[(i+1)%len(keys)]][k]
            return max(x,.327*p+.462*x+.211*n)
        front,back=lag(0),lag(1)
        old=matrix(shift(a,'hem',t))
        forward[t]=angles(product(old,matrix((front,0,0))))
        rear[t]=(-front-back,0,0)
        lining[t]=(-front,0,0)
    for key,track in (('hem',forward),('train',rear),('lining',lining)):
        if single and key!='hem':continue
        track[1]=track[0]
        continuous(a,key,track)

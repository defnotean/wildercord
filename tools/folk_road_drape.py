"""Fit travelling coats to the leg passing underneath each panel.

Open coats pivot independently at each side of the belt. A closed skirt
has a face, lining and train as in the city. All pieces stay descendants
of hem so stowing the garment on a bed still works.
"""
from rig_art import SIDES
from sect_anatomy import angles,transpose
from folk_motion import matrix,product
from folk_street_motion import apply,continuous,shift
from folk_street_drape import split,opening
from folk_road_cut import DELVER,SHEPHERD,LIGHTKEEPER,ASSAYER,SURVEYOR


def edge(box,pivot):
    # Actual chamfered edges, including angled cuff bands and heel caps.
    x,y,z=box['origin']
    width,h,depth=box['size']
    x+=width/2
    z+=depth/2
    for level,(dx,dz,w,d,r,lean,slope) in enumerate(box['wildercord_sections']):
        w/=2
        d/=2
        for u,v in ((w-r,-d),(r-w,-d),(-w,r-d),(-w,d-r),(r-w,d),(w-r,d),(w,d-r),(w,r-d)):
            point=(x+u+dx,y+level*h+u*lean+v*slope,z+v+dz)
            if 'rotation' in box:
                center=box['pivot']
                delta=apply(matrix(box['rotation']),tuple(q-c for q,c in zip(point,center)))
                point=tuple(c+q for c,q in zip(center,delta))
            yield tuple(q-c for q,c in zip(point,pivot))


def envelope(a):
    return {b.name:tuple(v for box in b.boxes for v in edge(box,b.point))
            for b in a.rig.joints.values() if b.name.startswith(('leg_','shin_','foot_'))}


def markers(a,f,t,core,edges):
    # Transform the travelling vertices into the moving belt frame.
    # On the herbalist's bias-cut skirt the hem also moves sideways.
    chest=matrix(shift(a,'body',t))
    cloth=matrix(shift(a,'hem',t))
    inv=transpose(product(chest,cloth))
    dx,dy,dz=shift(a,'hem',t,'position')
    wx,wy,wz=apply(chest,(dx,dy+f.band-14.18,dz))
    low,high=core['wildercord_sections']
    center=core['origin'][0]+core['size'][0]*.5
    h=core['size'][1]
    allowance=.098+1.191*abs(low[5])
    for s,suffix in SIDES:
        x,y,z=s*2.07-wx,14.54-wy-14.18,-wz
        rot=matrix((0,0,0))
        for prefix,height in (('leg_',7.35),('shin_',5.73),('foot_',0)):
            key=prefix+suffix
            rot=product(rot,matrix(shift(a,key,t)))
            q=product(inv,rot)
            x0,y0,z0=apply(inv,(x,y,z))
            for u,v,w in edges[key]:
                a0=x0+q[0][0]*u+q[0][1]*v+q[0][2]*w
                b0=y0+q[1][0]*u+q[1][1]*v+q[1][2]*w
                c0=z0+q[2][0]*u+q[2][1]*v+q[2][2]*w
                if b0<-h-2.61 or b0>14.179-f.band:continue
                slide=min(1,-b0/h)
                lateral=a0-center-high[0]-(low[0]-high[0])*slide
                yield lateral,b0-slide*lateral*low[5],c0+(allowance if c0>0 else -allowance)
            dx,dy,dz=apply(rot,(0,-height,0))
            x+=dx
            y+=dy
            z+=dz


def relax(track):
    # Smooth the release of the cloth as the heel leaves the ground.
    # Sample by phase so the extra keys at toe-off don't slow the fabric.
    keys=sorted(track)[:-1]
    def distance(a,b):
        return abs((a-b+.5)%1-.5)
    out={}
    for t in keys:
        weights=[(k,max(0,1-distance(k,t-.018)/.093)) for k in keys]
        mean=sum(track[k]*w for k,w in weights)/sum(w for k,w in weights)
        out[t]=max(track[t],mean)
    out[1]=out[0]
    return out


def tabs(a,f,times):
    hem=a.rig.joints['hem']
    panels={}
    for box in hem.boxes:
        x,y,z=(p+.5*s for p,s in zip(box['origin'],box['size']))
        side='right' if x>0 else 'left'
        back=z>0
        key=side,back
        if key not in panels:
            name=('back_' if back else 'front_')+side
            panels[key]=hem.joint(name,2.07 if x>0 else -2.07,f.band,0)
        panels[key].boxes.append(box)
    hem.boxes.clear()
    inset={DELVER:11.43,SHEPHERD:10.51,LIGHTKEEPER:13.53,ASSAYER:6.37,SURVEYOR:7.71}[f.job]
    for (side,back),panel in panels.items():
        fall={}
        sign=-1 if back else 1
        for t in times:
            swing=shift(a,'leg_'+side,t)[0]*sign
            if back:
                swing-=.341*shift(a,'shin_'+side,t)[0]
            fall[t]=2.117+.86*max(0,swing-inset)
        continuous(a,panel.name,{t:(sign*alpha,0,0) for t,alpha in relax(fall).items()})


def folds(a,f,times):
    if f.job in (DELVER,SHEPHERD,LIGHTKEEPER,ASSAYER,SURVEYOR):
        tabs(a,f,times)
        return
    core=split(a)
    edges=envelope(a)
    front,back={},{}
    for t in times:
        pts=tuple(markers(a,f,t,core,edges))
        front[t]=opening(core,pts,1,f.band)
        back[t]=opening(core,pts,-1,f.band)
    front,back=relax(front),relax(back)
    outer={}
    for t in times:
        old=matrix(shift(a,'hem',t))
        outer[t]=angles(product(old,matrix((front[t],0,0))))
    continuous(a,'hem',outer)
    continuous(a,'train',{t:(-front[t]-back[t],0,0) for t in times})
    continuous(a,'lining',{t:(-front[t],0,0) for t in times})

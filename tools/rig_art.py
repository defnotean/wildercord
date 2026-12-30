"""Author the WilderCord menagerie in model pixels, +Y up, -Z towards the player.
Material tiles are packed by face dimensions. UVs have a one-texel gutter.
The generator has no input photographs, model files or image references.
"""
from __future__ import annotations

import json
from math import asin, atan2, ceil, cos, degrees, dist, hypot, pi, radians, sin, sqrt
from pathlib import Path
from PIL import Image


def tidy(n):
    return int(n) if int(n)==n else round(n,4)


def vector(x):
    return [tidy(v) for v in x]


def mix(a,b,t):
    return tuple(round(x+(y-x)*t) for x,y in zip(a,b))


def tone(ramp):
    # Five authored stops per surface. Three-stop scales may be used for
    # tiny inlays and luminous glass, where two midtones are interpolated.
    v=[tuple(bytes.fromhex(k)) for k in ramp.split()]
    if len(v)==3:
        return v[0],mix(v[0],v[1],.5),v[1],mix(v[1],v[2],.55),v[2]
    assert len(v)==5 and all(len(i)==3 for i in v)
    return v


def add(p,q):
    return tuple(a+b for a,b in zip(p,q))


def offset(p,x=0,y=0,z=0):
    return add(p,(x,y,z))


def arc(x,y,r,a,z=0):
    return x+r*cos(radians(a)),y+r*sin(radians(a)),z


W=512
FACES=('north','south','east','west','up','down')
ZERO=(0,0,0)
SIDES=((-1,'left'),(1,'right'))


class Skin:
    """One tile per material, size and face treatment. Shade up-facing scales,
    punch the seam under overlapping plates and break large fields into pixels."""
    def __init__(self,colors,lights,paint):
        self.color={k:tone(v) for k,v in colors.items()}
        self.order={k:i for i,k in enumerate(colors)}
        self.brushes={}
        self.lights=lights
        self.paint=paint
        self.textures={name:Image.new('RGBA',(W,W)) for name in ('skin',*sorted(set(lights.values())))}
        self.shelves=[]
        self.density=1.3
        self.tiles={}

    def place(self,w,h):
        # First fit, with separate shelves for small trim and large panels.
        w,h=w+2,h+2
        choices=[(height-h,i) for i,(left,top,height) in enumerate(self.shelves)
                 if left+w<=W and height>=h and height-h<=max(2,h//2)]
        if not choices:
            y=sum(row[2] for row in self.shelves)
            if y+h>W:
                raise ValueError(f'Atlas full, {len(self.tiles)} tiles')
            self.shelves.append([0,y,h])
            row=self.shelves[-1]
        else:
            row=self.shelves[min(choices)[1]]
        x,y=row[0]+1,row[1]+1
        row[0]+=w
        return x,y

    def sample(self,mat,x,y,w,h):
        if mat in self.brushes:
            return self.brushes[mat](mat,x,y,w,h)
        code=self.order[mat]
        # Staggered clusters on cuts of stone, a light bevel on edges and
        # a shadow-side gradient. No random stream or platform image filters.
        line=(x+y//2+code*3)%max(5,w//3+2)
        noise=((x//2)*31+(y//2)*61+code*45+x*7+y*11+(x*y*5))%43
        v=2 if y*5<h*4 else 1
        if noise<6 or line==1 and noise<14:
            v+=1
        if noise>39:
            v-=1
        if y==h-1:
            v=0 if w>3 and h>4 else 1
        if x==w-1 and w>3:
            v=min(1,v)
        if x==0 and w>3 or y==0:
            v=4 if (x+y*3+code)%7<2 else 3
        if x+y==0:
            v=4
        if mat in self.lights:
            v=4 if 0<x<w-1 and 0<y<h-1 else 3 if y<=h//2 else 2
        return (mat,max(0,min(4,v)))

    def tile(self,mat,w,h,pattern=None):
        # Preserve pixel density even on a half-pixel bevel.
        w=max(2,min(46,int(ceil(w*self.density))))
        h=max(2,min(46,int(ceil(h*self.density))))
        if pattern:
            w,h,_=self.paint[pattern]
        key=mat,w,h,pattern
        if key in self.tiles:
            return self.tiles[key]
        at=self.place(w,h)
        self.tiles[key]=dict(uv=list(at),uv_size=[w,h])
        for y in range(-1,h+1):
            for x in range(-1,w+1):
                a,b=max(0,min(w-1,x)),max(0,min(h-1,y))
                point=at[0]+x,at[1]+y
                pix=self.paint[pattern][2](a,b) if pattern else None
                kind,value=pix or self.sample(mat,a,b,w,h)
                color=self.color[kind][value]+(255,)
                self.textures['skin'].putpixel(point,color)
                if kind in self.lights:
                    self.textures[self.lights[kind]].putpixel(point,color)
        return self.tiles[key]

    def face(self,mat,size,overrides):
        w,h,d=size
        uv={}
        for f,(u,v) in zip(FACES,[(w,h),(w,h),(d,h),(d,h),(w,d),(w,d)]):
            pattern=overrides.get(f)
            if pattern and pattern in self.color:
                uv[f]=self.tile(pattern,u,v)
            else:
                uv[f]=self.tile(mat,u,v,pattern)
        return uv


class Joint:
    def __init__(self,rig,name,parent,pivot):
        self.rig=rig
        self.name=name
        self.point=pivot
        self.boxes=[]
        self.data=dict(name=name,pivot=vector(pivot),cubes=self.boxes)
        if parent:
            self.data['parent']=parent.name

    def joint(self,name,x,y,z):
        return self.rig.joint(name,x,y,z,self)

    def translate(self,x,y,z):
        """Adjust the rest placement of a complete branch with all pivots."""
        delta=x,y,z
        self.point=add(self.point,delta)
        self.data['pivot']=vector(self.point)
        for cube in self.boxes:
            for key in ('origin','pivot'):
                if key in cube:
                    cube[key]=vector(add(cube[key],delta))
        for child in self.rig.joints.values():
            if child.data.get('parent')==self.name:
                child.translate(x,y,z)

    def box(self,mat,x,y,z,w,h,d,rx=0,ry=0,rz=0,pivot=None,**surfaces):
        assert min(w,h,d)>0 and set(surfaces)<=set(FACES), (self.name,mat,(x,y,z,w,h,d),surfaces)
        b=dict(origin=vector((x-w*.5,y-h*.5,z-d*.5)),size=vector((w,h,d)),
               uv=self.rig.skin.face(mat,(w,h,d),surfaces))
        if rx or ry or rz:
            b.update(pivot=vector(pivot or (x,y,z)),rotation=vector((rx,ry,rz)))
        self.boxes.append(b)
        return self

    def beam(self,mat,p,q,w,d=None,lap=.16,**surfaces):
        """Place a square or rectangular rod with its long axis through p and q."""
        length=dist(p,q)
        assert length>0, (p,q)
        center=tuple((a+b)/2 for a,b in zip(p,q))
        a,b,c=[y-x for x,y in zip(p,q)]
        pitch=degrees(atan2(c,hypot(a,b)))
        roll=degrees(atan2(-a,b)) if a or b else 0
        return self.box(mat,*center,w,length+lap,d if d else w,pitch,0,roll,**surfaces)

    def path(self,mat,points,w,d=None,lap=.2):
        for a,b in zip(points,points[1:]):
            self.beam(mat,a,b,w,d,lap)
        return self

    def hoop(self,mat,x,y,z,r,w,d=None,n=12,start=0,stop=360):
        v=[arc(x,y,r,start+(stop-start)*i/n,z) for i in range(n+1)]
        return self.path(mat,v,w,d,w*.17)

    def fringe(self,mat,x,y,z,step,depth,rows,sign=1,**surfaces):
        """Rows of a stepped feather or wing as (left edge,right edge)."""
        for i,(a,b) in enumerate(rows):
            if b>a:
                self.box(mat,x+sign*(a+b)*step/2,y-(i+.5)*step,z,
                         (b-a)*step,step,depth,**surfaces)
        return self


class Clip:
    def __init__(self,rig,duration,loop):
        self.rig=rig
        self.seconds=duration
        self.tracks={}
        self.contact=None
        self.data=dict(animation_length=duration,loop=loop,bones=self.tracks)

    def keys(self,bone,keys,channel='rotation'):
        name=bone if isinstance(bone,str) else bone.name
        assert name in self.rig.joints,name
        track=self.tracks.setdefault(name,{})
        assert channel not in track,(name,channel)
        result={}
        for t,pos in sorted(keys.items()):
            assert 0<=t<=1 and len(pos)==3, (name,t,pos)
            result[str(round(t*self.seconds,5))]=vector(pos)
        track[channel]=result
        return self

    def rot(self,bone,keys):
        return self.keys(bone,keys)

    def move(self,bone,keys):
        return self.keys(bone,keys,'position')

    def sway(self,bone,amp,phase=0,base=ZERO,cycles=1,move=False):
        f=cycles*8
        return self.keys(bone,{i/f:tuple(b+a*sin((i/f*cycles+phase)*pi*2) for a,b in zip(amp,base))
                               for i in range(f+1)},'position' if move else 'rotation')

    def attack(self,bone,wind,hit,follow=ZERO,at=.56,move=False,hold=.06,rest=ZERO):
        assert 0.22<at<.86
        if self.contact is None:
            self.contact=at*self.seconds
        return self.keys(bone,{0:rest,at*.61:wind,at-.09:wind,at:hit,at+hold:hit,
                               at+(1-at)*.64:follow,1:rest},'position' if move else 'rotation')


    def export(self):
        """Non-looping blows have a common marker, one second. Only the
        advance is warped. The recovery keeps its original playback speed."""
        if self.contact is None:
            return self.data
        def warp(t):
            return round(t/self.contact if t<=self.contact else 1+t-self.contact,5)
        output={}
        for name,channels in self.tracks.items():
            output[name]={path:{str(warp(float(t))):v for t,v in keys.items()} for path,keys in channels.items()}
        return dict(animation_length=warp(self.seconds),loop=self.data['loop'],bones=output)


class Rig:
    def __init__(self,stem,colors,lights):
        self.stem=stem
        self.name=stem.split('/')[-1]
        self.joints={}
        self.clips={}
        self.paint={}
        self.skin=Skin(colors,lights,self.paint)
        self.root=self.joint('root',0,0,0)

    def joint(self,name,x,y,z,parent=None):
        assert name not in self.joints,name
        joint=Joint(self,name,parent,(x,y,z))
        self.joints[name]=joint
        return joint

    def clip(self,name,duration,loop=False):
        key='animation.'+self.name+'.'+name
        assert key not in self.clips
        clip=Clip(self,duration,loop)
        self.clips[key]=clip
        return clip

    def texture(self,name,w,h,function):
        assert name not in self.paint and name not in self.skin.color
        self.paint[name]=w,h,function
        return name

    def intent(self):
        """Paint the advance image from the same face rectangles.

        Silvery bevels keep the striking group readable in the dark.
        Recesses stay translucent so the original pose remains visible
        through the rehearsal, even on a model with hundreds of parts.
        """
        sheet=Image.new('RGBA',(W,W))
        for tile in self.skin.tiles.values():
            x,y=tile['uv']
            width,height=tile['uv_size']
            for v in range(-1,height+1):
                for u in range(-1,width+1):
                    a,b=max(0,min(width-1,u)),max(0,min(height-1,v))
                    r,g,b0,_=self.skin.textures['skin'].getpixel((x+a,y+b))
                    tone=(r*2+g*5+b0)//8
                    rim=min(a,b,width-a-1,height-b-1)==0
                    reflection=24 if (a*2+b*3+x)%29<4 else 0
                    light=min(255,(213 if rim else 107)+tone//2+reflection)
                    alpha=238 if rim else min(211,92+tone//2+reflection)
                    sheet.putpixel((x+u,y+v),(light,light,min(255,light+25),alpha))
        self.skin.textures['intent']=sheet
        return self

    def write(self,g):
        def write_json(name,data):
            path=g.ASSETS/name
            path.parent.mkdir(parents=True,exist_ok=True)
            path.write_text(json.dumps(data,separators=(',',':'),allow_nan=False)+'\n',encoding='utf8',newline='\n')
        bones=[bone.data for bone in self.joints.values()]
        desc=dict(identifier='geometry.wildercord.'+self.name,texture_width=W,texture_height=self.skin.textures['skin'].height,
                  visible_bounds_width=12,visible_bounds_height=10,visible_bounds_offset=[0,3,0])
        write_json('models/entity/'+self.stem+'.geo.json',
                   {'format_version':'1.12.0','minecraft:geometry':[dict(description=desc,bones=bones)]})
        write_json('animations/entity/'+self.stem+'.animation.json',
                   dict(format_version='1.8.0',animations={s:c.export() for s,c in self.clips.items()}))
        for layer,skin in self.skin.textures.items():
            suffix='' if layer=='skin' else '_'+layer
            assert skin.getbbox(),(self.name,layer)
            g.save(skin,g.ASSETS / ('textures/entity/'+self.stem+suffix+'.png'))

    def summary(self):
        return (self.name,len(self.joints),sum(len(b.boxes) for b in self.joints.values()),
                len(self.clips),sum(s[2] for s in self.skin.shelves))


def backhand(r,source,dest):
    """Reflect an opposing stroke about the sagittal plane. A paw or
    wrist on the other side must take the lead on the returning cut."""
    clip=r.clips['animation.'+r.name+'.'+source]
    other=r.clip(dest,clip.seconds)
    other.contact=clip.contact
    for name,track in clip.tracks.items():
        reverse=name.replace('left','#swap#').replace('right','left').replace('#swap#','right')
        if reverse not in r.joints:
            reverse=name
        for channel,keys in track.items():
            other.tracks.setdefault(reverse,{})[channel]={
                time:([x,-y,-z] if channel=='rotation' else [-x,y,z]) for time,(x,y,z) in keys.items()
            }

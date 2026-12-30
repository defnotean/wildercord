"""Anatomical landmarks for the sixteen teachers, in model pixels.

The profile is measured upward from the soles. It is packed alongside
each suit so the runtime can solve both arms from the visible shoulders
to the existing moving hilt. The two hip sockets lead to planted feet.
"""
from typing import NamedTuple
from carving import bevel, bands, cut, ring as R, strip
from rig_art import tone


class Measure(NamedTuple):
    pelvis:float
    shoulder:float
    chin:float
    span:float
    socket:float
    upper:float
    reach:float
    belt:float
    case:float
    lead:float
    widen:float
    head:float
    waist:float
    chest:float
    glove:float
    shoe:float

    @property
    def thigh(self):
        return (self.pelvis-2)*.555

    @property
    def calf(self):
        return (self.pelvis-2)*.445

    @property
    def neck(self):
        return self.chin-self.pelvis-4

    @property
    def sash(self):
        return self.belt-self.pelvis

    @property
    def high(self):
        return self.shoulder-self.pelvis-4


# Hip, shoulder and chin heights. Shoulder and hip half-span. Arm and
# elbow to grip lengths. Sash, sheath, fore/aft and side step at ease.
# The last five measurements are widths, not scale factors.
MEASURES={
    'ember':     Measure(16.15,23.94,25.92,3.19,1.63,4.28,4.65,18.98,2.26, .84,-.54,3.03,4.67,5.87,1.86,2.08),
    'gale':      Measure(18.05,25.81,27.39,2.13,1.16,4.66,5.32,21.52,1.57,1.69,-3.041,2.94,2.64,3.86,1.10,1.75),
    'stone':     Measure(17.11,24.52,26.14,3.59,1.96,4.61,5.42,20.03,2.74, .67, .43,3.38,5.68,7.18,2.05,2.81),
    'rime':      Measure(17.69,25.32,27.133,2.29,1.14,4.52,5.21,21.54,1.51,1.27,-1.04,2.88,2.87,3.98,1.24,1.67),
    'thunder':   Measure(15.91,23.24,25.38,2.78,1.44,4.19,5.13,18.48,1.89,1.171, .48,2.99,3.88,5.36,1.76,2.05),
    'verdant':   Measure(16.37,22.74,24.48,2.17,1.34,4.14,4.73,19.31,1.57,1.24,-.304,2.97,2.94,4.19,1.36,1.71),
    'hollow':    Measure(17.92,25.82,27.64,1.91,1.09,4.51,5.67,21.67,1.33,1.31,-.758,2.51,2.54,3.41,1.19,1.64),
    'starlit':   Measure(16.23,22.93,24.63,1.97,1.14,4.37,5.31,19.54,1.44,1.26,-.391,2.66,2.64,3.54,1.13,1.61),
    'hourglass': Measure(13.92,22.16,24.052,3.13,1.51,4.11,4.85,16.86,2.11, .61,-.33,3.38,4.55,5.46,1.83,2.05),
    'crimson':   Measure(15.98,22.89,24.71,2.04,1.14,4.02,5.14,18.52,1.41,1.69,-1.768,2.83,2.89,4.03,1.14,1.51),
    'tide':      Measure(14.94,22.39,24.67,2.92,1.72,4.09,5.16,17.81,2.31, .66, .67,3.17,4.33,5.77,1.77,2.27),
    'iron':      Measure(14.87,23.18,25.71,3.04,1.76,4.34,5.18,17.67,2.38,1.14, .22,3.03,4.71,6.13,1.93,2.62),
    'dune':      Measure(16.78,24.05,26.12,2.54,1.42,4.43,5.16,20.02,1.85,1.12,-.517,3.19,3.95,4.93,1.27,2.09),
    'echo':      Measure(16.93,24.62,26.32,2.01,1.21,4.18,5.16,19.72,1.44,1.12,-.69,3.04,2.81,3.72,1.13,1.71),
    'dawn':      Measure(15.28,23.59,25.46,2.63,1.44,4.36,5.14,18.27,1.99, .51,-.47,3.22,4.11,5.13,1.62,2.21),
    'venom':     Measure(17.13,24.49,26.29,2.23,1.26,4.56,5.52,20.37,1.64,1.139,-.368,2.69,3.02,4.19,1.28,1.87)
}


def colours(p,stops):
    bank=p.r.skin
    for ink,ramp in stops.items():
        if ink not in bank.order:bank.order[ink]=len(bank.order)
        bank.color[ink]=tone(ramp)


def prepare(p):
    m=p.measure=MEASURES[p.school]
    p.hx=m.head
    p.hand=m.glove
    p.shoe=m.shoe
    p.waist=m.waist
    p.shoulders=m.chest
    # A thumb or the face of a tiny link has no room for four dark
    # borders. Keep adjacent tiles in the same family of values.
    bank=p.r.skin
    # Use the spare cloth atlas for the narrow metal bands, braids
    # and facial planes. Hand-stitched motifs keep their own charts.
    bank.density=3.7
    dark={'char','raven','black','walnut','sable','midnight','plum','trouser','obsidian','boot','void'}
    metals={'gold','brass','rim','rivets','rivet','steel','buckle','gold_light','bronze','ore','sundial',
            'border','vent','glare','strata','canopy','glacier','iron_edge','sleet','blade','chain'}
    hair={'raven','pine','mint','beard','snow','hair','berry','plait','obsidian','midnight'}
    def weave(ink,x,y,w,h):
        k=bank.order[ink]
        if ink in bank.lights:return ink,4 if (x+y+k)%4 else 3
        if min(w,h)<=2:
            return ink,(2 if ink in dark else 3)+int(y==0 and x==0 and ink in metals)
        u,v=x/(w-1),y/(h-1)
        # The dark far edge joins shaded faces at a seam. Use clusters of
        # light on hammered metal and longer strokes in hair and thread.
        if ink in ('skin','peach','nail','shadow','lip'):
            # Adjacent muscle bellies form one surface. A dark band
            # around each cut reads as a separate piece of armour.
            base=3-int(v>.87 and (u>.68 or u<.2))
            if .19<=u<.49 and .08<=v<=.32 and h>6 and w>4:base+=1
        elif ink in metals:
            # A wide glint follows a metal plane. On chain links it
            # should catch once per link, with no black lattice.
            base=2+int(v<.71 and u<.82)
            if y==0 and u<.7 or .18<u+.22*v<.41 and v<.46:base+=1
            elif y==h-1 and x==w-1 and min(h,w)>5:base=1
        elif ink in hair:
            grain=(x+y//7+k)%11
            base=3-int(ink in dark)-int(v>.81 or u>.92)
            if v<.5 and grain in (1,2,3):base+=1
            elif grain==7 and v>.38 and w>8:base-=1
        else:
            base=3-int(ink in dark)-int(v>.8 or u>.9)
            if (x+y//9+k)%12 in (2,3) and u<.72 and v<.41:base+=1
            elif (x+y//6+k)%12==0 and v>.56 and w>9:base-=1
        return ink,max(0,min(4,base))
    bank.sample=weave
    colours(p,{'nail':'97544b bd7f70 d99680 f0aa8b f7c49d',
               'seam':'251b29 3a2938 56393b 715047 9b7361',
               'tooth':'b78770 d5b59c ead7c5 fff0d2 ffffeb',
               'glint':'d3b7b4 f0d9c6 fdebd9 fff9e6 fffff9'})


def chart(p,id,mat,rows):
    width=len(rows[0])
    assert all(len(row)==width for row in rows)
    p.r.texture(id,width,len(rows),lambda x,y:(mat,int(rows[y][x])))
    return id


def hand(p,b,s,glove='skin',tip=None,nails=False,curve=.33,fan=0):
    """Open fingers hanging in a shallow cascade. When the guard rises,
    four separate digits curl around the shaft, with an opposing thumb."""
    g=p.hand/1.68
    t=tip or glove
    base=len(b.boxes)
    cut(b,glove,R(-1.46,1.42*g,1.04*g,.24*g),R(-.52,1.59*g,1.32*g,.32*g))
    cut(b,glove,R(-.52,1.59*g,1.32*g,.32*g),R(.38,1.17*g,1.19*g,.24*g))
    for j,length in enumerate((1.36,1.62,1.29,.95)):
        if p.school=='starlit' and s>0:
            length=(1.142,1.387,1.778,1.371)[j]
            curve=(1.157,1.324,.386,.276)[j]
        x=s*g*(j-1.5)*.34
        drop=-1.21
        k=.46+(length-.85)*.41
        z=-.31*g+.17*j*g
        if fan:
            root=(x,drop,z*.311)
            spread=x+fan*(j-1.5)*.377*s
            joint=((spread+x)*.5,drop-k,z*.327-.073)
            pad=(spread,drop-length+.12+curve*.26,z*.261-.139-curve*.61)
            nail=(spread-.14*s,drop-length+.103+curve*.538,z*.18-.146-curve)
            strip(b,t,root,joint,.353*g,.509*g,end=(.333*g,.432*g))
            strip(b,t,joint,pad,.319*g,.391*g,end=(.291*g,.319*g))
            strip(b,t,pad,nail,.309*g,.326*g,end=(.259*g,.314*g))
        else:
            strip(b,t,(x,drop,z),(x+.08*s,drop-k,z-.14),.369*g,.479*g,end=(.326*g,.384*g))
            strip(b,t,(x+.08*s,drop-k,z-.14),(x-.188*s,drop-length+.07,z-.14-curve),.316*g,.37*g,
                  end=(.291*g,.31*g))
        if nails:b.box('nail',x-.137*s,drop-length+.16,z-.29-curve,.24*g,.26,.13)
    strip(b,glove,(-.48*s*g,-.65,-.24*g),(-1.094*s*g,-1.03,-.41*g),.56*g,.59*g)
    strip(b,t,(-1.094*s*g,-1.03,-.41*g),(-1.195*s*g,-1.76,-.51*g),.44*g,.51*g,end=(.37*g,.41*g))
    p.relaxed.update(id(q) for q in b.boxes[base:])
    base=len(b.boxes)
    # The leather core in master_forge has a radius of .96 or 1.11,
    # even for a very slim hand. Wrap around the real handle rather
    # than uniformly shrinking the hand into it with the wrist.
    r=1.11 if p.school in ('stone','iron','tide','dawn') else .968
    span=1.241+g*.758
    knuckle=.368+g*.151
    bevel(b,glove,.236*s,-1+r,.0,1.73,.614+g*.17,span)
    strip(b,glove,(s*.811,-1+r,0),(s*(r+.153),-.686,0),.726,span)
    for j in range(4):
        z=(j-1.5)*span*.243
        width=span*.235
        x=r+.116+.036*(j%2)
        heel=1+r+.041
        strip(b,glove,(s*x,-.759,z),(s*.914,-1-r*.759,z),knuckle,width)
        strip(b,t,(s*.914,-1-r*.759,z),(s*.17,-heel,z),knuckle,width)
        strip(b,t,(s*.17,-heel,z),(-s*.661,-heel+.151,z),knuckle-.025,width)
        strip(b,t,(-s*.661,-heel+.151,z),(-s*x,-1.254,z),knuckle-.063,width)
    strip(b,glove,(-s*.439,-.019,-.29*span),(-s*1.038,-.391,-.409*span),.746,.649)
    strip(b,t,(-s*1.038,-.391,-.409*span),(-s*(r+.258),-1.293,-.041*span),.634,.613)
    p.holding.update(id(q) for q in b.boxes[base:])


def shoe(p,b,s,hue,sole,welt=None,high=.0):
    w=p.shoe
    length=2.57+w*.51
    bevel(b,sole,0,-1.796,-.69,w+.04,.408,length+.09,.123)
    cut(b,hue,R(-1.61,w,length,.31,0,-.69),R(-.99,w-.12,length-.18,.31,0,-.66,0,.06))
    cut(b,hue,R(-1.14,w-.18,length-.43,.35,0,-.58,0,.06),
        R(-.35,w-.34,length-1.31,.32,0,-.19,0,.17))
    cut(b,hue,R(-.77,w-.34,length-1.16,.28,0,-.17),R(.56+high,w-.37,w-.11,.33))
    if welt:
        b.box(welt,0,-1.56,-.7-length*.49,w-.56,.17,.16)
        b.box(welt,s*(w*.5-.12),-1.52,-.71,.19,.21,length-.78)
        b.box(welt,0,-.22,-.54*w,w-.53,.21,.16,rz=s*11)


def sheath(p,base,metal,wrap):
    # The mouth sits just behind the left hip. A separate hilt vanishes
    # as the actual blade comes into the right hand.
    a=p.scabbard
    bevel(a,base,0,0,7.83,1.13,1.37,27.94,.15)
    for z in (-5.93,-5.21,14.49,20.97,21.57):a.box(metal,0,0,z,1.21,1.45,.26)
    a.box(wrap,.473,.39,-3.61,.27,.88,3.3)
    # The attachment sits on the body, under the left arm. The two
    # bands around the mouth belong to the hanging scabbard instead.
    m=p.measure
    for dx in (-.124,.218):
        strip(p.hips,wrap,(m.case-.539+dx,m.sash,.319),(m.case+.348+dx,m.sash-.654,1.899),.329,.399)
        strip(p.hips,metal,(m.case+.348+dx,m.sash-.654,1.899),(m.case+.57+dx,m.sash-1.059,2.453),.156,.237)
    grip=p.sheath_hilt
    x=-.125
    w=.896 if p.hand<1.5 else 1.058
    strip(grip,base,(x,0,-.181),(x,0,-6.708),w,w,end=(w*.91,w*.93))
    for j in range(6):
        z=-1.072-j*.969
        d=w+.074-j*.014
        strip(grip,wrap,(x,.074,z+.229),(x,-.074,z-.229),d,d)
    # The light sits inside a pointed ferrule, well below the elbow.
    strip(grip,metal,(x,0,-6.234),(x,0,-6.649),w+.074,w+.076,end=(w+.178,w+.171))
    strip(grip,metal,(x,0,-6.651),(x,0,-7.064),w+.178,w+.171,end=(w*.511,w*.513))
    strip(grip,p.lamp,(x,0,-7.011),(x,0,-7.287),w*.448,w*.436,end=(.131,.172))
    # Repeat a feature of the drawn guard on the resting side. Do not
    # attach this decoration to the active sword or the case mouth.
    for s in (-1,1):
        if p.school in ('stone','iron','tide','dawn'):
            bevel(grip,metal,x,s*.881,-.273,.992,1.921,.619,corner=.179,rx=-s*18)
            bevel(grip,wrap,x,s*1.769,-.583,1.115,.528,.688)
            bevel(grip,metal,x,s*1.916,-.676,.597,.426,.811)
        elif p.school in ('verdant','ember','venom','thunder','crimson'):
            strip(grip,metal,(x,s*.127,-.229),(x,s*1.382,-.496),.861,.627,end=(.629,.481))
            strip(grip,metal,(x,s*1.379,-.484),(x,s*1.963,.049),.651,.536,end=(.276,.208))
        else:
            strip(grip,metal,(x,0,-.249),(x,s*1.811,-.261),.931,.681,end=(.348,.381))
            bevel(grip,base,x,s*1.447,-.249,.597,.311,.576)
            bevel(grip,metal,x,s*1.911,-.244,.443,.477,.482)
        strip(grip,metal,(x,0,-.308),(x+s*.612,0,-.308),.731,.636,end=(.398,.451))


COATS={
    'ember':'master_cinder',
    'gale':'master_gale',
    'stone':'master_stone',
    'rime':'master_rime',
    'thunder':'master_thunder',
    'verdant':'master_verdant',
    'hollow':'master_hollow',
    'starlit':'master_starlit',
    'hourglass':'master_hourglass',
    'crimson':'master_crimson',
    'tide':'master_tide',
    'iron':'master_iron',
    'dune':'master_dune',
    'echo':'master_echo',
    'dawn':'master_dawn',
    'venom':'master_venom',
}


def carve(p):
    from importlib import import_module
    prepare(p)
    import_module(COATS[p.school]).robe(p)

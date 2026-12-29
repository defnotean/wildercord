"""Tidefolk with segmented gill fins, illuminated jewels and trailing bells."""
from folk_art import Person,HAND as X,S,SWATCH,star,roll,brim,purse
from folk_motion import Motion,hold
from folk_inns import (Y,H,B,G,I,L,C,W,M,barrel,earring,basket,dial,bun)
from folk_blossoms import flower,knot,sleeves


ABYSS=(
    '2c194d 604989 9a8ac8 cac8ed fef1fd',
    '0b3447 256063 4a998e 83c6b6 e2fcdc',
    '482358 72467e a670a1 e2abd5 fff8f5',
    '191839 293569 436799 629ac3 b3eafa',
    '391732 682852 a54269 dc7883 ffc7a5',
    '113840 295b54 628b68 b4be76 f9eea9',
    '180e2e 452445 704567 a16e88 f7b1c4',
    '193559 3b5e99 62a6bf 98f2ed ebffe9',
    '351e21 6b382e 99634c cf9962 fce29b',
)
D='deep'
T='fin'
A='silk'
F='trim'
R='shell'
Q='foam'
U='indigo'
P='blossom'
STYLES=(
    ('pearl_jeweler','violet','violet','mulberry'),
    ('abyssal_cartographer','sea','blue','sea'),
    ('kelp_alchemist','cloud','indigo','blue'),
)


def fabric(index,v):
    name,hair,coat,trim=STYLES[index]
    if v:
        hair=('blond','ink','copper','mist','violet','sea')[(v-1)*3+index]
        coat=('sea','sage','berry','blue','mulberry','jade')[(v-1)*3+index]
        trim=('moss','ochre','mulberry','mist','violet','indigo')[(v-1)*3+index]
    colors={'skin':ABYSS[v*3+index],D:SWATCH[hair],A:SWATCH[coat],F:SWATCH[trim],
            T:SWATCH[(P,'wisp','sage')[v]],
            R:'784263 be7689 e9adad ffdcbd fff7ed',Q:'117367 29b884 93f5bd f1fed0 fffde5'}
    return name,colors


def tides(index,v,**kw):
    name,colors=fabric(index,v)
    p=Person(name if not v else name+'_'+str(v),0,D,A,F,U,dyes=colors,face=index+8*v,**kw)
    h=p.head
    p.locks(v-1 if v!=1 else 1)
    for s in S:
        a=h.joint('fin'+str(s+1),s*4.39,26.67,0)
        for j in range(4):
            a.box(T,(4.53+j*.69)*s,26.91+j*.31,.11+.17*j,1.16,3.54-j*.52,1.16,rz=9*s)
        for j in range(3):
            a.beam('skin',(s*4.46,26.44,-.36),
                   (s*(7.82-j*.67),29.07-j*2.01,1.33-j*.37),.46,.66)
        p.motion.append((a.name,(8,13*s,7*s),.35*s))
        for j in range(3+v):
            p.face.box(T,s*(2.32+j*.41),26.57-j%2*.41,-4.3,.32,.27,.26,rz=34)
        if v==1:
            p.hair.box(D,s*3.86,28.02,-4.12,1.54,5.11,1.33,rz=8*s)
            p.hair.box(D,s*1.66,30.92,-4.39,2.56,2.81,1.61,rz=17*s)
        if v==2:
            earring(h,s,5.71,25.26,-.11)
            p.hair.box(D,1.86*s,30.91,-4.73,3.07,1.61,1.47,rz=-11)
    return p


def scallop(a,x,y,z,r=1):
    for j in range(-2,3):
        k=(2-abs(j))*.47
        a.box(R if j%2 else L,x,y+(1.03+k*.5)*r,z,
              1.09*r,(2.33+k)*r,1.57*r,rz=j*22,pivot=(x,y,z))
        a.box(R,x,y+r,z-.76*r,.34*r,2.04*r,.33*r,rz=j*22,pivot=(x,y,z))
    a.box(G,x,y-.23*r,z,1.66*r,.89*r,1.74*r)


def fitted(index,v,*args,**kw):
    from folk_troupe import Actor
    name,colors=fabric(index,v)
    if v==0:
        # Preserve each dye slot when expanding the original palettes.
        if index==0:
            colors[D]='180e2f 28173f 432560 614182 9062a1'
            colors[A]='281440 40215d 674183 995ea7 d187ca'
            colors[F]='743667 995891 c689b0 efb5cb f8d4df'
        if index==1:
            colors[D]='12142c 1f303f 24515a 3c7777 82aca1'
            colors[A]='141628 243240 354960 516575 738694'
            colors[F]='2a3839 48625d 688575 99ab89 d3d8b4'
            colors['skin']='285262 4b8a87 73b6a4 a9d4c2 d9fcdf'
        if index==2:
            colors[D]='61415f 916c8b b594af e7c2d8 fbe2e7'
            colors[A]='191431 252040 372c57 594a84 8b7fb4'
            colors[F]='273051 344370 476192 698cb2 94b8cb'
    colors.update({
        'brine':'281f35 494261 665985 9679af c9a8d4',
        'lilac':'844f83 a667a2 d49cda edc8ef fcf1ff',
        'petal':'702858 a64064 cc618a f6939f ffdad0',
        'light':'735591 a88be2 cbadfb e0d2ff fbf6ff',
        'bell':'63477e 7c5da7 9f81d1 c6a6ef ecd8ff',
        'pool':'7970a7 8f87bf b79ad5 d2bdec f1e6ff',
        'surf':'5f76a4 79afcb 8cd2cb b0f0cf e8ffe3',
        'kelp':'2a592a 3d8841 72b637 b3d648 d8f06c',
        'lagoon':'213044 305065 48809a 6598a4 a8c3c6',
        'tide':'8a5530 a86541 c38957 e2b47e f4d7a4',
        'spray':'c082ac e8a6c5 f3c1d1 fbe0d8 ffffec',
        'nacre':'d182ab edb3bb ffd6cc fff2d1 fffff1',
        'extract':'165c68 138272 2ba37d 48ca7a b6ec6c',
    })
    return Actor(name,0,D,*args,dyes=colors,variant=v,**kw)


def pearl_jeweler(v=0):
    from folk_reef import ornaments
    return ornaments(fitted(0,v,3.432,1.647,2.969,mass=.943,length=10.573,lead=.392))


def cartographer(v=0):
    from folk_reef import sounding
    return sounding(fitted(1,v,4.161,2.015,4.618,mass=1.072,length=10.373,lead=.846))


def alchemist(v=0):
    from folk_reef import infusion
    return infusion(fitted(2,v,3.961,1.884,4.174,mass=1.011,length=10.281,lead=.571))


PEOPLE=(pearl_jeweler,cartographer,alchemist)


def write(g):
    for actor in PEOPLE:
        for v in range(3):
            actor(v).rig.write(g)

"""The people of WilderCord, sculpted in 1/16 block units.
Pivots are absolute at rest. Every material is a hand-authored ramp.
No references or outside textures are inputs to this generator.
"""
from rig_art import Rig, SIDES


SWATCH={
    'ink':'0a0c18 171524 2a2030 45303a 694944',
    'iron':'151a29 333849 52596b 8993a1 c5d2d7',
    'silver':'434454 777885 9fa4b0 d8d7cc fff3ce',
    'gold':'512439 a54d2d e19232 f7c864 fff0ae',
    'brass':'3c2028 78352a af5c33 d58946 f0b47c',
    'paper':'774942 ab7c5b d4b18a f5dcaf fff4cf',
    'white':'937c78 c4aca2 e6d6bf fff3da fff9e6',
    'pupil':'090613 17101b 211224 382337 74413d',
    'lip':'481c2e 652034 8d3341 b5584d d5765a',
    'belt':'1f111d 3c1d24 572929 833d31 a8613b',
    'hide':'311421 622d26 974831 c06d3d e48f54',
    'wood':'311520 6f3427 a3542e cd7f3d ebb365',
    'straw':'69412a 955633 c37d3c edb259 f5d884',
    'carmine':'340f25 651629 9a2232 d14a42 f3835a',
    'moss':'192326 35432a 596232 949543 c8c26f',
    'sea':'0a2731 0f484e 186b70 3e9891 87cec0',
    'indigo':'100e25 221b3c 35345d 555487 797c9c',
    'mist':'463e55 676180 877f9c b8b8cd e0d9da',
    'cinder':'a63218 fd671f ffe283',
    'lantern':'db5728 f5bc62 fff2a1',
    'wisp':'376fb4 55cbdc d8fff1',
    'gem':'25134e 5148a2 7368ce b583e6 f6cafa',
    'glass':'112a40 1a4c6a 227388 5bb2c8 afe5e4',
    'coal':'130f18 211c25 2b2834 433a46 6a5360',
    'chestnut':'271323 421f24 673327 94482e c36935',
    'raven':'0b0916 191421 29222d 41303a 543d3d',
    'grey':'494257 736475 a29394 cdc1b3 e9dac3',
    'cloud':'454257 736980 a397ac d6cacf f6e4e2',
    'copper':'3f1520 782226 aa3b1f d75f24 f49e54',
    'blond':'4a2727 97502c c38244 e4ac61 f1cd7a',
    'blossom':'5e2749 9c4361 df7a8c f6aaa6 ffcdb4',
    'berry':'270c26 4b1430 741e40 a5375a d75663',
    'mulberry':'24122e 421f4d 653263 914d84 bd7498',
    'violet':'1a122e 322049 4b3269 775997 b29ac4',
    'jade':'113431 195340 217156 4da775 89ce89',
    'sage':'25312b 46533a 647451 9aa66f c6ce99',
    'blue':'121731 19365d 245886 4181ae 82adc8',
    'ochre':'5c261e 994025 d87728 f6ac34 ffda6a',
}
SKINS=(
    '81403c bd6949 e79864 f9b77f ffcc96',
    '542837 864037 af5c3d cc7b51 e39b62',
    '351726 56262c 7a392e 9a5339 bd7654',
    '873b3d bd6656 e69779 f7c29c ffd6b5',
    '55304a a7727e d6a4aa f4d0c9 ffe3d8',
    '39212a 753524 955039 b67144 da9161',
    '613032 a54f34 c87a4e d99564 f5b97e',
    '231322 432027 633326 854531 a96241',
)
S=(-1,1)
HAND=6.25
EYES=27.55
FLOWERS={'cinder','wisp','lantern'}


def star(h,x,y,z,gem='gem',w=1):
    h.box('gold',x,y,z,w*1.8,w*1.8,.28,rz=45)
    h.box(gem,x,y,z-.22,w*1.03,w*1.03,.27,rz=45)


def roll(h,x,y,z,w=7,r=1.4,silk='carmine',wrap='paper'):
    h.box(wrap,x,y,z,w,2*r,2*r)
    h.box(wrap,x,y,z,w-.1,2.15*r,2.15*r,rx=45)
    for s in S:
        h.box(silk,x+w*.31*s,y,z,.82,2.24*r,2.25*r)
        h.box('hide',x+w*.5*s,y,z,.22,r,r,rx=45)


def purse(h,x,y,z,w=3,body='belt'):
    h.box(body,x,y,z,w,w*.87,1.8)
    h.box('hide',x,y+.51,z-.35,w+.17,w*.46,1.7)
    h.box('gold',x,y+.12,z-1.2,.65,.58,.32)


def brim(h,mat,y,r,ht=1,rx=0,rz=0):
    for a in (0,45):
        h.box(mat,0,y,0,r*1.7,ht,r*1.7,rx,a,rz)


class Person:
    """Proportions, tailoring blocks and articulation shared by townspeople."""
    def __init__(self,role,skin,hair,coat,shirt,boots,*,width=1,eye='chestnut',brow=0,smile=0,age=False,dyes=None,face=0,bald=False):
        colors={**SWATCH,'skin':SKINS[skin],**(dyes or {})}
        self.role=role
        self.motion=[]
        self.rig=rig=Rig('folk/'+role,colors,{})
        self.body=b=rig.root.joint('body',0,11.4,0)
        self.head=h=b.joint('head',0,23.25,0)
        self.face=f=h.joint('fine_face',0,23.25,0)
        self.mouth=m=h.joint('mouth',0,25.5,-4.36)
        self.lids=l=h.joint('blink',0,28.8,-4.4)
        self.hair=h.joint('fine_locks',0,29,0)
        self.trim=b.joint('fine_trim',0,13,0)
        self.skirt=b.joint('hem',0,13,0)
        self.pack=b.joint('pack',0,19,2.6)
        self.cape=b.joint('cape',0,21.6,3)
        self.legs={}
        self.arms={}
        self.fore={}
        self.grip={}
        self.hair_color=hair
        self.width=width
        self.skin=skin
        # Coarse forms retain eyes, hairline and broad clothing at distance.
        def features(x,y):
            if y<3 or x in (0,11) or y==11:
                return 'skin',1 if y in (0,11) else 2
            if y==7 and x in (1,2,9,10):
                return 'skin',2
            return 'skin',3 if y<9 or x in (4,5,6,7) else 2
        rig.texture('face',12,12,features)
        h.box('skin',0,27.68,-.12,8.55,8.28,8.15,north='face')
        if not bald:
            h.box(hair,0,29.25,2.69,8.95,7.3,3.2)
            h.box(hair,0,31.24,0,8.85,2.14,8.83)
        h.box('skin',0,23.22,0,4.2,1.6,3.95)
        f.box('skin',0,26.61,-4.36,.75+face%3*.13,.51+(face*3%4)*.08,.54+(face*7%5)*.07)
        m.box('lip',0,25.43,-4.29,1.55,.32,.22)
        # Keep both large irises at distance. A close performance can
        # now replace them without covering the lids with a skin patch.
        eyes=h.joint('still_eyes',0,23.25,0) if role in ('inner','wanderer','instructor') else h
        for s in S:
            h.box('skin',4.35*s,26.85,.16,1.03,1.84,1.6)
            if not bald:h.box(hair,s*4.09,29.48,-.85,1.0,3.55,5.28)
            x=s*(1.84+(face*3%5)*.082)
            eyes.box('white',x,27.58,-4.29,1.94+.09*(face%3),1.24+.08*(face%4),.27)
            eyes.box(eye,x-s*.12,27.56,-4.51,1.14+.09*(face%3),1.26+.08*(face%4),.25)
            f.box('pupil',x-s*.14,27.81,-4.69,1.1,1.03,.23)
            f.box('white',x-.43,27.97,-4.85,.4,.43,.17)
            f.box('ink',x,28.24,-4.68,2.03,.29,.25)
            f.box(hair,x,29.13,-4.37,2.22,.36+(face%3)*.1,.47,rz=brow*s+(face%5-2)*2)
            l.box('skin',x,28.9,-4.04,2.44,1.64,.25)
            l.box('ink',x,28.34,-4.07,2,.23,.23)
            f.box('skin',s*2.91,26.36,-4.21,.69,.19,.12)
            if age:
                f.box(hair,x+s*1.03,27.05,-4.27,.66,.19,.16,rz=-16*s)
            if smile:
                m.box('lip',.86*s,25.43+smile*.14,-4.27,.63,.27,.25,rz=s*smile*23)
        b.box(coat,0,17.9,.1,8.3*width,9.95,5.35*width)
        b.box(shirt,0,21.62,0,8.38*width,2.87,5.5*width)
        b.box(coat,0,13.1,0,8.7*width,3.9,5.5*width)
        b.box('belt',0,13.58,-.04,8.86*width,1.72,5.8*width)
        b.box('gold',0,13.66,-3*width,2.08,1.44,.49)
        self.trim.box('belt',0,13.66,-3.29*width,1,.66,.21)
        for s,suffix in SIDES:
            x=s*HAND
            leg=rig.root.joint('leg_'+suffix,s*2.07,11.7,0)
            self.legs[s]=leg
            leg.box(boots,s*2.09,8.39,0,3.89,6.8,3.92)
            leg.box('belt',s*2.09,3.26,.03,3.69,5.16,3.65)
            leg.box('hide',s*2.09,5.18,0,3.89,1.17,3.92)
            leg.box('belt',s*2.09,1.61,-.83,3.99,2.03,5.4)
            leg.box('ink',s*2.09,.44,-.75,4.08,.88,5.46)
            shoulder=b.joint('arm_'+suffix,x,21.25,.12)
            self.arms[s]=shoulder
            fore=shoulder.joint('fore_'+suffix,x,16.52,0)
            self.fore[s]=fore
            grip=fore.joint('grip_'+suffix,x,12.47,-.24)
            self.grip[s]=grip
            shoulder.box(shirt,x,19.25,0,3.87,5.87,4.29)
            shoulder.box(shirt,x,21.65,0,4.03,1.4,4.53)
            fore.box('skin',x,14.5,0,3.23,4.38,3.45)
            fore.box('skin',x,12.42,-.28,3.45,2.84,3.81)
            fore.box('skin',x-s*1.28,12.84,-1.77,1.29,1.75,1.6)

        if role.startswith('dawn_'):
            from folk_meal import company
            company(self)

    def bend_knees(self):
        """Keep the original UVs and the resting pose. The boot and shin
        now have separate hinges for a planted lunge or a kneeling guard."""
        for s,suffix in SIDES:
            thigh=self.legs[s]
            calf=thigh.joint('shin_'+suffix,s*2.07,5.91,0)
            boot=calf.joint('foot_'+suffix,s*2.07,1.62,0)
            for b in list(thigh.boxes):
                middle=b['origin'][1]+b['size'][1]*.5
                if middle>6.1:
                    continue
                thigh.boxes.remove(b)
                (boot if middle<2.5 else calf).boxes.append(b)

    def cuffs(self,shirt,band='gold',glove=None):
        for s in S:
            x=s*HAND
            a=self.fore[s]
            a.box(shirt,x,15.95,.05,3.73,2.74,4.02)
            a.box(band,x,14.42,.02,4.06,1.07,4.34)
            if glove:
                a.box(glove,x,12.47,-.36,3.65,3.03,3.91)
                a.box(glove,x-s*1.31,12.82,-1.8,1.36,1.92,1.76)

    def locks(self,side=1,mat=None):
        m=mat or self.hair_color
        for s in S:
            for i in range(3):
                x=s*(1.7+i*1.27)
                self.hair.box(m,x,30.76-.35*i,-4.1+i*.15,1.78,2.55+.34*i,1.42,rx=10,rz=side*26*s)
            self.hair.box(m,s*4.18,28.75,-2.65,1.23,3.98,1.71,rz=s*12)

    def scarf(self,mat,trim='gold'):
        b=self.body
        b.box(mat,0,22.86,.11,8.39,1.87,6.07)
        b.box(mat,0,22.12,-2.73,7.86,1.2,1.35,rz=6)
        b.box(mat,-1.87,21.18,-3.29,2.11,1.52,1.09,rz=-23)
        self.trim.box(trim,-1.43,21.6,-3.93,1.15,1.12,.5,rz=45)

    def robe(self,mat,trim,hem=4):
        a=self.skirt
        for i in range(3):
            dh=(12.9-hem)/3
            a.box(mat,0,12.9-dh*(i+.5),.18,(9.2+i*.55)*self.width,dh+.06,6.8+i*.45)
        a.box(trim,0,hem+.22,.13,10.53*self.width,.85,7.87)
        a.box(trim,.15,(hem+12.9)/2,-3.85,.85,12.9-hem,.47)

    def cloak(self,mat,edging,drop=17):
        a=self.cape
        for i in range(3):
            dh=drop/3
            y=22.67-(i+.5)*dh
            z=3.26+i*1.17
            a.box(mat,0,y,z,10+1.37*i,dh+.32,1.37,rx=-11)
            for s in S:
                a.box(edging,s*(4.91+i*.7),y,z+.02,1,dh+.34,1.56,rx=-11)
        a.box(edging,0,22.7-drop,6.27,13.7,1,1.63)
        for s in S:
            self.arms[s].box(mat,HAND*s,21.27,.26,4.54,3.5,5.38,rz=12*s)

    def stash(self):
        # A leather harness and a double-pocket travelling case.
        a=self.pack
        a.box('belt',0,16.5,5.49,9.73,11.85,5.1)
        a.box('hide',0,19.65,8.13,9.8,4.93,.95,rx=7)
        roll(a,0,23.65,5.9,11.7,1.65,'belt','paper')
        for s in S:
            a.box('hide',s*2.45,14.17,8.51,4.38,3.98,2.17)
            a.box('brass',s*2.43,15.19,9.73,.94,1.32,.73)
            a.box('belt',s*2.43,18.79,8.6,.98,6.35,.9)
            self.body.box('belt',s*3.18,20,-2.6,1.29,7.2,.9,rz=s*9)
            self.body.box('gold',s*3.45,19.6,-3.06,1.41,1.16,.55)


def write(g):
    import sect_art
    sect_art.write(g)
    import sect_class
    sect_class.write(g)
    import folk_inns
    folk_inns.write(g)
    import folk_blossoms, folk_sea
    folk_blossoms.write(g)
    folk_sea.write(g)
    import folk_crowd
    folk_crowd.write(g)
    import folk_windows
    folk_windows.write(g)
    import road_fighters
    road_fighters.write(g)
    import folk_crossings
    folk_crossings.write(g)
    import folk_dawn
    folk_dawn.write(g)
    import folk_wind
    folk_wind.write(g)
    import folk_ironwork
    folk_ironwork.write(g)
    import folk_scholars
    folk_scholars.write(g)
    import folk_drapers
    folk_drapers.write(g)
    import folk_pilots
    folk_pilots.write(g)
    import folk_wedding
    folk_wedding.write(g)

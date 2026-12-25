"""Carvings and articulated silhouettes for the six imported encounter rigs.

The original cubes, pivots, attack animation tracks and forward axes stay in place.
The eight square UV chips fit under each rig's last authored texture island.
"""
from math import radians, sin, cos
from inscription_art import mix

SOOT, MAIL, TRIM, POLISH, SILK, RUNE, FLAME, HEART = range(8)
CHIPS = {
    'archivist':     '11102a 313052 a8743e fcd377 3a4885 404f6f 37dfdf eaffff',
    'cinder_warden': '211724 463342 9f4831 ed9660 7d2939 5d4341 ff631e ffd579',
    'thalassor':     '0b1430 1d476c 4088a9 a1e3dd 295975 013551 33ffe5 c9feff',
    'nyxara':        '201333 483669 b77abb ddc3ff 623393 644d92 ee86ff fff2df',
    'kharvok':       '2b161e 584038 b76b3d ffc46d 7d2933 51312c ff8322 ffed9b',
    'vaelkhor':      '0b1d27 155160 987840 ecd18a 383278 372b57 3aeeee d6ffff',
}


def paint(name,skin,glow):
    colors = [tuple(bytes.fromhex(code)) for code in CHIPS[name].split()]
    for slot,c in enumerate(colors):
        for y in range(16):
            for x in range(16):
                u,v = 8+slot*24+x,232+y
                px = (x*37+y*71+x*y*17)%29
                shade = .78+.14*(px/28)
                if y<2 or x==1:
                    shade = 1
                if y>13 or x==14:
                    shade = .57
                if slot in (TRIM,POLISH):
                    shade = (.53,.95,1,.8,.82,.85,.77,.89,.75,.74,.89,.83,.8,.88,.76,.62)[y]
                if slot==SILK:
                    shade = (.45,.63,.78,.62,.78,.96,.85,.61)[x%8]
                if slot in (FLAME,HEART):
                    shade = .96 if 2<x<13 else .68
                col = mix((6,8,26),c,shade)
                if slot==RUNE:
                    d = abs(x-7.5)+abs(y-7.5)
                    if d in (3,7) or x in (2,13) and y in (2,13):
                        col = colors[POLISH]
                    if d<=2:
                        col = colors[FLAME]
                if slot==MAIL and (x in (2,13) and y in (2,13)):
                    col = colors[TRIM]
                if slot==POLISH and (x+y)%16==3:
                    col = mix(col,(255,242,193),.35)
                skin.putpixel((u,v),(*col,255))
                alpha = 230 if slot in (FLAME,HEART) else 177 if col==colors[FLAME] else 0
                glow.putpixel((u,v),(*col,alpha))


def adorn(name,bones,skin,glow):
    paint(name,skin,glow)

    def add(bone,slot,x,y,z,w,h,d,roll=0,pitch=0,yaw=0):
        face = {side: {'uv':[8+slot*24,232], 'uv_size':[16,16]}
                for side in ('north','south','east','west','up','down')}
        cube = dict(origin=[round(x-w/2,3),round(y-h/2,3),round(z-d/2,3)],
                    size=[w,h,d],pivot=[round(p,3) for p in (x,y,z)],
                    rotation=[pitch,yaw,roll],uv=face)
        bones[bone].setdefault('cubes',[]).append(cube)

    def sides():
        for s,side in ((-1,'left'),(1,'right')):
            yield s,side

    if name=='archivist':
        # Open folios on each shoulder, articulated coat tails, and a masked brow.
        add('head',SOOT,0,44.7,-5.94,9.4,5.5,.55)
        add('head',RUNE,0,48.8,-6.15,3.8,3.8,.9,45)
        add('head',POLISH,0,41,-6,2,2,.8,45)
        add('hem_front',RUNE,0,5,-5.85,7.5,7.5,1,45)
        add('hem_front',TRIM,0,1.35,-6,14,1.1,1.1)
        add('tome',TRIM,0,28.1,-13.15,1.45,5.9,.75)
        for s,side in sides():
            add('head',FLAME,s*2.25,44.9,-6.37,2.8,.95,.4,-s*13)
            add('head',HEART,s*1.7,45.1,-6.64,.8,1,.25)
            add('head',POLISH,s*3,46.45,-6.4,5.4,.68,.7,s*11)
            add('head',TRIM,s*5.5,43.6,-5.8,1.45,7.3,2,s*6)
            add('head',FLAME,s*6.2,40,-5.9,.7,2.8,.6)
            add('mantle',MAIL,s*8.5,37.4,0,7.3,5.4,8.6,s*7)
            add('mantle',TRIM,s*8.5,38.9,-.6,7.9,1.1,9,s*7)
            add('mantle',RUNE,s*9.2,36.5,-4.7,4,4,1,45)
            for i in range(3):
                add('mantle',POLISH,s*(8.2+i*1.4),39+i*.56,1,.9,4+i,6,-s*(24+i*11))
            add('stole_'+side,TRIM,s*4.7,19,-5.7,1,24,1)
            for i in range(3):
                add('stole_'+side,POLISH,s*3.2,8+5*i,-5.8,2.2,2.2,.75,45)
            add('hem_'+side,SILK,s*7.4,5.8,.7,3,10,8,-s*9)
            add('hem_'+side,POLISH,s*8,1.8,0,3.6,1.2,9,-s*9)
            add('sleeve_'+side,TRIM,s*8.5,21,0,5.6,1.35,7.8)
            add('tome_'+side,RUNE,s*3.55,28.4,-13.38,4.3,4.3,.66)
            add('tome_'+side,POLISH,s*3.55,30.75,-13.4,6,.58,.7)
            add('tome_'+side,FLAME,s*4.4,24.3,-12.6,.8,3.2,.6,s*8)

    if name=='cinder_warden':
        # Staggered grate, bolt heads and hot metal vents in the forearms.
        add('chest',SOOT,0,29,-6.6,11.6,12,1)
        add('chest',FLAME,0,29,-7.3,9.8,9,.8)
        add('chest',HEART,0,29,-7.86,5.1,6,.5)
        for i in (-4,-2,0,2,4):
            add('chest',MAIL,i,29,-8.4,.92,10,1.3)
        for y in (23.8,34.2):
            add('chest',TRIM,0,y,-8,12,1.7,2.1)
        add('head',SOOT,0,40.3,-7.5,8.6,4.5,.9)
        add('head',MAIL,0,38,-7.6,6,3,2)
        for x in (-2,0,2):
            add('head',FLAME,x,38,-8.7,.7,2.7,.6)
        add('pelvis',RUNE,0,20.7,-6.3,5.8,5.8,1.4,45)
        for s,side in sides():
            add('head',HEART,s*2.3,41,-8.1,3.2,1,.7,s*14)
            add('head',TRIM,s*3,42.4,-8.1,5,1.3,1.4,s*14)
            add('head',MAIL,s*5.1,44,0,3.1,6,5,-s*19)
            add('head',POLISH,s*6.3,47.7,0,1.6,3.6,2,-s*13)
            for i in range(3):
                # Progressively thinner overhanging shoulder plates.
                bone = 'pauldron_'+side
                x,y = s*(12.5+i*1.45),42-i*3
                add(bone,MAIL,x,y,0,10-i,2.9,13-i,-s*15)
                add(bone,TRIM,x,y+.7,0,10.4-i,.82,13.4-i,-s*15)
                add(bone,FLAME,x,y-.67,-6.62+i*.5,5-i,.56,.6,-s*15)
            add('pauldron_'+side,RUNE,s*13.2,43.4,-6,5.6,5.6,2.5,45)
            add('pauldron_'+side,FLAME,s*14.8,48.7,0,3,1,5,-s*16)
            for i in range(3):
                add('gauntlet_'+side,TRIM,s*(10.6+2.4*i),16,-4.7,1.7,7,1.9)
                add('gauntlet_'+side,FLAME,s*(10.6+2.4*i),15.4,-5.8,.7,3,.45)
            add('forearm_'+side,MAIL,s*12.5,23,0,9,4.8,9)
            add('forearm_'+side,TRIM,s*12.5,25,0,9.4,1,9.4)
            add('thigh_'+side,SILK,s*6.4,16,-4.6,5.5,8,1,-s*13)
            add('shin_'+side,RUNE,s*4.9,10,-5,5.6,5.6,2,45)
            add('shin_'+side,TRIM,s*4.9,4.4,0,6.7,1.6,9.4)
            add('foot_'+side,MAIL,s*4.9,1.5,-5,7,2,2)

    if name=='thalassor':
        # A pressure ridge down the snout, paired barbels and a lanternfish jaw.
        for i in range(4):
            add('head',TRIM,0,31-i*1.1,-30-i*4,7-i,1.9,5,-1,13)
            add('head',FLAME,0,32-i*1.1,-30-i*4,1.6,.8,5,0,13)
        for s,side in sides():
            add('head',MAIL,s*3.2,24,-48.7,5.1,5,2,s*7)
            add('head',SOOT,s*3,25.4,-49.9,2.6,1.4,.6,s*12)
            add('head',FLAME,s*3,24.2,-50.1,2.9,.8,.7,s*12)
            add('head',POLISH,s*5.6,21,-46.7,1.7,6,1.9,s*8,14)
            add('head',MAIL,s*7.4,28,-34,2.7,5.8,8,-s*13,9)
            add('head',FLAME,s*8,28,-37.6,2.4,2.4,4,s*14)
            add('head',HEART,s*8.35,28,-39.7,1.5,1.6,.5,s*14)
            add('head',TRIM,s*7.1,30,-37,4.6,1.2,9,s*22,12)
            for i in range(5):
                add('head',POLISH,s*5.9,20.2,-43+i*2.8,1,3-i*.25,1.4,-s*7,8)
            for i in range(4):
                add('jaw',POLISH,s*5.7,21.2,-44.4+i*3,1,2,1.25,s*7,8)
            for i in range(3):
                add('jaw',FLAME if i==2 else TRIM,s*(7.2+i*2.1),18-i*1.4,-43+i*5,1.1,1.1,6,0,15,s*22)
            for joint,y,z,x in [('chest',20,0,10.3),('tail_1',21,20,7.6),
                                ('tail_2',20,35,5.6),('tail_3',20,50,4.1),('tail_4',20,64,2.8)]:
                add(joint,MAIL,s*x,y,z,3,7,9,s*16,17)
                add(joint,FLAME,s*(x+1.5),y,z,.65,1.2,8,0,18)
                add(joint,TRIM,s*x,y+3.2,z+3,1.5,5,5,-s*22,38)
            for i in range(4):
                bone = ('wing_' if i<2 else 'wing_tip_') + side
                x = s*(24+9*i)
                add(bone,TRIM,x,24-i*1.6,-5,10,1.7,2,-s*10)
                add(bone,FLAME,x,24.5-i*1.6,-6,9,.7,1,-s*10)
                add(bone,MAIL,x,19-i*1.6,7,2,8,12,-s*13,38)
        for i in range(5):
            add('dorsal_sail',FLAME,0,37+i*1.5,-7+i*4,2.6,2,4.5,0,-17)
        for i in (-1,1):
            add('tail_fan',FLAME,0,20+i*8,80,2.6,2,18,0,-i*33)

    if name=='nyxara':
        # A moon veil, rays of the outer halo and two split, luminous sabres.
        add('head',SOOT,0,51.7,-5.1,8.3,7,1)
        add('head',SILK,0,48.9,-5.7,6.4,2.5,.6)
        add('head',POLISH,0,53.9,-5.8,2.6,2.6,.6,45)
        add('head',HEART,0,53.9,-6.2,1.3,1.3,.4,45)
        add('waist',RUNE,0,29,-3.6,5.4,5.4,1,45)
        add('skirt_front',SILK,0,18,-4.7,5.5,14,1.2)
        add('skirt_front',RUNE,0,13,-5.6,4.6,4.6,1,45)
        for s,side in sides():
            add('head',FLAME,s*2.15,51.8,-5.9,2.25,.86,.6,s*16)
            add('head',HEART,s*1.8,51.65,-6.3,.9,.94,.28)
            add('head',TRIM,s*2.75,53.1,-5.8,3.8,.85,.6,s*21)
            add('brow_wing_'+side,POLISH,s*5.7,54.2,-1,1.4,8,4,-s*32)
            add('brow_wing_'+side,FLAME,s*7.6,57.8,-1,1,3,2,-s*19)
            for i in range(4):
                a = radians(20+35*i)
                x,y = s*14*sin(a),53+14*cos(a)
                add('halo_outer',TRIM,x,y,4.5,1.8,7-i*.63,1,-s*(20+35*i))
                add('halo_outer',FLAME,x,y,3.75,.8,5-i*.55,.55,-s*(20+35*i))
            add('pauldron_'+side,MAIL,s*9,44,0,7,5,9,s*25)
            add('pauldron_'+side,RUNE,s*9.4,44,-4.9,4.6,4.6,1,45)
            add('chest',POLISH,s*4.2,40,-5.3,1,9,1,-s*42)
            add('chest',FLAME,s*3.7,37,-5.3,.6,7,.6,s*32)
            for i in range(3):
                add('cloak_tail_'+side,SILK,s*(6.7+2*i),31-i,6,3.2,20-i,1.8,s*(8+i*8),8)
                add('cloak_hem_'+side,TRIM,s*(7+i*3),16-i*3,7,1,15,1,s*(12+i*5),12)
                add('cloak_hem_'+side,FLAME,s*(8+i*3.3),9-i*2.6,5.7,1.8,1.8,1,45)
            add('knee_'+side,RUNE,s*3.5,12.3,-3.65,3.5,3.5,1,45)
            add('shin_'+side,POLISH,s*3.4,7,-3,1,7,.8)
            add('blade_'+side,TRIM,s*10,24,-4,2,6,5,-s*9,25)
            add('blade_'+side,FLAME,s*11.2,20,-7,1.6,10,2,-s*7,29)
            tip = 'blade_r_tip' if s>0 else 'blade_l_tip'
            add(tip,POLISH,s*12.4,13,-11,1.8,10,3,-s*9,35)
            add(tip,HEART,s*13,11,-13,1,8,.8,-s*5,36)

    if name=='kharvok':
        # Tempered jaw cage and an anvil head banded around a white-hot wedge.
        add('head',SOOT,0,54.6,-6.1,10,4,1)
        add('head',TRIM,0,56,-6.95,2,6,.9)
        add('pelvis',RUNE,0,22.1,-6.1,7.2,7.2,1,45)
        add('skirt_front',SILK,0,17,-5.6,7.5,11,1)
        add('skirt_front',POLISH,0,12,-6.4,7.4,1,1)
        add('maul_head',MAIL,-14.5,7,-2.5,11,10,14.6)
        for z in [-9,-6,1,4]:
            add('maul_head',TRIM,-14.5,7,z,11.5,10.5,1.1)
        for z in [-10,5]:
            add('maul_head',RUNE,-14.5,7,z,7,7,1.5,45)
            add('maul_head',FLAME,-14.5,7,z-1,4,4,1,45)
        for s,side in sides():
            add('head',HEART,s*2.8,54.4,-6.8,3.2,.96,.8,s*20)
            add('visor_brow',TRIM,s*3.7,56.1,-7.3,6,1.5,1.25,s*21)
            add('horn_'+side,POLISH,s*8.9,60,0,4.2,1.6,4.6,-s*26)
            add('horn_'+side,FLAME,s*10.3,64.5,0,2,4,2,-s*14)
            add('pauldron_'+side,RUNE,s*14.5,44,-6.1,8,8,1.5,45)
            for i in range(3):
                add('shoulder_cap_'+side,MAIL,s*(12+i*3),50-i,1,3,8-i,6,-s*(15+i*14))
                add('shoulder_cap_'+side,FLAME,s*(12+i*3),51-i,-2.3,1,4-i,.6,-s*(15+i*14))
            for i in range(3):
                add('forearm_'+side,MAIL,s*14,26+i*3,0,8-i*.5,2.5,8.5,s*4)
                add('forearm_'+side,TRIM,s*14,27+i*3,0,8.25-i*.5,.65,8.8,s*4)
            add('forearm_'+side,FLAME,s*14,29,-4.7,1.3,6,.75)
            add('tasset_'+side,RUNE,s*7.8,17,-5.7,5.5,7.5,1,s*13)
            add('knee_'+side,MAIL,s*5,12,-5.5,5.6,5.6,2,45)
            add('knee_'+side,FLAME,s*5,12,-6.6,2.6,2.6,.6,45)
            add('shin_'+side,TRIM,s*5,6,-3.9,7,1.6,1.8)
        for i in (-3,-1,1,3):
            add('jaw_grate',MAIL,i,50.2,-6.8,1.2,5.5,1.5)
            add('jaw_grate',FLAME,i,49.5,-7.65,.58,2.4,.4)

    if name=='vaelkhor':
        # The gilded feather mantle spans the shoulder joints and reacts to the
        # existing wing sweep. A separate lantern cage belongs to the bell hand.
        add('head',RUNE,0,54,-13,5,5,1.8,45)
        add('head',HEART,0,54,-14,1.5,2.4,.5,45)
        add('jaw',POLISH,0,45,-12.5,2.8,3.8,1.5,45)
        add('waist',RUNE,0,31,-7,5.5,5.5,1,45)
        for s,side in sides():
            add('head',TRIM,s*3.7,51.3,-11.9,6,1.5,2,s*23)
            add('head',FLAME,s*3.5,50,-12.2,4.6,1,2,s*23)
            add('head',POLISH,s*4.5,47,-9,1.5,5,4,-s*28)
            for i in range(4):
                add('chest',MAIL,s*(8+i*2.7),43+i*1.4,3,3,12-i,4,-s*(32+i*10),-8)
                add('chest',TRIM,s*(8+i*2.7),43+i*1.4,.7,1.2,12-i,1,-s*(32+i*10),-8)
                add('chest',FLAME,s*(10.4+i*2.6),47+i*.7,.4,1.25,3,.7,-s*(32+i*10),-8)
            add('skirt_front',SILK,s*4,20,-5.6,4.2,13,1.25,s*11)
            add('skirt_front',POLISH,s*5.9,19.7,-6.6,.9,13,1,s*11)
            add('skirt_front',FLAME,s*4.8,16,-6.5,2,2,1,45)
            add('crus_'+side,RUNE,s*4.5,13,-6,4.4,4.4,1,45)
            add('foot_'+side,TRIM,s*4.8,2,-6.6,5,1.6,2)
            add('lantern_cage',TRIM,-16.5+s*3.4,19,-4,1,10,5,s*7)
            add('lantern_cage',FLAME,-16.5+s*3.9,13.3,-4,1.3,3.6,1.3,s*7)
        add('halberd',POLISH,17.7,58.2,-4,2.6,10,2.8,5)
        add('halberd',FLAME,17.7,62,-4,1.6,8,1.7,5)
        add('halberd',RUNE,17.6,53.5,-4,6,6,3.5,45)
        add('halberd',TRIM,21.4,53.5,-4,3.4,10,2.6,-17)
        add('halberd',HEART,23.2,53.2,-4,1.3,10,1.2,-17)

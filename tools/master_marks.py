"""Tiny school embroideries. Stitch paths use a 19 by 25 grid.
The same crest shrinks to a shoulder and expands into a long train."""
from math import cos, sin, radians

# Silk, highlight, deep shadow, contrast, edge, hair, iris, inlay, complexion.
HOUSE={
    'ember':     ('garnet','scarlet','char','coal','gold','raven','honey','sun',0),
    'gale':      ('teal','willow','depth','mint','silver','raven','brass','foam',6),
    'stone':     ('basalt','tawny','char','lava','gold','raven','honey','sun',2),
    'rime':      ('frost','white','midnight','cerulean','silver','snow','glacier','floe',4),
    'thunder':   ('iris','orchid','midnight','amethyst','gold','raven','gold','sun',5),
    'verdant':   ('fir','leaf','pine','willow','gold','pine','honey','seed',6),
    'hollow':    ('plum','orchid','black','mauve','gold','black','sun','sun',5),
    'starlit':   ('midnight','royal','sable','ivory','gold','midnight','royal','sun',1),
    'hourglass': ('walnut','tawny','char','indigo','gold','snow','coal','sun',0),
    'crimson':   ('wine','garnet','sable','scarlet','brass','raven','scarlet','ruby',3),
    'tide':      ('cobalt','lagoon','midnight','mint','ivory','mint','teal','foam',6),
    'iron':      ('steel','silver','char','walnut','silver','coal','ivory','chalk',2),
    'dune':      ('walnut','tawny','char','scarlet','gold','raven','honey','sun',2),
    'echo':      ('orchid','mauve','plum','ivory','gold','berry','glacier','floe',3),
    'dawn':      ('ivory','white','tawny','lava','gold','snow','coal','sun',5),
    'venom':     ('iris','royal','sable','lime','gold','midnight','seed','seed',0)
}

TONES={
    'black':'030408 07060d 0c0b11 161220 281f32',
    'char':'120d19 201b24 342834 463640 685352',
    'raven':'100b14 1a121e 2d1e28 49303a 734649',
    'garnet':'351120 631628 90222d b23137 f35238',
    'wine':'1b0b1d 350f23 581528 822436 b63e40',
    'scarlet':'5f1426 972033 ce272f f14635 ff8552',
    'ivory':'8f6f64 d3b091 f3dcc0 fff0d6 fffcf9',
    'snow':'6a5e7b 9e94ac ddd9e6 f7f4fc ffffff',
    'willow':'525338 808659 aeb77d d0dba2 edf2c4',
    'lagoon':'0b2844 1b5760 328087 52a6a0 8bdaca',
    'teal':'102331 193943 2b5a5d 387772 68ac9a',
    'mint':'365054 66867e 9cc7ad cbe4c1 f4ffe7',
    'depth':'091628 132735 193842 264851 52686b',
    'basalt':'221722 342630 48363a 634c48 916b5a',
    'steel':'201a2a 443948 73666e 9e9093 c1afad',
    'silver':'3d3246 645870 a49aa8 d5cccd fff6ef',
    'tawny':'4d251b 894525 b7702b ee9d3e ffd076',
    'lava':'5c211d 92361e c8541d f1812d ffc451',
    'walnut':'301822 492429 67391e 935531 da8739',
    'gold':'63251f a75123 dd842d ffc455 fff1ad',
    'honey':'5b251e 9e502d d58830 ffbc4d fff5d1',
    'frost':'534f76 8f99c0 c5d5ed e2f3ff fcffff',
    'cerulean':'14265a 294f93 466ba8 759dd7 a8dcf4',
    'cobalt':'161b3f 1f3162 365589 4d79b8 88b1ed',
    'glacier':'135277 2882c8 54baf1 a4faff ffffff',
    'orchid':'301535 552053 823380 b44fa6 e981cb',
    'mauve':'472854 7e4a8e a16ca6 d599d7 ffc5f8',
    'amethyst':'23113b 442367 643390 9046ba d477e9',
    'plum':'170e25 291731 40234c 663467 894c8e',
    'iris':'150e2d 221748 3c276d 523da1 886ddb',
    'sable':'0b0719 181125 291b38 39264a 65476d',
    'midnight':'0b0b20 151332 201f49 2f2e65 4d508d',
    'royal':'121744 24256e 3736a0 474fb9 747cec',
    'pine':'0e1514 19251e 283323 424932 657143',
    'fir':'0c1816 172e20 25492b 396033 619044',
    'leaf':'2d380e 4c5d13 788726 a1bb36 dbdf65',
    'lime':'505510 8c9811 b8d31e dfee5f ffff93',
    'sun':'dd5315 f69619 ffbd32 ffe35a fffdc4',
    'foam':'28978b 45cfb7 77ffe1 c3fff4 f5fffe',
    'floe':'2384da 4ac7f7 88eeff baffff fcffff',
    'ruby':'bd1627 eb252f ff4c3b ff8773 ffc08a',
    'chalk':'cca798 e0cab7 f4e6ce fff2da fffef9',
    'seed':'68b323 a9e51d deff1c eeff5f ffffaf'
}


def embroider(r,school):
    _,_,_,_,edge,_,_,lamp,_=HOUSE[school]
    # Stitches and dark outlines use different registers in the atlas.
    thread=edge if school!='echo' else 'floe'
    grid={}
    def stitch(x,y,level=3,m=thread,radius=0):
        for a in range(-radius,radius+1):
            for b in range(-radius,radius+1):
                if a*a+b*b<=radius*radius:grid[round(x+a),round(y+b)]=m,level
    def run(*knots,m=thread,level=3,width=0):
        for (x,y),(u,v) in zip(knots,knots[1:]):
            n=1+round(max(abs(x-u),abs(y-v))*2)
            for i in range(n+1):
                stitch(x+(u-x)*i/n,y+(v-y)*i/n,level,m,width)
    def ring(x,y,rad,m=thread):
        run(*[(x+rad*cos(radians(i)),y+rad*sin(radians(i))) for i in range(0,361,10)],m=m)
    if school=='ember':
        run((4,18),(2,14),(5,9),(5,12),(8,9),(10,4),(9,1),(14,7),(14,12),(16,10),(16,15),(10,20),
            (7,18),(7,15),(10,12),(10,15),width=1,level=2)
        run((5,18),(4,15),(10,8),(11,5),(13,10),(12,14),(9,17),level=4)
    elif school in ('gale','verdant'):
        run((2,22),(10,15),(12,12),(14,8),(15,2))
        for x,y,d in [(6,19,-1),(9,16,1),(11,13,-1),(13,10,1),(14,7,-1)]:
            run((x,y),(x+4*d,y-2),(x+4*d,y-5),(x+d,y-3),(x,y))
            if school=='verdant':stitch(x+d*2,y-2,3,'leaf',1)
        if school=='gale':run((1,19),(9,11),(10,6),(8,3))
    elif school=='stone':
        for y in (7,13,18):
            run((0,y+3),(4,y+1),(9,y-4),(13,y),(18,y+1),width=1,level=2)
            run((0,y+2),(4,y),(9,y-5),(14,y-1),(18,y),level=4)
    elif school in ('rime','dawn'):
        for a in range(0,360,45):
            def point(t,u=0):
                x,y=cos(radians(a)),sin(radians(a))
                return 9+t*x-u*y,11+t*y+u*x
            run(point(0),point(8 if a%90 else 10),level=4)
            if school=='rime':
                run(point(6,-2),point(4),point(6,2),level=4)
        if school=='dawn':
            ring(9,11,5)
            stitch(9,11,3,'sun',3)
        else:stitch(9,11,4,'white',1)
    elif school=='thunder':
        run((12,2),(4,13),(11,11),(6,22),(15,9),(9,11),(12,2),width=1)
        run((12,2),(4,13),(12,10),(6,22),level=4)
    elif school=='hollow':
        for x in range(0,8,2):run((x,23),(x,11),(9,2+x),(18-x,11),(18-x,23),m='orchid',level=2)
        stitch(9,12,3,'mauve',1)
    elif school=='starlit':
        for x,y in [(3,20),(7,13),(15,10),(13,4),(4,9),(7,13),(15,20)]:
            if grid:run(last,(x,y),level=1)
            stitch(x,y,4)
            last=x,y
        for x,y in [(3,20),(15,10),(4,9),(13,4)]:
            run((x-2,y),(x+2,y),level=4)
            run((x,y-2),(x,y+2),level=4)
        stitch(7,13,3,'sun',1)
    elif school=='hourglass':
        for y in (3,21):run((4,y),(14,y),width=1,level=1,m='walnut')
        run((5,4),(5,7),(13,17),(13,20),(5,20),(5,17),(13,7),(13,4),(5,4),m='walnut',level=2)
        run((7,8),(11,8),(9,10),(7,8),m='tawny')
        run((6,19),(9,17),(12,19),m='tawny')
    elif school=='crimson':
        run((0,16),(5,16),(8,12),(10,7),(14,6),(16,8),(16,11),(13,12),(12,9),width=1)
        run((5,16),(5,20),(9,21),(11,18),(8,17))
    elif school=='tide':
        run((0,21),(5,19),(10,13),(13,9),(12,6),(9,5),(6,7),(5,10),(5,6),(7,3),(12,2),(16,5),
            (17,10),(13,16),(9,19),(18,15),width=1,m='white')
        run((0,17),(5,15),(10,9),(9,8),(8,10),m='mint',level=3,width=1)
        for x,y in ((3,2),(1,7),(2,11),(17,1),(4,13)):stitch(x,y,4,'white')
    elif school=='iron':
        for x in range(-12,23,6):
            run((x,0),(x+22,24),level=1)
            run((x+22,0),(x,24),level=2)
    elif school=='dune':
        run((0,18),(10,18),(10,13),(5,13),(5,15),(8,15),width=1)
        run((11,17),(15,17),(15,11),(9,11),(9,7),(13,7),(13,9))
    elif school=='echo':
        run((0,14),(4,14),(5,10),(8,18),(11,6),(13,14),(16,12),(18,12))
    elif school=='venom':
        for y in (1,7,13):
            run((0,y),(9,y+7),(18,y),m='royal',level=4,width=1)
            run((0,y+2),(9,y+9),(18,y+2),m='midnight',level=1)
    assert grid
    def motif(x,y):
        if (x,y) in grid:return grid[x,y]
        if (x-1,y-1) in grid:return HOUSE[school][2],1
    def lace(x,y):
        if (x+y)%6==0:return thread,4
        if (x+y*2)%6==1:return thread,1
        if y in (0,4):return thread,2
    def quilt(x,y):
        if not (x+y)%6 or not (x-y)%6:return HOUSE[school][2],2
        if (x+y)%6==1:return HOUSE[school][0],3
    r.texture('sigil',19,25,motif)
    r.texture('braid',27,5,lace)
    r.texture('quilt',22,20,quilt)

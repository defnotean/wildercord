"""Pixel-painted metal along each master's actual blade.

Four texels per model unit. Every facet samples its own material column
but keeps height continuous across the mouths of scallops and teeth.
Small casts in inventory and in the player's hand use the same swatches.
"""
from math import sin,cos
from PIL import Image
from regalia_art import rgb

# Dark body, flat, secondary bevel, cutting edge, chased recess, mount,
# polished lip, winding, light channel, white core and cabochon.
# Lines follow the sixteen individual greatblade studies.
FINISH = {
    'ember':     '201924 512c32 965049 d7c8c5 442120 a76130 ffbe63 b72736 f3560f ffc041 ff791b',
    'gale':      '243e4a 3c7570 bbc8c8 f6f7f1 353348 858795 eff4ff 377766 149066 b0ffb6 39fc97',
    'stone':     '3f3034 705253 b4978b f6dbb5 542722 b7602e ffd576 955e4a ff590a ffd441 ff9f19',
    'rime':      '12274a 20497d 91bbdf effbff 333555 7188b0 d5f4ff 264786 0b85fa b3efff 4db2fa',
    'thunder':   '5f2409 d77308 ffc743 fff5d3 57251d b76a28 ffd277 202349 ffb10a fffff2 ffb214',
    'verdant':   '0d2722 195338 70963d b8d35a 422127 b97934 ffea89 316142 d9a445 ffea81 ff466c',
    'hollow':    '190f22 3f2346 8d648e d3b1d2 2b1735 84628c f0c7ff 772a94 e362ff ffcaff d450ff',
    'starlit':   '0e133e 15235a 5b62ac f6ce80 572928 bd7126 ffe7a0 244699 775dce fffbb9 ffaa28',
    'hourglass': '452425 855559 ceaa7d ffeacc 4a2722 b7631b ffd46b 6a3433 c1590a ffdf50 ff8b0a',
    'crimson':   '290e1b 541421 983342 e4afa1 280e23 974150 ffba8b 92182b 970d1a ff7048 fb1922',
    'tide':      '051236 004491 adc8e0 fffff5 442936 b97731 ffd393 235297 2571c3 63e8ff 1a88ee',
    'iron':      '221820 493c41 958383 e0d4cd 281d2d 886f73 e6d3c0 42323d 623e4a e3c2b9 cfae9a',
    'dune':      '7a341d c9772d f4a948 fff3c6 591020 c77b3b ffda81 cf2437 ff810a ffd34b ff9525',
    'echo':      '0a1d23 174449 89a9ab c8e2e1 353143 728592 c1eaf5 203441 028779 77fff1 10ddbd',
    'dawn':      '874720 d8883d eebc6a fff1cd 572519 b1641a fbd483 b14321 f78e18 fff5c1 ff7117',
    'venom':     '261327 512649 995880 f8ceee 401d29 da8a20 ffea82 652457 778907 c6fc12 b9ff12'
}
# Positions and tilt of the major reflected planes along the blade.
POLISH = {
    'ember':     ((7,14,22,30,38,43),-.79),
    'gale':      ((6,15,28,30,39),1.54),
    'stone':     ((8,15,21,28,36,43),-.55),
    'rime':      ((6,11,19,25,32,37,43),.84),
    'thunder':   ((7,12,24,26,36,42),-2.41),
    'verdant':   ((6,10,19,29,39),2.13),
    'hollow':    ((8,16,23,30,38),-1.41),
    'starlit':   ((7,10,26,41),.81),
    'hourglass': ((5,12,17,34,41),-.63),
    'crimson':   ((8,17,24,32,39),.93),
    'tide':      ((6,12,21,28,36,42),1.61),
    'iron':      ((7,11,19,27,35,42),-.61),
    'dune':      ((6,13,17,25,34,42),2.31),
    'echo':      ((7,11,24,33,42),-.77),
    'dawn':      ((6,10,14,29,39,43),-.36),
    'venom':     ((6,14,22,30,39),1.12)
}


def fleck(name,mat,u,y):
    """Selective inlay. Width is signed across one plane, from -1 to 1."""
    t=y/4
    if mat==7:
        if name in ('thunder','starlit','verdant','stone','ember','dune','venom','hollow'):
            # Broad webbing under the exposed spiral, narrower for
            # the rapier and sabre so the two turnovers stay distinct.
            pitch={'starlit':8,'thunder':10,'verdant':8,'hollow':7}.get(name,6)
            band=(y-int(u*3.9))%pitch
            if band<1:return .55
            if band<2:return 1.44
            return .94+.063*cos(y*.69+u)
        # Diamond binding around the leather core, underneath the wire.
        a=(y+u*2.5)%6
        b=(y-u*2.5)%6
        if min(a,b)<.8:return .64
        if min(a,b)<1.6:return 1.31
        return .94
    if t<5.75:return 1.
    if name=='ember':
        if mat in (8,9):
            tongue=sin(t*1.6+u*2.28)+.5*cos(t*.74-u*5)
            return 1.3 if tongue>.68 else .7 if tongue<-.54 else .98
        if mat==3:return .54 if (t-7.7+u*.44)%7.76<2.45 else .9
    elif name=='gale' and mat in (1,2,8):
        curl=(u-.76*sin(.92*t))**2+(t%5.4-2.7)**2*.176
        if .56<curl<.84:return 1.31
        if .34<curl<.51:return .72
    elif name=='stone' and mat in (0,1,2):
        if (y+int(abs(u)*7))%23<2:return .68
        if (y-int(u*3))%11==0:return 1.15
    elif name=='rime' and mat in (1,2):
        if abs(u)<.14 or abs((t%3)-1.4)<.46*abs(u):return 1.24
    elif name=='thunder' and mat in (1,8,9):
        if abs(u-((t*1.5)%2-1))<.24:return 1.25
    elif name=='verdant' and mat in (1,2):
        vein=(y-int(9*abs(u)))%17
        if vein<2:return 1.34
        if vein==2:return .69
        return .81 if u<0 else 1.
    elif name=='hollow' and mat in (1,8,9):
        return (1.29 if abs(u)<.44 else 1.08) if mat==9 else (1.19 if abs(u)<.44 else .81)
    elif name=='starlit' and mat in (0,1):
        return 1.46 if (y*3+int(u*19))%31<2 else .67+.34*(1+sin(t*.66+u))
    elif name=='hourglass' and mat in (1,2):
        return .67 if (int(abs(u)*9)+y)%31<2 else 1.
    elif name=='crimson' and mat in (1,2,8):
        if abs(u-.62*cos(t*.81))<.27:return 1.34
        return .81 if u<-.5 else .98
    elif name=='tide' and mat in (1,2):
        if .08<(t+cos(u*2.4))%3<.59:return 1.32
    elif name=='iron' and mat in (0,1):
        return 1.53 if abs(u)>.85 else .68 if abs(u)>.69 else .9
    elif name=='dune' and mat in (1,2):
        a=(y-int((1-u*u)*10))%19
        if a<4:return .66 if a<2 else 1.32
    elif name=='echo' and mat in (1,2,8):
        if (y+int(abs(u)*3))%36<2:return 1.49
    elif name=='dawn' and mat in (2,6):
        return 1.04 if abs(u)<.77 else .71
    elif name=='venom' and mat in (1,8):
        if (y+int(4*abs(u)))%8<2:return 1.31
        if (y+int(4*abs(u)))%8==2:return .66
    return 1.

def paint(name,mat,code):
    """A single width between two ridgelines over the blade's whole length."""
    base=rgb(code)
    peaks,tilt=POLISH[name]
    tile=Image.new('RGBA',(32,256))
    pixels=tile.load()
    for v in range(256):
        # Height is in quarter-pixels. Leave a margin past the tip and pommel.
        y=192-v
        t=y*.25
        for x in range(32):
            u=(x-15.5)/14.5
            grain=(((x//3*7+y//2*23+mat*11)^(x*y//47))%11-5)*.008
            bevel=mat in (2,3,5,6)
            if -8.45<t<4 and mat in (4,5,6,7):
                # Fine winding wire, with shadow in the hollow of the braid.
                shade=(.77,.991,1.336,1.146,.846)[min(4,max(0,int((u+1)*2.5)))]
            elif t<7.3:
                # Keep a small asymmetric glint on the light side of the stone.
                shiny=(y-3*u)%11
                shade=(1.12 if u<-.27 else .96 if u<.28 else .75)
                if shiny<2:shade+=.21
                if abs(u)>.82:shade+=.25 if u<0 else -.13
            elif mat in (8,9,10):
                shade=.97 if abs(u)>.65 else 1.14
                if mat==9:shade+=.12 if abs(u)<.32 else -.03
            else:
                # A facing plane and an opposed plane should still read as
                # different even in inventory lighting. Hard specular notches
                # catch on the teeth. Dark flats stay quiet between glints.
                shade=(.88 if bevel else .91)+(.17 if u<-.35 else 0)
                if u<-.85:shade+=.27
                if u>.62:shade-=.084
                if u>.86:shade+=.25 if bevel else .13
                d=min(abs(t-u*tilt-p) for p in peaks)
                if d<.29:shade+=.43
                elif d<.92:shade+=.23
                elif d<1.48:shade+=.085
                elif d>2.5:shade-=.117
                if mat==3:
                    # Leave a thin cutting line against the darker bevel.
                    if abs(u)>.81:shade=max(shade,1.03)
                    elif abs(u)>.67:shade-=.11
            if mat in (5,6,10) and t<7.3:
                shade+=.07
            shade=round((shade*fleck(name,mat,u,y)+grain)*19)/19
            white=0
            if shade>1.17 and mat not in (0,1,4,7):
                white=min(.49,(shade-1.17)*.94)
            pixels[x,v]=(*[min(255,round(c*shade+(255-c)*white)) for c in base],255)
    return tile



# One sprite per school in the item atlas. It has the same 256 rows
# as the actor. Six mips of a checkerboard cross-section would merge
# neighbouring gold and enamel, so keep a generous inset on each side.
WIDTH=22


def coat(elements, length, palm, units):
    """Carry each block of a casting back to the height it occupied on
    the original mesh. Retain the light channel on both broadsides.
    Up and down are the two cross-sections at the ends of this block."""
    origin=8-length/2+palm
    for block in elements:
        section=int(block['faces']['south']['texture'][1:])
        u0=(section*WIDTH+3)/16
        u1=(section*WIDTH+WIDTH-3)/16
        def row(y):
            return round((192.5-4*(y-origin)*units)/16,4)
        top=row(block['to'][1])
        foot=row(block['from'][1])
        assert 0<top<foot<16 and 0<=section<11
        for face,info in block['faces'].items():
            low=top if face!='down' else max(top,foot-.125)
            high=foot if face!='up' else min(foot,top+.125)
            info.update(texture='#metal',uv=[u0,low,u1,high])
        if section in (8,9,10):
            block['light_emission']=12 if section==9 else 9


def write(g,order):
    assert set(order)==set(POLISH)==set(FINISH) and len(order)==16
    atlas=Image.new('RGBA',(512,4096))
    for row,name in enumerate(order):
        colors=FINISH[name].split()
        assert len(colors)==11
        item=Image.new('RGBA',(256,256))
        for mat,color in enumerate(colors):
            strip=paint(name,mat,color)
            atlas.paste(strip,(mat*32,row*256))
            item.paste(strip.resize((WIDTH,256),Image.Resampling.BOX),(mat*WIDTH,0))
        g.save(item,g.ASSETS/f'textures/block/forge_{name}_fold.png')
    g.save(atlas,g.ASSETS/'textures/entity/master_rig/honed.png')

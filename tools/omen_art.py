"""Hand plotted, tintable pixels for environmental warnings.

The wide stamps lie on the actual surface. Small sprites lift off it during
a windup. There is no border texture. A chip of solid ground is a native 3D
block fragment with the particle material of the block underneath instead.
"""
from math import cos, pi, sin
from random import Random
from PIL import Image, ImageDraw


def make(name):
    im = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(im)

    def tone(lum, alpha=255):
        return lum, lum, lum, alpha

    def poly(points, lum, alpha=255):
        d.polygon(points, tone(lum, alpha))

    def stroke(points, lum=255, w=1, alpha=255):
        d.line(points, tone(lum, alpha), w)

    def box(rect, lum=255, alpha=255):
        d.rectangle(rect, tone(lum, alpha))

    def spot(x, y, size=2, lum=255, alpha=255):
        box((x, y, x+size-1, y+size-1), lum, alpha)

    def radial(n, radius, phase=0):
        return [(round(15.5+cos(a)*radius(i)), round(15.5+sin(a)*radius(i)))
                for i in range(n) for a in [i*2*pi/n+phase]]

    if name == "scorch":
        rng = Random(62)
        for r in range(14, 1, -2):
            poly(radial(25, lambda i: r+rng.uniform(-1.7, 1.7), r*.25), 255, 260-15*r)
        for i in range(58):
            x, y = radial(1, lambda i: rng.uniform(10, 15), i*2.4)[0]
            spot(x, y, 1+i%2, 255, 51+7*(i%17))
    elif name in ("crack", "slag", "rift"):
        routes = {
            "crack": [[(0,17),(5,17),(8,14),(14,14),(18,18),(22,15),(27,15),(31,11)],
                      [(7,15),(7,21),(12,26),(12,29)],[(13,14),(11,10),(12,6),(8,3)],
                      [(17,17),(17,21),(22,25),(24,25)],[(23,15),(23,10),(27,6)]],
            "slag": [[(1,10),(4,13),(10,13),(15,18),(24,18),(29,23)],
                     [(5,26),(5,22),(10,18),(10,13),(13,8),(20,6)],
                     [(19,18),(17,22),(13,24),(14,29)],[(21,18),(25,12),(24,6),(27,4)]],
            "rift": [[(2,14),(9,14),(14,9),(18,9),(23,15),(26,15),(30,12)],
                     [(7,14),(13,21),(20,21),(23,15)],[(10,9),(13,6),(17,6)],
                     [(15,25),(22,25),(26,21)],[(17,11),(15,15),(17,19)]],
        }[name]
        for w, v, a in [(6, 255, 33), (3, 255, 102), (1, 255, 255)]:
            for points in routes:
                stroke(points, v, w, a)
        for x,y in routes[0][1:-1]:
            spot(x-1, y-1)
        if name == "slag":
            poly([(11,14),(14,11),(19,10),(21,13),(19,16),(15,16)], 255, 196)
            spot(15,12,3)
    elif name in ("rosette", "window"):
        if name == "rosette":
            for i in range(8):
                points = []
                for theta, r in [(0,4),(-.36,8),(-.16,12),(0,15),(.16,12),(.36,8)]:
                    a = i*pi/4 + theta
                    points.append((round(15.5+cos(a)*r),round(15.5+sin(a)*r)))
                poly(points, 172, 170)
                stroke(points+[points[0]], 249)
            poly(radial(8, lambda i: 5 if i%2 else 3), 238)
            spot(14,14,4,105)
        else:
            wall = [(8,29),(8,12),(10,9),(10,7),(15,2),(16,2),(21,7),(21,9),(23,12),(23,29)]
            poly(wall, 82, 162)
            stroke(wall+[wall[0]], 236, 2)
            stroke([(11,27),(11,13),(15,9),(16,9),(20,13),(20,27)], 165, 2)
            box((15,13,16,29), 244)
            box((8,17,23,18), 223)
            spot(14,6,4)
            for x in (5,25):
                box((x,14,x+1,29),152)
                box((x,7,x+1,10))
            box((5,28,26,30),231)
    elif name == "web":
        for j in range(7):
            a = j*2*pi/7
            point = lambda r,t: (round(15+cos(a+t)*r),round(15+sin(a+t)*r))
            stroke([point(0,0),point(15,0)], 210,1,192)
            for r in (6,10,15):
                stroke([point(r,0),point(r-3,pi/7),point(r,2*pi/7)], 212,1,155)
        for x,y in [(16,16),(20,23),(4,21),(25,4),(6,7)]:
            spot(x,y)
    elif name in ("current","pool"):
        for k in range(3):
            for r in (9,15):
                points = []
                for i in range(23):
                    t = i/22
                    angle = k*2*pi/3+t*1.86
                    radius = r*(1-.34*t) if name=="current" else r-1.4*sin(angle*3)
                    points.append((round(15.5+cos(angle)*radius),round(15.5+sin(angle)*radius)))
                stroke(points, 243, 2, 128)
                stroke(points[2:9])
                spot(*points[10], 2, 196)
        if name=="pool":
            poly(radial(12, lambda i: 6-i%3), 255, 91)
    elif name == "current_tail":
        for row, points in enumerate([
            [(0,13),(5,12),(16,12),(22,14),(25,14),(28,11)],
            [(2,16),(7,16),(12,14),(20,15),(23,17),(29,17),(31,14)],
            [(5,20),(15,18),(21,20),(27,19)],
        ]):
            stroke(points, 169, 3, 93)
            stroke(points[1:], 231 if row==1 else 165, 1, 219)
            spot(*points[-1], 2, 255)
        spot(27,8,2,212)
        spot(18,10,1,188)
    elif name == "flame":
        poly([(14,1),(17,6),(17,10),(22,15),(23,10),(27,16),(27,22),(21,29),(12,30),
              (6,26),(5,17),(9,19),(8,11),(11,8),(12,12),(15,9)], 93, 181)
        poly([(14,7),(17,14),(21,18),(24,16),(23,24),(18,28),(12,27),(8,23),(9,18),
              (13,20),(12,14),(15,16)], 189)
        poly([(16,14),(20,21),(19,25),(15,28),(12,23),(15,21)], 255)
        spot(5,9,2,185)
        spot(20,4,3)
    elif name == "moth":
        for side in [-1,1]:
            def wing(points):
                return [(int(15.5+side*x),y) for x,y in points]
            poly(wing([(1,15),(7,8),(14,4),(13,13),(9,17),(11,21),(6,28),(5,23),(1,21)]), 95)
            poly(wing([(2,15),(9,9),(13,6),(10,14),(6,17)]), 229)
            poly(wing([(2,19),(8,17),(9,20),(6,24)]), 178)
            stroke(wing([(1,15),(3,8),(6,5)]), 246)
            x,y = wing([(8,13)])[0]
            spot(x-1, y-1, 3, 69)
            spot(x,y,1)
        box((14,13,16,21),254)
    elif name in ("crescent","fang","spike","fin"):
        if name=="crescent":
            poly([(14,1),(9,6),(8,13),(10,18),(17,22),(23,21),(30,17),
                  (24,26),(20,28),(11,28),(5,23),(2,17),(2,11),(6,5)],168)
            stroke([(13,2),(8,7),(7,14),(11,20),(18,23),(25,21),(29,18)],255,2)
            spot(18,9,3)
            stroke([(19,6),(19,14)])
            stroke([(15,10),(23,10)])
        elif name=="fang":
            poly([(5,4),(14,2),(24,7),(22,16),(16,24),(6,30),(11,20),(11,12)],147)
            poly([(15,5),(22,8),(20,16),(8,28),(15,17)],255)
        elif name=="fin":
            poly([(1,26),(8,21),(13,14),(24,3),(30,2),(26,8),(23,19),(24,26)],159)
            stroke([(1,26),(8,21),(14,13),(24,3),(30,2)],251,2)
            for i in range(3):
                stroke([(10+4*i,25),(19+2*i,14)],209)
        else:
            poly([(15,1),(22,18),(19,24),(23,29),(9,29),(8,20)],91)
            poly([(15,1),(17,21),(10,27),(10,17)],255)
            poly([(15,6),(21,19),(17,22)],157)
            stroke([(4,30),(7,22),(8,30)],231,2)
    elif name=="spark":
        poly(radial(16, lambda i: 15 if i%4==0 else 5 if i%2==0 else 3), 255, 159)
        box((15,3,16,28))
        box((8,15,23,16))
        spot(13,13,6)
        spot(2,23,3)
        spot(26,4,2)
    elif name=="bubble":
        d.ellipse((3,3,28,28),tone(200,21),tone(234,164),2)
        stroke([(6,14),(8,10),(12,7),(16,6)],255,3)
        stroke([(21,24),(25,21),(26,18)],198,2)
        spot(10,13,2,235)
    elif name=="foam":
        for x,y,r in [(6,18,4),(13,15,5),(17,18,5),(22,14,6),(26,8,3)]:
            d.ellipse((x-r,y-r,x+r,y+r),tone(210,165))
            stroke([(x-r,y),(x-2,y-r+1),(x+1,y-r)],254,2)
        for x,y,s in [(3,10,2),(11,5,3),(19,2,2),(19,27,2),(5,24,3)]:
            spot(x,y,s)
    elif name=="leaf":
        poly([(28,3),(28,12),(24,20),(19,25),(9,26),(5,19),(8,12),(16,8)],147)
        poly([(27,4),(20,15),(8,24),(7,17),(12,10)],222)
        stroke([(2,30),(23,9)],255,2)
        stroke([(13,19),(22,18)],211)
        stroke([(15,16),(15,10)],135)
    elif name=="thorn":
        poly([(4,31),(10,21),(8,10),(14,4),(23,2),(14,10),(15,19),(12,28)],130)
        stroke([(8,30),(13,19),(12,12),(14,7),(21,3)],255,2)
        poly([(12,17),(24,11),(18,20),(11,22)],197)
        poly([(9,29),(5,22),(2,22),(5,29)],200)
    elif name=="feather":
        poly([(6,26),(7,16),(12,8),(25,2),(30,2),(27,14),(22,17),(16,17),(23,19),
              (16,24),(11,23),(12,26)],200)
        stroke([(4,29),(23,9)],109,3)
        stroke([(2,30),(26,6)],255)
        stroke([(14,14),(13,11)],118)
    elif name=="page":
        poly([(4,3),(22,3),(26,8),(26,28),(5,28),(6,20),(4,13)],245)
        poly([(22,3),(26,9),(21,9)],134)
        for y,x in [(8,18),(11,22),(13,17),(18,21),(20,22),(23,14)]:
            stroke([(9,y),(x,y)],73)
        box((7,27,24,29),145)
    elif name=="chain":
        for h in [1,15]:
            d.rounded_rectangle((8,h,22,h+15),4,outline=tone(174),width=4)
            stroke([(10,h+8),(10,h+3),(15,h+2)],255,2)
        box((14,11,16,20),245)
    elif name=="shard":
        poly([(3,17),(12,6),(24,3),(30,14),(28,22),(16,30),(6,25)],128)
        poly([(3,17),(12,6),(24,3),(20,14),(8,20)],241)
        poly([(20,14),(24,3),(29,14),(27,21)],182)
        stroke([(5,17),(12,16),(18,11)],255,2)
    elif name == "breaker":
        # A foaming crest seen edge-on. The lower strip bites into the
        # tinted body of the water; the trailing tip turns back on itself.
        poly([(0,27),(4,24),(7,22),(9,17),(13,12),(17,9),(23,9),
              (26,11),(28,13),(29,17),(26,16),(24,14),(20,16),
              (19,20),(22,25),(31,27),(31,31),(0,31)],156,222)
        poly([(0,29),(6,27),(10,22),(15,18),(14,23),(11,28),
              (18,24),(24,27),(31,28),(31,31),(0,31)],94,192)
        poly([(5,23),(8,17),(10,17),(10,13),(16,8),(21,8),(21,6),(25,8),
              (25,11),(28,11),(29,16),(26,14),(23,12),(18,13),(12,17)],250)
        stroke([(14,19),(16,16),(19,15)],221,2)
        stroke([(15,26),(18,24),(22,26),(24,26),(25,27),(30,27)],241)
        for x,y,s in [(9,10,2),(15,5,2),(23,2,2),(29,7,1),(2,19,2),(5,15,1)]:
            spot(x,y,s)
    elif name == "shallows":
        # Choppy highlights. Deliberately leave most of the interior open.
        poly([(1,14),(8,6),(13,7),(19,4),(25,10),(31,14),(28,21),
              (17,28),(10,25),(3,22)],156,137)
        stroke([(0,15),(5,14),(6,12),(12,12),(18,8),(20,8)],246,2,193)
        stroke([(10,22),(17,22),(19,19),(23,19),(26,17),(30,17)],250,1,205)
        stroke([(9,17),(13,17),(17,15)],219,1,189)
        box((21,13,24,13),223)
        box((8,25,12,25),179)
    elif name == "vine":
        # A heavy root, side growth and patches of exposed cambium.
        poly([(1,31),(5,25),(8,24),(10,17),(8,11),(13,6),(19,6),(25,2),
              (23,7),(16,11),(17,18),(21,20),(26,16),(28,12),(29,20),
              (24,26),(18,25),(20,29),(26,31)],93)
        poly([(2,31),(10,24),(13,18),(11,11),(15,8),(22,6),(14,12),(16,20),
              (14,24),(17,31)],153)
        stroke([(5,30),(11,24),(13,19),(12,11),(18,7),(24,5)],244,2)
        stroke([(15,21),(21,24),(25,22),(28,17)],211,2)
        stroke([(16,25),(21,29),(24,29)],193)
        poly([(11,15),(4,14),(2,9),(8,10)],220)
        stroke([(9,20),(5,20),(3,17)],153)
        spot(20,9,2,224)
    elif name == "coppice":
        for points,lum in [
            ([(14,27),(9,24),(5,25),(1,19),(7,19),(12,22)],129),
            ([(15,27),(18,19),(23,14),(31,13),(28,20),(22,24)],195),
            ([(15,27),(12,14),(14,7),(20,0),(21,10),(17,18)],238),
            ([(14,22),(4,14),(2,7),(10,10),(14,18)],189)]:
            poly(points,lum)
        stroke([(16,30),(15,23),(17,14),(18,7)],98,2)
        stroke([(17,26),(25,18)],112)
        stroke([(14,24),(6,12)],116)
        stroke([(16,26),(16,29)],248,2)
    elif name == "lode":
        poly([(8,30),(4,16),(10,12),(11,6),(16,1),(22,8),(23,15),
              (29,10),(28,22),(22,29),(16,27)],105)
        poly([(12,10),(16,2),(20,10),(16,26)],251)
        poly([(16,26),(20,10),(22,8),(21,21)],183)
        poly([(4,16),(10,13),(14,26),(9,24)],183)
        poly([(23,16),(29,10),(25,20),(20,24)],227)
        stroke([(5,16),(9,18),(12,17)],255,2)
        stroke([(12,10),(16,12),(21,10)],250,2)
        stroke([(16,16),(17,13),(17,11)],153)
    elif name == "fork":
        # A spark branches up from the earth and grounds on both sides.
        for pts in [[(3,30),(7,23),(6,19),(14,16),(13,10),(18,7),(19,0)],
                    [(14,16),(21,19),(21,23),(28,31)],
                    [(13,11),(7,8),(6,3)],[(21,22),(25,18),(30,17)]]:
            stroke(pts,198,4,51)
            stroke(pts,255,1,236)
        spot(13,14,3)
        spot(18,4,2)
        spot(7,20,2)
        spot(23,18,2)
    elif name == "inkblot":
        poly([(2,11),(6,7),(13,9),(18,3),(24,6),(26,13),
              (30,18),(25,22),(24,28),(19,26),(14,30),(9,23),(2,20),(5,15)],241,219)
        for x,y,w in [(3,3,2),(4,24,3),(28,9,2),(10,28,2),(28,25,1)]:
            spot(x,y,w,252,231)
        stroke([(7,12),(12,11),(17,6),(21,7)],108,2)
        stroke([(24,20),(21,23),(17,22)],184)
    elif name == "wisps":
        stroke([(0,18),(6,15),(13,15),(18,17),(24,17),(28,13),
                (27,10),(23,8),(20,10),(21,12),(24,12)],235,2,224)
        stroke([(6,22),(12,19),(21,20),(25,19)],255,1,185)
        stroke([(12,12),(15,11),(16,9)],179,1,206)
        spot(30,7,1,255)
    elif name == "halo":
        for j in range(3):
            pts=[]
            for k in range(18):
                a=j*2*pi/3+k*.091
                r=13.4-k*.33
                pts.append((round(15.5+cos(a)*r),round(15.5+sin(a)*r)))
            stroke(pts,194,4,73)
            stroke(pts,255,1)
            spot(*pts[0],2)
    elif name == "reach":
        # A bone-white knuckle at each bend and a darker, broken radius.
        poly([(13,31),(14,25),(8,18),(8,14),(12,16),(20,14),(22,19),(18,24),(19,31)],105)
        stroke([(15,31),(16,22),(11,19),(10,16)],215,2)
        stroke([(19,31),(18,25),(21,21)],168,2)
        for joints in (
            [(13,21),(8,20),(4,16),(3,13),(6,11)],
            [(12,18),(9,12),(8,6),(11,2),(12,5)],
            [(15,18),(15,9),(15,4),(19,1),(19,5)],
            [(18,18),(21,11),(22,6),(26,4),(25,9)],
            [(20,20),(25,15),(27,12),(29,12),(28,15)]):
            stroke(joints,111,3)
            stroke(joints,226,1)
            for x,y in joints[1:4]:
                spot(x-1,y,2,255)
        stroke([(14,20),(18,19),(19,17)],250)
        spot(15,23,2,251)
    elif name == "pale":
        # A hood with an empty face and two beads of fire.
        poly([(3,29),(6,17),(10,14),(10,10),(13,4),(20,0),(18,6),
              (23,11),(24,16),(29,24),(23,22),(19,30),(17,25),
              (10,31),(11,24),(7,22)],198,196)
        poly([(13,18),(9,13),(15,6),(21,13),(20,18),(15,21)],235)
        poly([(12,16),(12,12),(16,9),(20,13),(19,18),(16,20)],27,247)
        poly([(17,19),(21,17),(23,15),(26,22),(21,20),(18,24),(14,25)],158)
        stroke([(2,26),(7,17),(9,17),(12,10),(17,3)],255,2)
        spot(13,14,2)
        spot(18,14,2)
        spot(5,10,2)
        stroke([(25,3),(24,7),(27,9)],218,2)
    elif name == "lantern":
        # Long flame with a dark heart, torn end and blue outer tongue.
        poly([(2,13),(7,16),(9,5),(13,9),(19,0),(19,6),(25,13),(23,19),
              (28,14),(29,21),(23,28),(16,31),(10,29),(4,22)],152,155)
        poly([(7,13),(11,17),(14,11),(17,6),(17,12),(22,17),(21,23),
              (26,19),(23,25),(17,30),(12,28),(8,23)],242)
        poly([(12,25),(16,16),(19,21),(17,26),(14,27)],94)
        stroke([(12,27),(16,29),(21,27),(25,22)],255,2)
        spot(6,6,2)
        spot(3,9)
        spot(23,3,2)
        spot(26,8)
    elif name == "chladni":
        # Tracer dust gathers along the still nodes of a vibrating tile.
        for y in range(32):
            for x in range(32):
                u,v=(x-15.5)*pi/16,(y-15.5)*pi/16
                f=sin(2*u)*sin(v)+sin(2*v)*sin(u)
                g=(7*x*y+3*x+13*y)%11
                if u*u+v*v<9.7 and abs(f)<.12+.026*g:
                    spot(x,y,1,255-6*g,254-9*g)
        for k in range(8):
            a=k*pi/4
            x=round(15+12*cos(a))
            y=round(15+12*sin(a))
            spot(x,y,2)
    elif name == "peal":
        for s in (-1,1):
            def t(x,y):return 15.5+s*(x+.5),y
            stroke([t(0,1),t(4,6),t(5,13),t(9,15),t(10,19),t(6,24),t(0,30)],248,2)
            stroke([t(5,2),t(9,7),t(9,11),t(14,16),t(14,20),t(12,23)],173)
            stroke([t(3,10),t(6,16),t(6,19),t(0,25)],214)
        poly([(15,10),(18,17),(15,23),(13,17)],244)
        spot(8,25,2)
        spot(22,25,2)
    elif name == "quartz":
        poly([(4,24),(7,12),(16,3),(23,9),(20,13),(26,17),(22,26),(13,30)],164)
        poly([(6,23),(10,13),(16,5),(14,18),(19,14),(23,17),(16,25),(10,28)],226)
        poly([(11,24),(14,17),(17,19),(21,15),(23,18),(16,26)],122)
        stroke([(5,24),(8,12),(16,4),(22,9)],255,2)
        stroke([(20,13),(25,17),(22,24)],255)
        spot(3,12,2)
        spot(26,7)
    elif name == "bisque":
        poly([(2,5),(16,0),(28,3),(24,14),(30,23),(21,30),(8,28),(11,18),(4,18)],162)
        poly([(3,6),(16,2),(26,4),(21,14),(27,22),(19,28),(9,27),(13,17),(6,16)],255)
        stroke([(3,7),(18,3),(26,6)],77,2)
        stroke([(11,25),(20,25),(27,21)],127,2)
        for i in range(5):
            a=i*2*pi/5
            x,y=round(16+4*cos(a)),round(14+4*sin(a))
            poly([(16,14),(x-1,y+2),(x-2,y),(x,y-2),(x+2,y)],63)
        spot(15,13,3)
        stroke([(11,15),(15,20),(14,24),(19,26)],149,2)
    elif name == "boil":
        for x,y,r in [(16,19,10),(6,10,5),(22,7,5),(26,17,4),(7,24,4)]:
            poly([(u-16+x,v-16+y) for u,v in radial(10,lambda i:r)],163,147)
            stroke([(x-r,y),(x-r//2,y-r+1),(x+1,y-r),(x+r-1,y-2)],246,2)
            stroke([(x+r//2,y+r//2),(x,y+r-1),(x-r//2,y+r//2)],198)
            spot(x-1,y-2,2)
    elif name == "draught":
        poly([(3,26),(9,20),(5,14),(6,9),(11,3),(18,2),(22,6),
              (16,6),(13,10),(15,12),(24,9),(30,14),(28,22),(23,23),
              (19,29),(12,30),(11,26)],159,142)
        stroke([(3,25),(12,22),(7,15),(8,8),(13,5),(16,5)],227,2)
        stroke([(11,28),(17,25),(22,18),(18,16),(14,18),(12,16)],244,2)
        stroke([(25,22),(28,17),(26,13),(23,12)],195,2)
        spot(3,6,2)
        spot(21,3,2)
        spot(23,5)
        spot(6,29)
    elif name == "rime":
        for j in range(6):
            a=j*pi/3
            def p(x,z):
                return round(15.5+cos(a)*x-sin(a)*z),round(15.5+sin(a)*x+cos(a)*z)
            stroke([p(2,0),p(15,0)],213,2,213)
            for s in (-1,1):
                stroke([p(3,0),p(6,3*s),p(4,4*s)],244,2)
                stroke([p(9,0),p(13,4*s)],251)
                spot(*p(14,5*s),1,193)
            spot(*p(7,0),2,255)
    elif name == "floe":
        poly([(0,12),(6,5),(13,6),(17,1),(26,3),(30,9),(26,13),
              (31,21),(26,28),(22,27),(15,31),(6,29),(3,25),(6,20)],132,121)
        for facet in [
            [(0,12),(12,7),(18,11),(13,18),(8,17)],
            [(18,11),(19,3),(28,9),(25,14)],
            [(15,19),(21,13),(28,21),(23,26),(18,28)],
            [(9,20),(14,20),(15,28),(6,27)]]:
            poly(facet,216,163)
            stroke(facet[:3],253)
        stroke([(3,15),(9,20),(14,19),(17,23)],252)
        spot(27,2,2)
        spot(4,22)
    else:
        raise ValueError(name)
    return im


def export(folder):
    names = ("scorch crack slag rift rosette window web current pool flame moth "
             "crescent fang spike fin spark bubble foam leaf thorn feather page chain shard current_tail "
             "breaker shallows vine coppice lode fork inkblot wisps halo reach pale lantern rime floe chladni peal quartz bisque boil draught").split()
    (folder / "omen").mkdir(parents=True, exist_ok=True)
    for name in names:
        make(name).save(folder / "omen" / (name + ".png"))
    return ["wildercord:omen/"+n for n in names]

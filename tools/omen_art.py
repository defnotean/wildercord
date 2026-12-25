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
    else:
        raise ValueError(name)
    return im


def export(folder):
    names = ("scorch crack slag rift rosette window web current pool flame moth "
             "crescent fang spike fin spark bubble foam leaf thorn feather page chain shard current_tail").split()
    (folder / "omen").mkdir(parents=True, exist_ok=True)
    for name in names:
        make(name).save(folder / "omen" / (name + ".png"))
    return ["wildercord:omen/"+n for n in names]

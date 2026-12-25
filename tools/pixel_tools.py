"""32-pixel icon drawing tools. All coordinates are native pixels and all colors
are opaque palette entries. A one-pixel contour is added after the last stroke.
"""
from PIL import Image, ImageChops, ImageDraw
from inscription_art import mix


def ramp(values):
    return tuple(tuple(bytes.fromhex(c)) for c in values.split())


INK = (19,10,27)
CLEAR = (0,0,0,0)
WHITE = (255,255,245)

# Ordered from cast shadow to the edge that faces the upper-left light.
GOLD = ramp('4d1b09 8b3707 c56805 ef9a14 ffda44 fff6a4')
COPPER = ramp('521527 862622 b7411e ed692c ffa652 ffe4a1')
STEEL = ramp('201d35 3c3d5c 636786 929cb5 c5d0dc f5f9ff')
BONE = ramp('42263a 875040 c28557 e7b577 f9dfaa fffbea')
WOOD = ramp('401422 642721 8e402b c26232 f1994f ffc778')
EBONY = ramp('150e26 271b38 3b2948 5c4964 8c7395 cdbcd3')
RED = ramp('3a0620 740322 ab0724 e41929 ff5153 ffb58c')
FLAME = ramp('61051e ab1110 ea3605 ff7614 ffc82c fff880')
VIOLET = ramp('270943 4a0f72 7c1cb8 b449fa e891ff fdeaff')
ROSE = ramp('4e0734 920b55 c61f71 f84493 ff86b6 ffe1ea')
BLUE = ramp('10164d 172876 284fb2 387fea 69caff d0faff')
ICE = ramp('101f4d 1c3c70 296ea6 45acf0 82e4ff f5fff9')
AZURE = ramp('032044 014967 027f91 00bacc 5df6ef d2fffa')
JADE = ramp('062233 004640 04704e 00b06c 54ed85 ddffd0')
MOSS = ramp('142228 1e4420 3d7218 77a627 bbeb33 f4ff98')


class Tile:
    def __init__(self):
        self.image = Image.new('RGBA',(32,32))
        self.pen = ImageDraw.Draw(self.image)

    def fill(self, color, *points):
        self.pen.polygon(points,color)

    def line(self, color, *points, w=1):
        self.pen.line(points,color,w,joint='curve')

    def spot(self, color, *points):
        self.pen.point(points,color)

    def bar(self, color, x0,y0,x1,y1):
        self.pen.rectangle((x0,y0,x1,y1),color)

    def oval(self, color, x0,y0,x1,y1):
        self.pen.ellipse((x0,y0,x1,y1),color)

    def rim(self, color, x0,y0,x1,y1, w=1):
        self.pen.ellipse((x0,y0,x1,y1),outline=color,width=w)

    def cord(self, mat, *points, w=3):
        """A turned rod with one stroke of reflected light."""
        self.line(mat[0],*points,w=w+2)
        self.line(mat[2],*points,w=w)
        self.line(mat[3],*points,w=max(w-2,1))
        self.line(mat[4],*(v-1 for v in points))

    def dot(self, mat, x,y,r=2):
        self.oval(mat[0],x-r,y-r,x+r,y+r)
        self.oval(mat[3],x-r+1,y-r+1,x+r-1,y+r-1)
        self.spot(mat[5],x-1,y-1,x,y-1)
        self.spot(mat[4],x,y+1)

    def jewel(self, mat, x,y,w,h):
        self.fill(mat[0], x-w,y,x,y-h,x+w,y,x,y+h)
        self.fill(mat[2], x-w+1,y,x,y-h+1,x+w-1,y,x,y+h-1)
        self.fill(mat[3], x-w+1,y,x,y-h+1,x,y+h-1)
        self.fill(mat[4], x-w+1,y,x,y-h+1,x,y)
        self.line(mat[5], x-w+1,y-1,x,y-h+1)
        self.line(mat[4], x+w-2,y+1,x,y+h-1)
        self.line(mat[1], x+1,y-1,x+w-2,y)
        self.spot(WHITE,x-1,y-1)

    def orb(self, mat, x,y,r):
        if r<=2:
            self.dot(mat,x,y,r)
            return
        self.oval(mat[0],x-r,y-r,x+r,y+r)
        self.oval(mat[2],x-r+1,y-r+1,x+r-1,y+r-1)
        self.oval(mat[3],x-r+1,y-r+1,x+r-2,y+r-3)
        z = max(2,r//2)
        self.oval(mat[4],x-r+2,y-r+2,x+z-2,y)
        self.oval(mat[5],x-r+2,y-r+2,x-1,y-1)
        self.line(mat[4],x+1,y+r-2,x+r-2,y+1)
        self.spot(WHITE,x-z,y-z)
        self.spot(mat[5],x+r-2,y+1)

    def glint(self, mat, x,y,n=2):
        self.line(mat[4],x-n,y,x+n,y)
        self.line(mat[4],x,y-n,x,y+n)
        self.spot(WHITE,x,y)

    def finish(self, contour=INK):
        alpha = self.image.getchannel('A')
        # Four-way outline. A square filter would turn diagonal tips into clubs.
        ring = alpha
        for x,y in ((1,0),(0,1),(-1,0),(0,-1)):
            mask = Image.new('L',(32,32))
            mask.paste(alpha,(x,y))
            ring = ImageChops.lighter(ring,mask)
        result = Image.new('RGBA',(32,32))
        result.paste(contour,(0,0,32,32),ring)
        result.paste(self.image,(0,0),alpha)
        return result

    def shimmer(self, phase, x,y,mat, reach=8):
        """The light stays inside the gem as it breathes. It cannot change UV bounds."""
        for i in range(max(0,x-reach),min(32,x+reach+1)):
            for j in range(max(0,y-reach),min(32,y+reach+1)):
                k = self.image.getpixel((i,j))
                f = 1-((i-x)**2+(j-y)**2)/reach**2
                if k[3] and f>.0 and max(k[:3])>92:
                    tint = WHITE if min(k[:3])>120 else mat[4]
                    self.spot(mix(k[:3],tint,f*phase*.6),i,j)

"""Pear lantern, knot and the two swans cut into its front pane.
The two necks enclose one heart, even at native inventory scale.
"""
from pixel_tools import Tile, WHITE, GOLD as G, RED as R, AZURE as A, ramp

B=ramp('150939 100b58 1b21a1 283adc 5f8aff c0faff')
F=ramp('540817 9d0712 de1605 f83b06 ff8d08 ffe654')


def lantern():
    p=Tile()
    # Bunched lengths of silk. The cords leave separate points of the base.
    p.line(R[2],14,22,16,26,19,28)
    p.line(R[1],20,21,24,25)
    for u,v in ((14,23),(16,25),(21,22)):
        p.bar(G[1],u,v,u+1,v+1)
        p.spot(G[5],u,v)
    p.fill(R[1],17,26,21,27,22,29,19,30,18,28)
    p.fill(R[1],22,24,27,25,30,27,29,29,26,30,26,29,23,27)
    p.fill(R[3],22,24,26,25,29,27,29,28,27,27,25,27,27,29,24,27)
    p.line(R[4],23,25,26,25,28,26)
    p.line(R[4],18,27,20,28,20,29)
    p.line(G[4],21,24,22,23)
    p.spot(A[4],20,22,15,24)
    # Hanging ring and bow.
    p.oval(G[1],14,1,21,8)
    p.rim(G[3],14,1,21,7)
    p.line(G[5],14,4,15,2,17,1,19,1)
    p.spot(WHITE,15,2)
    p.oval((0,0,0,0),16,3,20,6)
    p.line(G[5],20,6,21,5)
    p.spot(G[4],16,6,17,5,18,5,19,5)
    p.fill(B[1],14,7,12,4,10,4,7,6,7,8,11,8)
    p.fill(B[3],13,7,11,6,8,6,10,4,11,4)
    p.line(B[4],8,6,10,4,11,4)
    p.line(G[3],7,7,9,6,11,7)
    p.fill(B[1],13,7,6,8,2,10,1,13,3,14,3,12,8,11)
    p.fill(B[3],10,8,6,10,3,10,5,8)
    p.line(G[3],2,11,5,10,7,10)
    p.line(B[4],3,9,6,8)
    p.fill(B[0],13,7,10,11,6,13,6,17,4,20,4,22,2,21,1,19,4,16,5,12,8,9)
    p.fill(B[2],13,7,8,11,6,15,6,18,3,19,2,21,1,19,4,17,5,13,8,9)
    p.line(B[4],2,18,5,17,6,16)
    p.line(B[3],6,14,7,11,11,8)
    p.line(G[3],2,20,4,19,6,19)
    # Lacquered foot. A flash of reflected orange.
    p.fill(R[0],9,18,23,19,21,22,16,23,12,22)
    p.fill(R[2],12,20,19,20,21,21,16,22,12,21)
    p.line(G[3],13,21,15,21,16,22,18,21)
    p.spot(G[4],16,20)
    # Red center behind the birds and separate bevels on each side.
    p.fill(G[1],7,14,11,9,21,9,25,13,24,18,21,20,11,20,8,18)
    p.fill(F[3],7,14,11,9,20,9,25,13,23,18,21,19,11,19,8,17)
    p.fill(F[5],7,14,10,13,10,17,9,18)
    p.line(F[4],8,14,8,16,9,17)
    p.line(G[4],9,12,11,10,12,10)
    p.fill(F[1],10,13,13,10,20,10,22,13,22,17,20,19,12,19,10,17)
    p.fill(F[2],11,14,14,12,19,12,21,13,21,17,20,18,12,18)
    p.line(F[4],11,13,13,11,19,11,21,13)
    p.line(F[5],22,11,24,14,23,17)
    p.line(G[4],10,14,10,17,12,19,20,19)
    p.line(G[5],12,19,16,19)
    p.spot(WHITE,13,19,8,14)
    # One pixel of red between chests. Heads turn in, wings turn out.
    for s in (-1,1):
        def bird(color,*xy):
            for i in range(0,len(xy),2):
                p.spot(color,16+s*xy[i],xy[i+1])
        bird(G[3],1,13,2,14,1,15,1,16,2,17,3,17,4,16,5,14)
        bird(G[4],2,12,1,12,3,13,3,14,2,15,3,15,1,16,2,16,4,15,4,16,3,17)
        bird(G[5],2,12,1,12,3,13,2,14,1,15,1,16,2,16,3,16,4,15,5,14,4,17,5,16)
        bird(WHITE,2,12,1,16,4,15)
    p.spot(F[4],16,13)
    # Blue enamel hood and half a gold eye on each scallop.
    p.fill(B[0],7,11,13,6,19,6,23,9,26,10,24,12,21,11,20,10,13,10,11,11)
    p.fill(B[2],8,10,13,7,19,7,24,10,21,10,18,8,18,10,14,10,14,8,11,10)
    p.line(G[4],8,10,10,11,12,10,13,9,14,10,18,10,20,9,23,11,25,11,26,10)
    p.spot(G[5],9,11,13,9,15,10,18,10,24,11)
    p.spot(A[3],11,9,15,8,16,9,18,9,22,9,23,10)
    p.spot(A[5],16,9,22,9)
    p.fill(G[1],14,6,18,5,20,6,20,8,16,7)
    p.line(G[4],15,6,18,5,20,6)
    p.spot(A[4],18,6)
    p.line(B[1],13,7,19,8,w=2)
    p.line(B[3],13,6,15,7,18,8)
    p.bar(B[2],12,6,14,8)
    p.spot(B[4],12,6,13,6,15,7)
    # Separate the lit wings from their reflection in the side glass.
    for u in (10,22):
        p.line(F[1],u,14,u,17)
    for s in (-1,1):
        p.spot(G[5],16+s*4,16,16+s,15)
        p.spot(G[4],16+s*3,15,16+s*2,17)
        p.spot(F[3],16+s,13)
        p.spot(F[2],16+s*2,11)
    p.spot(F[2],16,12)
    p.spot(F[4],16,13,23,17,23,16)
    p.line(F[5],23,13,23,16)
    p.line(G[3],24,16,23,18,21,19)
    p.line(G[2],8,18,10,19)
    p.line(B[4],4,10,2,11,1,12)
    p.line(B[3],3,13,1,12)
    p.line(B[3],3,19,2,21,4,23,5,23)
    p.line(B[2],4,20,4,22,5,23,6,23)
    p.line(B[4],5,15,5,13,9,9)
    p.line(G[2],6,15,6,17)
    p.line(B[3],14,7,16,8,18,8)
    p.spot(B[4],13,7,15,8)
    p.line(R[2],23,25,25,27,27,28,29,28)
    p.line(R[3],24,25,27,26,29,27)
    p.line(R[3],17,26,19,28,20,29)
    p.spot(G[5],11,13,21,13)
    return p.finish()


LANG={
    'item.wildercord.feast_lantern':'Seven Streets',
    'item.wildercord.feast_lantern.desc':'Light a feast on flat ground. Stay to share a meal.',
    'item.wildercord.feast_lantern.guest':'Crouch and use to invite a different friend.',
    'item.wildercord.feast_lantern.fire':'Take them to a place they want to see.',
}


def write(g):
    key='feast_lantern'
    g.save(lantern(),g.ASSETS / ('textures/item/'+key+'.png'))
    g.item_model(key,key)
    g.write_json(g.ASSETS / ('items/'+key+'.json'),{
        'model':{'type':'minecraft:model','model':'wildercord:item/'+key}
    })

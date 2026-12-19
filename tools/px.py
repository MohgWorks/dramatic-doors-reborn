"""Tiny pixel-map helpers: draw sprites from letter grids, wood ramps, framed badge icons."""
from PIL import Image
VT='/tmp/vanilla/x/assets/minecraft/textures/'
def sprite(rows, pal, size=16):
    im=Image.new('RGBA',(size,size),(0,0,0,0))
    for y,r in enumerate(rows):
        for x,ch in enumerate(r):
            if ch in pal: im.putpixel((x,y),pal[ch])
    return im
def ramp_from(path,n=5):
    im=Image.open(VT+path).convert('RGBA')
    cs=sorted({im.getpixel((x,y))[:3] for x in range(16) for y in range(16)},key=lambda c:sum(c))
    k=len(cs); return [cs[int(i*(k-1)/(n-1))]+(255,) for i in range(n)]
def bbox(im):
    return im.getbbox()
def big(im,s=8): return im.resize((im.size[0]*s,im.size[1]*s),Image.NEAREST)

N=32
def _inside(x,y):
    if not (0<=x<N and 0<=y<N): return False
    for cx,cy in ((x,y),(N-1-x,y),(x,N-1-y),(N-1-x,N-1-y)):
        if cx+cy<3: return False
    return True
def badge(rim,light,shadow,bg=(24,31,58),out=(10,12,24)):
    im=Image.new('RGBA',(N,N),(0,0,0,0))
    ring=lambda x,y: any(not _inside(x+dx,y+dy) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
    for y in range(N):
        for x in range(N):
            if not _inside(x,y): continue
            if ring(x,y): c=rim
            elif any(ring(x+dx,y+dy) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))): c=light if x+y<N-1 else shadow
            else: c=bg
            im.putpixel((x,y),c+(255,))
    return im
def place_centered(icon,art):
    """Paste art so its visible bbox has equal margins on both axes; returns margins."""
    l,t,r,b=art.getbbox(); w,h=r-l,b-t
    assert (N-w)%2==0 and (N-h)%2==0, f'art bbox {w}x{h} cannot be centered exactly in {N}'
    ox=(N-w)//2-l; oy=(N-h)//2-t
    icon.alpha_composite(art,(ox,oy))
    return check(icon,art,ox,oy)
def check(icon,art,ox,oy):
    l,t,r,b=art.getbbox()
    L=ox+l; T=oy+t; R=N-(ox+r); B=N-(oy+b)
    mask=[[icon.getpixel((x,y))[3]>0 for x in range(N)] for y in range(N)]
    sym=all(mask[y][x]==mask[y][N-1-x]==mask[N-1-y][x] for y in range(N) for x in range(N))
    return dict(left=L,right=R,top=T,bottom=B,frame_symmetric=sym)
def outline(art,col):
    """1px outline around the art (4-neighbour), drawn under it."""
    w,h=art.size; o=Image.new('RGBA',(w+2,h+2),(0,0,0,0))
    for y in range(h):
        for x in range(w):
            if art.getpixel((x,y))[3]:
                for dx,dy in ((0,1),(1,0),(2,1),(1,2),(1,1)): o.putpixel((x+dx,y+dy),col+(255,))
    o.alpha_composite(art,(1,1)); return o

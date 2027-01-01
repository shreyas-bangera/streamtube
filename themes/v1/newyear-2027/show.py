"""New Year 2027 header, frame by frame (SVG); balloons, city and fireworks come from peek.py (the teaser).
python3 show.py FRAMES [OUTDIR]"""
import math,random,sys,os,re
from peek import W,H,Y,XS,COL,CITY,f,circ,spark,digit,string,burst,frame as teaser
DEFS=re.search(r'<svg.*?</defs>',teaser(0),re.S)[0]
rnd=random.Random(2027)
# (x, y, radius, starts at, lasts, colours): a steady show, a big finish around the loop's end
SHOW=[(560,52,48,.02,.24,0,1),(1150,46,50,.10,.24,1,0),(648,40,40,.20,.22,2,3),(1246,58,40,.27,.22,4,0),(884,34,44,.34,.22,3,1),(540,46,46,.43,.24,1,2),(1120,58,44,.50,.22,0,4),
      (620,54,48,.60,.25,4,2),(1200,44,52,.63,.26,1,3),(790,34,40,.69,.24,0,1),(980,34,40,.72,.24,2,0),(1110,40,46,.78,.24,3,4)]
CONF=[(rnd.uniform(500,1272),rnd.uniform(0,150),rnd.choice((1,1,2)),rnd.randrange(5),rnd.uniform(0,6.28),rnd.choice((-3,-2,2,3))) for _ in range(20)]
def face(p):
    happy=.40<p<.56 or p>.84       # laughing eyes now and then
    s=''
    for ex in (-13,9):
        if happy: s+=f'<path d="M{ex-7},-33 Q{ex},-44 {ex+7},-33" stroke="#5B0F3E" stroke-width="4.2"/>'
        else:
            b=.12 if .2<p<.215 or .66<p<.675 else 1; lx=3*math.sin(2*math.pi*p*2)
            s+=f'<g transform="translate({ex},-35) scale(1,{b})"><ellipse rx="8" ry="9.5" fill="#fff" stroke="#6B1048" stroke-width="1.6"/><circle cx="{f(lx)}" cy="-1" r="4.3" fill="#1B1230"/><circle cx="{f(lx-1.4)}" cy="-3" r="1.4" fill="#fff"/></g>'
    return s
def partyhat(): return '<g transform="translate(-4,-50) rotate(-8)" stroke="none"><path d="M-13,4 L0,-25 L13,4 Q0,9 -13,4 Z" fill="#2A5BD7"/><path d="M-9.5,-4 L9.5,-4 L7,-10 L-6.8,-10 Z M-4.4,-15 L4.4,-15 L2.2,-20 L-2.2,-20 Z" fill="#FFD54F"/><circle cx="0" cy="-26" r="4.4" fill="#FFF3B0"/></g>'
def frame(p):
    s=DEFS
    for k,(x,y,r,a,d,c1,c2) in enumerate(SHOW):
        t=((p-a)%1)/d
        s+=burst(x,y,r,t,COL[c1],COL[c2],k)
        u=((p-a+.06)%1)/.06                       # its rocket: a spark climbing from the rooftops
        if u<1:
            yy=132-(132-y)*u**.7
            for q in range(5): s+=circ(x+1.5*math.sin(q*2+p*200),min(134,yy+q*7),2.6-q*.4,('#FFF3B0','#FFD54F')[q%2],1-q/5)
    bob=lambda i:3.2*math.sin(2*math.pi*(p*3-i*.16)); tilt=lambda i:2.6*math.sin(2*math.pi*(p*3-i*.16)+1)
    for i,d in enumerate('202'): s+=string(XS[i],Y+50+bob(i),2*tilt(i))+digit(d,XS[i],Y+3+bob(i),tilt(i))
    hop=13*abs(math.sin(2*math.pi*p*3)); r=8*math.sin(2*math.pi*p*3)   # the 7 dances
    s+=string(XS[3]-4,Y+60-hop,3*r*.3)+f'<g transform="translate({XS[3]-2},{f(Y+21-hop)}) scale(.86)">'+digit('7',0,0,r,'pink',face(p)+partyhat())+'</g>'
    for (x0,y0,v,c,ph,spin) in CONF:
        y=(y0+p*154*v)%154; x=x0+9*math.sin(2*math.pi*p*2+ph); w=8*abs(math.cos(math.pi*p*6+ph))+2
        s+=f'<rect x="{f(-w/2)}" y="-2.6" width="{f(w)}" height="5.2" rx="1" fill="{COL[c]}" transform="translate({f(x)},{f(y)}) rotate({f(360*p*spin+ph*57)})"/>'
    return s+CITY+'</svg>'
if __name__=='__main__':
    N=int(sys.argv[1]); o=sys.argv[2] if len(sys.argv)>2 else 'svg'; os.makedirs(o,exist_ok=True)
    for i in range(N): open(f'{o}/f{i:03d}.svg','w').write(frame(i/N))

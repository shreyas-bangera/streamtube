"""New Year teaser header, frame by frame (SVG). python3 gen.py FRAMES [OUTDIR]"""
import math,random,sys,os
W,H=1440,224          # the app shows rows 0-154
random.seed(27)
f=lambda v:f'{v:.1f}'
def ease(t): t=max(0,min(1,t)); return t*t*(3-2*t)
def seg(p,a,b): return ease((p-a)/(b-a))
def circ(x,y,r,c,o=1): return f'<circle cx="{f(x)}" cy="{f(y)}" r="{f(r)}" fill="{c}" opacity="{o:.2f}"/>'
def spark(x,y,s,c,o=1): return f'<path d="M{f(x)},{f(y-s)} Q{f(x)},{f(y)} {f(x+s)},{f(y)} Q{f(x)},{f(y)} {f(x)},{f(y+s)} Q{f(x)},{f(y)} {f(x-s)},{f(y)} Q{f(x)},{f(y)} {f(x)},{f(y-s)} Z" fill="{c}" opacity="{o:.2f}"/>'
# digits as thick strokes, centred on 0,0, about 60x86
DIG={'2':'M-22,-20 C-22,-40 22,-42 22,-18 C22,2 -14,14 -23,37 L25,37','0':'M0,-37 C-29,-37 -29,37 0,37 C29,37 29,-37 0,-37 Z',
 '6':'M18,-34 C-14,-34 -25,-6 -24,14 C-23,44 25,44 24,14 C23,-10 -16,-10 -23,12','7':'M-24,-34 L24,-34 C10,-12 -4,10 -6,38'}
def digit(d,x,y,rot=0,pal='gold',extra=''):
    edge,shine={'gold':('#8F5E08','#FFF9DC'),'pink':('#8E1A5E','#FFE3F5')}[pal]
    s=f'<g transform="translate({f(x)},{f(y)}) rotate({f(rot)})" fill="none" stroke-linecap="round" stroke-linejoin="round">'
    s+=f'<path d="{DIG[d]}" stroke="{edge}" stroke-width="29"/><path d="{DIG[d]}" stroke="url(#{pal})" stroke-width="24"/>'
    s+=f'<path d="{DIG[d]}" stroke="url(#{pal}2)" stroke-width="13"/><path d="{DIG[d]}" stroke="{shine}" stroke-width="4.5" opacity=".85" transform="translate(-4,-5)" stroke-dasharray="26 15 9 40"/>'
    return s+extra+'</g>'
def string(x,y,sway): return f'<path d="M{f(x)},{f(y)} q{f(6+sway)},14 0,26 q{f(-6+sway)},14 0,30" fill="none" stroke="#C9A24A" stroke-width="2"/>'
# city: low under the logo and the search icon, higher in the middle
def city():
    back=front=win=''; x=-6
    while x<W:
        w=random.randint(26,46); mid=max(0,1-abs(x-885)/470); h=16+random.randint(0,12)+mid*random.randint(6,20)
        back+=f'<rect x="{x}" y="{f(158-h-9)}" width="{w-3}" height="{f(h+12)}"/>'; x+=w
    x=-14
    while x<W:
        w=random.randint(30,52); mid=max(0,1-abs(x-885)/470); h=13+random.randint(0,9)+mid*random.randint(4,16); y=158-h
        front+=f'<rect x="{x}" y="{f(y)}" width="{w-2}" height="{f(h+2)}"/>'
        if random.random()<.3: front+=f'<path d="M{x+4},{f(y)} L{f(x+w/2-1)},{f(y-9)} L{x+w-6},{f(y)} Z"/>'
        for wx in range(x+5,x+w-8,8):
            for wy in range(int(y)+4,152,7):
                if random.random()<.6: win+=f'<rect x="{wx}" y="{wy}" width="3.6" height="3.4" fill="{random.choice(("#FFD66B","#FFE9A8","#FFB84D"))}"/>'
        x+=w
    return f'<g fill="#41538F">{back}</g><g fill="#1D2A57">{front}</g>{win}'
CITY=city()
COL=('#FFD54F','#FF5FA8','#5FD3FF','#A98BFF','#6BE59A')
def burst(cx,cy,R,t,c1,c2,seed):
    """A firework: t 0 (just burst) to 1 (gone)"""
    if t<=0 or t>=1: return ''
    rnd=random.Random(seed); r=R*(1-(1-t)**2.6); o=min(1,(1-t)*1.7); s=''
    for ring,(n,k,c) in enumerate(((16,1,c1),(10,.58,c2))):
        for i in range(n):
            a=2*math.pi*(i+ring*.5)/n+rnd.uniform(-.05,.05); d=r*k*rnd.uniform(.92,1.05); g=16*t*t
            x,y=cx+d*math.cos(a),cy+d*math.sin(a)+g; x0,y0=cx+d*.62*math.cos(a),cy+d*.62*math.sin(a)+g*.5
            s+=f'<path d="M{f(x0)},{f(y0)} L{f(x)},{f(y)}" stroke="{c}" stroke-width="2.6" stroke-linecap="round" opacity="{o*.75:.2f}"/>'+circ(x,y,2.7*(1-t*.4),c,o)
    if t<.25: s+=circ(cx,cy,14*(1-t*4)+2,'#FFFBE0',1-t*3)
    return s
def rocket(x,y,c,fuse=0,rot=0,flame=0):
    s=f'<g transform="translate({f(x)},{f(y)}) rotate({rot})">'
    s+='<rect x="-1.3" y="8" width="2.6" height="34" fill="#A9743F"/>'
    if flame: s+=f'<path d="M-6,12 Q0,{f(34+8*flame)} 6,12 Z" fill="#FFB52E"/><path d="M-3,12 Q0,{f(24+5*flame)} 3,12 Z" fill="#FFF3B0"/>'
    s+=f'<rect x="-7.5" y="-18" width="15" height="31" rx="2" fill="{c}"/><rect x="-7.5" y="-9" width="15" height="4" fill="#FFF6DC"/><rect x="-7.5" y="2" width="15" height="4" fill="#FFF6DC"/><path d="M-10,-17 L0,-35 L10,-17 Z" fill="#FFD54F"/><rect x="-5.5" y="-17" width="3" height="29" fill="#fff" opacity=".35"/>'
    return s+'</g>'
Y=62; XS=(745,838,931,1024)
def eyes(p):
    look=6*math.sin(2*math.pi*(p-.53)/.2) if .53<p<.73 else 0
    blink=.12 if (.575<p<.59 or .675<p<.69) else 1
    s=''
    for ex in (-13,9): s+=f'<g transform="translate({ex},-35) scale(1,{blink})"><ellipse rx="8" ry="9.5" fill="#fff" stroke="#6B1048" stroke-width="1.6"/><circle cx="{f(look*.55)}" cy="1" r="4.3" fill="#1B1230"/><circle cx="{f(look*.55-1.4)}" cy="-1" r="1.4" fill="#fff"/></g>'
    return s
def frame(p):
    s=f'''<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><defs>
<linearGradient id="gold" gradientUnits="userSpaceOnUse" x1="-20" y1="-48" x2="22" y2="50"><stop offset="0" stop-color="#FFE68A"/><stop offset=".5" stop-color="#EDB02C"/><stop offset="1" stop-color="#C07A0C"/></linearGradient>
<linearGradient id="gold2" gradientUnits="userSpaceOnUse" x1="-20" y1="-48" x2="22" y2="50"><stop offset="0" stop-color="#FFF7CC"/><stop offset=".45" stop-color="#FFD55C"/><stop offset="1" stop-color="#EBA526"/></linearGradient>
<linearGradient id="pink" gradientUnits="userSpaceOnUse" x1="-20" y1="-48" x2="22" y2="50"><stop offset="0" stop-color="#FF9AD5"/><stop offset=".5" stop-color="#F0429E"/><stop offset="1" stop-color="#A8206F"/></linearGradient>
<linearGradient id="pink2" gradientUnits="userSpaceOnUse" x1="-20" y1="-48" x2="22" y2="50"><stop offset="0" stop-color="#FFD0EC"/><stop offset=".45" stop-color="#FF74BC"/><stop offset="1" stop-color="#DB3790"/></linearGradient>
</defs>'''
    s+=burst(1170,48,50,(p-.60)/.26,'#FFD54F','#FF5FA8',1)+burst(596,50,46,(p-.70)/.24,'#5FD3FF','#A98BFF',2)
    # the rocket that goes: up from its place, then the burst
    go=seg(p,.49,.60) if p<.60 else 1
    if .49<=p<.60:
        y=97-49*((p-.49)/.11)**1.5
        for k in range(7): s+=spark(1170+4*math.sin(k*2.3+p*90),y+34+k*8,5-k*.5,COL[k%5],1-k/7)
        s+=rocket(1170,y,'#E8383D',flame=.5+.5*math.sin(p*400))
    # balloons
    bob=lambda i:2.6*math.sin(2*math.pi*(p*2+i*.23)); tilt=lambda i:2.2*math.sin(2*math.pi*(p*2+i*.31))
    for i,d in enumerate('202'): s+=string(XS[i],Y+48+bob(i),2*tilt(i))+digit(d,XS[i],Y+bob(i),tilt(i))
    # the 6: wobbles, floats off, and comes back down at the end
    wob=10*math.sin(2*math.pi*p*14)*seg(p,.22,.27)*(1-seg(p,.34,.40)); up=seg(p,.31,.47)**1.3-seg(p,.83,.97); y6=Y+bob(3)-190*up; x6=XS[3]+26*math.sin(math.pi*up)
    if up<.99: s+=string(x6,y6+48,2*tilt(3)+wob*.4)+digit('6',x6,y6,tilt(3)+wob)
    # the 7 peeks
    pk=seg(p,.49,.555)-seg(p,.735,.79)
    if pk>0:
        r=5*math.sin(2*math.pi*(p-.49)/.13)*pk; s+=digit('7',XS[3],Y+128-100*pk,r,'pink',eyes(p))
        for k in range(5):
            a=math.pi*(1.12+.19*k); d=58+6*math.sin(2*math.pi*p*6+k); s+=spark(XS[3]+d*math.cos(a),Y+20+d*math.sin(a)*.95,(6 if k%2 else 8)*pk*(.7+.3*math.sin(2*math.pi*p*10+k*2)),COL[(k*2)%5],pk)
    # rockets waiting, fuses fizzing
    for k,(x,c) in enumerate(((1128,'#2A7DE1'),(1170,'#E8383D'),(1212,'#8E4FD0'))):
        y=97
        if k==1:
            if .49<=p<.90: continue
            if p>=.90: y+=60*(1-seg(p,.90,.98))
        s+=rocket(x,y,c)+f'<path d="M{x+4},{f(y+12)} q8,4 7,13" fill="none" stroke="#6B4A2E" stroke-width="2"/>'
        g=.5+.5*math.sin(2*math.pi*(p*22+k*.37)); s+=spark(x+11,y+26,5+4*g,'#FFD54F')+circ(x+11,y+26,2.2,'#FFFBE0')
    # a few twinkles in the open sky
    for k,(x,y) in enumerate(((672,26),(676,98),(1088,28))):   # close to the balloons: a frame stores one changed area
        g=max(0,math.sin(2*math.pi*(p*3+k*.29))); s+=spark(x,y,3+6*g,COL[k%5],g)
    return s+CITY+'</svg>'
if __name__=='__main__':
    N=int(sys.argv[1]); o=sys.argv[2] if len(sys.argv)>2 else 'svg'; os.makedirs(o,exist_ok=True)
    for i in range(N): open(f'{o}/f{i:03d}.svg','w').write(frame(i/N))

import base64,random,math,sys
W,H=1440,224
B=156
X='/tmp/claude-0/-home-user/4a01b11b-15f0-52d9-a36d-6adff2cf441d/scratchpad/xmas/'
b64=base64.b64encode(open(X+'sleigh2-trim.png','rb').read()).decode()
random.seed(8)
def pine(x,base,h,col,snow=None):
    w=h*0.55; p=[]
    for f,ww in ((0.0,1.0),(0.3,0.78),(0.56,0.55)):
        y=base-h*f; t=y-h*0.5
        p.append(f'<path d="M{x-w*ww/2:.1f},{y:.1f} L{x:.1f},{t:.1f} L{x+w*ww/2:.1f},{y:.1f} Z" fill="{col}"/>')
        if snow: p.append(f'<path d="M{x-w*ww/2+2:.1f},{y-1:.1f} Q{x:.1f},{y-6:.1f} {x+w*ww/2-2:.1f},{y-1:.1f} L{x+w*ww/4:.1f},{y-2:.1f} Q{x:.1f},{y-3:.1f} {x-w*ww/4:.1f},{y-2:.1f} Z" fill="{snow}"/>')
    p.append(f'<rect x="{x-1.5:.1f}" y="{base:.1f}" width="3" height="5" fill="#3B2A1E"/>')
    return ''.join(p)
def star5(x,y,r,col,o=1):
    pts=[]
    for k in range(10):
        a=-math.pi/2+k*math.pi/5; rr=r if k%2==0 else r*0.45
        pts.append(f'{x+rr*math.cos(a):.1f},{y+rr*math.sin(a):.1f}')
    return f'<polygon points="{" ".join(pts)}" fill="{col}" opacity="{o:.2f}"/>'
def hy(x,y0,amp,ph): return y0+amp*math.sin(x/170+ph)+amp*0.4*math.sin(x/61+ph*2)
def hill(y0,amp,ph):
    pts=[f'M-10,{B+10}',f'L-10,{y0:.1f}']
    for x in range(0,W+40,40): pts.append(f'L{x},{hy(x,y0,amp,ph):.1f}')
    pts.append(f'L{W+10},{B+10} Z'); return ' '.join(pts)
# fixed scenery (same random layout every frame)
STARS=[(random.uniform(520,1230),random.uniform(10,70),random.uniform(2.5,4.5),random.uniform(0,6.28)) for _ in range(14)]
FAR=''.join(pine(x,hy(x,112,5,0.5)+2,random.uniform(14,22),'#2B4270') for x in range(6,W,20))
MID=''.join(pine(x,hy(x,126,5,2.0)+2,random.uniform(20,30),'#1E5B3C','#EAF2FB') for x in list(range(10,420,26))+list(range(560,760,30))+list(range(1300,1440,26)))
tx,tb,th=1120,hy(1120,140,4,4.0)+3,48
BULBS=[(tx+random.uniform(-th*0.2,th*0.2),tb-random.uniform(6,th*0.75),random.choice(["#FF4D4D","#FFD54F","#4FC3F7","#FF8A65"]),random.uniform(0,6.28)) for _ in range(12)]
FLAKES=[(random.uniform(0,W),random.uniform(0,B),random.uniform(1.2,2.6),random.uniform(0.6,1.4),random.uniform(0,6.28)) for _ in range(24)]
hx,hb=880,hy(880,126,5,2.0)+3
sx,sb=480,hy(480,140,4,4.0)+2
lx,lb=300,hy(300,140,4,4.0)
mx,my=1000,40
def frame(t, T):
    p=t/T                       # 0..1 through the loop
    s=[]
    s.append(f'''<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><defs>
<radialGradient id="moonGlow"><stop offset="0" stop-color="#FFE9A8" stop-opacity="0.75"/><stop offset="1" stop-color="#FFE9A8" stop-opacity="0"/></radialGradient>
<radialGradient id="moon" cx="0.4" cy="0.4" r="0.7"><stop offset="0" stop-color="#FFFDF2"/><stop offset="1" stop-color="#F0D98E"/></radialGradient>
<radialGradient id="warm"><stop offset="0" stop-color="#FFE29A" stop-opacity="0.95"/><stop offset="1" stop-color="#FFC24A" stop-opacity="0"/></radialGradient>
<linearGradient id="snowFront" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#DCE7F4"/></linearGradient>
<linearGradient id="snowMid" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#E6EEF8"/><stop offset="1" stop-color="#C9D8EA"/></linearGradient>
<filter id="paper" filterUnits="userSpaceOnUse" x="-20" y="-20" width="{W+40}" height="{H+40}"><feDropShadow dx="0" dy="-2.5" stdDeviation="2.4" flood-color="#000" flood-opacity="0.4"/></filter>
<filter id="spark" filterUnits="userSpaceOnUse" x="-20" y="-20" width="{W+40}" height="{H+40}"><feDropShadow dx="0" dy="0" stdDeviation="2.5" flood-color="#FFD96A" flood-opacity="0.95"/></filter>
</defs>''')
    # moon, gently glowing
    g=1.0
    s.append(f'<circle cx="{mx}" cy="{my}" r="{70*g:.1f}" fill="url(#moonGlow)"/><circle cx="{mx}" cy="{my}" r="30" fill="url(#moon)"/>'
             f'<circle cx="{mx-9}" cy="{my-6}" r="5" fill="#E7CF86" opacity="0.5"/><circle cx="{mx+10}" cy="{my+9}" r="3.5" fill="#E7CF86" opacity="0.45"/>')
    # twinkling stars
    for (x,y,r,ph) in STARS:
        o=0.35+0.65*(0.5+0.5*math.sin(2*math.pi*p*3+ph))
        s.append(star5(x,y,r*(0.8+0.3*o),'#F2C14E',o))
    # Santa's sleigh flies across the sky, in front of the moon, with a sparkle trail
    fx0,fx1=470,1150; sw,sh=170,170*487/1600
    x=fx0+(fx1-fx0)*p; y=18+10*math.sin(2*math.pi*p)+3*math.sin(2*math.pi*p*6)
    fade=min(1,p/0.08,(1-p)/0.08)
    trail=[]
    for i in range(16):
        q=i/15; tx2=x+10-q*140; ty2=y+sh*0.85+q*6+3*math.sin(q*9+p*40)
        trail.append(star5(tx2,ty2,(1-q)*5+1.5,'#FFE08A',(1-q)*fade))
    s.append(f'<g filter="url(#spark)">{"".join(trail)}</g>')
    s.append(f'<image href="data:image/png;base64,{b64}" x="{x:.1f}" y="{y:.1f}" width="{sw}" height="{sh:.1f}" opacity="{fade:.2f}" transform="rotate({-4+2*math.sin(2*math.pi*p*6):.2f} {x+sw/2:.1f} {y+sh/2:.1f})"/>')
    # landscape (lowered under the logo)
    s.append('<g transform="translate(0,10)">')
    s.append(f'<g filter="url(#paper)"><path d="{hill(112,5,0.5)}" fill="#33508A"/>{FAR}</g>')
    # cottage: windows flicker, smoke rises
    flick=0.75+0.25*math.sin(2*math.pi*p*7)*math.sin(2*math.pi*p*3+1)
    smoke=''.join(f'<circle cx="{hx+35+4*math.sin((p*3+k/3)*6.28):.1f}" cy="{hb-44-((p*3+k/3)%1)*30:.1f}" r="{2.5+((p*3+k/3)%1)*4:.1f}" fill="#DDE6F2" opacity="{0.6*(1-((p*3+k/3)%1)):.2f}"/>' for k in range(3))
    cottage=(f'<rect x="{hx}" y="{hb-22}" width="44" height="22" fill="#8C3B2A"/><path d="M{hx-6},{hb-21} L{hx+22},{hb-40} L{hx+50},{hb-21} Z" fill="#F4F8FD"/>'
             f'<rect x="{hx+32}" y="{hb-42}" width="6" height="12" fill="#6E2E20"/>'
             f'<circle cx="{hx+10}" cy="{hb-12}" r="12" fill="url(#warm)" opacity="{0.5*flick:.2f}"/><circle cx="{hx+34}" cy="{hb-12}" r="12" fill="url(#warm)" opacity="{0.5*flick:.2f}"/>'
             f'<rect x="{hx+6}" y="{hb-16}" width="9" height="8" fill="#FFC85A" opacity="{flick:.2f}"/><rect x="{hx+29}" y="{hb-16}" width="9" height="8" fill="#FFC85A" opacity="{flick:.2f}"/>'
             f'<rect x="{hx+18}" y="{hb-13}" width="8" height="13" fill="#4A2117"/><circle cx="{hx+22}" cy="{hb-28}" r="3" fill="none" stroke="#2E7D32" stroke-width="2"/>')
    s.append(f'<g filter="url(#paper)"><path d="{hill(126,5,2.0)}" fill="url(#snowMid)"/>{MID}{cottage}</g>{smoke}')
    # front: tree lights blink in turn, star glows, lamp glows, snowman
    tree=pine(tx,tb,th,'#1F6B42','#F4F8FD')
    for i,(bx,by,c,ph) in enumerate(BULBS):
        on=0.5+0.5*math.sin(2*math.pi*p*4+ph)
        tree+=f'<circle cx="{bx:.1f}" cy="{by:.1f}" r="{3.6*on+0.5:.1f}" fill="{c}" opacity="{0.35*on:.2f}"/><circle cx="{bx:.1f}" cy="{by:.1f}" r="2" fill="{c}" opacity="{0.45+0.55*on:.2f}"/>'
    sg=0.6+0.4*math.sin(2*math.pi*p*2)
    tree+=f'<circle cx="{tx}" cy="{tb-th*1.06-2:.1f}" r="{9+5*sg:.1f}" fill="url(#warm)" opacity="{0.7*sg:.2f}"/>'+star5(tx,tb-th*1.06-2,5.5,'#FFD54F')
    gifts=(f'<rect x="{tx+18}" y="{tb-13}" width="13" height="11" fill="#C62828"/><rect x="{tx+23.5}" y="{tb-13}" width="2.5" height="11" fill="#FFD54F"/>'
           f'<rect x="{tx+33}" y="{tb-9}" width="10" height="7" fill="#1E6FD9"/><rect x="{tx+37}" y="{tb-9}" width="2" height="7" fill="#FFD54F"/>')
    snowman=(f'<circle cx="{sx}" cy="{sb-9}" r="10" fill="#FFFFFF" stroke="#C9D7E8" stroke-width="1"/><circle cx="{sx}" cy="{sb-24}" r="7" fill="#FFFFFF" stroke="#C9D7E8" stroke-width="1"/>'
             f'<rect x="{sx-6}" y="{sb-33}" width="12" height="2" fill="#222"/><rect x="{sx-4}" y="{sb-41}" width="8" height="8" fill="#222"/>'
             f'<path d="M{sx},{sb-24} l7,1.5 l-7,1.5 Z" fill="#F08A24"/><rect x="{sx-7}" y="{sb-19}" width="14" height="3" fill="#D21F2B"/>'
             f'<circle cx="{sx-2.5}" cy="{sb-26}" r="1" fill="#222"/><circle cx="{sx+2.5}" cy="{sb-26}" r="1" fill="#222"/>')
    lg=0.7+0.3*math.sin(2*math.pi*p*3+2)
    lamp=f'<circle cx="{lx+1}" cy="{lb-24:.0f}" r="{12+6*lg:.1f}" fill="url(#warm)" opacity="{lg:.2f}"/><rect x="{lx-1}" y="{lb-20:.0f}" width="2.5" height="20" fill="#2C2C2C"/><rect x="{lx-5}" y="{lb-28:.0f}" width="10" height="9" rx="1.5" fill="#FFE29A" stroke="#2C2C2C" stroke-width="1.5"/>'
    s.append(f'<g filter="url(#paper)"><path d="{hill(140,4,4.0)}" fill="url(#snowFront)"/>{tree}{gifts}{snowman}{lamp}</g>')
    s.append('</g>')
    # gentle snowfall over the whole strip (loops seamlessly)
    fl=[]
    for (x0,y0,r,sp,ph) in FLAKES:
        y=(y0+p*B*sp*2)%B; xx=x0+6*math.sin(2*math.pi*p*2+ph)
        o=min(1,(B-y)/30)
        fl.append(f'<circle cx="{xx:.1f}" cy="{y:.1f}" r="{r}" fill="#FFFFFF" opacity="{0.85*o:.2f}"/>')
    s.append(f'<g>{"".join(fl)}</g></svg>')
    return ''.join(s)
if __name__=='__main__':
    N=int(sys.argv[1]); T=N
    import os; os.makedirs('svg',exist_ok=True)
    for i in range(N):
        open(f'svg/f{i:03d}.svg','w').write(frame(i,T))

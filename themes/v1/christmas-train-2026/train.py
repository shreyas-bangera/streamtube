"""Christmas toy train header, frame by frame (SVG). python3 gen.py FRAMES [OUTDIR]"""
import math,random,sys,os
W,H=1440,224
RAIL=141            # top of the rail; the app shows rows 0-154
XL,XR=592,1238      # tunnel mouths: right of the logo, left of the search icon
S=1.16              # train scale
random.seed(4)
def f(v): return f'{v:.1f}'
def circ(x,y,r,c,o=1,extra=''): return f'<circle cx="{f(x)}" cy="{f(y)}" r="{f(r)}" fill="{c}"'+(f' opacity="{o:.2f}"' if o<1 else '')+f' {extra}/>'
def rect(x,y,w,h,c,rx=0,extra=''): return f'<rect x="{f(x)}" y="{f(y)}" width="{f(w)}" height="{f(h)}" fill="{c}" rx="{rx}" {extra}/>'
def path(d,c,extra=''): return f'<path d="{d}" fill="{c}" {extra}/>'
def line(d,c,w,extra=''): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" {extra}/>'
def star(x,y,r,c,o=1):
    p=' '.join(f'{x+(r if k%2==0 else r*.45)*math.cos(-math.pi/2+k*math.pi/5):.1f},{y+(r if k%2==0 else r*.45)*math.sin(-math.pi/2+k*math.pi/5):.1f}' for k in range(10))
    return f'<polygon points="{p}" fill="{c}" opacity="{o:.2f}"/>'
def wheel(x,r,a,c='url(#red)'):
    s=circ(x,-r,r,'#2A1A12')+circ(x,-r,r-2,c)+circ(x,-r,r-4.5,'#FFF6DC')
    n=6 if r>12 else 4
    for k in range(n):
        t=a+k*math.pi/n*2
        s+=line(f'M{f(x)},{f(-r)} L{f(x+(r-3)*math.cos(t))},{f(-r+(r-3)*math.sin(t))}','#C21C24',2 if r>12 else 1.8)
    return s+circ(x,-r,2.8,'url(#gold)')
def snowcap(x0,x1,y,h=5):
    n=max(2,round((x1-x0)/14)); w=(x1-x0)/n
    d=f'M{f(x0)},{f(y+1)} Q{f(x0-1)},{f(y-h)} {f(x0+5)},{f(y-h)} L{f(x1-5)},{f(y-h)} Q{f(x1+1)},{f(y-h)} {f(x1)},{f(y+1)} '
    for k in range(n): d+=f'q{f(-w/2)},{4 if k%2 else 7} {f(-w)},0 '
    return path(d+'Z','url(#snow)')
def pine(x,b,h,lit=None,p=0):
    s=rect(x-3,b-6,6,8,'#5A3A22'); w=h*.6
    for i,(k,m) in enumerate(((0,1),(.27,.8),(.52,.58))):
        y=b-5-h*k*.92; t=y-h*.46; a=w*m/2
        s+=path(f'M{f(x-a)},{f(y)} Q{f(x-a*.35)},{f(y-h*.16)} {f(x)},{f(t)} Q{f(x+a*.35)},{f(y-h*.16)} {f(x+a)},{f(y)} Q{f(x)},{f(y+5)} {f(x-a)},{f(y)} Z','url(#pine)')
        s+=path(f'M{f(x-a)},{f(y)} Q{f(x-a*.5)},{f(y-h*.1)} {f(x-a*.18)},{f(y-h*.2)} Q{f(x-a*.3)},{f(y-h*.03)} {f(x+a*.1)},{f(y-h*.07)} Q{f(x+a*.4)},{f(y-h*.02)} {f(x+a)},{f(y)} Q{f(x)},{f(y+4)} {f(x-a)},{f(y)} Z','#FFFFFF','opacity="0.92"') if lit is None else ''
    if lit:
        for i,(dx,dy,c) in enumerate(lit):
            on=.5+.5*math.sin(2*math.pi*(p*6)+i*2.1)
            s+=circ(x+dx,b-dy,3+3*on,c,.35*on)+circ(x+dx,b-dy,2.6,c,.55+.45*on)
        y=b-5-h*.52*.92-h*.46-3; g=.6+.4*math.sin(2*math.pi*p*3)
        s+=circ(x,y,13,'url(#warm)',g)+star(x,y,7.5,'#FFD54F')
    return s
def gift(x,b,w,h,c,r='url(#gold)',bow=True):
    s=rect(x,b-h,w,h,c,2)+rect(x+w*.4,b-h,w*.2,h,r)+rect(x,b-h*.62,w,h*.2,r)
    if bow: s+=path(f'M{f(x+w/2)},{f(b-h)} q-9,-10 -11,-3 q0,5 11,3 q9,-10 11,-3 q0,5 -11,3 Z',r)
    return s
def engine(d,p):
    a=-d/16; b=-d/10
    s=circ(10,-60,19,'url(#warm)',.9)                                           # headlight glow
    s+=path('M-4,-3 L24,-3 L24,-22 Z','url(#gold)')+line('M4,-4 L22,-16 M12,-4 L22,-10','#9A6A10',1.2)
    s+=rect(16,-60,88,38,'url(#green)',15)+rect(16,-60,15,38,'#173F2A',7)
    s+=rect(44,-60,4,38,'url(#gold)')+rect(84,-60,4,38,'url(#gold)')
    s+=line('M34,-54 L80,-54','#9BE7B4',3,'opacity="0.55"')
    s+=path('M27,-59 L30,-80 L24,-88 L50,-88 L44,-80 L47,-59 Z','url(#red)')+rect(22,-91,30,5,'url(#gold)',2)
    s+=path('M58,-60 Q58,-73 67,-73 Q76,-73 76,-60 Z','url(#gold)')+circ(67,-75,2.6,'#FFF3C4')
    s+=circ(16,-60,6.5,'url(#gold)')+circ(14,-60,4,'#FFFBE0')
    # wreath on the boiler
    s+=f'<circle cx="66" cy="-41" r="8.5" fill="none" stroke="#2FA35A" stroke-width="5"/>'
    for k in range(6): s+=circ(66+8.5*math.cos(k*1.05),-41+8.5*math.sin(k*1.05),1.5,'#FF5A5A')
    s+=path('M66,-32 q-8,-6 -8,0 q1,5 8,1 q7,4 8,-1 q0,-6 -8,0 Z','#E8383D')
    # cab with Santa
    s+=rect(100,-86,52,66,'url(#red)',4)+rect(108,-78,36,31,'#FFD98A',4)+rect(108,-78,36,31,'url(#warmwin)',4)
    n=1.2*math.sin(2*math.pi*p*8)
    s+=f'<g transform="translate(0,{f(n)})">'
    s+=path('M112,-47 Q112,-57 125,-57 Q138,-57 138,-47 Z','#D21F2B')+circ(124,-62,8,'#F6C7A1')
    s+=path('M115,-62 Q114,-49 124,-48 Q134,-49 133,-62 Q129,-57 124,-57 Q118,-57 115,-62 Z','#FFFFFF')+circ(116.6,-62,2.2,'#EB9A7C')
    s+=circ(120.4,-64.5,1.1,'#2B1A12')+path('M115,-67 Q117,-77 127,-76 Q138,-74 139,-64 Q134,-70 132,-67 Z','#E8383D')+rect(114,-69,19,4,'#FFFFFF',2)+circ(139.5,-63,2.8,'#FFFFFF')+'</g>'
    s+=f'<rect x="108" y="-78" width="36" height="31" rx="4" fill="none" stroke="url(#gold)" stroke-width="2.4"/>'
    s+=rect(106,-40,40,14,'none',3,'stroke="url(#gold)" stroke-width="1.6"')+star(126,-33,5,'#FFD54F')
    s+=rect(94,-92,64,7,'#8E1117',3)+snowcap(94,158,-91,6)
    s+=rect(10,-25,144,6,'url(#gold)',2)
    s+=wheel(36,10,b)+wheel(70,16,a)+wheel(107,16,a)+wheel(140,10,b)
    k=(70+9*math.cos(a),-16+9*math.sin(a))
    s+=line(f'M{f(k[0])},{f(k[1])} l37,0','#E9EEF5',4)+line(f'M{f(k[0])},{f(k[1])} L38,-18','#C9D3DF',3)+circ(*k,2.6,'url(#gold)')+circ(k[0]+37,k[1],2.6,'url(#gold)')
    return s
def wagon(col,load,d):
    return line('M-12,-15 L4,-15','#6B4A2E',4)+load+path('M2,-42 L92,-42 L87,-15 L7,-15 Z',col)+rect(0,-45,94,5,'url(#gold)',2)+snowcap(0,94,-44,4)+line('M12,-22 L82,-22','#FFFFFF',1.5,'opacity="0.35"')+star(47,-29,6,'#FFE08A')+wheel(24,10,-d/10,'url(#green)')+wheel(70,10,-d/10,'url(#green)')
def loads(p):
    g=gift(8,-42,30,26,'#2A6FD6')+gift(36,-42,24,34,'#E8383D')+gift(60,-42,28,22,'#2E9E5B',)+gift(20,-68,20,16,'#F28C28','#FFF3C4')+gift(62,-64,18,15,'#8E3FC0')
    t=pine(47,-40,52,[(-12,10,'#FF5A5A'),(2,14,'#FFD54F'),(13,9,'#4FC3F7'),(-6,25,'#4FC3F7'),(8,28,'#FF5A5A'),(-1,38,'#FFD54F')],p)
    w=18*math.sin(2*math.pi*p*7)
    m=f'<g transform="rotate({f(w)} 60 -62)">'+line('M58,-60 L76,-76 M70,-71 L70,-79 M71,-72 L79,-71','#5A3A22',2.6)+'</g>'+line('M34,-58 L20,-50','#5A3A22',2.6)
    m+=circ(47,-49,17,'url(#ball)')+circ(47,-72,12.5,'url(#ball)')+circ(42.5,-75,1.7,'#222')+circ(50.5,-75,1.7,'#222')+path('M46,-72 L31,-69 L46,-68.5 Z','#F08A24')
    m+=line('M42,-66 q5,3.5 10,0','#333',1.4)+path('M36,-64 Q47,-57 58,-64 L58,-58 Q47,-52 36,-58 Z','#2E9E5B')+path('M54,-60 l7,14 l-8,1 l-3,-13 Z','#24854A')
    m+=rect(35,-85,25,4,'#1E1E1E',2)+rect(39,-99,17,15,'#1E1E1E',2)+rect(39,-89,17,4,'#D21F2B')
    m+=line('M80,-42 L80,-66 q0,-8 -7,-8 q-6,1 -6,7','#FFFFFF',5.5)+line('M80,-42 L80,-66 q0,-8 -7,-8 q-6,1 -6,7','#E8383D',5.5,'stroke-dasharray="4.5 5" style="stroke-linecap:butt"')
    n=.55+.45*math.sin(2*math.pi*p*5)
    r=line('M50,-80 C50,-92 42,-96 40,-104 M48,-91 C42,-91 38,-90 34,-94 M60,-80 C62,-92 70,-95 72,-104 M63,-91 C69,-91 73,-90 77,-94','#8A5B33',3.4)
    r+=path('M44,-40 Q42,-62 48,-72 L68,-72 Q74,-58 74,-40 Z','url(#fur)')+f'<ellipse cx="70" cy="-77" rx="9" ry="4" fill="#8A5B33" transform="rotate(-18 70 -77)"/>'
    r+=f'<ellipse cx="54" cy="-71" rx="15" ry="12" fill="url(#fur)"/><ellipse cx="42" cy="-66" rx="9.5" ry="7.5" fill="#C99A6B"/>'
    r+=circ(50,-75,2.2,'#1A100A')+circ(49.4,-75.7,.7,'#fff')+circ(34,-68,12,'url(#nose)',n)+circ(34.5,-68,4.4,'#FF2A2A')+circ(33.4,-69.3,1.3,'#FFD0D0')
    r+=path('M46,-58 Q58,-50 71,-58 L72,-52 Q58,-44 46,-52 Z','#D21F2B')+circ(53,-48,3.4,'url(#gold)')
    return [('url(#red)',g),('url(#blue)',t),('url(#purple)',m),('url(#red)',r)]
LEN=(168+4*106)*S
def mountain(x0,x1,peak,top,edge,seed):
    """A snowy mountain with the tunnel at its inner edge"""
    d=f'M{x0},158 C{x0+(peak-x0)*.35:.0f},{top+70} {x0+(peak-x0)*.7:.0f},{top+6} {peak},{top} C{peak+(x1-peak)*.45:.0f},{top+4} {x1-3 if edge>0 else x1-(x1-peak)*.3:.0f},{top+34 if edge>0 else top+60} {x1},158 Z'
    return path(d,'url(#rock)')
BACK=''.join(pine(x,b,h) for x,b,h in ((668,143,66),(716,144,88),(792,143,58),(905,144,80),(958,143,54),(1058,144,90),(1112,143,62),(1172,144,76)))
FL=[(random.uniform(470,1300),random.uniform(0,150),random.uniform(1.4,2.6),random.choice((1,1,2)),random.uniform(0,6.28)) for _ in range(0)]
DEFS='''<defs>
<linearGradient id="red" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FF6A62"/><stop offset=".4" stop-color="#DB232C"/><stop offset="1" stop-color="#8E0F17"/></linearGradient>
<linearGradient id="green" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#5FD08A"/><stop offset=".4" stop-color="#1F8A4C"/><stop offset="1" stop-color="#0E4A28"/></linearGradient>
<linearGradient id="blue" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#6FB4FF"/><stop offset=".45" stop-color="#2468CC"/><stop offset="1" stop-color="#123C82"/></linearGradient>
<linearGradient id="purple" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#6ED69A"/><stop offset=".45" stop-color="#1F8A4C"/><stop offset="1" stop-color="#0E4A28"/></linearGradient>
<linearGradient id="gold" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFF0B0"/><stop offset=".5" stop-color="#F2BE45"/><stop offset="1" stop-color="#B07A12"/></linearGradient>
<linearGradient id="pine" x1="0" y1="0" x2="1" y2="0"><stop offset="0" stop-color="#2F9A57"/><stop offset="1" stop-color="#11572E"/></linearGradient>
<linearGradient id="fur" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#B57B47"/><stop offset="1" stop-color="#7A4C28"/></linearGradient>
<linearGradient id="snow" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#D5E4F5"/></linearGradient>
<linearGradient id="rock" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset=".5" stop-color="#D3E2F4"/><stop offset="1" stop-color="#86A5CB"/></linearGradient>
<radialGradient id="ball" cx=".38" cy=".32" r=".8"><stop offset="0" stop-color="#FFFFFF"/><stop offset=".65" stop-color="#EDF3FA"/><stop offset="1" stop-color="#B4C9E2"/></radialGradient>
<radialGradient id="warm"><stop offset="0" stop-color="#FFE48A" stop-opacity=".95"/><stop offset="1" stop-color="#FFC240" stop-opacity="0"/></radialGradient>
<radialGradient id="warmwin"><stop offset="0" stop-color="#FFF3C0"/><stop offset="1" stop-color="#FFC04D"/></radialGradient>
<radialGradient id="nose"><stop offset="0" stop-color="#FF3A3A" stop-opacity=".9"/><stop offset="1" stop-color="#FF3A3A" stop-opacity="0"/></radialGradient>
<clipPath id="open"><rect x="%d" y="-10" width="%d" height="240"/></clipPath></defs>'''%(XL,XR-XL)
def frame(p):
    travel=(XR-XL)+LEN+40
    d=((p+.30)%1)*travel; x=XR+10-d                                             # the train's front
    s=f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">{DEFS}'+BACK
    # ground and track, end to end
    s+=path('M-5,146 C180,138 330,150 520,143 C800,136 1000,146 1240,142 C1330,140 1400,146 1445,143 L1445,160 L-5,160 Z','url(#snow)')
    for k in range(XL-8,XR+10,13): s+=rect(k,144,7,5,'#7A5230',1)
    s+=rect(XL-10,RAIL,XR-XL+20,3,'#5F6F86',1)
    for e in (XL,XR): s+=f'<ellipse cx="{e}" cy="98" rx="17" ry="55" fill="#8C6A4E"/><ellipse cx="{e}" cy="101" rx="11" ry="47" fill="#1B1410"/>'
    # smoke: puffs left behind by the chimney, some of them stars
    s+='<g clip-path="url(#open)">'
    n=9
    for k in range(n):
        age=(p*12+k/ n*1.0*3)%3/3; cxp=x+37*S+age*150; y=RAIL-92*S-6-age*16; r=5+age*10
        o=.85*(1-age)
        s+=circ(cxp,y,r,'#DCE6F2',o)+circ(cxp-r*.3,y-r*.3,r*.55,'#FFFFFF',o)
        if k%3==0: s+=star(cxp+4,y-r-1,4.5,'#FFD54F',o)
    ox=x
    for i,(c,l) in enumerate([(None,None)]+loads(p)):
        bob=.9*math.sin(2*math.pi*p*14+i*1.3)
        s+=f'<g transform="translate({f(ox)},{f(RAIL+bob*.5)}) scale({S})">'+(engine(d/S,p) if c is None else wagon(c,l,d/S))+'</g>'
        ox+=(168 if c is None else 106)*S
    s+='</g>'
    s+=mountain(462,XL+3,548,26,1,1)+path('M548,26 C534,38 522,58 512,76 L530,66 L538,80 L550,62 L562,76 L570,58 L577,64 C572,44 562,30 548,26 Z','#FFFFFF')
    s+=f'<g transform="translate({XR+XL},0) scale(-1,1)">'
    s+=path(f'M{XL-92},158 C{XL-74},120 {XL-60},66 {XL-34},60 C{XL-12},62 {XL-2},100 {XL+3},158 Z','url(#rock)')+path(f'M{XL-34},60 C{XL-46},68 {XL-54},84 {XL-60},98 L{XL-46},90 L{XL-38},102 L{XL-28},88 L{XL-18},98 L{XL-10},88 C{XL-16},72 {XL-24},62 {XL-34},60 Z','#FFFFFF')+'</g>'
    s+=pine(486,150,40)+pine(1322,150,30)
    for (x0,y0,r,v,ph) in FL: s+=circ(x0+5*math.sin(2*math.pi*p*2+ph),(y0+p*152*v)%152,r,'#FFFFFF',.9)
    return s+'</svg>'
if __name__=='__main__':
    N=int(sys.argv[1]); o=sys.argv[2] if len(sys.argv)>2 else 'svg'; os.makedirs(o,exist_ok=True)
    for i in range(N): open(f'{o}/f{i:03d}.svg','w').write(frame(i/N))

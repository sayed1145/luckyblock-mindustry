# 合成原创 8-bit 背景音乐 (无第三方素材)
import math, random, struct, wave, sys
sr=22050; dur=float(sys.argv[2]); bpm=112; beat=60/bpm
n=int(sr*dur); buf=[0.0]*n
def note(m): return 440*2**((m-69)/12)
def add(t,length,freq,vol,kind):
    s=int(t*sr); L=int(length*sr)
    for i in range(L):
        if s+i>=n: break
        p=(i*freq/sr)%1
        v = (1 if p<.25 else -1) if kind=="sq" else (4*abs(p-.5)-1) if kind=="tri" else random.uniform(-1,1)
        buf[s+i]+=v*vol*min(1,i/200)*(1-i/L)**1.4
chords=[[60,64,67],[57,60,64],[53,57,60],[55,59,62]]
random.seed(7); t=0; bar=0
while t<dur:
    c=chords[bar%4]
    for k in range(8):
        tt=t+k*beat/2
        add(tt,beat*.45,note(c[[0,1,2,1,0,2,1,2][k]]+12),.09,"sq")
        if k%2==0: add(tt,beat*.9,note(c[0]-24),.22,"tri")
        if k%4==2: add(tt,.09,1,.08,"noise")
        add(tt,.025,1,.03,"noise")
    if bar>=2:
        for k in range(4):
            if random.random()<.7: add(t+k*beat,beat*.8,note(random.choice(c)+24),.05,"sq")
    t+=4*beat; bar+=1
for i in range(n):
    buf[i]*=min(1,i/sr, (n-i)/(sr*3))
w=wave.open(sys.argv[1],"wb"); w.setnchannels(1); w.setsampwidth(2); w.setframerate(sr)
w.writeframes(b"".join(struct.pack("<h",int(max(-1,min(1,x))*30000)) for x in buf)); w.close()

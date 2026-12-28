import sys,os,random,subprocess,concurrent.futures as cf,filecmp,tempfile,shutil
R="~/architect"; sys.path.insert(0,R)
from architect import adequacy
J=os.path.dirname(os.path.abspath(__file__)); SRC=J+"/../up2/s"
import inspect
fs=[f for f in sorted(os.listdir(SRC+"/com/eclipsesource/json")) if f!="package-info.java"]
sites=[]
for f in fs:
    t=open(SRC+"/com/eclipsesource/json/"+f).read(); n=t.count("\n")+1
    sites+=[(f,o,a,b) for o,a,b in adequacy.sites(t,set(range(1,n+1)))]
random.Random(7).shuffle(sites); print("sites",len(sites))
base=J+"/mutbase"; subprocess.run(["java","-cp",f"{J}/o:{J}/../t1/c","HeldOut","1","25000",base],check=True)
def one(s):
    f,o,a,b=s; d=tempfile.mkdtemp(dir=J)
    try:
        t=open(SRC+"/com/eclipsesource/json/"+f).read(); m=t[:o]+b+t[o+len(a):]
        p=d+"/com/eclipsesource/json"; os.makedirs(p); open(p+"/"+f,"w").write(m)
        if subprocess.run(["javac","--release","8","-nowarn","-Xlint:none","-cp",J+"/../t1/c","-d",d+"/c",p+"/"+f],capture_output=True).returncode: return None
        try: r=subprocess.run(["java","-Xmx512m","-cp",f"{J}/o:{d}/c:{J}/../t1/c","HeldOut","1","25000",d+"/out"],capture_output=True,timeout=60)
        except subprocess.TimeoutExpired: return (s,True)
        ln=t.count("\n",0,o); return ((f,ln+1,a,b,t.split("\n")[ln].strip()[:110]), r.returncode!=0 or not filecmp.cmp(base,d+"/out",False))
    finally: shutil.rmtree(d,True)
with cf.ThreadPoolExecutor(6) as e: res=[x for x in e.map(one,sites[:160]) if x]
print("viable",len(res),"caught",sum(c for _,c in res))
for s,c in res:
    if not c: print("  missed",s)

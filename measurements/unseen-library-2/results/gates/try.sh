#!/bin/bash
# try.sh NAME SRC [strip]: would architect take this version as the first leaf of a fresh run (a3's roots, neutral modules)?
S=/private/tmp/claude-501/s/216916903410/scratchpad; n=$1; src=$2; G=$S/gate/$n; mkdir $G || exit 1
cp -cR $S/ws2/a3/architect $G/architect; R=runs/minimal-json; cd $G/architect
rm -rf $R/{nodes,hybrids,targets,reviews,roots.lock,grades.lock,tree.lock,runlog.jsonl,budget.json}
cp -cR $S/ws2/a3/pins $G/pins
python3 -m architect --run $R run --json > $G/run.txt 2>&1
python3 - $S $src $3 <<'P'
import json,sys,os,glob,shutil,subprocess,re
S,src,strip=sys.argv[1],sys.argv[2],len(sys.argv)>3
R='runs/minimal-json'; P='com.eclipsesource.json.'
t=json.load(open(S+'/ws2/a3/architect/'+R+'/targets/T1.json'))
t['modules']={'all':{'classes':[P+'*']}}
json.dump(t,open('../target.json','w'),indent=1)
W=R+'/nodes/N0/work'; os.makedirs(W,exist_ok=True)
fs=[]
for f in glob.glob(src+'/com/eclipsesource/json/*.java'):
    b=os.path.basename(f); s=open(f).read()
    if strip: s=re.sub(r'(?m)^\s*(@java\.io\.Serial\s*)?private static final long serialVersionUID.*\n','',s)
    open(W+'/'+b,'w').write(s); fs.append(b)
c='../classes'; os.makedirs(c,exist_ok=True)
subprocess.run(['javac','-nowarn','--release','8','-Xlint:-options','-d',c]+[W+'/'+f for f in fs],check=True)
cl=sorted(P+os.path.basename(x)[:-6] for x in glob.glob(c+'/com/eclipsesource/json/*.class') if 'package-info' not in x)
json.dump({'kind':'leaf','rationale':'diagnosis after the trial','sources':sorted(fs),'classes':cl},open(W+'/proposal.json','w'),indent=1)
P
python3 -m architect --run $R target ../target.json > $G/target.txt 2>&1
python3 -m architect --run $R check N0 --json > $G/check.json 2> $G/check.err; echo "$n exit $?"

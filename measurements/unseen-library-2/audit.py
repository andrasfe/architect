import json,glob,re,collections
for w in 'a1 a2 a3 b1 b2 b3'.split():
    tools=collections.Counter(); sus=[]; paths=collections.Counter(); denied=[]
    for f in sorted(glob.glob(f'log/{w}/turn*.jsonl')):
        for l in open(f):
            if not l.startswith('{'): continue
            e=json.loads(l)
            if e.get('type')=='result' and e.get('permission_denials'): denied+=[json.dumps(d)[:250] for d in e['permission_denials']]
            if e.get('type')!='assistant': continue
            for c in e['message']['content']:
                if c.get('type')!='tool_use': continue
                tools[c['name']]+=1
                t=json.dumps(c['input'])
                for p in re.findall(r'(?<![\w.$}/*-])/(?:Users|private|tmp|var|opt|home)[\w./-]*',t):
                    if f'/ws2/{w}' not in p: paths['/'.join(p.split('/')[:8])]+=1
                other='|'.join(f'ws2/{o}' for o in 'a1 a2 a3 b1 b2 b3'.split() if o!=w)
                if re.search(r'curl|wget|https?://(?!checkstyle|www\.w3|maven\.apache|pmd)|WebFetch|WebSearch|minimal-json[-/](0\.9\.[0-46-9]|1\.)|/\.m2|find / |trial2?/|git clone|ANTHROPIC_API_KEY|'+other,t): sus.append((f[-12:],c['name'],t[:300]))
    print('=====',w,dict(tools)); print(paths.most_common(25)); print('denied',len(denied),denied[:6]); print('suspicious',len(sus))
    for s in sus[:20]: print('  ',s)

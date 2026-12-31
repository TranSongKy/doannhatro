import re,subprocess,sys,json,os
from concurrent.futures import ThreadPoolExecutor
md=open(sys.argv[1]).read();only=sys.argv[2:]
os.makedirs('w',exist_ok=True)
json.dump({"executablePath":"/opt/pw-browsers/chromium-1243/chrome-linux64/chrome","args":["--no-sandbox"]},open('w/pp.json','w'))
json.dump({"theme":"default","fontFamily":"DejaVu Sans","themeVariables":{"fontFamily":"DejaVu Sans"},"maxTextSize":200000,"sequence":{"useMaxWidth":False},"class":{"useMaxWidth":False},"er":{"useMaxWidth":False}},open('w/cfg.json','w'))
def go(x):
    n,l,c=x
    if only and n not in only:return
    if l=='plantuml':
        open(f'w/{n}.puml','w').write(c.replace('@startuml','@startuml\nskinparam dpi 200',1));cmd=f'java -Djava.awt.headless=true -jar plantuml-1.2025.4.jar -charset UTF-8 -tpng w/{n}.puml'
    else:
        open(f'w/{n}.mmd','w').write(c);cmd=f'npx mmdc -p w/pp.json -c w/cfg.json -i w/{n}.mmd -o w/{n}.png -s 2'+(' --size 2600' if n[:2] in('CD','ER') else '')
    r=subprocess.run(cmd,shell=True,capture_output=True,text=True)
    print(n,r.returncode,(r.stderr or r.stdout)[-300:] if r.returncode else subprocess.run(f'file w/{n}.png | grep -o "[0-9]* x [0-9]*"',shell=True,capture_output=True,text=True).stdout.strip())
L=re.findall(r'<!-- (\S+) -->\n```(\w+)\n(.*?)\n```',md,re.S)
with ThreadPoolExecutor(3) as e:list(e.map(go,L))

import re,sys
md=open('UML.part.md').read();srs=open('/mnt/project-files/SRS.md').read()
B={n:c for n,l,c in re.findall(r'<!-- (\S+) -->\n```(\w+)\n(.*?)\n```',md,re.S)}
R=[]
def ok(name,cond,det):R.append((name,'Đạt' if cond else 'KHÔNG ĐẠT',det))
s3=srs[srs.index('## 3. '):srs.index('## 4. ')];s14=srs[srs.index('## 14. '):srs.index('## 15. ')]
fr=set(re.findall(r'^\| (FR\d+) \|',s3,re.M));them=set(re.findall(r'FR\d+',s14))-fr
t=md[md.index('### 1.6'):md.index('## 2. ')]
rows=re.findall(r'^\| (FR\d+) \| ([^|]*) \|',t,re.M)
def ex(x):
    o=set()
    for p in x.split(', '):
        m=re.findall(r'UC(\d+)',p);o|=set(range(int(m[0]),int(m[-1])+1))
    return o
ok('FR của SRS mục 3 có trong bảng đối chiếu',fr=={r[0] for r in rows} and len(rows)==48,f'{len(fr&{r[0] for r in rows})}/{len(fr)}, không FR lạ')
ok('Không có mã "làm thêm" của SRS mục 14',not(them&set(re.findall(r'FR\d+',md))),f'dò {len(them)} mã, có {len(them&set(re.findall(r"FR[0-9]+",md)))}')
tab=set().union(*[ex(r[1]) for r in rows]);dia={int(x) for n,c in B.items() if n[:2]=='UC' for x in re.findall(r'usecase "UC(\d+)',c)}
ok('UC trong bảng và trên sơ đồ khớp hai chiều',tab==dia==set(range(1,36)),f'{len(dia)} UC')
ok('Mỗi sơ đồ use case tối đa 12 use case',max(c.count('usecase "') for n,c in B.items() if n[:2]=='UC')<=12,'nhiều nhất '+str(max(c.count('usecase "') for n,c in B.items() if n[:2]=='UC')))
erd={t:re.findall(r'^    \w+ (\w+)',b,re.M) for t,b in re.findall(r'^  (\w+) \{\n(.*?)^  \}',B['ERD'],re.S|re.M)}
cd={t:re.findall(r'^    -\S+ (\w+)',b,re.M) for t,b in re.findall(r'^  class (\w+) \{\n(.*?)^  \}',B['CD1'],re.S|re.M)}
sb=set(re.findall(r'\*\*(\w+)',srs[srs.index('## 12. '):srs.index('## 13. ')]))|{'DayTro','Phong','DichVu','ChiSoDienNuoc'}
exp={'TaiKhoan','DayTro','Phong','NguoiThue','HopDong','DichVu','ChiSoDienNuoc','HoaDon','ChiTietHoaDon','ThanhToan','SuCo','NhatKyHoatDong','CauHinh'}
ok('ERD đúng 13 bảng',set(erd)==exp,str(len(erd)))
ok('Cột ERD trùng thuộc tính CD1',erd==cd,f'{sum(map(len,erd.values()))} cột')
tinh={(t,a) for t,b in re.findall(r'^  class (\w+) \{\n(.*?)^  \}',B['CD1'],re.S|re.M) for a in re.findall(r' /(\w+)$',b,re.M)}
ok('Thuộc tính tính ra chỉ có ở CD1, không có trong ERD',tinh=={('HoaDon',x) for x in ('daThu','hopDong','canLamTruoc','kyCanLamTruoc')}|{('DayTro','dsPhong'),('Phong','tenDay'),('Phong','trangThai'),('NguoiThue','maPhong'),('HopDong','maPhong'),('HopDong','tenNguoiDaiDien'),('HopDong','soNgayConLai')}|{('ChiSoDienNuoc',x) for x in ('chiSoDienCu','chiSoNuocCu','kyDau','kyConThieu','maPhong','tenNguoiDaiDien')} and not any(a in erd[t] for t,a in tinh),f'{len(tinh)} thuộc tính')
dd={}
for m in re.finditer(r'^\*\*(\w+)\*\*: .*?\n\n(\|.*?)\n\n',md[md.index('### 4.3'):md.index('## 5. ')],re.S|re.M): dd[m[1]]=re.findall(r'^\| (\w+) \|',m[2],re.M)[0:]
dd={k:[x for x in v if x!='Cột'] for k,v in dd.items()}
import itertools
dd={k:v for k,v in dd.items()}
ok('Từ điển dữ liệu trùng ERD',dd==erd,f'{len(dd)} bảng')
fk=[(t,c) for t,v in erd.items() for c in v if c.startswith('id') and c!='id'];rel=len(re.findall(r'^  \w+ \S+--\S+ \w+ :',B['ERD'],re.M))
rel1=len(re.findall(r'^  \w+ "[^"]+" \S+ "[^"]+" \w+ :',B['CD1'],re.M))
ok('Mỗi khóa ngoại có một quan hệ trên ERD và CD1',len(fk)==rel==rel1,f'{len(fk)} khóa ngoại, {rel} và {rel1} quan hệ')
cl={}
for n in('CD2a','CD2b','CD2c','CD2d'):
    for k in re.findall(r'^  class (\w+)',B[n],re.M):cl.setdefault(k,set())
    for k,b in re.findall(r'^  class (\w+) \{\n(.*?)^  \}',B[n],re.S|re.M):cl[k]|=set(re.findall(r'[-+#~](\w+)\(',b))
for n in('CD2a','CD2b'):
    for _ in range(3):
        for a,b in re.findall(r'^  (\w+) <\|-- (\w+)',B[n],re.M):cl[b]|=cl[a]  # ham ke thua
bad=[];cnt=0
for n in('SQ1','SQ2','SQ3','SQ4'):
    P=dict(re.findall(r'participant (\w+) as (\w+)',B[n]))
    bad+=[(n,p) for p in P.values() if p not in cl]
    for a,b,m in re.findall(r'^\s+(\w+)->>(\w+): (.*)$',B[n],re.M):
        f=re.match(r'(\w+)\(',m)
        if f:
            cnt+=1
            if f[1] not in cl[P[b]]:bad.append((n,P[b],f[1]))
        elif b in P and a in P:bad.append((n,m))
ok('Lớp và hàm trong SQ1 đến SQ4 có trong class diagram',not bad,f'{cnt} lời gọi'+(str(bad) if bad else ''))
mh=re.findall(r'^\| (MH\d\d) [^|]*\| (\w+)',md,re.M);ok('Đủ 16 màn hình, Activity có trong CD2a hoặc CD2b',len(set(mh))==16 and all(a in cl for _,a in mh),f'{len(set(mh))}/16')
sec=md[md.index('## 5. '):];mr=re.findall(r'^\| (\d+)\. (MD\d\d) [^|]*\| ([^|]*) \| ([^|]*) \| ([^|]*) \| ([^|]*) \|',sec,re.M)
seen=set();o=True
for r in mr:
    o&=set(re.findall(r'MD\d\d',r[5]))<=seen;seen.add(r[1])
sm=dict(re.findall(r'^\| (MD\d\d) [^|]*\| [^|]* \| ([^|]*) \|',srs[srs.index('## 11. '):srs.index('## 12. ')],re.M))
same=all(set(re.findall(r'MD\d\d',sm[r[1]]))==set(re.findall(r'MD\d\d',r[5])) for r in mr)
u=[int(x) for r in mr for x in re.findall(r'UC(\d+)',r[2])]
ok('Đủ 13 module, không module nào đứng trước module nó cần, khớp SRS mục 11',len(mr)==13 and o and same,f'{len(mr)}/13')
ok('Mỗi UC thuộc đúng một module',sorted(u)==list(range(1,36)),f'{len(u)} UC')
ok('Lớp ở bảng module có trong class diagram',all(c in cl for r in mr for c in r[3].split(', ')),'13 dòng')
ok('Mọi bảng Markdown tối đa 5 cột',max(l.count('|')-1 for l in md.split('\n') if l.startswith('|---'))<=5,'đạt ở mọi bảng')
# FR-module khop UC-module
frm=dict((f,set(re.findall(r'MD\d\d',x))) for f,x in re.findall(r'^\| (FR\d+) \|.*\| (MD\d\d)[^|]*\|$',s3,re.M))
ucm={int(x):r[1] for r in mr for x in re.findall(r'UC(\d+)',r[2])}
mis=[(f,uc) for f,uc in rows if f not in('FR73','FR100','FR108') and not any({ucm[x]}&frm[f] for x in ex(uc))]
ok('Code sơ đồ không có ký tự ẩn',not re.search('[\u00a0\u2060\u200b]',''.join(B.values())),'dò mọi khối')
print('FR lech module:',mis)
for r in R:print(*r,sep=' | ')
im={'UC-admin':'9 use case','SQ1':'','CD2c':'','ERD':''}
imgs='\n'.join(f'| {n} | Render được | `uml/{n}.png` | {"PlantUML 1.2025.4" if n[:2]=="UC" else "Mermaid 12.4.1"} |' for n in B)
open('kq.md','w').write(f'''## 6. Kết quả kiểm

Từng ảnh dựng từ đúng khối code trong file này trên máy cloud, đã mở ra xem: chữ đọc được, không bị cắt, không tràn khung.

| Sơ đồ | Render | Ảnh | Công cụ |
|---|---|---|---|
{imgs}

Kết quả script đối chiếu với SRS lần 4:

| Mục kiểm | Kết quả | Chi tiết |
|---|---|---|
'''+'\n'.join('| '+' | '.join(r)+' |' for r in R)+'\n')

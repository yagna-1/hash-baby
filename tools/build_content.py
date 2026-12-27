"""Builds app/src/main/assets/content.json from the hand written text in tools/."""
import json,sys
sys.path.insert(0,"tools")
from new_foods import rows
from about_foods import ABOUT
from journey import STAGES,CRY
from guide import GUIDE,AGES,NEW
import indian_foods as IN
from backing import backing, ICMR
P="app/src/main/assets/content.json"
c=json.load(open(P))
names={f["name"] for f in c["foods"]}
emoji={f["group"]:f["emoji"] for f in c["foods"]}
emoji.setdefault("Dishes","🍲")
indian={r["name"]:r for r in IN.rows()}
for r in rows():
    if r["name"] in names: continue
    f={k:r.get(k,"") for k in ("name","local","prep","older","allergen","choking","group")}
    f["minMonths"]=6; f["emoji"]=emoji.get(f["group"],"🍽"); c["foods"].append(f)
for n,r in indian.items():
    old=next((x for x in c["foods"] if x["name"]==n),None)
    if old: old.update({k:r[k] for k in ("local","prep","older","allergen","choking","group","minMonths")})
    else:
        f={k:r[k] for k in ("name","local","prep","older","allergen","choking","group","minMonths")}
        f["emoji"]=emoji.get(f["group"],"🍽"); c["foods"].append(f)
    ABOUT[n]=(r["nutrients"],r["about"])
missing=[f["name"] for f in c["foods"] if f["name"] not in ABOUT]
extra=[n for n in ABOUT if n not in {f["name"] for f in c["foods"]}]
if missing or extra: sys.exit(f"missing {missing}\nextra {extra}")
for f in c["foods"]:
    nutrients,about=ABOUT[f["name"]]
    f["nutrients"]=[n.strip() for n in nutrients.split(",")]; f["about"]=about; f["icmr"]=f["name"] in ICMR
    f["minMonths"],f["basis"],f["why"]=backing(f["name"],f["minMonths"])
for lo,hi,m,why,fix in NEW:
    if m not in [x["mistake"] for x in c["mistakes"]]: c["mistakes"].append(dict(mistake=m,why=why,fix=fix))
for m in c["mistakes"]:
    m["min"],m["max"]=AGES.get(m["mistake"]) or next((n[0],n[1]) for n in NEW if n[2]==m["mistake"])
c["guide"]=GUIDE
unknown=[n for n in ICMR if n not in {f["name"] for f in c["foods"]}]
if unknown: sys.exit(f"ICMR list has unknown foods {unknown}")
for f in c["foods"]:
    if f["name"] in ("Raw papaya","Wood apple"): f["emoji"]="🧺"  # no photo: a basket, not a wrong fruit
c["version"]="0.5"; c["journey"]=STAGES; c["cry"]=CRY
json.dump(c,open(P,"w"),ensure_ascii=False,indent=1)
print(len(c["foods"]),"foods",len(c["play"]),"play",len(STAGES),"stages")

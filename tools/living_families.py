"""Connect the runtime mob rows with declarations, goals and possible test locations.
Call from living_inventory.py, or with a survey directory and output directory.
The source indices are search aids. A source hit does not prove a route was run.
"""
import argparse
import csv
import re
from collections import Counter,defaultdict
from pathlib import Path


def read(table):
    with table.open(encoding="utf-8-sig",newline="") as f:
        return list(csv.DictReader(f,delimiter="\t"))


def tab(path,cols,rows):
    with path.open("w",encoding="utf-8",newline="") as f:
        w=csv.writer(f,delimiter="\t",lineterminator="\n")
        w.writerow(cols.split())
        w.writerows(rows)


def assign(path):
    text=path.read_text(encoding="utf8").split("public enum Kindred {")[1].split('UNKNOWN("","");')[0]
    entries={}
    for kind,args in re.findall(r"([A-Z]+)\((.*?)\),",text,re.S):
        mod,base=args.split(',')
        for ns,v in [('minecraft',base),('wildercord',mod)]:
            for key in ''.join(re.findall(r'"([^"]*)"',v)).split():
                name=ns+':'+key
                if name in entries:
                    raise ValueError("Duplicate family for "+name)
                entries[name]=kind
    return entries


def pages(source,out,root):
    src=root/'src/main/java/dev/wildercord'
    families=assign(src/'folk/Kindred.java')
    all_actors=read(source/'actors.tsv')
    jobs=read(source/'jobs.tsv')
    schools=read(source/'schools.tsv')
    fields=defaultdict(list)
    for row in read(source/'type_fields.tsv'):
        fields[row['class']].append(row)
    roster={r['id']:r for r in all_actors if r['category']=='mob'}
    missing=set(roster)^{k for k,v in families.items() if v!='EXCLUDED'}
    if missing:
        raise SystemExit("Reconcile active families with this native survey: "+', '.join(sorted(missing)))
    identifiers=defaultdict(set)
    for k,r in roster.items():
        c=r['class'].rsplit('.',1)[-1]
        identifiers[c].add(k)
        for field in fields[c]:
            identifiers[Path(field['path']).stem+'.'+field['field']].add(k)
            identifiers[field['field']].add(k)
        if k.startswith("minecraft:"):
            identifiers["EntityTypes."+k.partition(':')[2].upper()].add(k)
    pattern=re.compile(r'\b(?:'+'|'.join(map(re.escape,sorted(identifiers,key=len,reverse=True)))+r')\b')
    tests=defaultdict(set)
    references=defaultdict(set)
    origins=defaultdict(set)
    for area in ('main','gametest','client'):
        for path in sorted((root/'src'/area/'java/dev/wildercord').rglob("*.java")):
            text=path.read_text(encoding='utf8')
            relative=path.relative_to(root).as_posix()
            for token in set(pattern.findall(text)):
                for key in identifiers[token]:
                    references[key].add(relative)
                    if area=='gametest':tests[key].add(path.stem)
            if area!='main':continue
            for i,line in enumerate(text.splitlines()):
                if not re.search(r"\b(?:spawn\w*|create|addFreshEntity\w*|convertTo|getBreedOffspring|new|register\w*|setOwner|tame)\b",line,re.I):continue
                for token in set(pattern.findall(line)):
                    for k in identifiers[token]:
                        if not k.startswith('wildercord:') and '.' not in token:continue
                        label='declaration' if 'EntityType<' in line else 'factory or use'
                        origins[k].add((relative,i+1,label,line.strip()[:185]))
    routes=[]
    def brief(e):
        return ', '.join(a.partition(':')[0]+' '+a.rpartition('.')[2] for a in e.split(',') if a)
    profiles=[]
    for k,a in sorted(roster.items()):
        identity=a['class'].split('.')[-1]
        family=families[k]
        if k=="wildercord:rusk":
            policy="RuskBond, keeper journal and scent requests"
        elif family in {'HOUND','CAT','GRAZER','LITTLE','FLIER','SHORE','SWIM','MOUNT'}:
            policy='AnimalDay in idle gaps'
        elif family in {'PACK','AMBUSH','REEF','HUNTER'}:
            policy='HoldGround after harm or a witnessed loss'
        else:
            policy='Existing AI and Life history'
        base=' | '.join(row['path']+'#L'+row['line'] for row in fields[identity])
        task=' | '.join(sorted(tests[k]))
        profiles.append([k,family,policy,identity,a['summon'],base,brief(a['default_goals']),a['renderer'],a['carrier'],len(origins[k]),len(references[k]),task])
        routes.extend([[k,*entry] for entry in sorted(origins[k])])
    out.mkdir(exist_ok=True,parents=True)
    tab(out/'coverage.tsv','id family behaviour class summonable declaration vanilla_or_existing_priorities renderer carrier factory_candidates source_files native_test_candidates',profiles)
    tab(out/'appearances.tsv','id source line kind context',routes)
    roles=[]
    for r in schools:
        roles.append(['wildercord:sword_master',r['school'],'master',1,'style and stance'])
        for rank in r['ranks'].strip('[]').split(', '):
            roles.append(['wildercord:sect_member',r['school'],rank,'','school and rank, not a count of individuals'])
    for j in jobs:
        roles.append(['wildercord:oathhold_citizen',j['office'],j['role'],j['posts'],'planned posts, not a distinct controller per job'])
    tab(out/'roles.tsv','actor affiliation role planned distinction',roles)
    variants=[]
    for k,a in sorted(roster.items()):
        if not k.startswith('wildercord:'):continue
        classes=a['inheritance'].split(',')
        for name in classes:
            if not name.startswith("dev.wildercord."): continue
            path=root/"src/main/java"/(name.partition('$')[0].replace('.','/')+'.java')
            if not path.is_file():continue
            for i,s in enumerate(path.read_text(encoding="utf8").splitlines(),1):
                if re.search(r'(?:public|private|protected|final|[ \t]) (?:enum \w+|(?:static )?(?:final )?(?:int|String|byte|boolean|UUID|EntityDataAccessor<[^>]+>) \w*(?:variant|skin|rank|persona|age\b|baby|promotion|grade|coat|attitude|school|story|name|nature|gender|owner|colou?r|kind|role|appearance|marking|family|breed|speckle|typeid|stage|style|trait)\w*)',s,re.I):
                    variants.append([k,path.relative_to(root).as_posix(),i,s.strip()[:175]])
    tab(out/'variant-sources.tsv','id source line inspect',variants)
    print(len(profiles),'mob types',len(roles),'role rows',len(routes),'possible factories',len(variants),'variant declarations')
    print(dict(Counter(families[k] for k in roster)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("survey",type=Path)
    p.add_argument("out",type=Path)
    p.add_argument("--root",type=Path,default=Path.cwd())
    cli=p.parse_args()
    pages(cli.survey.resolve(),cli.out.resolve(),cli.root.resolve())

"""Rebuild the street walks from a fresh room-survey native run.

Use JDK 25, NumPy and SciPy (tested with SciPy 1.18.1). The solver runs
off line. It never reads a world. Re-run with --check to compare bytes.
The first part of the measurement omits only the generated extra beds.
"""
import argparse
import subprocess
import shutil
import tempfile
import hashlib
import numpy as np
from scipy.sparse import csr_matrix
from scipy.sparse.csgraph import min_weight_full_bipartite_matching
import csv
from pathlib import Path


HERE=Path(__file__).resolve().parent
BASE=HERE.parents[1]
ASSET=BASE/'src/main/resources/wildercord/oathhold/ways.bin.gz'


def match(folder):
    people=list(csv.DictReader((folder/"people.tsv").open(encoding="utf8"),delimiter="\t"))
    old=set(tuple(map(int,row.split("\t")[:3])) for row in (folder/"leases.tsv").read_text(encoding="utf8").splitlines())
    n=len(people)
    posts=np.array([[int(r[k]) for k in ('x','y','z')]for r in people])
    i,j,steps=np.fromfile(folder/'choices.bin',dtype='>i4').astype(np.int32).reshape(-1,3).T
    q=np.loadtxt(folder/'bunks.tsv',dtype=np.int32)
    m=len(q)
    # Prefer shorter routes, a usable existing room, then a lower floor
    # on a tie. Account for the extra time on the stairs.
    weights=(steps+2)**2+steps+q[j,4]*1820+np.abs(posts[i,1]-q[j,1])*8
    row=np.r_[i,np.arange(n)]
    col=np.r_[j,m+np.arange(n)]
    v=np.r_[weights,np.full(n,5000000,dtype=np.int32)]
    a=csr_matrix((v,(row,col)),shape=(n,n+m))
    u,w=min_weight_full_bipartite_matching(a)
    assert np.array_equal(u,np.arange(n))
    dist=csr_matrix((steps,(i,j)),shape=(n,m))
    actual=(w<m);chosen=np.full((n,2),-1,dtype=int)
    chosen[actual,0]=w[actual]
    chosen[actual,1]=dist[u[actual],w[actual]].A1
    np.savetxt(folder/"rooms.tsv",chosen,fmt="%d",delimiter="\t")
    print("located",sum(actual),"assigned spare",sum(q[w[actual],4]),"outliers",sum(~actual)-len(old))
    print("steps",np.quantile(chosen[actual,1],[0,.25,.5,.75,.85,.9,.95,.99,1]))
    vacant={tuple(posts[k]) for k in range(n) if not actual[k]}
    if old!=vacant or len(np.unique(w[actual]))!=actual.sum():
        raise RuntimeError(f"unhoused {vacant-old}, double-booked {old-vacant}")


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("survey",type=Path,nargs="?",default=BASE/"build/oathhold-survey")
    parser.add_argument("--check",action="store_true")
    args=parser.parse_args()
    with tempfile.TemporaryDirectory(prefix="oathhold-streets-") as d:
        work=Path(d)
        for name in ["stone.bin.gz","palette.tsv","people.tsv","leases.tsv"]:
            shutil.copyfile(args.survey/name,work/name)
        subprocess.run(["javac","-encoding","UTF-8","-proc:none","-d",d,
                        *[str(HERE/(n+".java")) for n in ("Atlas","Berths","Write")]],check=True)
        java=["java","-Xmx3384m","-cp",d]
        subprocess.run([*java,"Berths",d,"3","292","184"],check=True)
        match(work)
        subprocess.run([*java,"Write",d],check=True)
        expected=(work/"ways.bin.gz").read_bytes()
        print(len(expected),"bytes",hashlib.sha256(expected).hexdigest())
        if args.check:
            if expected!=ASSET.read_bytes():
                raise SystemExit("Street walks have changed. Rebuild and test against a fresh survey.")
        else:
            ASSET.parent.mkdir(exist_ok=True,parents=True)
            ASSET.write_bytes(expected)


if __name__=="__main__":
    main()

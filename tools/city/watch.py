"""Plan night inspections over existing Oathhold paving, away from occupied posts.
Rebuild after tools/city/rooms.py, then check with --check. No world access.
"""
from pathlib import Path
from collections import Counter, defaultdict, deque
from struct import unpack, calcsize
import argparse
import gzip

FOLDER = Path(__file__).resolve().parents[2] / 'src/main/resources/wildercord/oathhold'
GRID = (128, 262144, -128, -262144)
LIMIT = 66


def at(x, y, z):
    return ((z + 1024) << 18) + ((x + 1024) << 7) + y + 12


def xyz(tile):
    return ((tile >> 7 & 2047) - 1024, (tile & 127) - 12, (tile >> 18 & 2047) - 1024)


def mix(k):
    k = (k ^ (k >> 16)) * 0x7feb352d & 0xffffffff
    k = (k ^ (k >> 15)) * 0x846ca68b & 0xffffffff
    return k ^ (k >> 16)


def night(cell):
    return mix(cell) % 8 < 3


def paths():
    with gzip.open(FOLDER / 'ways.bin.gz', 'rb') as stream:
        def get(fmt):
            return unpack(">" + fmt, stream.read(calcsize(">" + fmt)))
        stamp, count = get('II')
        assert stamp == 0x57434D31
        for _ in range(count):
            post, length = get('IH')
            role = stream.read(length).decode("utf-8")
            get('IB')
            for route in range(5):
                if route:
                    get('BI')
                n, = get('H')
                data = stream.read(n)
                assert len(data) == n
                yield post, role, route, data
        assert not stream.read()

class WatchBook:
    """Shared, reversible paving. No bedrooms, doors or shortcuts over walls."""

    def __init__(self):
        self.graph = defaultdict(set)
        self.posts = {}
        self.traffic = Counter()
        self.near = {}
        for post, role, route, walk in paths():
            self.posts[post] = role
            here = post
            if route == 0:
                continue
            last_floor = False
            for turn in walk:
                there = here + GRID[turn & 3] + ((turn >> 2) & 3) - 1
                hold = bool(turn & 112)
                if not hold and not last_floor and (turn & 12) == 4:
                    self.graph[here].add(there)
                    self.graph[there].add(here)
                    if role != 'watchman':
                        self.traffic[there] += 1
                here, last_floor = there, hold
        self.watch = [p for p, k in self.posts.items() if k == 'watchman' and night(p)]
        self.zone(self.watch, 36)

    def zone(self, origins, reach):
        q = deque(origins)
        for mark in origins:
            self.near[mark] = 0
        while q:
            a = q.popleft()
            if self.near[a] < reach:
                for b in self.graph.get(a, ()):
                    if self.near.get(b, 999) > self.near[a] + 1:
                        self.near[b] = self.near[a] + 1
                        q.append(b)

    def walk(self, post):
        via = {post: None}
        dist = {post: 0}
        q = deque([post])
        while q:
            now = q.popleft()
            if dist[now] >= LIMIT:
                continue
            for direction in GRID:
                there = now + direction
                if there in self.graph.get(now, ()) and there not in via:
                    via[there] = now
                    dist[there] = dist[now] + 1
                    q.append(there)
        return via, dist

    def trace(self, via, goal):
        trail = [goal]
        while via[goal] is not None:
            goal = via[goal]
            trail.append(goal)
        return list(reversed(trail))

    def route(self, post):
        via, dist = self.walk(post)
        # The lane beside the Marigold curtain after the last round.
        # Avoid the four performers' marks and their rail.
        if post == at(-62, 1, 658) and at(-40, 1, 633) in via:
            return self.trace(via, at(-40, 1, 633))

        def score(cell):
            through = sum(min(self.traffic[p], 15) for p in self.graph.get(cell, ()))
            return min(self.near.get(cell, 40), 36) * 6 + through - abs(dist[cell] - 44) + mix(cell ^ post) % 10

        options = [cell for cell, steps in dist.items() if 21 <= steps <= 58
                   and cell not in self.posts and self.traffic[cell] >= 1
                   and self.near.get(cell, 40) >= 15 and len(self.graph[cell]) >= 3]
        if options:
            return self.trace(via, max(options, key=score))

    def issue(self):
        result = {}
        for post in sorted(self.watch, key=lambda p: (p != at(-62, 1, 658), p)):
            route = self.route(post)
            if route is None:
                continue
            self.zone([route[-1]], 24)
            result[post] = route
        return result

def write():
    book = WatchBook()
    rounds = book.issue()
    rows = ["# Watch post x y z and overnight walk in city space. Rebuild with tools/city/watch.py."]
    ends = set()
    for post, route in sorted(rounds.items()):
        assert route[-1] not in ends and route[-1] not in book.posts
        assert night(post) and book.posts[post] == "watchman"
        assert 22 <= len(route) <= 59 and post == route[0]
        ends.add(route[-1])
        codes = []
        for here, there in zip(route, route[1:]):
            assert there in book.graph[here] and here in book.graph[there]
            codes.append("ESWN"[GRID.index(there - here)])
        rows.append(" ".join(map(str, xyz(post))) + " " + "".join(codes))
    print(f"{len(rounds)} crossing inspections. {len(book.watch) - len(rounds)} other night posts keep their local checks.")
    return ("\n".join(rows) + "\n").encode("ascii")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    options = parser.parse_args()
    planned = write()
    output = FOLDER / "night-watch.txt"
    if options.check:
        if output.read_bytes().replace(b"\r\n", b"\n") != planned:
            raise SystemExit("The patrol sheet differs. Re-run python tools/city/watch.py")
    else:
        output.write_bytes(planned)

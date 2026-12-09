"""Removes from each res/values-*/strings_plus.xml the strings that strings.xml in the same
folder now defines too, after the original Thumb Key translated them. Two files defining one
string break the build. Prints the removed names; changes nothing when there are none."""

import re
import sys
from pathlib import Path

NAME = re.compile(r'<(?:string|plurals|string-array)\s+name="([^"]+)"')

res = Path(sys.argv[1] if len(sys.argv) > 1 else "app/src/main/res")
for plus in sorted(res.glob("values*/strings_plus.xml")):
    main = plus.with_name("strings.xml")
    if not main.exists():
        continue
    defined = set(NAME.findall(main.read_text(encoding="utf-8")))
    kept, dropped = [], []
    for line in plus.read_text(encoding="utf-8").splitlines(keepends=True):
        match = NAME.search(line)
        if match and match.group(1) in defined:
            dropped.append(match.group(1))
        else:
            kept.append(line)
    if dropped:
        plus.write_text("".join(kept), encoding="utf-8")
        print(f"{plus}: {', '.join(dropped)}")

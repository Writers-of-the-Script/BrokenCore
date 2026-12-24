with open("./efx-presets.h", "r") as f:
    lines = f.readlines()

presets: dict[str, str] = {}
iter_ = lines.__iter__()

while True:
    try:
        item = iter_.__next__()

        if item.startswith("#define") and item.strip().endswith("\\"):
            name = item.split(" ")[1]
            content = iter_.__next__().strip()

            presets[name] = content
    except StopIteration:
        break

out: list[str] = []

for k, v in presets.items():
    v = v.removeprefix("{").removesuffix("}").strip()
    parts: list[str] = []
    inside = False
    cur = ""

    for ch in v:
        if ch == "{":
            inside = True
        elif ch == "}":
            inside = False
        elif ch == "," and not inside:
            parts.append(cur.strip())
            cur = ""
        else:
            cur += ch

    parts.append(cur.strip())

    args: list[str] = []

    for item in parts:
        item = item.strip()

        if "," in item:
            args.append(f"floatArrayOf({item})")
        else:
            args.append(item)

    out.append(f"@JvmField val {k} = ReverbPreset({', '.join(args)})")

print("\n".join(out))

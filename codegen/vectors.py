OPS = {
    "plus": "add",
    "times": "mul",
    "div": "div",
    "minus": "sub",
}

TYPES = {
    "f": "Float",
    "d": "Double",
    "i": "Int",
}

SIZES = [2, 3, 4]

code = ""

for size in SIZES:
    for (kt, joml) in OPS.items():
        for (jty, kty) in TYPES.items():
            code += f"operator fun Vector{size}{jty}c.{kt}(other: Vector{size}{jty}c): Vector{size}{jty} = {joml}(other, Vector{size}{jty}())\n"
            code += f"operator fun Vector{size}{jty}c.{kt}(other: Number): Vector{size}{jty} = {joml}(other.to{kty}(), Vector{size}{jty}())\n"
            code += "\n"

print(code)

"""How often this study finds a true ratio of costs, by simulation: power.py SESSION_SD TASK_SD (standard deviations of the logarithm of the cost)."""
import math, random, sys, time
sess, eff = map(float, sys.argv[1:])
rnd = random.Random(1)
def p(ds):
    """Two-sided sign-flip p: all sums built by doubling, half of the flips, as the other half mirrors it."""
    sums = [ds[0]]
    for d in ds[1:]:
        sums = [s + d for s in sums] + [s - d for s in sums]
    o = abs(sum(ds)) - 1e-12
    return sum(abs(s) >= o for s in sums) / len(sums)
def power(r, n=4000):
    return round(sum(p([math.log(r) + rnd.gauss(0, eff) + rnd.gauss(0, sess * math.sqrt(2 / 3)) for _ in range(8)]) <= .05 for _ in range(n)) / n, 2)
t = time.time()
print("session sd", sess, "task sd", eff, {r: power(r) for r in (1, 1.1, 1.15, 1.2, 1.3, 1.4)}, f"{time.time()-t:.1f}s")

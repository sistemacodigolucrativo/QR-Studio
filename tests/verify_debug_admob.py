"""Check the actual generated prodDebug resources and constants, not only source text."""
from pathlib import Path
import json
import re

root = Path(__file__).resolve().parents[1]
config = json.loads((root / "config/universal-build-admob.json").read_text(encoding="utf-8"))
generated = root / "app/build/generated"
def is_prod_debug(path):
    return "prodDebug" in path.parts or ("prod" in path.parts and "debug" in path.parts)


build_configs = [p for p in generated.rglob("BuildConfig.java") if is_prod_debug(p)]
assert len(build_configs) == 1, f"Expected one generated prodDebug BuildConfig, got {build_configs}"
source = build_configs[0].read_text(encoding="utf-8")
mode = "off" if config["mode"] == "off" else "test"
assert re.search(r'ADS_MODE\s*=\s*"' + mode + r'"', source), "prodDebug has unsafe mode"
demo_publisher = "ca-app-pub-3940256099942544"
assert demo_publisher + "~3347511713" in source
units = re.findall(r'ADS_[A-Z]+_ID\s*=\s*"([^"]+)"', source)
assert len(units) == 7 and all(x.startswith(demo_publisher) for x in units), units
resources = [p for p in generated.rglob("*.xml") if is_prod_debug(p) and "ub_admob_app_id" in p.read_text(encoding="utf-8")]
assert resources, "prodDebug generated AdMob manifest resource missing"
assert all(demo_publisher + "~3347511713" in p.read_text(encoding="utf-8") for p in resources)
print("prodDebug: demo IDs and safe mode verified")

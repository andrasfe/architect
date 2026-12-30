"""The two money rules of this trial: never an API key, never paid overage. And: leave the person some of the week."""
import os, sys
KEYS = ("ANTHROPIC_API_KEY", "ANTHROPIC_AUTH_TOKEN", "CLAUDE_CODE_USE_BEDROCK", "CLAUDE_CODE_USE_VERTEX")
STOP_AT = 0.80          # of any usage window of the subscription


def refuse_keys():
    bad = [k for k in KEYS if os.environ.get(k)]
    if bad:
        sys.exit(f"refused: {', '.join(bad)} is set; this trial runs on the subscription only")


def problem(event):
    """Why a run must stop at this line of Claude Code's output, or None."""
    if event.get("type") == "system" and event.get("subtype") == "init" and event.get("apiKeySource") != "none":
        return f"api key in use ({event.get('apiKeySource')})"
    if event.get("type") == "rate_limit_event":
        i = event.get("rate_limit_info") or {}
        if i.get("isUsingOverage"):
            return "paid overage"
        for w, u in (i.get("unifiedWindows") or {}).items():
            if (u.get("utilization") or 0) >= STOP_AT:
                return f"usage window {w} at {u['utilization']:.0%}"
    return None

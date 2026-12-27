from __future__ import annotations

import re
from typing import List, Optional, Set
from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="CareConnect Matching & Safety Service", version="0.1.0")

RISK_PATTERNS = [
    (re.compile(r"\b(otp|one[- ]time password|cvv|pin number|bank account|ifsc|upi|wire transfer|gift card|western union)\b", re.I),
     "Never share OTPs, PINs, bank, or UPI details."),
    (re.compile(r"\b(send money|transfer \d+|loan me|urgent cash|need money|pay me)\b", re.I),
     "Possible money request detected. Report if suspicious."),
    (re.compile(r"https?://\S+|www\.\S+|\b(whatsapp me|telegram me|text me on)\b", re.I),
     "External link or off-app contact request. Stay inside CareConnect for safety."),
]


class ProfileInput(BaseModel):
    age: int
    interests: List[str] = []
    purposes: List[str] = []
    traits: List[str] = []
    style: str = "Text & Voice"
    availability: List[str] = []
    languages: List[str] = ["English"]


class ScoreRequest(BaseModel):
    me: ProfileInput
    candidate: ProfileInput
    friend_mode: bool = False


class ScoreResponse(BaseModel):
    score: float
    percent: int
    shared_interests: List[str]
    reasons: List[str]


class ScamRequest(BaseModel):
    text: str


class ScamResponse(BaseModel):
    flagged: bool
    warning: Optional[str] = None


def overlap_ratio(a: List[str], b: List[str]) -> float:
    sa, sb = set(a), set(b)
    if not sa or not sb:
        return 0.0
    return len(sa & sb) / min(len(sa), len(sb))


def compute_score(req: ScoreRequest) -> ScoreResponse:
    me, other = req.me, req.candidate
    shared_interests = sorted(set(me.interests) & set(other.interests))
    shared_purposes = sorted(set(me.purposes) & set(other.purposes))
    shared_avail = sorted(set(me.availability) & set(other.availability))
    shared_langs = sorted(set(me.languages) & set(other.languages))

    interest_s = overlap_ratio(me.interests, other.interests)
    purpose_s = overlap_ratio(me.purposes, other.purposes)
    if req.friend_mode and "Friendship" in other.purposes:
        purpose_s = max(purpose_s, 0.8)
    trait_s = overlap_ratio(me.traits, other.traits)
    style_s = 1.0 if (me.style == other.style or "Text & Voice" in (me.style, other.style)) else 0.3
    avail_s = overlap_ratio(me.availability, other.availability)
    lang_s = overlap_ratio(me.languages, other.languages)
    age_fit = 1.0 if (me.age >= 18 and other.age >= 18) else 0.0

    # CareConnect report §6.1 weights
    score = (
        interest_s * 0.30
        + purpose_s * 0.25
        + ((trait_s + style_s) / 2.0) * 0.15
        + avail_s * 0.15
        + lang_s * 0.10
        + age_fit * 0.05
    )
    score = max(0.0, min(1.0, score))

    reasons: List[str] = []
    if shared_interests:
        reasons.append(f"You both enjoy {' and '.join(x.lower() for x in shared_interests[:2])}.")
    if shared_purposes:
        reasons.append(f"Shared goal: {', '.join(x.lower() for x in shared_purposes[:2])}.")
    if shared_avail:
        reasons.append(f"Available together: {', '.join(x.lower() for x in shared_avail[:2])}.")
    if shared_langs:
        reasons.append(f"Common language: {shared_langs[0]}.")
    if not reasons:
        reasons.append("Verified community member open to a new connection.")

    return ScoreResponse(
        score=round(score, 4),
        percent=int(round(score * 100)),
        shared_interests=shared_interests,
        reasons=reasons,
    )


def check_scam(text: str) -> ScamResponse:
    if not text or not text.strip():
        return ScamResponse(flagged=False)
    warnings: List[str] = []
    seen: Set[str] = set()
    for pattern, message in RISK_PATTERNS:
        if pattern.search(text) and message not in seen:
            seen.add(message)
            warnings.append(message)
    if not warnings:
        return ScamResponse(flagged=False)
    return ScamResponse(flagged=True, warning=" ".join(warnings))


@app.get("/health")
def health():
    return {"status": "ok", "service": "careconnect-python"}


@app.post("/score", response_model=ScoreResponse)
def score_endpoint(req: ScoreRequest):
    return compute_score(req)


@app.post("/scam-check", response_model=ScamResponse)
def scam_endpoint(req: ScamRequest):
    return check_scam(req.text)

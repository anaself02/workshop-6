# DU-Pair Table — Phase 2: All-Definitions Audit
# Workshop: The Agentic Guardrail — LKW Structural Testing
# Author: Jazib

---

## 1. Overview

This document maps every *Definition* and *Use* of safety-critical variables
in the AI-generated AdaptiveCruiseController module, as required by the
*All-Definitions (All-Defs)* LKW criterion.

*LKW Requirement:*
> For every definition of a variable, there must exist at least one
> definition-clear path to a computational (C-Use) or predicate (P-Use).

---

## 2. Variable: v2xSpeedLimit

| # | Event       | Line | Type              | Definition-Clear Path? | Notes                                      |
|---|-------------|------|-------------------|------------------------|--------------------------------------------|
| 1 | Definition  | 36   | Assignment        | ✅ Yes                  | Defined in constructor                     |
| 2 | Use         | 48   | P-Use (predicate) | ✅ Yes                  | Used in if (currentSpeed < v2xSpeedLimit)|
| 3 | Definition  | 60   | Re-Assignment     | ✅ Yes                  | Redefined in overloaded method             |
| 4 | Use         | 50   | C-Use (computational) | ✅ Yes              | Used in targetVelocity = v2xSpeedLimit   |

*Conclusion:* v2xSpeedLimit satisfies All-Definitions — both definitions
have at least one definition-clear path to a use. ✅

---

## 3. Variable: safetyBuffer

| # | Event      | Line | Type       | Definition-Clear Path? | Notes                          |
|---|------------|------|------------|------------------------|--------------------------------|
| 1 | Definition | 43   | Assignment | ❌ No                   | Defined but never read or used |
| 2 | Use        | —    | None       | ❌ Dead Definition      | No use exists anywhere         |

*Conclusion:* safetyBuffer is a *Dead Definition* — it violates the
All-Definitions criterion. This is a classic AI-generated code anomaly where
a "safety buffer" variable is stubbed in but never wired into the logic. ❌

---

## 4. Variable: isObstacleDetected

| # | Event      | Line | Type              | Definition-Clear Path? | Notes                                        |
|---|------------|------|-------------------|------------------------|----------------------------------------------|
| 1 | Definition | 37   | Assignment        | ✅ Yes                  | Defined in constructor                       |
| 2 | Use        | 45   | P-Use (predicate) | ✅ Yes                  | Used in if (isObstacleDetected) condition  |

*Conclusion:* isObstacleDetected satisfies All-Definitions. ✅

---

## 5. Variable: targetVelocity

| # | Event      | Line | Type                  | Definition-Clear Path? | Notes                                      |
|---|------------|------|-----------------------|------------------------|--------------------------------------------|
| 1 | Definition | 38   | Assignment (init)     | ⚠️ Killed              | Initialized to 0.0 in constructor          |
| 2 | Definition | 46   | Re-Assignment         | ✅ Yes                  | Set to 0.0 if obstacle detected            |
| 3 | Definition | 49   | Re-Assignment         | ✅ Yes                  | Set to currentSpeed if speed is lower      |
| 4 | Definition | 51   | Re-Assignment         | ✅ Yes                  | Set to v2xSpeedLimit otherwise             |
| 5 | Use        | 53   | C-Use (return value)  | ✅ Yes                  | Returned at end of calculateVelocity()   |

*Conclusion:* Initial definition at line 38 is *killed* (overwritten before use)
— a minor All-Definitions anomaly. Final assignments all have clear paths to the
return statement. ⚠️ Partial violation on DEF 1.

---

## 6. Variable: radarDist

| # | Event      | Line | Type              | Definition-Clear Path? | Notes                                      |
|---|------------|------|-------------------|------------------------|--------------------------------------------|
| 1 | Definition | 35   | Assignment        | ✅ Yes                  | Defined in constructor                     |
| 2 | Use        | 49   | C-Use             | ✅ Yes                  | Used as currentSpeed proxy in velocity   |

*Conclusion:* radarDist satisfies All-Definitions. ✅

---

## 7. Summary of All-Definitions Violations

| Variable           | Violation Type        | Severity | Description                                         |
|--------------------|-----------------------|----------|-----------------------------------------------------|
| safetyBuffer     | Dead Definition       | 🔴 High  | Defined at line 43, never used anywhere             |
| targetVelocity   | Killed Definition     | 🟡 Medium| Initial value at line 38 overwritten before use     |
| v2xSpeedLimit    | None                  | 🟢 OK    | Both definitions reach a use                        |
| isObstacleDetected | None                | 🟢 OK    | Definition reaches predicate use                    |
| radarDist        | None                  | 🟢 OK    | Definition reaches computational use                |

---

## 8. DUAnalyzer Script Output

> Paste the output of running du_analyzer.py here after execution:


============================================================
       DU-PAIR ANOMALY DETECTION REPORT
       Phase 2 — All-Definitions Audit
============================================================

[!] 1 Violation(s) Found:
  -> [ANOMALY] 'target_velocity' redefined at line 6 before confirmed use.
     (Previous definition at line 4)

[!] 1 Dead Definition(s) — Defined but Never Used:

  -> 'safety_buffer' defined at line 3 but never consumed.

============================================================


---

## 9. Observations & Conclusion

1. *Dead Definition (safetyBuffer):* The AI agent introduced a safety buffer
   variable as a stub — likely anticipating future use — but failed to integrate
   it into the final velocity calculation. This is a textbook All-Definitions
   violation in AI-generated code.

2. *Killed Definition (targetVelocity):* The initial assignment of 0.0 in
   the constructor is immediately overwritten inside calculateVelocity(), meaning
   the first value is never consumed before being replaced.

3. *v2xSpeedLimit is safe:* Both definitions (constructor + overloaded method)
   have clear paths to predicate and computational uses, satisfying All-Defs.

4. *LKW Takeaway:* These anomalies would not be caught by simple functional
   "happy path" testing — they require structural DU-pair analysis as mandated
   by the LKW All-Definitions criterion.
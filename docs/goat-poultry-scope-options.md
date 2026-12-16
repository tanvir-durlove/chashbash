# ছাগল/পোল্ট্রি scope — options for Tanvir's decision

Status: prep only, nothing user-facing added (testing plan: no half features).
Internal `LivestockSpecies` model now exists so any option slots in without
rework; cattle remains the only enabled species.

## Option A — MVP-তে নেই, পরে (recommended default)
Cattle + crops ship Jan 2027; goat/poultry added post-launch with researched
prices/training. Pros: focus, data quality, review capacity. Cons: users
starting smaller (goat/poultry need far less capital) wait.

## Option B — শুধু পরিকল্পনা (planning-only)
Budget/count calculator like cattle (animal price, shed, feed, income range
with source/confidence) for goat and/or poultry; training/triage later.
Needs: price research per species (goat: Black Bengal breed prices, feed,
housing; poultry: layer/broiler chick, feed conversion, shed, egg/meat price,
mortality/disease risk ranges), vet/agronomist review. Est. one research
pass + one PR per species.

## Option C — পূর্ণ (planning + training + triage)
As B plus lesson paths and red-flag triage (never diagnosis/dose; poultry
disease spreads fast, so escalation text needs vet review). Largest scope;
risks delaying January target.

## Recommendation
A for launch, B as first post-launch release (goat before poultry: lower
disease-outbreak risk, common youth entry point). Tanvir to confirm; until
then no goat/poultry UI, strings, or seed prices are added.

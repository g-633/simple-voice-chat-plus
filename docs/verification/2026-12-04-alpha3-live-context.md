# Alpha.3 diagnostic live evidence

Owner manually visited hub, MP1 and MP2. Exact installed diagnostic
binary 323c473c9e585266840d53a97a11556f6c08b8f9bacfd01941c14d88bb739d35.
Three distinct diagnostic records in latest.log: hub UNKNOWN with
fresh TAB and sole footer mismatch, MP group STABILIZING and then
CANDIDATE with exact original signature and fresh TAB. Diagnostic
deduplication means the two MP visits cannot be independently
attributed; the original alpha.2 MP failures remain unexplained.
No voice behavior or timing acceptance claimed.

Added one locally observed complete hub signature variant, differing
only in footer digest, to the closed QA instance's registry. Original
five records retained; six exact signatures for five groups.
No classifier relaxation, wildcards, automatic learning, JAR change
or public signature data. Previous registry SHA256:
43e7d8728d73c2f9dae44b491180cc8b118232ea7a714af8ece50f6f1d28dbc1.
Updated registry SHA256:
39d7d7e30b775f513c535f29e5cc128a95965dc487ab0e1053af518ee914d9ec.
Backup .voiceplus-registry-backup-00a3cfou inside QA instance.
Actual registry parser and 40-tick fixture replay passed all six
signatures. Other running instance left untouched. No client launch.
Next: restart QA and confirm hub and each MP visit separately.
Further unknown signatures require evidence; do not treat a single
footer variation as proof that footer is globally dispensable.
